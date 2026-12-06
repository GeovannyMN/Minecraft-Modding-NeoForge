package net.galak.vohasar.entity.custom;

import net.galak.vohasar.entity.AttributeProfile;
import net.galak.vohasar.entity.MobSpec;
import net.galak.vohasar.entity.ai.PacedMeleeAttackGoal;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Tupã-Raiv (unified mob plan, §4.1): the fast soldier of the hostile branch. Chases with the vanilla
 * melee goal and discharges a short electric shock on every landed hit.
 */
public class TupaRaivMob extends AbstractVohasarMonster {

    public static final MobSpec SPEC = new MobSpec(
            new AttributeProfile(24, 5, 4, 0, 32, 330, 0, 0),
            5,
            0.6F, 1.8F,
            MobCategory.MONSTER,
            0x2F4F6F, 0xE8B84B);

    /** Extra damage of the discharge, on top of the melee hit. */
    public static final float SHOCK_DAMAGE = 2.0F;
    /** Duration of the Slowness I the discharge applies (two seconds). */
    private static final int SHOCK_SLOWNESS_TICKS = 40;
    /** Half the vanilla cadence: 40 ticks between hits instead of 20. */
    private static final int ATTACK_INTERVAL_TICKS = 40;
    /** 40% of the 0.4 the discharge first used: the thunderclap drowned out everything else. */
    private static final float SHOCK_SOUND_VOLUME = 0.16F;

    public TupaRaivMob(EntityType<? extends TupaRaivMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public MobSpec spec() {
        return SPEC;
    }

    @Override
    protected void addMovementGoals(GoalSelector goalSelector) {
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void addCombatGoals(GoalSelector goalSelector) {
        goalSelector.addGoal(2, new PacedMeleeAttackGoal(this, 1.0, ATTACK_INTERVAL_TICKS));
    }

    /**
     * Electric discharge: extra damage plus Slowness I for two seconds. The shock lands in the same
     * tick as the hit, so the target's invulnerability window has to be cleared first; otherwise it
     * discards the second damage as a duplicate hit of the same tick.
     */
    @Override
    protected void nextHitEffect(LivingEntity target) {
        target.invulnerableTime = 0;
        target.hurt(this.damageSources().mobAttack(this), SHOCK_DAMAGE);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                SHOCK_SLOWNESS_TICKS, 0), this);
        this.level().playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT,
                SoundSource.HOSTILE, SHOCK_SOUND_VOLUME, 1.4F);
    }
}
