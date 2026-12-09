package net.galak.vohasar.entity.custom;

import net.galak.vohasar.entity.AttributeProfile;
import net.galak.vohasar.entity.MobSpec;
import net.galak.vohasar.entity.ai.CuriousSwimmerGoal;
import net.galak.vohasar.entity.ai.LeapOutOfWaterGoal;
import net.galak.vohasar.entity.ai.SurfaceForAirGoal;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.level.Level;

/**
 * Boto (unified mob plan, §4.2): the aquatic passive of the rivers. It swims, and unlike a fish its
 * air runs out under water, so it comes up to the surface to breathe.
 */
public class BotoMob extends AbstractVohasarWaterAnimal {

    public static final MobSpec SPEC = new MobSpec(
            new AttributeProfile(14, 0, 0, 0, 16, 250, 0, 0),
            2,
            0.8F, 0.5F,
            MobCategory.WATER_CREATURE,
            0xC98C8C, 0x7A4A4A);

    /** One minute under water: long enough to cross a river, short enough that the trip up shows. */
    public static final int MAX_AIR_TICKS = 1200;
    /** One chance in 200 per tick: a leap about every ten seconds while the water ahead is clear. */
    public static final int LEAP_INTERVAL = 200;
    /** Upward speed only the leap impulse reaches: the rise to breathe stops at 0.12. */
    private static final double LEAP_SPEED = 0.3;

    private boolean leaping;

    public BotoMob(EntityType<? extends BotoMob> entityType, Level level) {
        super(entityType, level);
    }

    /**
     * The jump pose (§6) needs a sign the surfacing goal cannot fake. That goal adds at most 0.12 of
     * vertical speed, so any upward speed over {@code LEAP_SPEED} comes from the leap impulse. The
     * flag opens on that impulse and clears once the boto is back in the water or on the ground, so
     * the whole arc keeps the jump pose and the short bob at the top of a breath does not.
     */
    @Override
    public void tick() {
        super.tick();
        boolean inWater = this.level().getFluidState(this.blockPosition()).is(FluidTags.WATER);
        this.leaping = nextLeaping(this.leaping, this.getDeltaMovement().y, inWater,
                this.onGround());
    }

    /**
     * Jump pose rule (§6): the leap impulse opens the flag and the water or the ground close it. The
     * rise to breathe adds 0.12 of vertical speed at most, so it never passes {@code LEAP_SPEED}: a
     * boto that only comes up for air keeps the {@code surface} pose.
     */
    public static boolean nextLeaping(boolean leaping, double vertical, boolean inWater,
                                      boolean onGround) {
        if (vertical > LEAP_SPEED) {
            return true;
        }
        if (inWater || onGround) {
            return false;
        }
        return leaping;
    }

    /** True from the leap impulse until the boto lands again; the model uses it for the jump pose. */
    public boolean isLeaping() {
        return this.leaping;
    }

    @Override
    public MobSpec spec() {
        return SPEC;
    }

    /**
     * The air supply has two owners. Under water the game's breath hook does the work: the supply
     * drains while the eyes are under water and refills once they are not (the boto is not in
     * {@code #minecraft:can_breathe_under_water}). On land the base {@code WaterAnimal} flop is kept, so
     * a stranded boto still loses air instead of sitting there healthy forever. The base would also pin
     * the supply at 300 under water (fish never drown), which is why the water case is skipped.
     *
     * <p>No goal brings a stranded boto back either: {@code WaterBoundPathNavigation} only builds paths
     * in water (only the dolphin type may breach) and {@code SmoothSwimmingMoveControl} moves the mob
     * only while the navigation has a path, so a beached boto waits for the player to push it.
     */
    @Override
    protected void handleAirSupply(int airSupply) {
        // Asked from the world: the entity's own water flags come from a cache that is refreshed on a
        // different schedule, and a stale answer here either drowns the boto at the surface or keeps a
        // stranded one healthy.
        boolean bodyInWater = this.level().getFluidState(this.blockPosition()).is(FluidTags.WATER);
        if (!bodyInWater) {
            super.handleAirSupply(airSupply);
        }
    }

    @Override
    public int getMaxAirSupply() {
        return MAX_AIR_TICKS;
    }

    /**
     * Surfacing first (it must not wait for a random swim), then the curiosity that makes the boto
     * swim after a player or a boat, the occasional leap, and free swimming last.
     */
    @Override
    protected void addExtraGoals(GoalSelector goalSelector) {
        goalSelector.addGoal(1, new SurfaceForAirGoal(this, 1.2));
        goalSelector.addGoal(2, new CuriousSwimmerGoal(this, 1.15));
        goalSelector.addGoal(3, new LeapOutOfWaterGoal(this, LEAP_INTERVAL));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1.0, 40));
    }
}
