package fr.xerneas02.nomoregap;

import fr.xerneas02.nomoregap.config.NoMoreGapConfig;
import fr.xerneas02.nomoregap.network.NoMoreGapNetworking;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(NoMoreGap.MOD_ID)
public final class NoMoreGap {
    public static final String MOD_ID = "no_more_gap";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(MOD_ID, path); }

    public NoMoreGap(IEventBus modBus, ModContainer container) {
        NoMoreGapConfig.initialize();
        modBus.register(NeoForgeRegistries.class);
        modBus.register(NoMoreGapNetworking.class);
        NeoForge.EVENT_BUS.register(NeoForgeEvents.class);
    }
}
