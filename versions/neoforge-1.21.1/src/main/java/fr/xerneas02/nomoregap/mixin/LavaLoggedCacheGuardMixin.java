package fr.xerneas02.nomoregap.mixin;

import fr.xerneas02.nomoregap.lava.LavaLogging;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Vanilla shape caches (e.g. WallBlock) are keyed by block state and do not cover the extra
 * {@code lava_logged} variants, so direct {@code block.getXShape(...)} calls inside
 * {@code BlockStateBase.Cache.<init>} can return null and crash bootstrap. Redirect those
 * calls to the shape of the same state with the opposite {@code lava_logged} value.
 */
@Mixin(targets = "net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase$Cache")
abstract class LavaLoggedCacheGuardMixin {
    @Redirect(method = "<init>", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getCollisionShape(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private VoxelShape noMoreGap$guardCollisionShape(Block block, BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = state.getCollisionShape(level, pos, context);
        if (shape == null && state.hasProperty(LavaLogging.LAVA_LOGGED)) {
            shape = state.cycle(LavaLogging.LAVA_LOGGED).getCollisionShape(level, pos, context);
        }
        return shape != null ? shape : Shapes.block();
    }

    @Redirect(method = "<init>", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getOcclusionShape(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private VoxelShape noMoreGap$guardOcclusionShape(Block block, BlockState state, BlockGetter level, BlockPos pos) {
        VoxelShape shape = state.getOcclusionShape(level, pos);
        if (shape == null && state.hasProperty(LavaLogging.LAVA_LOGGED)) {
            shape = state.cycle(LavaLogging.LAVA_LOGGED).getOcclusionShape(level, pos);
        }
        return shape != null ? shape : Shapes.empty();
    }
}
