package net.galak.vohasar.entity.ai;

import java.util.EnumSet;
import net.galak.vohasar.entity.custom.AbstractVohasarWaterAnimal;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Surfacing for air (boto, unified mob plan §4.2; the class name comes from §8.4): the air supply
 * drains while the eyes are under water, so the boto swims up the water column and pushes its head
 * out of the top block until it can breathe again.
 */
public class SurfaceForAirGoal extends Goal {

    /** Below half of the supply the trip is worth it: the swim up must fit in the air left. */
    private static final float AIR_THRESHOLD = 0.5F;
    private static final int SEARCH_HEIGHT = 24;
    /** Rise applied inside the top water block; the move control alone would keep the head under. */
    private static final double RISE = 0.04;
    private static final double MAX_RISE = 0.12;

    private final AbstractVohasarWaterAnimal boto;
    private final double speed;
    private BlockPos surface;

    public SurfaceForAirGoal(AbstractVohasarWaterAnimal boto, double speed) {
        this.boto = boto;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        // Eyes under water is the whole condition: it already says the boto is in the water, without
        // asking the entity's cached water flags.
        if (!this.eyesUnderWater()
                || this.boto.getAirSupply() > this.boto.getMaxAirSupply() * AIR_THRESHOLD) {
            return false;
        }
        this.surface = this.surfaceAbove();
        return this.surface != null;
    }

    @Override
    public void start() {
        this.swimUp();
    }

    @Override
    public boolean canContinueToUse() {
        return this.eyesUnderWater();
    }

    /**
     * Asked from the world, not through {@code isEyeInFluid}: that one reads the fluid cache the entity
     * fills on its tick, so it answers "no" for a mob that has not ticked yet.
     */
    private boolean eyesUnderWater() {
        return this.boto.level().getFluidState(
                BlockPos.containing(this.boto.getX(), this.boto.getEyeY(), this.boto.getZ()))
                .is(FluidTags.WATER);
    }

    @Override
    public void tick() {
        // The surface block does not move, so one path is enough; a finished path means the swim stalled
        // short of the top (a block in the way) and asks for a new one from the current position.
        if (this.boto.getNavigation().isDone()) {
            this.swimUp();
        }
        if (this.boto.blockPosition().getY() >= this.surface.getY()) {
            Vec3 motion = this.boto.getDeltaMovement();
            this.boto.setDeltaMovement(motion.x, Math.min(motion.y + RISE, MAX_RISE), motion.z);
        }
    }

    private void swimUp() {
        this.boto.getNavigation().moveTo(this.surface.getX() + 0.5, this.surface.getY() + 0.5,
                this.surface.getZ() + 0.5, this.speed);
    }

    /** Highest water block of the column above the boto, or null when nothing above is water. */
    private BlockPos surfaceAbove() {
        Level level = this.boto.level();
        BlockPos.MutableBlockPos cursor = this.boto.blockPosition().mutable();
        BlockPos highest = null;
        for (int step = 0; step < SEARCH_HEIGHT && level.getFluidState(cursor).is(FluidTags.WATER); step++) {
            highest = cursor.immutable();
            cursor.move(0, 1, 0);
        }
        return highest;
    }
}
