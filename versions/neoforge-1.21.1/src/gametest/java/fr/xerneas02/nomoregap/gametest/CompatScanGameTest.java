package fr.xerneas02.nomoregap.gametest;

import fr.xerneas02.nomoregap.compat.ModBlockCompat;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.neoforged.testframework.annotation.ForEachTest;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;
import net.neoforged.testframework.gametest.ExtendedGameTestHelper;

import java.nio.file.Files;

/** The compat scan must record vanilla blocks (with hitboxes) into the config folder. */
@ForEachTest(groups = "no_more_gap.compat")
public class CompatScanGameTest {
    @GameTest(timeoutTicks = 200, skyAccess = true)
    @EmptyTemplate(value = "3x3x3")
    @TestHolder(description = "Compat scan writes blocks.json and marks normal blocks as allowed")
    static void scanRecordsBlocks(ExtendedGameTestHelper helper) {
        int count = ModBlockCompat.scan();
        helper.assertTrue(count > 100, "Scan must record many blocks, got " + count);
        helper.assertTrue(Files.exists(ModBlockCompat.file()), "blocks.json must exist at " + ModBlockCompat.file());
        try {
            String json = Files.readString(ModBlockCompat.file());
            helper.assertTrue(json.contains("minecraft:torch"), "blocks.json must contain minecraft:torch");
        } catch (java.io.IOException e) {
            throw new AssertionError("Cannot read blocks.json", e);
        }
        helper.assertTrue(ModBlockCompat.isAllowed(Blocks.TORCH), "Torch must be allowed as a part");
        helper.assertTrue(!ModBlockCompat.isAllowed(Blocks.CHEST), "EntityBlock (chest) must stay denied by default");
        var shape = ModBlockCompat.shapeFor(Blocks.TORCH.defaultBlockState(), helper.getLevel(), BlockPos.ZERO, CollisionContext.empty());
        helper.assertTrue(!shape.isEmpty(), "Recorded hitbox for torch must be non-empty");
        helper.succeed();
    }
}
