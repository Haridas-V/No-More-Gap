package fr.xerneas02.nomoregap.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Null-safe guard for {@link Block#isShapeFullBlock} when a lava-logged variant has no cached shape. */
@Mixin(Block.class)
abstract class LavaLoggedFullBlockGuardMixin {
    @Inject(method = "isShapeFullBlock", at = @At("HEAD"), cancellable = true, require = 0)
    private static void noMoreGap$guardIsShapeFullBlock(VoxelShape shape, CallbackInfoReturnable<Boolean> callback) {
        if (shape == null) callback.setReturnValue(false);
    }

    @Inject(method = "isFaceFull", at = @At("HEAD"), cancellable = true, require = 0)
    private static void noMoreGap$guardIsFaceFull(VoxelShape shape, Direction direction, CallbackInfoReturnable<Boolean> callback) {
        if (shape == null) callback.setReturnValue(false);
    }
}
