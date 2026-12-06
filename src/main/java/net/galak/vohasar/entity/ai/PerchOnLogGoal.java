package net.galak.vohasar.entity.ai;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.entity.custom.AraraMob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Arara perching (unified mob plan, §4.2): picks a nearby {@code vohasar_log} or
 * {@code vohasar_leaves} block with open space above, walks/flies onto its top and stays there until a
 * player sprints close (the take-off trigger) or the perch time runs out.
 */
public class PerchOnLogGoal extends Goal {

    private static final int SEARCH_INTERVAL = 40;
    /** Vertical reach of the search, in blocks above and below the bird. */
    private static final int SEARCH_HEIGHT = 4;
    /** Squared distance to the top of the trunk that counts as landed (half a block). */
    private static final double LANDED_RADIUS_SQR = 0.25;

    private final AraraMob arara;
    private final double searchRadius;
    private final double takeoffRange;

    @Nullable
    private BlockPos perchPos;
    private int perchTicks;
    private int perchLimit;

    public PerchOnLogGoal(AraraMob arara, double searchRadius, double takeoffRange) {
        this.arara = arara;
        this.searchRadius = searchRadius;
        this.takeoffRange = takeoffRange;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    /**
     * No ground requirement: the bird is usually airborne, and the flying move control takes it to the
     * perch from there. Requiring {@code onGround()} left the goal waiting for the few ticks between
     * two flights, so it practically never started.
     */
    @Override
    public boolean canUse() {
        if (this.arara.isPerched()) {
            return false;
        }
        if (this.arara.getRandom().nextInt(SEARCH_INTERVAL) != 0) {
            return false;
        }
        this.perchPos = this.findPerch();
        return this.perchPos != null;
    }

    @Override
    public void start() {
        this.perchTicks = 0;
        this.perchLimit = 100 + this.arara.getRandom().nextInt(300);
        if (this.perchPos != null) {
            this.arara.getNavigation().moveTo(this.perchPos.getX() + 0.5,
                    this.perchPos.getY() + 1.0, this.perchPos.getZ() + 0.5, 1.0);
        }
    }

    @Override
    public boolean canContinueToUse() {
        if (this.perchPos == null || this.sprintingPlayerNearby()) {
            return false;
        }
        if (this.arara.isPerched()) {
            return this.perchTicks < this.perchLimit && this.isPerchBlock();
        }
        return !this.arara.getNavigation().isDone();
    }

    @Override
    public void tick() {
        if (this.perchPos == null) {
            return;
        }
        if (this.arara.isPerched()) {
            this.perchTicks++;
            return;
        }
        // Measured against the real position, not the block position: block coordinates are integers,
        // so a block-distance check accepted a bird hovering a block beside the trunk and left it
        // perched in the air. The move control stops within a millimetre of the target.
        if (this.arara.position().distanceToSqr(this.perchPos.getX() + 0.5,
                this.perchPos.getY() + 1.0, this.perchPos.getZ() + 0.5) < LANDED_RADIUS_SQR) {
            this.arara.setPerched(true);
        }
    }

    @Override
    public void stop() {
        this.arara.setPerched(false);
        this.arara.getNavigation().stop();
        this.perchPos = null;
    }

    private boolean isPerchBlock() {
        return isPerchBlock(this.arara.level().getBlockState(this.perchPos));
    }

    private boolean sprintingPlayerNearby() {
        Player player = this.arara.level().getNearestPlayer(this.arara, this.takeoffRange);
        return player != null && player.isSprinting();
    }

    /**
     * Nearest wood with room above it, not a random probe: sampling a handful of positions in a volume
     * of thousands almost never hit a specific trunk, so the goal rarely found a perch that was three
     * blocks away. The scan is bounded (21x9x21 for the 10-block radius) and runs once every 40 ticks.
     */
    @Nullable
    private BlockPos findPerch() {
        BlockPos origin = this.arara.blockPosition();
        int radius = (int) this.searchRadius;
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;

        for (BlockPos candidate : BlockPos.betweenClosed(
                origin.offset(-radius, -SEARCH_HEIGHT, -radius),
                origin.offset(radius, SEARCH_HEIGHT, radius))) {
            double distance = candidate.distSqr(origin);
            if (distance >= bestDistance) {
                continue;
            }
            if (isPerchBlock(this.arara.level().getBlockState(candidate))
                    && this.arara.level().getBlockState(candidate.above()).isAir()
                    && this.arara.level().getBlockState(candidate.above(2)).isAir()) {
                bestDistance = distance;
                best = candidate.immutable();
            }
        }
        return best;
    }

    private static boolean isPerchBlock(BlockState state) {
        return state.is(ModBlocks.VOHASAR_LOG.get()) || state.is(ModBlocks.VOHASAR_LEAVES.get());
    }
}
