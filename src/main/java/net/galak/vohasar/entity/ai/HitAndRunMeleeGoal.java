package net.galak.vohasar.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.phys.Vec3;

/**
 * Melee goal of a hit-and-run mob (unified mob plan, §2.4, §4.1): the vanilla goal keeps chase,
 * reach and cooldown, and this subclass adds a short retreat after every attack.
 *
 * <p>The retreat starts where the vanilla cooldown is reset, which happens once per attack, and runs
 * for {@link #RETREAT_TICKS} instead of the chase. The destination is computed once, when the hit
 * lands, so the mob does not repath every tick.</p>
 */
public class HitAndRunMeleeGoal extends MeleeAttackGoal {

    private static final int RETREAT_TICKS = 20;
    private static final double RETREAT_DISTANCE = 4.0;

    private final double retreatSpeed;
    private int retreatTicks;

    public HitAndRunMeleeGoal(PathfinderMob mob, double speedModifier, double retreatSpeed) {
        super(mob, speedModifier, true);
        this.retreatSpeed = retreatSpeed;
    }

    @Override
    protected void resetAttackCooldown() {
        super.resetAttackCooldown();
        this.retreatTicks = RETREAT_TICKS;
        this.retreat();
    }

    @Override
    public void tick() {
        if (this.retreatTicks > 0) {
            this.retreatTicks--;
            return;
        }
        super.tick();
    }

    /** Keeps the goal alive while stepping away, even if the target left the melee reach. */
    @Override
    public boolean canContinueToUse() {
        if (this.retreatTicks > 0) {
            return this.mob.getTarget() != null;
        }
        return super.canContinueToUse();
    }

    @Override
    public void stop() {
        super.stop();
        this.retreatTicks = 0;
    }

    private void retreat() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        Vec3 away = this.mob.position().subtract(target.position());
        away = away.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : away.normalize();
        Vec3 destination = this.mob.position().add(away.scale(RETREAT_DISTANCE));
        this.mob.getNavigation().moveTo(destination.x, destination.y, destination.z, this.retreatSpeed);
    }
}
