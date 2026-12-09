package net.galak.vohasar.entity.ai;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.galak.vohasar.entity.custom.CapivaraMob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Herd following (capybara, unified mob plan §4.2): the oldest adult of the group leads and the
 * others walk after it, stopping at {@link #MIN_DISTANCE} blocks.
 *
 * <p>"Oldest" is the lowest entity id, which is the order the server spawned the mobs in: a stable
 * order that needs no clock. A capybara only follows a neighbour with a smaller id, so two of them
 * can never follow each other — the leader simply has nobody to follow and this goal never starts
 * for it, which is why the group gathers around the leader instead of drifting away.</p>
 */
public class FollowHerdLeaderGoal extends Goal {

    /** Close enough: the group counts as gathered and the capybara can sit down. */
    private static final double MIN_DISTANCE = 3.0;
    private static final int REPATH_INTERVAL = 10;

    private final CapivaraMob capivara;
    private final double herdRange;
    private final double speed;
    private CapivaraMob leader;

    public FollowHerdLeaderGoal(CapivaraMob capivara, double herdRange, double speed) {
        this.capivara = capivara;
        this.herdRange = herdRange;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        this.leader = this.findLeader();
        return this.leader != null && this.farFromLeader();
    }

    @Override
    public void start() {
        this.capivara.getNavigation().moveTo(this.leader, this.speed);
    }

    @Override
    public boolean canContinueToUse() {
        // Same range that found the leader: past it the leader left the herd, not the other way.
        return this.leader.isAlive()
                && this.farFromLeader()
                && this.capivara.distanceToSqr(this.leader) <= this.herdRange * this.herdRange;
    }

    @Override
    public void tick() {
        if (this.capivara.tickCount % REPATH_INTERVAL == 0) {
            this.capivara.getNavigation().moveTo(this.leader, this.speed);
        }
    }

    @Override
    public void stop() {
        this.leader = null;
        this.capivara.getNavigation().stop();
    }

    private boolean farFromLeader() {
        return this.capivara.distanceToSqr(this.leader) > MIN_DISTANCE * MIN_DISTANCE;
    }

    /** The oldest adult in range; babies follow the parent through {@code FollowParentGoal}. */
    private CapivaraMob findLeader() {
        if (this.capivara.isBaby()) {
            return null;
        }
        List<CapivaraMob> herd = this.capivara.level().getEntitiesOfClass(CapivaraMob.class,
                this.capivara.getBoundingBox().inflate(this.herdRange),
                other -> other.isAlive() && other.getId() < this.capivara.getId());
        return herd.stream().min(Comparator.comparingInt(CapivaraMob::getId)).orElse(null);
    }
}
