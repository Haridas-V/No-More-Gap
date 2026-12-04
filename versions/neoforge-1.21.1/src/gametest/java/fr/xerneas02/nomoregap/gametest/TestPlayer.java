package fr.xerneas02.nomoregap.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A lightweight, controllable mock player used to drive the port's real
 * interaction handlers inside game tests. It never joins the world, so tests
 * control its position and view direction precisely.
 */
public final class TestPlayer extends Player {
    private boolean sneaking;
    private final boolean creative;

    public TestPlayer(Level level, GameProfile profile, boolean creative) {
        super(level, BlockPos.ZERO, 0.0f, profile);
        this.creative = creative;
    }

    @Override
    public boolean isCreative() {
        return creative;
    }

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isSecondaryUseActive() {
        return sneaking;
    }

    public void setSneaking(boolean sneaking) {
        this.sneaking = sneaking;
    }
}
