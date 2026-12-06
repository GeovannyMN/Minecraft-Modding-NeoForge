package net.galak.vohasar.entity.custom;

import net.galak.vohasar.entity.AttributeProfile;
import net.galak.vohasar.entity.MobSpec;
import net.galak.vohasar.entity.ai.HitAndRunMeleeGoal;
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
 * Curupira (unified mob plan, §4.1): agile soldier of the hostile branch. Reuses the humanoid rig and
 * the melee goal, extended to step back after every hit.
 */
public class CurupiraMob extends AbstractVohasarMonster {

    public static final MobSpec SPEC = new MobSpec(
            new AttributeProfile(90, 4, 2, 0, 24, 350, 0, 0),
            8,
            0.6F, 1.8F,
            MobCategory.MONSTER,
            0x4E6B3A, 0xC8552F);

    /** Short blindness of the trickster's blow (three seconds). */
    private static final int BLINDNESS_TICKS = 60;

    public CurupiraMob(EntityType<? extends CurupiraMob> entityType, Level level) {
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
        goalSelector.addGoal(2, new HitAndRunMeleeGoal(this, 1.0, 1.2));
    }

    /** The blow blinds instead of adding damage: the Curupira wins by disengaging, not by force. */
    @Override
    protected void nextHitEffect(LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_TICKS, 0), this);
    }
}
