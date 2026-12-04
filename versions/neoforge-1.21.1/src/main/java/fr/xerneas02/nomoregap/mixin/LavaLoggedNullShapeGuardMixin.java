package fr.xerneas02.nomoregap.mixin;

import fr.xerneas02.nomoregap.lava.LavaLogging;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla builds several per-state shape maps (e.g. WallBlock) only over the properties it
 * knows. The extra {@code lava_logged} property creates states missing from those maps, so
 * shape lookups can return null and crash bootstrap. This guard falls back to the shape of
 * the same state with the opposite {@code lava_logged} value, which is always cached.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class LavaLoggedNullShapeGuardMixin {

    private static VoxelShape noMoreGap$fallback(BlockState self, VoxelShape shape, java.util.function.Supplier<VoxelShape> alt) {
        if (shape != null || !self.hasProperty(LavaLogging.LAVA_LOGGED)) return shape;
        VoxelShape cycled = alt.get();
        return cycled != null ? cycled : shape;
    }

    @Inject(method = "getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void noMoreGap$guardGetShape(BlockGetter level, BlockPos pos, CollisionContext context,
                                         CallbackInfoReturnable<VoxelShape> callback) {
        BlockState self = (BlockState) (Object) this;
        callback.setReturnValue(noMoreGap$fallback(self, callback.getReturnValue(),
                () -> self.cycle(LavaLogging.LAVA_LOGGED).getShape(level, pos, context)));
    }

    @Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void noMoreGap$guardGetCollisionShape(BlockGetter level, BlockPos pos, CollisionContext context,
                                                  CallbackInfoReturnable<VoxelShape> callback) {
        BlockState self = (BlockState) (Object) this;
        callback.setReturnValue(noMoreGap$fallback(self, callback.getReturnValue(),
                () -> self.cycle(LavaLogging.LAVA_LOGGED).getCollisionShape(level, pos, context)));
    }

    @Inject(method = "getOcclusionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void noMoreGap$guardGetOcclusionShape(BlockGetter level, BlockPos pos,
                                                  CallbackInfoReturnable<VoxelShape> callback) {
        BlockState self = (BlockState) (Object) this;
        callback.setReturnValue(noMoreGap$fallback(self, callback.getReturnValue(),
                () -> self.cycle(LavaLogging.LAVA_LOGGED).getOcclusionShape(level, pos)));
    }

    @Inject(method = "getFaceOcclusionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void noMoreGap$guardGetFaceOcclusionShape(BlockGetter level, BlockPos pos, Direction direction,
                                                      CallbackInfoReturnable<VoxelShape> callback) {
        BlockState self = (BlockState) (Object) this;
        callback.setReturnValue(noMoreGap$fallback(self, callback.getReturnValue(),
                () -> self.cycle(LavaLogging.LAVA_LOGGED).getFaceOcclusionShape(level, pos, direction)));
    }

    @Inject(method = "getBlockSupportShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void noMoreGap$guardGetBlockSupportShape(BlockGetter level, BlockPos pos,
                                                     CallbackInfoReturnable<VoxelShape> callback) {
        BlockState self = (BlockState) (Object) this;
        callback.setReturnValue(noMoreGap$fallback(self, callback.getReturnValue(),
                () -> self.cycle(LavaLogging.LAVA_LOGGED).getBlockSupportShape(level, pos)));
    }

    @Inject(method = "getVisualShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void noMoreGap$guardGetVisualShape(BlockGetter level, BlockPos pos, CollisionContext context,
                                               CallbackInfoReturnable<VoxelShape> callback) {
        BlockState self = (BlockState) (Object) this;
        callback.setReturnValue(noMoreGap$fallback(self, callback.getReturnValue(),
                () -> self.cycle(LavaLogging.LAVA_LOGGED).getVisualShape(level, pos, context)));
    }

    @Inject(method = "getInteractionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void noMoreGap$guardGetInteractionShape(BlockGetter level, BlockPos pos,
                                                    CallbackInfoReturnable<VoxelShape> callback) {
        BlockState self = (BlockState) (Object) this;
        callback.setReturnValue(noMoreGap$fallback(self, callback.getReturnValue(),
                () -> self.cycle(LavaLogging.LAVA_LOGGED).getInteractionShape(level, pos)));
    }
}
