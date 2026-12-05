package net.galak.vohasar.gametest;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.entity.AttributeProfile;
import net.galak.vohasar.entity.MobSpec;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.entity.ai.RestWhenAloneGoal;
import net.galak.vohasar.entity.custom.AbstractVohasarAnimal;
import net.galak.vohasar.entity.custom.AbstractVohasarWaterAnimal;
import net.galak.vohasar.entity.custom.CapivaraMob;
import net.galak.vohasar.item.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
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
 * already 1779 lines.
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
