package net.galak.vohasar.entity.ai;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.galak.vohasar.entity.custom.AbstractVohasarShoulderAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

/**
 * Follows the owner of a tamed mob (unified mob plan, §4.2). The vanilla {@code FollowOwnerGoal} only
 * accepts {@code TamableAnimal}, and {@link AbstractVohasarShoulderAnimal} cannot extend that class,
 * so this goal covers the same start/stop distances over the {@code OwnableEntity} owner.
 */
public class FollowTamedOwnerGoal extends Goal {

    private static final int REPATH_INTERVAL = 10;

    private final AbstractVohasarShoulderAnimal mob;
    private final double speedModifier;
    private final double startDistance;
    private final double stopDistance;
    private int pathTimer;

    @Nullable
    private Player owner;

    public FollowTamedOwnerGoal(AbstractVohasarShoulderAnimal mob, double speedModifier,
                                double startDistance, double stopDistance) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.startDistance = startDistance;
        this.stopDistance = stopDistance;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        // OwnableEntity#getOwner already searches the mob's own level, so another dimension is null.
        if (!(this.mob.getOwner() instanceof Player player) || player.isSpectator()) {
            return false;
        }
        this.owner = player;
        return this.mob.distanceToSqr(player) > this.startDistance * this.startDistance;
    }

    @Override
    public boolean canContinueToUse() {
        return this.owner != null && !this.owner.isSpectator()
                && this.owner.level() == this.mob.level()
                && this.mob.distanceToSqr(this.owner) > this.stopDistance * this.stopDistance;
    }

    @Override
    public void start() {
        this.pathTimer = 0;
    }

    @Override
    public void stop() {
        this.owner = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.owner == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(this.owner, 10.0F, this.mob.getMaxHeadXRot());
        // Repath while the owner keeps moving, not every tick.
        if (this.pathTimer > 0) {
            this.pathTimer--;
            return;
        }
        this.pathTimer = REPATH_INTERVAL;
        this.mob.getNavigation().moveTo(this.owner, this.speedModifier);
    }
}
