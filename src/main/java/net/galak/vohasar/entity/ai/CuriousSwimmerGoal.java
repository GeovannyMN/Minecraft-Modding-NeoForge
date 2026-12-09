package net.galak.vohasar.entity.ai;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.galak.vohasar.entity.custom.AbstractVohasarWaterAnimal;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;

/**
 * Aquatic curiosity (boto, unified mob plan §4.2): the boto swims after the closest player or boat
 * that floats in water, and keeps {@link #STOP_DISTANCE} blocks of room so it follows instead of
 * ramming.
 *
 * <p>Only targets whose feet are in water count. A player walking on the bank would pull the boto
 * onto land, and the water navigation cannot bring it back (it builds paths in water only). The fluid
 * is asked from the world for the same reason the air rules do: the entity water flags are refreshed
 * on a different schedule.</p>
 */
public class CuriousSwimmerGoal extends Goal {

    private static final double SEARCH_RANGE = 16.0;
    /** Close enough: the boto keeps company instead of pushing the target. */
    private static final double STOP_DISTANCE = 3.0;
    private static final int REPATH_INTERVAL = 10;

    private final AbstractVohasarWaterAnimal boto;
    private final double speed;

    @Nullable
    private Entity target;

    public CuriousSwimmerGoal(AbstractVohasarWaterAnimal boto, double speed) {
        this.boto = boto;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /**
     * Players on foot and boats are the company; a passenger does not count, because the boat under
     * them is the target. Public so the gametest can check the player branch without a real player
     * joined to the test level.
     */
    public static boolean isCuriousTarget(Entity entity) {
        if (entity instanceof Player player) {
            return !player.isSpectator() && !player.isPassenger();
        }
        return entity instanceof Boat;
    }

    @Override
    public boolean canUse() {
        this.target = this.findTarget();
        return this.target != null && this.tooFar();
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null
                && this.target.isAlive()
                && this.target.level() == this.boto.level()
                && this.floats(this.target)
                && this.tooFar();
    }

    @Override
    public void start() {
        this.boto.getNavigation().moveTo(this.target, this.speed);
    }

    @Override
    public void tick() {
        if (this.target == null) {
            return;
        }
        this.boto.getLookControl().setLookAt(this.target, 10.0F, this.boto.getMaxHeadXRot());
        if (this.boto.tickCount % REPATH_INTERVAL == 0) {
            this.boto.getNavigation().moveTo(this.target, this.speed);
        }
    }

    @Override
    public void stop() {
        this.target = null;
        this.boto.getNavigation().stop();
    }

    private boolean tooFar() {
        return this.boto.distanceToSqr(this.target) > STOP_DISTANCE * STOP_DISTANCE;
    }

    @Nullable
    private Entity findTarget() {
        List<Entity> around = this.boto.level().getEntitiesOfClass(Entity.class,
                this.boto.getBoundingBox().inflate(SEARCH_RANGE),
                entity -> entity.isAlive() && isCuriousTarget(entity) && this.floats(entity));
        return around.stream()
                .min(Comparator.comparingDouble(this.boto::distanceToSqr))
                .orElse(null);
    }

    private boolean floats(Entity entity) {
        return entity.level().getFluidState(entity.blockPosition()).is(FluidTags.WATER);
    }
}
