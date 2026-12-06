package net.galak.vohasar.entity.custom;

import net.galak.vohasar.entity.VohasarMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Base of the hostile branch (unified mob plan, §2.3). Being hostile is the class, never a flag:
 * only this branch targets players and declares combat goals.
 */
public abstract class AbstractVohasarMonster extends PathfinderMob implements Enemy, VohasarMob {

    protected AbstractVohasarMonster(EntityType<? extends AbstractVohasarMonster> entityType,
                                     Level level) {
        super(entityType, level);
    }

    /**
     * Called by {@code Mob}'s constructor on the server, before the concrete mob's constructor body
     * runs. The hooks below must therefore not touch instance fields; they read the static
     * {@code SPEC} of the concrete mob.
     */
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.addMovementGoals(this.goalSelector);
        this.addCombatGoals(this.goalSelector);
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Combat goals of the concrete mob; empty means it does not attack on its own. */
    protected void addCombatGoals(GoalSelector goalSelector) {
    }

    /**
     * Extra effect of a landed melee hit; empty means plain damage. Runs only on the server, after
     * the vanilla damage of {@link #doHurtTarget(Entity)}.
     */
    protected void nextHitEffect(LivingEntity target) {
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        boolean hit = super.doHurtTarget(entity);
        if (hit && entity instanceof LivingEntity living) {
            this.nextHitEffect(living);
        }
        return hit;
    }

    /** Locomotion goals of the concrete mob (stroll, avoid water, ...). */
    protected void addMovementGoals(GoalSelector goalSelector) {
    }

    /** Fixed XP from the spec: cancels the {@code Mob.xpReward} field and vanilla random ranges. */
    @Override
    protected int getBaseExperienceReward() {
        return this.spec().xp();
    }
}
