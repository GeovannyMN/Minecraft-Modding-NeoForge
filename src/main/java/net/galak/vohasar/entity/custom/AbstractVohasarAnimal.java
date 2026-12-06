package net.galak.vohasar.entity.custom;

import net.galak.vohasar.entity.VohasarMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

/**
 * Base of the passive land branch (unified mob plan, §2.3). Breeding is complete here; the concrete
 * mob only declares its food ({@link Animal#isFood}) and its offspring factory.
 */
public abstract class AbstractVohasarAnimal extends Animal implements VohasarMob {

    protected AbstractVohasarAnimal(EntityType<? extends AbstractVohasarAnimal> entityType,
                                    Level level) {
        super(entityType, level);
    }

    /**
     * Called by {@code Mob}'s constructor on the server, before the concrete mob's constructor body
     * runs. {@code TemptGoal} takes {@code this::isFood}, which is only invoked later, at runtime.
     */
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.0, this::isFood, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.addExtraGoals(this.goalSelector);
    }

    /** Branch-specific goals of the concrete mob (sit, perch, ...); empty by default. */
    protected void addExtraGoals(GoalSelector goalSelector) {
    }

    /** Fixed XP from the spec: cancels {@code Animal}'s random 1-3 reward. */
    @Override
    protected int getBaseExperienceReward() {
        return this.spec().xp();
    }
}
