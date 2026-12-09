package net.galak.vohasar.entity.ai;

import net.galak.vohasar.entity.custom.AbstractVohasarWaterAnimal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.JumpGoal;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/**
 * Occasional leap (boto, unified mob plan §4.2): the dolphin jump, moved to the water branch. Every
 * {@code interval} ticks the boto tries to leave the water; it only does so when the path ahead is
 * water with two air blocks above, so the arc lands back in water and not on a bank it cannot leave.
 */
public class LeapOutOfWaterGoal extends JumpGoal {

    /** Blocks ahead to check: enough to know the arc lands in water. */
    private static final int[] STEPS_TO_CHECK = {0, 1, 4, 5, 6, 7};
    private static final double FORWARD = 0.6;
    private static final double UP = 0.7;

    private final AbstractVohasarWaterAnimal boto;
    private final int interval;
    private boolean breached;

    public LeapOutOfWaterGoal(AbstractVohasarWaterAnimal boto, int interval) {
        this.boto = boto;
        this.interval = Math.max(1, interval);
    }

    @Override
    public boolean canUse() {
        if (this.boto.getRandom().nextInt(this.interval) != 0) {
            return false;
        }
        Direction direction = this.boto.getMotionDirection();
        int dx = direction.getStepX();
        int dz = direction.getStepZ();
        BlockPos base = this.boto.blockPosition();
        for (int step : STEPS_TO_CHECK) {
            if (!this.waterIsClear(base, dx, dz, step) || !this.surfaceIsClear(base, dx, dz, step)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        double vertical = this.boto.getDeltaMovement().y;
        return (!(vertical * vertical < 0.03F)
                || this.boto.getXRot() == 0.0F
                || !(Math.abs(this.boto.getXRot()) < 10.0F)
                || !this.inWater())
                && !this.boto.onGround();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void start() {
        Direction direction = this.boto.getMotionDirection();
        this.boto.setDeltaMovement(this.boto.getDeltaMovement().add(
                direction.getStepX() * FORWARD, UP, direction.getStepZ() * FORWARD));
        this.boto.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.boto.setXRot(0.0F);
    }

    @Override
    public void tick() {
        boolean wasOutside = this.breached;
        if (!wasOutside) {
            this.breached = this.inWater();
        }
        // Pitch follows the arc: level at the top, nose down on the way back.
        Vec3 motion = this.boto.getDeltaMovement();
        if (motion.y * motion.y < 0.03F && this.boto.getXRot() != 0.0F) {
            this.boto.setXRot(Mth.rotLerp(0.2F, this.boto.getXRot(), 0.0F));
        } else if (motion.length() > 1.0E-5F) {
            double flat = motion.horizontalDistance();
            double pitch = Math.atan2(-motion.y, flat) * 180.0F / (float) Math.PI;
            this.boto.setXRot((float) pitch);
        }
    }

    private boolean inWater() {
        return this.boto.level().getFluidState(this.boto.blockPosition()).is(FluidTags.WATER);
    }

    private boolean waterIsClear(BlockPos base, int dx, int dz, int scale) {
        BlockPos pos = base.offset(dx * scale, 0, dz * scale);
        return this.boto.level().getFluidState(pos).is(FluidTags.WATER)
                && !this.boto.level().getBlockState(pos).blocksMotion();
    }

    private boolean surfaceIsClear(BlockPos base, int dx, int dz, int scale) {
        return this.boto.level().getBlockState(base.offset(dx * scale, 1, dz * scale)).isAir()
                && this.boto.level().getBlockState(base.offset(dx * scale, 2, dz * scale)).isAir();
    }
}
