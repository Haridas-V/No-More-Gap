package fr.xerneas02.nomoregap.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.xerneas02.nomoregap.block.entity.CompositeBlockEntity;
import fr.xerneas02.nomoregap.block.entity.CompositeProxyBlockEntity;
import fr.xerneas02.nomoregap.geometry.ShapeTransformer;
import fr.xerneas02.nomoregap.lava.LavaLoggingReactions;
import fr.xerneas02.nomoregap.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Renders, for a proxy cell, only the anchor's parts whose geometry actually
 * intersects that cell. This keeps parts spanning several cells visible from
 * angles where the anchor cell itself is frustum-culled.
 */
public final class CompositeProxyBlockEntityRenderer implements BlockEntityRenderer<CompositeProxyBlockEntity> {
    private static final AABB CELL = new AABB(0, 0, 0, 1, 1, 1);

    public CompositeProxyBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CompositeProxyBlockEntity proxy, float tickProgress, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        var level = proxy.getLevel();
        if (level == null) return;
        if (!(level.getBlockEntity(proxy.anchor()) instanceof CompositeBlockEntity anchor)) return;
        var parts = anchor.parts().view();
        if (parts.isEmpty()) return;
        double offX = anchor.getBlockPos().getX() - proxy.getBlockPos().getX();
        double offY = anchor.getBlockPos().getY() - proxy.getBlockPos().getY();
        double offZ = anchor.getBlockPos().getZ() - proxy.getBlockPos().getZ();
        for (var part : parts) {
            if (part.state().getBlock() == ModBlocks.COMPOSITE || part.state().getBlock() == ModBlocks.COMPOSITE_PROXY) continue;
            var shape = part.state().getShape(level, anchor.getBlockPos(), CollisionContext.empty());
            if (shape.isEmpty()) continue;
            boolean intersects = false;
            for (var box : ShapeTransformer.transform(shape, part.transform()).toAabbs()) {
                if (box.move(-offX, -offY, -offZ).intersects(CELL)) { intersects = true; break; }
            }
            if (!intersects) continue;
            pose.pushPose();
            pose.translate(offX + part.transform().xDouble(), offY + part.transform().yDouble(), offZ + part.transform().zDouble());
            if (part.flags() == LavaLoggingReactions.FORMED_ROCK) {
                pose.translate(0.5, 0.5, 0.5);
                pose.scale(0.996f, 0.996f, 0.996f);
                pose.translate(-0.5, -0.5, -0.5);
            }
            pose.rotateAround(Axis.YP.rotationDegrees(part.transform().degrees()), 0.5f, 0, 0.5f);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                    part.state(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(CompositeProxyBlockEntity blockEntity) {
        return true;
    }
}
