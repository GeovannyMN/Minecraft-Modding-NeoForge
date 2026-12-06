package net.galak.vohasar.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * Melee goal whose attack cadence can be longer than the vanilla one.
 *
 * <p>{@link MeleeAttackGoal} hardcodes its 20-tick cooldown inside {@code resetAttackCooldown()}, so
 * there is no hook to stretch it; this subclass gates {@code checkAndPerformAttack} with its own
 * counter, and the vanilla cooldown keeps running underneath.</p>
 */
public class PacedMeleeAttackGoal extends MeleeAttackGoal {

    private final int attackIntervalTicks;
    private int ticksUntilAttack;

    public PacedMeleeAttackGoal(PathfinderMob mob, double speedModifier, int attackIntervalTicks) {
        super(mob, speedModifier, true);
        if (attackIntervalTicks < 1) {
            throw new IllegalArgumentException("attackIntervalTicks must be at least 1: "
                    + attackIntervalTicks);
        }
        this.attackIntervalTicks = attackIntervalTicks;
    }

    /** Ticks between two attacks, counting from the attack itself. */
    public int attackIntervalTicks() {
        return this.attackIntervalTicks;
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        if (this.ticksUntilAttack > 0) {
            this.ticksUntilAttack--;
            return;
        }
        if (this.canPerformAttack(target)) {
            this.ticksUntilAttack = this.attackIntervalTicks;
        }
        super.checkAndPerformAttack(target);
    }
}
