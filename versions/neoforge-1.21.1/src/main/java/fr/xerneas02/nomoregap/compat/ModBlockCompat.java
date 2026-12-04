package fr.xerneas02.nomoregap.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import fr.xerneas02.nomoregap.NoMoreGap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.ModList;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Automatic compatibility registry for blocks from other mods (and vanilla).
 *
 * <p>Blocks are detected through the NeoForge/vanilla block registry. For every block,
 * each block state's collision ({@link VoxelShape}) bounding boxes are analysed and stored
 * in {@code config/nomoregap/compat/blocks.json}, together with a fingerprint of the
 * installed mod list. When a mod is added, removed or updated, the fingerprint changes
 * and the data is rescanned automatically at startup; otherwise the saved data is reused.
 *
 * <p>Blocks whose behaviour cannot be handled automatically can be given a specific
 * adapter (see {@link #registerAdapter}) or overridden in the JSON file.
 */
public final class ModBlockCompat {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIR = FMLPaths.CONFIGDIR.get().resolve("nomoregap").resolve("compat");
    private static final Path FILE = DIR.resolve("blocks.json");

    private static final Map<String, BlockEntry> ENTRIES = new HashMap<>();
    private static final Map<String, CompatAdapter> ADAPTERS = new HashMap<>();
    private static String fingerprint = "";

    private ModBlockCompat() {}

    /** Per-block recorded data. {@code states} maps a state key ("prop=value,...") to hitboxes. */
    public record BlockEntry(String block, boolean entityBlock, boolean allowed, String adapter,
                             Map<String, List<double[]>> states) {}

    public interface CompatAdapter {
        default boolean isAllowed(BlockState state) { return true; }
        /** Return null to fall back to the recorded/live shape. */
        default VoxelShape shape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return null; }
    }

    public static void registerAdapter(String key, CompatAdapter adapter) {
        ADAPTERS.put(key, adapter);
    }

    public static Path file() { return FILE; }

    public static synchronized void load() {
        ENTRIES.clear();
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE)) {
            Data data = GSON.fromJson(reader, Data.class);
            if (data == null || data.blocks == null) return;
            fingerprint = data.meta == null || data.meta.fingerprint == null ? "" : data.meta.fingerprint;
            for (BlockEntry entry : data.blocks) ENTRIES.put(entry.block(), entry);
        } catch (IOException | RuntimeException exception) {
            NoMoreGap.LOGGER.warn("Could not load {}. Using defaults.", FILE, exception);
        }
    }

    /** Rescan automatically when the installed mod set changed since the last scan. */
    public static synchronized void ensureFresh() {
        String current = currentFingerprint();
        if (!current.equals(fingerprint)) {
            NoMoreGap.LOGGER.info("Mod set changed (or no compat data yet): rescanning blocks.");
            scan();
        }
    }

    private static String currentFingerprint() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            TreeMap<String, String> mods = new TreeMap<>();
            for (var mod : ModList.get().getMods()) mods.put(mod.getModId(), mod.getVersion().toString());
            StringBuilder sb = new StringBuilder();
            mods.forEach((id, version) -> sb.append(id).append(':').append(version).append('\n'));
            return HexFormatHolder.hex(digest.digest(sb.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            return "unknown";
        }
    }

    /** Scans every registered block and writes {@code config/nomoregap/compat/blocks.json}. */
    public static synchronized int scan() {
        List<BlockEntry> entries = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (id == null) continue;
            boolean entityBlock = block instanceof EntityBlock;
            Map<String, List<double[]>> states = new TreeMap<>();
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                List<double[]> boxes = new ArrayList<>();
                VoxelShape shape;
                try {
                    shape = state.getCollisionShape(null, BlockPos.ZERO, CollisionContext.empty());
                } catch (RuntimeException exception) {
                    shape = Shapes.empty();
                }
                if (!shape.isEmpty()) {
                    for (var box : shape.toAabbs()) {
                        boxes.add(new double[]{box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ});
                    }
                }
                states.put(stateKey(state), boxes);
            }
            entries.add(new BlockEntry(id.toString(), entityBlock, !entityBlock, null, states));
        }
        entries.sort((a, b) -> a.block().compareTo(b.block()));
        Data data = new Data(new Meta(currentFingerprint(), System.currentTimeMillis()), entries);
        try {
            Files.createDirectories(DIR);
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(data, writer);
            }
            fingerprint = data.meta.fingerprint;
        } catch (IOException exception) {
            NoMoreGap.LOGGER.warn("Could not write {}.", FILE, exception);
            return -1;
        }
        ENTRIES.clear();
        for (BlockEntry entry : entries) ENTRIES.put(entry.block(), entry);
        NoMoreGap.LOGGER.info("Scanned {} blocks into {}", entries.size(), FILE);
        return entries.size();
    }

    private static String stateKey(BlockState state) {
        if (state.getValues().isEmpty()) return "default";
        TreeMap<String, String> sorted = new TreeMap<>();
        state.getValues().forEach((property, value) -> sorted.put(((Property<?>) property).getName(), String.valueOf(value)));
        StringBuilder sb = new StringBuilder();
        sorted.forEach((name, value) -> {
            if (sb.length() > 0) sb.append(',');
            sb.append(name).append('=').append(value);
        });
        return sb.toString();
    }

    /** Whether a block may become a composite part (adapter, then registry, then default). */
    public static boolean isAllowed(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        BlockState state = block.defaultBlockState();
        if (id != null) {
            BlockEntry entry = ENTRIES.get(id.toString());
            if (entry != null && entry.adapter() != null && ADAPTERS.containsKey(entry.adapter())) {
                return ADAPTERS.get(entry.adapter()).isAllowed(state);
            }
            if (entry != null) return entry.allowed();
        }
        return !(block instanceof EntityBlock);
    }

    /**
     * Hitbox for a part: specific adapter first, then the recorded per-state boxes,
     * then the default-state boxes, then the live shape query (unregistered mod blocks).
     */
    public static VoxelShape shapeFor(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (id != null) {
            BlockEntry entry = ENTRIES.get(id.toString());
            if (entry != null) {
                if (entry.adapter() != null && ADAPTERS.containsKey(entry.adapter())) {
                    VoxelShape adapted = ADAPTERS.get(entry.adapter()).shape(state, level, pos, context);
                    if (adapted != null) return adapted;
                }
                List<double[]> boxes = entry.states() == null ? null : entry.states().get(stateKey(state));
                if (boxes == null && entry.states() != null) boxes = entry.states().get("default");
                if (boxes != null && !boxes.isEmpty()) {
                    VoxelShape shape = Shapes.empty();
                    for (double[] b : boxes) shape = Shapes.or(shape, Shapes.box(b[0], b[1], b[2], b[3], b[4], b[5]));
                    return shape;
                }
            }
        }
        return state.getShape(level, pos, context);
    }

    private record Meta(String fingerprint, long generatedAt) {}
    private record Data(Meta meta, List<BlockEntry> blocks) {}

    private static final class HexFormatHolder {
        static String hex(byte[] bytes) {
            return java.util.HexFormat.of().formatHex(bytes);
        }
    }
}
