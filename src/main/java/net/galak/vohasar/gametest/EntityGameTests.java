package net.galak.vohasar.gametest;

import java.util.List;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.entity.AttributeProfile;
import net.galak.vohasar.entity.MobSpec;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.entity.ai.CuriousSwimmerGoal;
import net.galak.vohasar.entity.ai.FollowHerdLeaderGoal;
import net.galak.vohasar.entity.ai.LeapOutOfWaterGoal;
import net.galak.vohasar.entity.ai.HitAndRunMeleeGoal;
import net.galak.vohasar.entity.ai.SurfaceForAirGoal;
import net.galak.vohasar.entity.ai.PerchOnLogGoal;
import net.galak.vohasar.entity.ai.PacedMeleeAttackGoal;
import net.galak.vohasar.entity.ai.RestWhenAloneGoal;
import net.galak.vohasar.entity.custom.AbstractVohasarAnimal;
import net.galak.vohasar.entity.custom.AbstractVohasarMonster;
import net.galak.vohasar.entity.custom.CurupiraMob;
import net.galak.vohasar.entity.custom.AbstractVohasarWaterAnimal;
import net.galak.vohasar.entity.custom.AraraMob;
import net.galak.vohasar.entity.custom.BotoMob;
import net.galak.vohasar.entity.custom.CapivaraMob;
import net.galak.vohasar.entity.custom.MapinguariMob;
import net.galak.vohasar.entity.custom.TupaRaivMob;
import net.galak.vohasar.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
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

    /**
     * Herd (§4.2): the oldest capybara leads and a member starts following only once it is far from the
     * leader. The questions are asked to the goal, not through the world: walking a mob needs ground
     * under it and a path the test level does not always give, while the goal decisions do not.
     */
    @GameTest(template = "empty")
    public static void capybara_follows_the_herd_leader(GameTestHelper helper) {
        CapivaraMob leader = helper.spawn(ModEntities.CAPIVARA.get(), 4, 1, 4);
        CapivaraMob follower = helper.spawn(ModEntities.CAPIVARA.get(), 12, 1, 4);

        FollowHerdLeaderGoal herd = goalOf(follower, FollowHerdLeaderGoal.class);
        helper.assertTrue(herd != null, "the capybara must wire FollowHerdLeaderGoal");
        helper.assertTrue(leader.getId() < follower.getId(),
                "the first spawned capybara must own the lowest id");

        FollowHerdLeaderGoal leaderHerd = goalOf(leader, FollowHerdLeaderGoal.class);
        helper.assertTrue(leaderHerd != null && !leaderHerd.canUse(),
                "the oldest capybara has no leader to follow");
        helper.assertTrue(herd.canUse(),
                "a capybara far from the herd leader must follow it, distance is "
                        + follower.distanceTo(leader));

        follower.setPos(leader.getX() + 1.0, leader.getY(), leader.getZ());
        helper.assertTrue(!herd.canUse(),
                "a capybara next to the herd leader must stay with it, distance is "
                        + follower.distanceTo(leader));
        helper.succeed();
    }

    /** The goal of the given type wired to a mob, or null when it is missing. */
    private static <G extends Goal> G goalOf(Mob mob, Class<G> type) {
        return mob.goalSelector.getAvailableGoals().stream()
                .map(WrappedGoal::getGoal)
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst()
                .orElse(null);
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
     * Arara (§4.2): a trunk taller than the bird is a perch. The check is on the goal's decisions, not
     * on the flight itself: waiting for the landing made this test pass or fail from one run to the
     * next, because the goal gives up after {@code APPROACH_TICKS} (200) and a 500-tick test allows
     * only a couple of attempts. Here the goal must find the top of the four-block log, ask for a path
     * over it, and accept a bird that stands on the log top as perched.
     */
    @GameTest(template = "empty")
    public static void arara_reaches_a_tall_perch(GameTestHelper helper) {
        AraraMob arara = helper.spawn(ModEntities.ARARA.get(), 1, 1, 1);
        for (int y = 1; y <= 4; y++) {
            helper.setBlock(3, y, 3, ModBlocks.VOHASAR_LOG.get());
        }
        arara.goalSelector.removeAllGoals(goal -> true);

        PerchOnLogGoal perch = new PerchOnLogGoal(arara, 10.0, 4.0);
        helper.assertTrue(foundPerch(perch), "the goal must find the top of the tall log");
        perch.start();

        Path path = arara.getNavigation().getPath();
        helper.assertTrue(path != null, "the goal must give the bird a path to the perch");
        BlockPos top = helper.absolutePos(new BlockPos(3, 4, 3));
        helper.assertTrue(path.getTarget().distSqr(top.above(2)) <= 4.0,
                "the path must end over the trunk, it ends at " + path.getTarget());

        // The landing rule: a bird standing on the trunk top counts as perched. The path is dropped
        // first, otherwise the move control would fly the bird off the top during the delay.
        arara.getNavigation().stop();
        arara.setPos(top.getX() + 0.5, top.getY() + 1.0, top.getZ() + 0.5);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(arara.blockPosition().equals(top.above()),
                    "the bird must stand on the trunk top, it is at " + arara.blockPosition());
            perch.tick();
            helper.assertTrue(arara.isPerched(), "a bird on the trunk top must be perched");
            helper.succeed();
        });
    }

    /** The goal rolls a 1-in-40 gate before it searches; the loop gives the search a fair chance. */
    private static boolean foundPerch(PerchOnLogGoal perch) {
        for (int attempt = 0; attempt < 2000; attempt++) {
            if (perch.canUse()) {
                return true;
            }
        }
        return false;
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

    /**
     * Mapinguari (§4.1): the tank ignores knockback, hits once every three seconds and a landed blow
     * leaves the target lethargic — a long, strong Slowness on top of the heavy damage.
     */
    @GameTest(template = "empty")
    public static void mapinguari_hit_causes_lethargy(GameTestHelper helper) {
        MapinguariMob mapinguari = helper.spawn(ModEntities.MAPINGUARI.get(), 1, 1, 1);
        helper.assertTrue(mapinguari.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) == 1.0,
                "the mapinguari must ignore knockback, resistance is "
                        + mapinguari.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));

        PacedMeleeAttackGoal goal = goalOf(mapinguari, PacedMeleeAttackGoal.class);
        helper.assertTrue(goal != null && goal.attackIntervalTicks()
                        == MapinguariMob.ATTACK_INTERVAL_TICKS,
                "the mapinguari must hit every " + MapinguariMob.ATTACK_INTERVAL_TICKS
                        + " ticks, got " + (goal == null ? "no paced goal" : goal.attackIntervalTicks()));

        Cow target = helper.spawn(EntityType.COW, 2, 1, 1);
        helper.assertTrue(mapinguari.doHurtTarget(target), "the melee hit must land");

        MobEffectInstance lethargy = target.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        helper.assertTrue(lethargy != null, "a mapinguari blow must leave the target lethargic");
        helper.assertTrue(lethargy.getAmplifier() == 1,
                "lethargy must be Slowness II, got amplifier " + lethargy.getAmplifier());
        helper.assertTrue(lethargy.getDuration() == MapinguariMob.LETHARGY_TICKS,
                "lethargy must last " + MapinguariMob.LETHARGY_TICKS + " ticks, got "
                        + lethargy.getDuration());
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

    /**
     * Boto (§4.2, §8.4): the aquatic branch breathes. Below half of its air supply the surfacing goal
     * takes over and swims the boto up the water column.
     */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void boto_breathes_at_surface(GameTestHelper helper) {
        buildPool(helper);
        BotoMob boto = helper.spawn(ModEntities.BOTO.get(), 5, 2, 5);

        SurfaceForAirGoal surface = boto.goalSelector.getAvailableGoals().stream()
                .map(wrapped -> wrapped.getGoal())
                .filter(SurfaceForAirGoal.class::isInstance)
                .map(SurfaceForAirGoal.class::cast)
                .findFirst()
                .orElse(null);
        helper.assertTrue(surface != null, "the boto must wire SurfaceForAirGoal");
        helper.assertTrue(boto.getMaxAirSupply() == BotoMob.MAX_AIR_TICKS,
                "the boto must declare its own air supply, got " + boto.getMaxAirSupply());
        helper.assertTrue(eyesUnderWater(boto), "the boto must spawn under water");

        boto.setAirSupply(boto.getMaxAirSupply() / 4);
        // The goal reads the water around the boto, which is only known after the first tick.
        helper.runAfterDelay(5, () -> helper.assertTrue(surface.canUse(),
                "a boto low on air must swim up, air is " + boto.getAirSupply()));
        helper.succeedWhen(() -> {
            int y = helper.relativePos(boto.blockPosition()).getY();
            helper.assertTrue(y >= 4, "the boto must reach the top water block, block y is " + y);
        });
    }

    /**
     * Boto air model (§4.2): the supply drains while the eyes are under water. The goals are removed so
     * nothing moves the boto during the check. The refill half is not staged here: coming up to breathe
     * needs the entity water flags, which the test level does not refresh for a mob that is moved by
     * hand, so the surface behaviour is checked in game only.
     */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void boto_air_drains_under_water(GameTestHelper helper) {
        buildPool(helper);
        BotoMob boto = helper.spawn(ModEntities.BOTO.get(), 5, 2, 5);
        boto.goalSelector.removeAllGoals(goal -> true);
        helper.assertTrue(eyesUnderWater(boto), "the boto must start under water");

        int max = boto.getMaxAirSupply();
        boto.setAirSupply(max);
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(boto.getAirSupply() < max,
                    "air must drain under water, supply went from " + max + " to "
                            + boto.getAirSupply());
            helper.succeed();
        });
    }

    /**
     * Boto stranded (§4.2): no goal can bring it back. {@code WaterBoundPathNavigation} builds paths in
     * water only (only the dolphin type may breach) and the swimming move control moves the mob only
     * while the navigation has a path, so the player has to push it. The test pins that limit and the
     * air it loses on land, which comes from the base {@code WaterAnimal} rule.
     */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void boto_stranded_on_land_loses_air(GameTestHelper helper) {
        buildPool(helper);
        // Shore at the same level as the water, one block away from the pool edge.
        for (int x = 9; x <= 12; x++) {
            for (int z = 2; z <= 8; z++) {
                for (int y = 0; y <= 4; y++) {
                    helper.setBlock(x, y, z, Blocks.STONE);
                }
            }
        }
        BotoMob boto = helper.spawn(ModEntities.BOTO.get(), 10, 5, 5);

        helper.assertTrue(!boto.getNavigation().moveTo(5.5, 4.0, 5.5, 1.0),
                "a stranded boto must not get a path back into the water");
        boto.setAirSupply(boto.getMaxAirSupply());
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(boto.getAirSupply() < boto.getMaxAirSupply(),
                    "a stranded boto must lose air, supply is " + boto.getAirSupply());
            helper.succeed();
        });
    }

    /**
     * Boto curiosity (§4.2): the boto swims after a player or a boat that floats in water and keeps
     * three blocks of room. The boat is a real entity, so the follow decision is checked end to end; the
     * player branch of the filter is checked on a mock player, because no player is joined to the test
     * level to be found by the search.
     */
    @GameTest(template = "empty")
    public static void boto_is_curious_about_players_and_boats(GameTestHelper helper) {
        buildPool(helper);
        BotoMob boto = helper.spawn(ModEntities.BOTO.get(), 5, 2, 5);
        CuriousSwimmerGoal curiosity = goalOf(boto, CuriousSwimmerGoal.class);
        helper.assertTrue(curiosity != null, "the boto must wire CuriousSwimmerGoal");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertTrue(CuriousSwimmerGoal.isCuriousTarget(player),
                "a player on foot is company for the boto");
        Cow cow = helper.spawn(EntityType.COW, 1, 5, 1);
        helper.assertTrue(!CuriousSwimmerGoal.isCuriousTarget(cow),
                "a cow is not company for the boto");

        Boat boat = helper.spawn(EntityType.BOAT, 8, 2, 2);
        helper.assertTrue(curiosity.canUse(),
                "a boat four blocks away must draw the boto, distance is " + boto.distanceTo(boat));

        boat.setPos(boto.getX() + 1.0, boto.getY(), boto.getZ());
        helper.assertTrue(!curiosity.canUse(),
                "a boat beside the boto must not draw it, distance is " + boto.distanceTo(boat));

        BlockPos farWater = helper.absolutePos(new BlockPos(8, 2, 2));
        boat.setPos(farWater.getX() + 0.5, farWater.getY(), farWater.getZ() + 0.5);
        helper.assertTrue(curiosity.canUse(),
                "the boat must draw the boto again, distance is " + boto.distanceTo(boat));

        // A boat pulled onto the bank is out of the water: the boto must not follow it onto land.
        BlockPos bank = helper.absolutePos(new BlockPos(11, 5, 5));
        boat.setPos(bank.getX() + 0.5, bank.getY(), bank.getZ() + 0.5);
        helper.assertTrue(!curiosity.canUse(), "a boat out of the water must not draw the boto");
        helper.succeed();
    }

    /**
     * Boto leap (§4.2): the dolphin jump on the water branch. The goal is built with an interval of one
     * so the random gate always opens, which leaves the geometry check and the impulse to be tested.
     */
    @GameTest(template = "empty")
    public static void boto_leaps_out_of_water(GameTestHelper helper) {
        buildWater(helper, 2, 8, 1, 20);
        BotoMob boto = helper.spawn(ModEntities.BOTO.get(), 5, 4, 2);
        helper.assertTrue(goalOf(boto, LeapOutOfWaterGoal.class) != null,
                "the boto must wire LeapOutOfWaterGoal");
        boto.goalSelector.removeAllGoals(goal -> true);
        // Facing south: ten blocks of water ahead and open sky above the top water block.
        boto.setYRot(0.0F);
        boto.setYHeadRot(0.0F);

        LeapOutOfWaterGoal leap = new LeapOutOfWaterGoal(boto, 1);
        helper.setBlock(5, 5, 2, Blocks.STONE);
        helper.assertTrue(!leap.canUse(), "a roof over the boto must stop the leap");

        helper.setBlock(5, 5, 2, Blocks.AIR);
        helper.assertTrue(leap.canUse(), "clear water ahead must let the boto leap");
        leap.start();
        double up = boto.getDeltaMovement().y;
        helper.assertTrue(up > 0.5, "the leap must push the boto up, vertical speed is " + up);
        helper.succeed();
    }

    /**
     * Boto jump pose (§4.2, §6): the pose must come from the leap, not from the feet leaving the water.
     * The flag on the entity opens on the leap impulse and stays open until the boto is back in the
     * water; the small push of {@code SurfaceForAirGoal} must not open it, or a boto that only bobs up
     * to breathe shows the jump.
     */
    @GameTest(template = "empty")
    public static void boto_jump_pose_needs_the_leap_impulse(GameTestHelper helper) {
        helper.assertTrue(!BotoMob.nextLeaping(false, 0.12, true, false),
                "the rise to breathe must not show the jump pose");
        helper.assertTrue(BotoMob.nextLeaping(false, 0.7, true, false),
                "the leap impulse must open the jump pose");
        helper.assertTrue(!BotoMob.nextLeaping(true, 0.0, true, false),
                "back in the water must close the jump pose");
        helper.assertTrue(!BotoMob.nextLeaping(true, 0.0, false, true),
                "the ground must close the jump pose");
        helper.assertTrue(BotoMob.nextLeaping(true, -0.4, false, false),
                "the fall after the leap must keep the jump pose");
        helper.succeed();
    }

    /** The fluid at the eye, asked from the world: the entity cache is only filled on its tick. */
    private static boolean eyesUnderWater(net.minecraft.world.entity.Entity entity) {
        return entity.level().getFluidState(
                BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ()))
                .is(FluidTags.WATER);
    }

    /** Stone floor at y=0 and water from y=1 to y=4, inside the 32-block empty template. */
    private static void buildPool(GameTestHelper helper) {
        buildWater(helper, 2, 8, 2, 8);
    }

    /** The same pool over a rectangle of the template; the floor is one block of stone. */
    private static void buildWater(GameTestHelper helper, int minX, int maxX, int minZ, int maxZ) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
                for (int y = 1; y <= 4; y++) {
                    helper.setBlock(x, y, z, Blocks.WATER);
                }
            }
        }
    }

    private static String id(ModEntities.Entry<?> entry) {
        return EntityType.getKey(entry.type().get()).toString();
    }
}
