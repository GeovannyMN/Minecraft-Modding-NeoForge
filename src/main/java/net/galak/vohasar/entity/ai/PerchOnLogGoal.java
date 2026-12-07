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
    /** Ticks the flight to the perch may take before the bird gives up. */
    private static final int APPROACH_TICKS = 200;
    /**
     * Height above the trunk block the path aims at. One block above the perch point, so the path ends
     * over the trunk and the last block is a short glide down onto its top instead of a side approach
     * into the face of the block.
     */
    private static final double APPROACH_HEIGHT = 2.0;

    private final AraraMob arara;
    private final double searchRadius;
    private final double takeoffRange;

    @Nullable
    private BlockPos perchPos;
    private int perchTicks;
    private int perchLimit;
    private int approachTicks;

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
        this.approachTicks = 0;
        this.perchLimit = 100 + this.arara.getRandom().nextInt(300);
        this.flyToApproach();
    }

    private void flyToApproach() {
        if (this.perchPos != null) {
            this.arara.getNavigation().moveTo(this.perchPos.getX() + 0.5,
                    this.perchPos.getY() + APPROACH_HEIGHT, this.perchPos.getZ() + 0.5, 1.0);
        }
    }

    /**
     * The flight lasts until the bird is perched, not until the path ends: the path's last node is one
     * block short of the point the bird has to stand on, and ending on {@code navigation.isDone()}
     * dropped it in mid-air — it climbed four blocks, lost the path and fell back. The descent after
     * the path is left to gravity, which the glide in {@code AraraMob#travel} slows down.
     */
    @Override
    public boolean canContinueToUse() {
        if (this.perchPos == null || this.sprintingPlayerNearby()) {
            return false;
        }
        if (this.arara.isPerched()) {
            return this.perchTicks < this.perchLimit && this.isPerchBlock();
        }
        return this.approachTicks < APPROACH_TICKS;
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
        this.approachTicks++;
        // Landed means standing on the perch block: the path ends one block above it and gravity,
        // slowed by the glide, puts the bird down on the top. Checking the block underneath avoids
        // the old trap of a bird hovering beside the trunk counting as perched.
        if (this.arara.onGround()
                && this.arara.blockPosition().equals(this.perchPos.above())) {
            this.arara.setPerched(true);
            return;
        }
        // The path stopped over the trunk without a perch (it missed the top, or ended beside it) and
        // the bird is on the ground: another approach is cheap while the budget lasts.
        if (this.arara.onGround() && this.arara.getNavigation().isDone()) {
            this.flyToApproach();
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
