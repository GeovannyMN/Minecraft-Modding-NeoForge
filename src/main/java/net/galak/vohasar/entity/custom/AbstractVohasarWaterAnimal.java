package net.galak.vohasar.entity.custom;

import net.galak.vohasar.entity.VohasarMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;

/**
 * Base of the aquatic branch (unified mob plan, §2.3). {@code WaterAnimal} is a
 * {@code PathfinderMob}, not an {@code Animal}: there is no breeding here, and air supply already
 * comes from {@code handleAirSupply(int)}.
 */
public abstract class AbstractVohasarWaterAnimal extends WaterAnimal implements VohasarMob {

    protected AbstractVohasarWaterAnimal(
            EntityType<? extends AbstractVohasarWaterAnimal> entityType, Level level) {
        super(entityType, level);
        // Same pair as the dolphin: smooth swimming plus a navigation bound to water.
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.25));
        this.addExtraGoals(this.goalSelector);
    }

    /** Branch-specific goals of the concrete mob (surface for air, ...); empty by default. */
    protected void addExtraGoals(GoalSelector goalSelector) {
    }

    /** Fixed XP from the spec: cancels {@code WaterAnimal}'s random 1-3 reward. */
    @Override
    protected int getBaseExperienceReward() {
        return this.spec().xp();
    }
}
