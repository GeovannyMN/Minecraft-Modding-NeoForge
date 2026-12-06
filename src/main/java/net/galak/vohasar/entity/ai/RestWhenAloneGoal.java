package net.galak.vohasar.entity.ai;

import java.util.EnumSet;
import net.galak.vohasar.entity.custom.CapivaraMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

/**
 * Rests when no player is close (capybara, unified mob plan §4.2): sits while the area is empty and
 * gets up as soon as someone approaches or the mob is hurt.
 */
public class RestWhenAloneGoal extends Goal {

    private static final int CHECK_INTERVAL = 40;

    private final CapivaraMob capivara;
    private final double playerRange;

    public RestWhenAloneGoal(CapivaraMob capivara, double playerRange) {
        this.capivara = capivara;
        this.playerRange = playerRange;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (this.capivara.getRandom().nextInt(CHECK_INTERVAL) != 0) {
            return false;
        }
        return this.capivara.onGround() && !this.capivara.isBaby() && this.nearestPlayer() == null;
    }

    @Override
    public void start() {
        this.capivara.setResting(true);
    }

    @Override
    public boolean canContinueToUse() {
        return this.capivara.isResting() && this.nearestPlayer() == null;
    }

    @Override
    public void stop() {
        this.capivara.setResting(false);
    }

    private Player nearestPlayer() {
        return this.capivara.level().getNearestPlayer(this.capivara, this.playerRange);
    }
}
