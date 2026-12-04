package fr.xerneas02.nomoregap;

import fr.xerneas02.nomoregap.registry.ModBlockEntities;
import fr.xerneas02.nomoregap.render.CompositeBlockEntityRenderer;
import fr.xerneas02.nomoregap.render.CompositeProxyBlockEntityRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = NoMoreGap.MOD_ID, value = Dist.CLIENT)
public final class NoMoreGapClient {
    private NoMoreGapClient() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.COMPOSITE, CompositeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.COMPOSITE_PROXY, CompositeProxyBlockEntityRenderer::new);
    }
}
