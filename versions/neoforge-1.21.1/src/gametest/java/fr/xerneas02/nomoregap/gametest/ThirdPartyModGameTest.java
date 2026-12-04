package fr.xerneas02.nomoregap.gametest;

import fr.xerneas02.nomoregap.block.CompositeBlock;
import fr.xerneas02.nomoregap.block.entity.CompositeBlockEntity;
import fr.xerneas02.nomoregap.compat.ModBlockCompat;
import fr.xerneas02.nomoregap.interaction.CompositePlacementHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.testframework.annotation.ForEachTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;
import net.neoforged.testframework.gametest.ExtendedGameTestHelper;

import java.nio.file.Files;

/**
 * Real third-party mod integration (Factory Blocks is installed in run/gameTestServer/mods):
 * its blocks must be auto-detected in the compat registry with recorded hitboxes, and one of
 * them must actually combine with a slab into a composite through the placement handler.
 */
@ForEachTest(groups = "no_more_gap.thirdparty")
public class ThirdPartyModGameTest {
    @GameTest(timeoutTicks = 200, skyAccess = true)
    @EmptyTemplate(value = "5x5x5")
    @TestHolder(description = "Third-party mod blocks are detected, recorded and placeable in a composite")
    static void thirdPartyBlocksAreCompatible(ExtendedGameTestHelper helper) {
        var level = helper.getLevel();
        if (!net.neoforged.fml.ModList.get().isLoaded("factory_blocks")) {
            // Mod not installed in this environment (e.g. CI): nothing to verify.
            helper.succeed();
            return;
        }
        // 1) Detection: the compat registry must contain factory_blocks entries.
        Block modBlock = null;
        final Block[] found = new Block[1];
        for (Block block : BuiltInRegistries.BLOCK) {
            var id = BuiltInRegistries.BLOCK.getKey(block);
            if (id != null && id.getNamespace().equals("factory_blocks") && !(block instanceof EntityBlock)) {
                found[0] = block;
                break;
            }
        }
        modBlock = found[0];
        helper.assertTrue(modBlock != null, "No factory_blocks block found in the registry");
        var modId = BuiltInRegistries.BLOCK.getKey(modBlock).toString();
        helper.assertTrue(Files.exists(ModBlockCompat.file()), "compat file missing: " + ModBlockCompat.file());
        try {
            String json = Files.readString(ModBlockCompat.file());
            helper.assertTrue(json.contains(modId), "compat file must record " + modId);
        } catch (java.io.IOException e) {
            throw new AssertionError(e);
        }
        helper.assertTrue(ModBlockCompat.isAllowed(modBlock), modId + " must be allowed as a part");
        var recorded = ModBlockCompat.shapeFor(modBlock.defaultBlockState(), level, BlockPos.ZERO, CollisionContext.empty());
        helper.assertTrue(!recorded.isEmpty(), "Recorded hitbox for " + modId + " must be non-empty");

        // 2) Real compatibility: place the mod block onto a slab in the same cell.
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(pos, Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM), 3);
        var player = new TestPlayer(level, new com.mojang.authlib.GameProfile(
                java.util.UUID.nameUUIDFromBytes("nmg-3p".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "nmg-3p"), false);
        player.setSneaking(true);
        player.getInventory().setItem(0, new ItemStack(((BlockItem) modBlock.asItem())));
        var hit = new BlockHitResult(new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5), Direction.UP, pos, false);
        var result = CompositePlacementHandler.useBlock(player, level, InteractionHand.MAIN_HAND, hit);
        var state = level.getBlockState(pos);
        helper.assertTrue(result != InteractionResult.PASS && state.getBlock() instanceof CompositeBlock,
                "Mod block must combine with the slab into a composite (result=" + result + ", state=" + state + ")");
        final Block target = modBlock;
        var composite = (CompositeBlockEntity) level.getBlockEntity(pos);
        helper.assertTrue(composite.parts().view().stream().anyMatch(p -> p.state().getBlock() == target),
                "Composite must contain the mod block part");
        helper.succeed();
    }
}
