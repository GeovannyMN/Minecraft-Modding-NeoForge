package net.galak.vohasar.gametest;

import java.util.List;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.entity.AttributeProfile;
import net.galak.vohasar.entity.MobSpec;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.entity.ai.HitAndRunMeleeGoal;
import net.galak.vohasar.entity.ai.PerchOnLogGoal;
import net.galak.vohasar.entity.ai.PacedMeleeAttackGoal;
import net.galak.vohasar.entity.ai.RestWhenAloneGoal;
import net.galak.vohasar.entity.custom.AbstractVohasarAnimal;
import net.galak.vohasar.entity.custom.AbstractVohasarMonster;
import net.galak.vohasar.entity.custom.CurupiraMob;
import net.galak.vohasar.entity.custom.AbstractVohasarWaterAnimal;
import net.galak.vohasar.entity.custom.AraraMob;
import net.galak.vohasar.entity.custom.CapivaraMob;
import net.galak.vohasar.entity.custom.TupaRaivMob;
import net.galak.vohasar.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Base tests of the mob hierarchy (unified mob plan, §7.4), parametrized by the spec list: a new mob
 * is covered by the first two tests without new code. Kept out of {@code ModGameTests}, which is
 * already large.
 */
@GameTestHolder(Vohasar.MOD_ID)
@PrefixGameTestTemplate(false)
public class EntityGameTests {

    @GameTest(template = "empty")
    public static void every_mob_spawns_with_declared_attributes(GameTestHelper helper) {
        for (ModEntities.Entry<?> entry : ModEntities.all()) {
            MobSpec spec = entry.spec();
            Mob mob = (Mob) entry.type().get().create(helper.getLevel());
            helper.assertTrue(mob != null, id(entry) + " did not create a mob");
            helper.assertTrue(mob.getMaxHealth() == spec.attributes().maxHealth(),
                    id(entry) + " max health " + mob.getMaxHealth()
                            + " does not match the spec " + spec.attributes().maxHealth());
            helper.assertTrue(mob.getAttributeValue(Attributes.FOLLOW_RANGE)
                            == spec.attributes().followRange(),
                    id(entry) + " follow range " + mob.getAttributeValue(Attributes.FOLLOW_RANGE)
                            + " does not match the spec " + spec.attributes().followRange());
            helper.assertTrue(mob.getExperienceReward(helper.getLevel(), null) == spec.xp(),
                    id(entry) + " xp " + mob.getExperienceReward(helper.getLevel(), null)
                            + " does not match the spec " + spec.xp());
            mob.discard();
        }
        helper.succeed();
    }

    /**
     * Every mob must carry the flying speed attribute: {@code FlyingMoveControl} reads it on take-off,
     * and vanilla {@code Mob.createMobAttributes()} does not include it. A spec without it crashes the
     * game with "Can't find attribute minecraft:generic.flying_speed" the first time a flying mob
     * leaves the ground.
     */
    @GameTest(template = "empty")
    public static void every_mob_declares_flying_speed(GameTestHelper helper) {
        for (ModEntities.Entry<?> entry : ModEntities.all()) {
            Mob mob = (Mob) entry.type().get().create(helper.getLevel());
            helper.assertTrue(mob != null, id(entry) + " did not create a mob");
            helper.assertTrue(mob.getAttributeValue(Attributes.FLYING_SPEED) > 0.0,
                    id(entry) + " has no flying speed: "
                            + mob.getAttributeValue(Attributes.FLYING_SPEED));
            mob.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void every_passive_mob_has_no_combat_goals(GameTestHelper helper) {
        for (ModEntities.Entry<?> entry : ModEntities.all()) {
            Mob mob = (Mob) entry.type().get().create(helper.getLevel());
            helper.assertTrue(mob != null, id(entry) + " did not create a mob");

            if (!(mob instanceof AbstractVohasarAnimal)
                    && !(mob instanceof AbstractVohasarWaterAnimal)) {
                mob.discard();
                continue;
            }
            helper.assertTrue(mob.getAttributeValue(Attributes.ATTACK_DAMAGE) == 0.0,
                    id(entry) + " attacks for " + mob.getAttributeValue(Attributes.ATTACK_DAMAGE));
            helper.assertTrue(mob.goalSelector.getAvailableGoals().stream()
                            .noneMatch(goal -> goal.getGoal() instanceof MeleeAttackGoal),
                    id(entry) + " declares a melee goal");
            helper.assertTrue(mob.targetSelector.getAvailableGoals().stream()
                            .noneMatch(goal -> goal.getGoal() instanceof NearestAttackableTargetGoal),
                    id(entry) + " targets players");
            mob.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void capybara_drops_nothing(GameTestHelper helper) {
        CapivaraMob capivara = ModEntities.CAPIVARA.get().create(helper.getLevel());
        helper.assertTrue(capivara != null, "capybara did not create");

        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ModEntities.CAPIVARA.get().getDefaultLootTable());
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.THIS_ENTITY, capivara)
                .withParameter(LootContextParams.ORIGIN, capivara.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE,
                        helper.getLevel().damageSources().generic())
                .create(LootContextParamSets.ENTITY);

        helper.assertTrue(table.getRandomItems(params).isEmpty(),
                "the capybara must not drop items");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void capybara_barter_roll_is_within_range(GameTestHelper helper) {
        CapivaraMob capivara = ModEntities.CAPIVARA.get().create(helper.getLevel());
        helper.assertTrue(capivara != null, "capybara did not create");

        RandomSource random = RandomSource.create(1234L);
        int successes = 0;
        for (int i = 0; i < 1000; i++) {
            if (capivara.rollBarter(random)) {
                successes++;
            }
        }
        helper.assertTrue(successes >= 270 && successes <= 330,
                "30% barter gave " + successes + " successes in 1000 rolls");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void capybara_sits_without_player(GameTestHelper helper) {
        CapivaraMob capivara = ModEntities.CAPIVARA.get().create(helper.getLevel());
        helper.assertTrue(capivara != null, "capybara did not create");
        helper.assertTrue(capivara.goalSelector.getAvailableGoals().stream()
                        .anyMatch(goal -> goal.getGoal() instanceof RestWhenAloneGoal),
                "the capybara must wire RestWhenAloneGoal");

        capivara.setResting(true);
        helper.assertTrue(capivara.getPose() == Pose.SITTING,
                "a resting capybara uses the sitting pose");

        capivara.hurt(helper.getLevel().damageSources().generic(), 1.0F);
        helper.assertTrue(!capivara.isResting() && capivara.getPose() == Pose.STANDING,
                "damage must wake the capybara");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void passive_breeding_uses_mod_food(GameTestHelper helper) {
        CapivaraMob capivara = ModEntities.CAPIVARA.get().create(helper.getLevel());
        helper.assertTrue(capivara != null, "capybara did not create");

        helper.assertTrue(capivara.isFood(new ItemStack(ModItems.SWEET_POTATO.get())),
                "sweet potato must feed the capybara");
        helper.assertTrue(capivara.isFood(new ItemStack(ModItems.CASSAVA.get())),
                "cassava must feed the capybara");
        helper.assertTrue(!capivara.isFood(new ItemStack(Items.WHEAT)),
                "wheat must not feed the capybara");

        AgeableMob baby = capivara.getBreedOffspring(helper.getLevel(), capivara);
        helper.assertTrue(baby instanceof CapivaraMob,
                "the offspring factory must return a capybara");
        helper.succeed();
    }

    /** Arara (§4.2): guarana feeds and tames it, and the shoulder waits for the 100-tick cooldown. */
    @GameTest(template = "empty")
    public static void arara_is_tamed_with_guarana(GameTestHelper helper) {
        AraraMob arara = helper.spawn(ModEntities.ARARA.get(), 1, 1, 1);

        helper.assertTrue(arara.isFood(new ItemStack(ModItems.GUARANA.get())),
                "guarana must feed the arara");
        helper.assertTrue(!arara.isFood(new ItemStack(Items.WHEAT)),
                "wheat must not feed the arara");
        helper.assertTrue(!arara.isTame(), "a fresh arara is wild");
        helper.assertTrue(!arara.canSitOnShoulder(),
                "a fresh arara cannot take the shoulder before the cooldown");

        arara.setOwnerUUID(java.util.UUID.randomUUID());
        helper.assertTrue(arara.isTame(), "setting an owner tames the arara");

        AgeableMob baby = arara.getBreedOffspring(helper.getLevel(), arara);
        helper.assertTrue(baby instanceof AraraMob,
                "the offspring factory must return an arara");
        helper.succeed();
    }

    /**
     * Arara (§4.2): the perch goal is wired, finds a vohasar_log placed next to the bird and the
     * perched flag drives the take-off. The goal rolls its search once every 40 ticks, so the loop
     * gives it 2000 chances: the odds of missing a reachable perch are (39/40)^2000, effectively zero.
     */
    @GameTest(template = "empty")
    public static void arara_perches_on_mod_wood(GameTestHelper helper) {
        AraraMob arara = helper.spawn(ModEntities.ARARA.get(), 1, 1, 1);
        PerchOnLogGoal perch = arara.goalSelector.getAvailableGoals().stream()
                .map(wrapped -> wrapped.getGoal())
                .filter(PerchOnLogGoal.class::isInstance)
                .map(PerchOnLogGoal.class::cast)
                .findFirst()
                .orElse(null);
        helper.assertTrue(perch != null, "the arara must wire PerchOnLogGoal");

        helper.setBlock(3, 2, 3, ModBlocks.VOHASAR_LOG.get());

        boolean found = false;
        for (int attempt = 0; attempt < 2000 && !found; attempt++) {
            found = perch.canUse();
        }
        helper.assertTrue(found, "the arara must find the vohasar_log placed next to it: "
                + helper.getBlockState(new BlockPos(3, 2, 3)));

        arara.setPerched(true);
        helper.assertTrue(arara.isPerched(), "setPerched(true) must stick");
        arara.setPerched(false);
        helper.assertTrue(!arara.isPerched(), "taking off must clear the perch");
        helper.succeed();
    }

    /**
     * Arara (§4.2): the bird must fly. This guards the failure that made it only walk: with the ground
     * navigation {@code PathfinderMob} hands out, {@code moveTo} refused any airborne target, so the
     * perch goal ended on its first tick and the flying stroll never left the floor. The goals are
     * cleared so nothing else picks a target during the check.
     */
    @GameTest(template = "empty")
    public static void arara_flies_to_an_air_target(GameTestHelper helper) {
        AraraMob arara = helper.spawn(ModEntities.ARARA.get(), 1, 3, 1);
        helper.assertTrue(arara.getNavigation() instanceof FlyingPathNavigation,
                "the arara must navigate in the air, not on the ground");

        arara.goalSelector.removeAllGoals(goal -> true);
        double startY = arara.getY();
        helper.assertTrue(arara.getNavigation().moveTo(arara.getX(), startY + 15.0, arara.getZ(), 1.0),
                "a target above the bird must be reachable");

        helper.runAfterDelay(20, () -> {
            helper.assertTrue(arara.getY() > startY + 1.0,
                    "the arara must climb, y went from " + startY + " to " + arara.getY());
            helper.succeed();
        });
    }

    /**
     * Arara (§4.2): a flight cut short in the air must end on the ground, not in a permanent hover.
     * The bird climbs with a path and no goals, the path is stopped while it is still up, and only the
     * move control is left to decide: it has to restore gravity and the glide has to reach the floor.
     */
    @GameTest(template = "empty", timeoutTicks = 350)
    public static void arara_lands_when_the_flight_ends(GameTestHelper helper) {
        AraraMob arara = helper.spawn(ModEntities.ARARA.get(), 1, 1, 1);
        arara.goalSelector.removeAllGoals(goal -> true);
        arara.getNavigation().moveTo(arara.getX(), arara.getY() + 20.0, arara.getZ(), 1.0);

        double startY = arara.getY();
        helper.runAfterDelay(60, () -> {
            double peak = arara.getY();
            helper.assertTrue(peak > startY + 3.0,
                    "the arara must climb before the flight is cut, y is " + peak);
            arara.getNavigation().stop();
            helper.runAfterDelay(250, () -> {
                helper.assertTrue(arara.onGround() && arara.getY() < peak - 2.0,
                        "the arara must come down when nothing flies it, y is " + arara.getY()
                                + " from a peak of " + peak
                                + " and onGround is " + arara.onGround());
                helper.succeed();
            });
        });
    }

    /**
     * Arara (§4.2): the bird survives the drop that ends a flight. With no goals the move control has
     * no path, so the arara simply falls; the parrot's empty {@code checkFallDamage} must keep the
     * landing from hurting it. A 15-block drop is well past the safe 3 blocks and would kill it.
     */
    @GameTest(template = "empty")
    public static void arara_ignores_fall_damage(GameTestHelper helper) {
        AraraMob arara = helper.spawn(ModEntities.ARARA.get(), 1, 1, 1);
        arara.goalSelector.removeAllGoals(goal -> true);
        double startY = arara.getY() + 15.0;
        arara.setPos(arara.getX(), startY, arara.getZ());

        helper.runAfterDelay(60, () -> {
            helper.assertTrue(arara.getY() < startY - 4.0,
                    "the arara must fall, y stayed at " + arara.getY());
            helper.assertTrue(arara.getHealth() == arara.getMaxHealth(),
                    "the fall must not hurt the arara, health is " + arara.getHealth());
            helper.succeed();
        });
    }

    /**
     * Arara (§4.2): the bird must climb onto a trunk taller than itself instead of hovering at its
     * base. A four-block log stands next to the spawn, well inside the perch search, and the bird has
     * to end up standing on its top (feet at y = 5).
     */
    @GameTest(template = "empty", timeoutTicks = 500)
    public static void arara_reaches_a_tall_perch(GameTestHelper helper) {
                AraraMob arara = helper.spawn(ModEntities.ARARA.get(), 1, 1, 1);
        for (int y = 1; y <= 4; y++) {
            helper.setBlock(3, y, 3, ModBlocks.VOHASAR_LOG.get());
        }
        // Every goal stays in place: the perch (priority 2) has to win over the flying stroll (5).

        helper.succeedWhen(() -> {
            int y = helper.relativePos(BlockPos.containing(arara.position())).getY();
            helper.assertTrue(arara.isPerched() && y >= 5,
                    "the arara must land on the trunk top, y is " + y
                            + " and the perch flag is " + arara.isPerched());
        });
    }

    /** Arara (§5): one to three feathers per bird. */
    @GameTest(template = "empty")
    public static void arara_drops_feathers(GameTestHelper helper) {
        AraraMob arara = helper.spawn(ModEntities.ARARA.get(), 1, 1, 1);
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ModEntities.ARARA.get().getDefaultLootTable());
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.THIS_ENTITY, arara)
                .withParameter(LootContextParams.ORIGIN, arara.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE,
                        helper.getLevel().damageSources().generic())
                .create(LootContextParamSets.ENTITY);

        int dropped = 0;
        for (int roll = 0; roll < 32; roll++) {
            List<ItemStack> items = table.getRandomItems(params);
            helper.assertTrue(items.size() >= 1 && items.size() <= 3,
                    "an arara must drop 1 to 3 items, got " + items.size());
            for (ItemStack stack : items) {
                helper.assertTrue(stack.is(Items.FEATHER), "an arara dropped " + stack);
                dropped += stack.getCount();
            }
        }
        helper.assertTrue(dropped > 0, "the arara loot table must not be empty");
        helper.succeed();
    }

    /** Hostile branch (§7.4): every hostile mob chases, targets players and resolves its loot. */
    @GameTest(template = "empty")
    public static void hostile_mobs_attack_and_drop(GameTestHelper helper) {
        int checked = 0;
        for (ModEntities.Entry<?> entry : ModEntities.all()) {
            Mob mob = (Mob) entry.type().get().create(helper.getLevel());
            helper.assertTrue(mob != null, id(entry) + " did not create a mob");

            if (!(mob instanceof AbstractVohasarMonster)) {
                mob.discard();
                continue;
            }
            checked++;

            helper.assertTrue(mob.getAttributeValue(Attributes.ATTACK_DAMAGE)
                            == entry.spec().attributes().attackDamage(),
                    id(entry) + " attack damage does not match the spec");
            helper.assertTrue(mob.goalSelector.getAvailableGoals().stream()
                            .anyMatch(goal -> goal.getGoal() instanceof MeleeAttackGoal),
                    id(entry) + " must chase with MeleeAttackGoal");
            helper.assertTrue(mob.targetSelector.getAvailableGoals().stream()
                            .anyMatch(goal -> goal.getGoal() instanceof NearestAttackableTargetGoal),
                    id(entry) + " must target players");

            LootTable table = helper.getLevel().getServer().reloadableRegistries()
                    .getLootTable(entry.type().get().getDefaultLootTable());
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.THIS_ENTITY, mob)
                    .withParameter(LootContextParams.ORIGIN, mob.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE,
                            helper.getLevel().damageSources().generic())
                    .create(LootContextParamSets.ENTITY);

            int dropped = 0;
            for (int i = 0; i < 32; i++) {
                List<ItemStack> items = table.getRandomItems(params);
                helper.assertTrue(items.size() <= 2,
                        id(entry) + " must drop at most 2 items, got " + items.size());
                for (ItemStack stack : items) {
                    helper.assertTrue(stack.is(ModItems.VOHASARITE.get()),
                            id(entry) + " dropped " + stack);
                    dropped += stack.getCount();
                }
            }
            helper.assertTrue(dropped > 0, id(entry) + " loot table must not be empty");
            mob.discard();
        }
        helper.assertTrue(checked > 0, "no hostile mob to test");
        helper.succeed();
    }

    /** The discharge (§4.1): a landed hit deals the shock damage and applies Slowness I. */
    @GameTest(template = "empty")
    public static void tupa_raiv_hit_applies_shock(GameTestHelper helper) {
        TupaRaivMob tupa = helper.spawn(ModEntities.TUPA_RAIV.get(), 1, 1, 1);
        Cow target = helper.spawn(EntityType.COW, 2, 1, 1);

        float healthBefore = target.getHealth();
        boolean hit = tupa.doHurtTarget(target);

        helper.assertTrue(hit, "the melee hit must land");
        float dealt = healthBefore - target.getHealth();
        helper.assertTrue(dealt >= TupaRaivMob.SPEC.attributes().attackDamage()
                        + TupaRaivMob.SHOCK_DAMAGE - 0.1F,
                "a hit must deal the melee damage plus the shock, dealt " + dealt);
        helper.assertTrue(target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN),
                "the shock must apply Slowness");
        helper.succeed();
    }

    /** Curupira (§4.1): the hit-and-run goal and the blindness of the blow. */
    @GameTest(template = "empty")
    public static void curupira_blinds_on_hit(GameTestHelper helper) {
        CurupiraMob curupira = helper.spawn(ModEntities.CURUPIRA.get(), 1, 1, 1);
        helper.assertTrue(curupira.goalSelector.getAvailableGoals().stream()
                        .anyMatch(goal -> goal.getGoal() instanceof HitAndRunMeleeGoal),
                "the curupira must wire HitAndRunMeleeGoal");

        Cow target = helper.spawn(EntityType.COW, 2, 1, 1);
        helper.assertTrue(curupira.doHurtTarget(target), "the melee hit must land");
        helper.assertTrue(target.hasEffect(MobEffects.BLINDNESS),
                "the curupira blow must blind");
        helper.succeed();
    }

    /** Balance: the Tupã-Raiv hits at half the vanilla cadence (40 ticks instead of 20). */
    @GameTest(template = "empty")
    public static void tupa_raiv_attacks_at_half_cadence(GameTestHelper helper) {
        TupaRaivMob tupa = helper.spawn(ModEntities.TUPA_RAIV.get(), 1, 1, 1);
        PacedMeleeAttackGoal goal = tupa.goalSelector.getAvailableGoals().stream()
                .map(wrapped -> wrapped.getGoal())
                .filter(PacedMeleeAttackGoal.class::isInstance)
                .map(PacedMeleeAttackGoal.class::cast)
                .findFirst()
                .orElse(null);

        helper.assertTrue(goal != null, "the tupa_raiv must use PacedMeleeAttackGoal");
        helper.assertTrue(goal.attackIntervalTicks() == 40,
                "the tupa_raiv attack interval must be 40 ticks, got "
                        + goal.attackIntervalTicks());
        helper.succeed();
    }

    /** The integer-to-attribute conversion has no other test. */
    @GameTest(template = "empty")
    public static void attribute_profile_converts_integers(GameTestHelper helper) {
        AttributeProfile profile = new AttributeProfile(24, 5, 4, 0, 32, 330, 0, 0);
        AttributeSupplier supplier = profile.toSupplier();

        helper.assertTrue(supplier.getValue(Attributes.MAX_HEALTH) == 24.0,
                "max health conversion");
        helper.assertTrue(supplier.getValue(Attributes.ATTACK_DAMAGE) == 5.0,
                "attack damage conversion");
        helper.assertTrue(supplier.getValue(Attributes.ARMOR) == 4.0, "armor conversion");
        helper.assertTrue(supplier.getValue(Attributes.FOLLOW_RANGE) == 32.0,
                "follow range conversion");
        helper.assertTrue(Math.abs(supplier.getValue(Attributes.MOVEMENT_SPEED) - 0.33) < 1e-9,
                "movement speed must be the per mille value divided by 1000, got "
                        + supplier.getValue(Attributes.MOVEMENT_SPEED));
        helper.succeed();
    }

    private static String id(ModEntities.Entry<?> entry) {
        return EntityType.getKey(entry.type().get()).toString();
    }
}
