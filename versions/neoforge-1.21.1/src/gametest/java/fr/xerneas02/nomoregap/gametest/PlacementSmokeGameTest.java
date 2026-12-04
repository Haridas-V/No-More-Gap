package fr.xerneas02.nomoregap.gametest;

import fr.xerneas02.nomoregap.block.CompositeBlock;
import fr.xerneas02.nomoregap.block.entity.CompositeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.testframework.annotation.ForEachTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;
import net.neoforged.testframework.gametest.ExtendedGameTestHelper;
import net.minecraft.gametest.framework.GameTest;

/**
 * Smoke test: a real {@link PlayerInteractEvent.RightClickBlock} posted on the
 * NeoForge event bus (the same event the in-game right click produces) with a
 * torch in hand on top of a bottom slab must create a two-part composite.
 * This exercises the full chain: event adapter -> placement handler -> composite.
 */
@ForEachTest(groups = "no_more_gap.smoke")
public class PlacementSmokeGameTest {
    @GameTest(timeoutTicks = 200, skyAccess = true)
    @EmptyTemplate(value = "5x5x5")
    @TestHolder(description = "Right-click with a torch on a slab creates a composite through the NeoForge event")
    static void rightClickEventCreatesComposite(ExtendedGameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        helper.getLevel().setBlock(pos, Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM), 3);

        var player = new TestPlayer(helper.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes(
                        "nmg-smoke".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "nmg-smoke"), false);
        player.setSneaking(true);
        player.getInventory().setItem(0, new ItemStack(Items.TORCH));
        var hit = new BlockHitResult(new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5),
                Direction.UP, pos, false);

        var event = new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, pos, hit);
        NeoForge.EVENT_BUS.post(event);

        var state = helper.getLevel().getBlockState(pos);
        helper.assertTrue(state.getBlock() instanceof CompositeBlock,
                "Expected a CompositeBlock at " + pos + " but found " + state);
        var be = helper.getLevel().getBlockEntity(pos);
        helper.assertTrue(be instanceof CompositeBlockEntity, "Missing CompositeBlockEntity at " + pos);
        helper.assertTrue(((CompositeBlockEntity) be).parts().size() == 2,
                "The cell must hold exactly two parts, got " + ((CompositeBlockEntity) be).parts().view());
        helper.succeed();
    }

    @GameTest(timeoutTicks = 200, skyAccess = true)
    @EmptyTemplate(value = "5x5x5")
    @TestHolder(description = "Direct placement handler call creates a composite")
    static void directHandlerCreatesComposite(ExtendedGameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        helper.getLevel().setBlock(pos, Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM), 3);

        var player = new TestPlayer(helper.getLevel(),
                new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes(
                        "nmg-smoke2".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "nmg-smoke2"), false);
        player.setSneaking(true);
        player.getInventory().setItem(0, new ItemStack(Items.TORCH));
        var hit = new BlockHitResult(new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5),
                Direction.UP, pos, false);

        var result = fr.xerneas02.nomoregap.interaction.CompositePlacementHandler.useBlock(
                player, helper.getLevel(), InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(result != net.minecraft.world.InteractionResult.PASS,
                "Handler must consume the placement, got " + result);

        var state = helper.getLevel().getBlockState(pos);
        helper.assertTrue(state.getBlock() instanceof CompositeBlock,
                "Expected a CompositeBlock at " + pos + " but found " + state);
        helper.succeed();
    }
}
