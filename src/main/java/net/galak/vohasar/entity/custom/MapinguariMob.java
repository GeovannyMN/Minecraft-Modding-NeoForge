package net.galak.vohasar.entity.custom;

import net.galak.vohasar.entity.AttributeProfile;
import net.galak.vohasar.entity.MobSpec;
import net.galak.vohasar.entity.ai.PacedMeleeAttackGoal;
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
 * Mapinguari (unified mob plan, §4.1): the slow tank of the hostile branch. High health and armour
 * behind the lowest speed in the mod, one heavy blow every three seconds and a landed hit leaves the
 * target lethargic.
 */
public class MapinguariMob extends AbstractVohasarMonster {

    public static final MobSpec SPEC = new MobSpec(
            new AttributeProfile(80, 25, 20, 8, 24, 210, 0, 1),
            12,
            1.6F, 2.0F,
            MobCategory.MONSTER,
            0x4A3B2A, 0xC9A24B);

    /** Lethargy of a landed blow: six seconds of Slowness II. */
    public static final int LETHARGY_TICKS = 120;
    /** Three times the vanilla cadence: 60 ticks between blows, so the heavy hit has a clear opening. */
    public static final int ATTACK_INTERVAL_TICKS = 60;

    public MapinguariMob(EntityType<? extends MapinguariMob> entityType, Level level) {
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

    /**
     * The 210‰ of the spec makes the approach slow; the long cadence makes room for the 25 of damage
     * between blows.
     */
    @Override
    protected void addCombatGoals(GoalSelector goalSelector) {
        goalSelector.addGoal(2, new PacedMeleeAttackGoal(this, 1.0, ATTACK_INTERVAL_TICKS));
    }

    /** The blow drags the target down: a long, strong Slowness instead of extra damage. */
    @Override
    protected void nextHitEffect(LivingEntity target) {
        // Amplifier 1 is Slowness II, the lethargy of the design.
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, LETHARGY_TICKS, 1),
                this);
    }
}
