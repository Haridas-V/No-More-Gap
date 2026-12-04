package fr.xerneas02.nomoregap.gametest;

import fr.xerneas02.nomoregap.block.CompositeBlock;
import fr.xerneas02.nomoregap.block.entity.CompositeBlockEntity;
import fr.xerneas02.nomoregap.interaction.CompositeInteractionHandler;
import fr.xerneas02.nomoregap.interaction.CompositePlacementHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gametest.framework.GameTest;
import net.neoforged.testframework.annotation.ForEachTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;
import net.neoforged.testframework.gametest.ExtendedGameTestHelper;

/**
 * Redstone inside a composite: a lever and a redstone lamp sharing a cell;
 * toggling the lever must light the lamp and make the composite emit signal 15
 * to an adjacent redstone dust line.
 */
@ForEachTest(groups = "no_more_gap.redstone")
public class RedstoneGameTest {
    @GameTest(timeoutTicks = 200, skyAccess = true)
    @EmptyTemplate(value = "5x5x5")
    @TestHolder(description = "Lever in a composite powers the lamp part and adjacent dust")
    static void leverPowersLampAndDust(ExtendedGameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(pos, Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM), 3);

        var player = new TestPlayer(level, new com.mojang.authlib.GameProfile(
                java.util.UUID.nameUUIDFromBytes("nmg-rs".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "nmg-rs"), false);
        player.setSneaking(true);

        // Place a redstone lamp into the slab cell -> composite (slab + lamp).
        player.getInventory().setItem(0, new ItemStack(Items.REDSTONE_LAMP));
        var hit = new BlockHitResult(new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5), Direction.UP, pos, false);
        var r1 = CompositePlacementHandler.useBlock(player, level, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(r1 != InteractionResult.PASS, "Lamp placement must be consumed, got " + r1);
        var composite = (CompositeBlockEntity) level.getBlockEntity(pos);
        helper.assertTrue(composite != null && composite.parts().size() == 2, "Expected 2 parts, got " + (composite == null ? "none" : composite.parts().view()));

        // Place a lever into the same cell.
        player.getInventory().setItem(0, new ItemStack(Items.LEVER));
        var r2 = CompositePlacementHandler.useBlock(player, level, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(r2 != InteractionResult.PASS, "Lever placement must be consumed, got " + r2);
        helper.assertTrue(composite.parts().size() == 3, "Expected 3 parts, got " + composite.parts().view());

        // Adjacent redstone dust must read the composite signal (0 while lever is off).
        BlockPos dustPos = pos.east();
        level.setBlock(dustPos, Blocks.REDSTONE_WIRE.defaultBlockState(), 3);
        helper.assertTrue(level.getBestNeighborSignal(pos) == 0, "Composite must emit no signal before the lever is on");

        // Toggle the lever through the interaction handler (aim at the cell).
        player.getInventory().setItem(0, ItemStack.EMPTY);
        player.setSneaking(false);
        var leverPart = composite.parts().view().stream()
                .filter(pt -> pt.state().getBlock() == Blocks.LEVER).findFirst().orElseThrow();
        var leverShape = fr.xerneas02.nomoregap.geometry.ShapeTransformer.transform(
                leverPart.state().getShape(level, pos, net.minecraft.world.phys.shapes.CollisionContext.empty()),
                leverPart.transform());
        var leverBox = leverShape.toAabbs().get(0);
        Vec3 target = new Vec3(pos.getX() + (leverBox.minX + leverBox.maxX) / 2,
                pos.getY() + (leverBox.minY + leverBox.maxY) / 2,
                pos.getZ() + (leverBox.minZ + leverBox.maxZ) / 2);
        Vec3 eye = target.add(0, 0.8, 1.6);
        player.setPos(eye.x, eye.y - player.getEyeHeight(), eye.z);
        double dx = target.x - eye.x, dy = target.y - eye.y, dz = target.z - eye.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));
        player.setYRot(yaw); player.setXRot(pitch);
        player.yHeadRot = yaw; player.yHeadRotO = yaw; player.yRotO = yaw; player.xRotO = pitch;
        var r3 = CompositeInteractionHandler.useBlock(player, level, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(r3 != InteractionResult.PASS, "Lever toggle must be consumed, got " + r3);

        helper.runAtTickTime(5, () -> {
            var lamp = composite.parts().view().stream()
                    .filter(p -> p.state().getBlock() == Blocks.REDSTONE_LAMP).findFirst().orElseThrow();
            helper.assertTrue(lamp.state().getValue(BlockStateProperties.LIT), "Lamp part must be lit after the lever is on");
            helper.assertTrue(level.getBlockState(pos).getSignal(level, pos, Direction.EAST) == 15,
                    "Composite block must emit signal 15 after the lever is on");
            helper.assertTrue(level.getBestNeighborSignal(dustPos) >= 15,
                    "Adjacent redstone dust must be powered by the composite");
            helper.succeed();
        });
    }
}
