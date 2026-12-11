package net.galak.vohasar.gametest;

import net.galak.vohasar.Config;
import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.block.custom.VohasarLampBlock;
import net.galak.vohasar.component.ModDataComponents;
import net.galak.vohasar.enchantment.ModEnchantments;
import net.galak.vohasar.enchantment.SwiftStepHandler;
import net.galak.vohasar.item.ModFoodProperties;
import net.galak.vohasar.item.ModItems;
import net.galak.vohasar.item.custom.BlinkWandHandler;
import net.galak.vohasar.item.custom.BlinkWandItem;
import net.galak.vohasar.util.ModTags;
import com.mojang.authlib.GameProfile;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * In-game regression tests. They run with {@code ./gradlew runGameTestServer} and are the
 * safety net for Minecraft/NeoForge upgrades: behaviour that a plain unit test cannot reach
 * (block interactions, entity transformation, datapack registries) is exercised here.
 */
@GameTestHolder(Vohasar.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ModGameTests {
    private static final String TEMPLATE = "empty";

    private ModGameTests() {
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    }

    private static Holder<Enchantment> enchantmentHolder(GameTestHelper helper, ResourceKey<Enchantment> key) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    private static ItemStack swiftStepArmor(Item item, Holder<Enchantment> enchantment) {
        ItemStack stack = new ItemStack(item);
        stack.enchant(enchantment, 1);
        return stack;
    }

    /**
     * The fake player is cached per level, so it carries armor and effects from the previous test.
     * Tests that look at player state reset it first instead of relying on test order.
     */
    private static ServerPlayer freshPlayer(GameTestHelper helper) {
        ServerPlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            player.setItemSlot(slot, ItemStack.EMPTY);
        }
        player.removeAllEffects();
        SwiftStepHandler.clearTracking(player.getUUID());
        BlinkWandHandler.clear(player.getUUID());
        return player;
    }

    /** Runs one server tick of the handler and returns the resulting Speed effect, if any. */
    private static MobEffectInstance tick(ServerPlayer player) {
        SwiftStepHandler.onPlayerTick(new PlayerTickEvent.Post(player));
        return player.getEffect(MobEffects.MOVEMENT_SPEED);
    }

    private static ItemStack blinkWandInHand(ServerPlayer player) {
        ItemStack wand = new ItemStack(ModItems.BLINK_WAND.get());
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0F;
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        return wand;
    }

    /** Uses the wand held in the main hand and returns the item's answer. */
    private static InteractionResultHolder<ItemStack> useBlinkWand(ServerPlayer player) {
        return player.getItemInHand(InteractionHand.MAIN_HAND).getItem()
                .use(player.level(), player, InteractionHand.MAIN_HAND);
    }

    /** Runs one server tick of the wand handler, which is where the dash and the immunity are applied. */
    private static void tickBlinkWand(ServerPlayer player) {
        BlinkWandHandler.onPlayerTick(new PlayerTickEvent.Post(player));
    }

    private static void assertCharges(GameTestHelper helper, ItemStack wand, int expected, String when) {
        long gameTime = helper.getLevel().getGameTime();
        int available = BlinkWandItem.availableCharges(wand, gameTime);
        helper.assertTrue(available == expected,
                when + ": expected " + expected + " ready charges, got " + available
                        + " at game time " + gameTime);
    }

    private static Set<String> paths(Collection<? extends DeferredHolder<?, ?>> entries) {
        return entries.stream()
                .map(holder -> holder.getId().getPath())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    @GameTest(template = TEMPLATE)
    public static void registeredContentIsLoaded(GameTestHelper helper) {
        ModBlocks.BLOCKS.getEntries().forEach(holder -> helper.assertTrue(
                BuiltInRegistries.BLOCK.containsKey(holder.getKey()),
                "block not registered: " + holder.getId()));
        ModItems.ITEMS.getEntries().forEach(holder -> helper.assertTrue(
                BuiltInRegistries.ITEM.containsKey(holder.getKey()),
                "item not registered: " + holder.getId()));

        helper.succeed();
    }

    /**
     * Pins every registry id. Renaming one breaks existing worlds and datapacks, so this is the
     * cheapest early warning when upgrading Minecraft or NeoForge.
     */
    @GameTest(template = TEMPLATE)
    public static void registryIdsAreStable(GameTestHelper helper) {
        Set<String> expectedBlocks = new TreeSet<>(Set.of(
                "vohasarite_block", "raw_vohasarite_block", "magical_block",
                "vohasarite_ore", "vohasarite_deepslate_ore", "vohasarite_nether_ore", "vohasarite_end_ore",
                "vohasarite_stair", "vohasarite_slab", "vohasarite_pressure_plate", "vohasarite_button",
                "vohasarite_fence", "vohasarite_fence_gate", "vohasarite_wall",
                "vohasarite_door", "vohasarite_trapdoor", "vohasarite_lamp",
                "vohasar_log", "stripped_vohasar_log", "vohasar_planks", "vohasar_leaves", "vohasar_sapling",
                "sweet_potatoes", "cassavas"));
        Set<String> expectedItems = new TreeSet<>(expectedBlocks);
        expectedItems.addAll(Set.of("vohasarite", "raw_vohasarite", "chisel", "guarana",
                "chocolated_milk", "acai", "vohasar_charcoal", "vohasar_ashes", "blink_wand",
                "vohassaryte_helmet", "vohassaryte_chestplate", "vohassaryte_leggings", "vohassaryte_boots",
                "vohassaryte_pickaxe", "vohassaryte_axe", "vohassaryte_shovel", "vohassaryte_sword", "vohassaryte_hoe",
                "sweet_potato", "cassava", "baked_sweet_potato", "baked_cassava",
                "capivara_spawn_egg", "tupa_raiv_spawn_egg", "curupira_spawn_egg", "arara_spawn_egg",
                "boto_spawn_egg", "mapinguari_spawn_egg"));

        Set<String> actualBlocks = paths(ModBlocks.BLOCKS.getEntries());
        Set<String> actualItems = paths(ModItems.ITEMS.getEntries());

        helper.assertTrue(expectedBlocks.equals(actualBlocks),
                "block ids changed. expected " + expectedBlocks + " but got " + actualBlocks);
        helper.assertTrue(expectedItems.equals(actualItems),
                "item ids changed. expected " + expectedItems + " but got " + actualItems);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void gameplayValuesMatchDesign(GameTestHelper helper) {
        FoodProperties guarana = ModFoodProperties.GUARANA;
        helper.assertTrue(guarana.nutrition() == 3, "guarana nutrition changed: " + guarana.nutrition());
        // FoodProperties#saturation is the effective value: nutrition * saturationModifier * 2
        // (guarana: 3 * 0.5 * 2 = 3.0).
        helper.assertTrue(guarana.saturation() == 3.0F, "guarana saturation changed: " + guarana.saturation());
        helper.assertTrue(guarana.effects().size() == 1, "guarana should have exactly one effect");

        MobEffectInstance speed = guarana.effects().get(0).effect();
        helper.assertTrue(speed.getEffect().value() == MobEffects.MOVEMENT_SPEED.value(),
                "guarana should grant speed, got " + speed.getEffect());
        helper.assertTrue(speed.getDuration() == 800, "speed duration changed: " + speed.getDuration());

        FoodProperties milk = ModFoodProperties.CHOCOLATED_MILK;
        helper.assertTrue(milk.nutrition() == 5, "chocolated milk nutrition changed: " + milk.nutrition());
        // chocolated milk: 5 * 0.9 * 2 = 9.0
        helper.assertTrue(milk.saturation() == 9.0F, "chocolated milk saturation changed: " + milk.saturation());
        helper.assertTrue(milk.effects().size() == 1, "chocolated milk should have exactly one effect");

        MobEffectInstance healthBoost = milk.effects().get(0).effect();
        helper.assertTrue(healthBoost.getEffect().value() == MobEffects.HEALTH_BOOST.value(),
                "chocolated milk should grant health boost, got " + healthBoost.getEffect());
        helper.assertTrue(healthBoost.getDuration() == 200,
                "health boost duration changed: " + healthBoost.getDuration());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void transformableTagIsPublished(GameTestHelper helper) {
        helper.assertTrue("vohasarpro:transformable_items".equals(ModTags.Items.TRANSFORMABLE_ITEMS.location().toString()),
                "transformable item tag was renamed: " + ModTags.Items.TRANSFORMABLE_ITEMS.location());
        helper.assertTrue(
                BuiltInRegistries.ITEM.wrapAsHolder(ModItems.VOHASARITE.get())
                        .is(ModTags.Items.TRANSFORMABLE_ITEMS),
                "vohasarpro:transformable_items datapack tag is missing vohasarite");
        helper.succeed();
    }

    /**
     * The config exposes the mod's three settings and ships them at the values the mechanics were tuned
     * for: the anvil discount on, 100 blocks for "Voahassando Alto" and one durability point per use.
     */
    @GameTest(template = TEMPLATE)
    public static void configDefaultsAreTheShippedOnes(GameTestHelper helper) {
        helper.assertTrue(Config.HALVE_VOHASARITE_ANVIL_COST.getDefault(),
                "the anvil discount should be on by default");
        helper.assertTrue(Config.HIGH_ALTITUDE_Y.getDefault() == 100.0,
                "the high altitude default changed: " + Config.HIGH_ALTITUDE_Y.getDefault());
        helper.assertTrue(Config.BLINK_WAND_DURABILITY_PER_USE.getDefault() == 1,
                "the wand durability default changed: " + Config.BLINK_WAND_DURABILITY_PER_USE.getDefault());
        helper.succeed();
    }

    /**
     * The swift_step level comes from how many armor pieces are enchanted: 1 piece = Speed I,
     * 2 or 3 pieces = Speed II, 4 pieces = Speed III.
     */
    @GameTest(template = TEMPLATE)
    public static void swiftStepScalesWithArmorPieces(GameTestHelper helper) {
        helper.assertTrue(SwiftStepHandler.speedAmplifier(0) == -1,
                "no enchanted piece should grant no speed, got " + SwiftStepHandler.speedAmplifier(0));
        helper.assertTrue(SwiftStepHandler.speedAmplifier(1) == 0,
                "1 piece should grant Speed I, got " + SwiftStepHandler.speedAmplifier(1));
        helper.assertTrue(SwiftStepHandler.speedAmplifier(2) == 1,
                "2 pieces should grant Speed II, got " + SwiftStepHandler.speedAmplifier(2));
        helper.assertTrue(SwiftStepHandler.speedAmplifier(3) == 1,
                "3 pieces should grant Speed II, got " + SwiftStepHandler.speedAmplifier(3));
        helper.assertTrue(SwiftStepHandler.speedAmplifier(4) == 2,
                "4 pieces should grant Speed III, got " + SwiftStepHandler.speedAmplifier(4));
        helper.succeed();
    }

    /**
     * A stronger Speed from a potion or another source is not tracked by the enchantment, so the handler
     * never removes or downgrades it.
     */
    @GameTest(template = TEMPLATE)
    public static void swiftStepLeavesForeignSpeedAlone(GameTestHelper helper) {
        MobEffectInstance own = new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1);
        MobEffectInstance foreign = new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 2);

        helper.assertTrue(SwiftStepHandler.isOwnEffect(own, 1),
                "an effect matching the tracked amplifier should be treated as ours");
        helper.assertTrue(!SwiftStepHandler.isOwnEffect(foreign, 1),
                "a stronger effect with another amplifier should not be treated as ours");
        helper.assertTrue(!SwiftStepHandler.isOwnEffect(own, null),
                "an untracked effect should never be treated as ours");
        helper.assertTrue(!SwiftStepHandler.isOwnEffect(null, 1),
                "a missing effect should not be treated as ours");
        helper.succeed();
    }

    /** The swift_step datapack definition keeps its single level, armor slots and enchanting costs. */
    @GameTest(template = TEMPLATE)
    public static void swiftStepDefinitionIsLoaded(GameTestHelper helper) {
        Enchantment swiftStep = enchantmentHolder(helper, ModEnchantments.SWIFT_STEP).value();
        var definition = swiftStep.definition();

        helper.assertTrue(definition.maxLevel() == 1,
                "swift_step must have a single level, got " + definition.maxLevel());
        helper.assertTrue(definition.weight() == 5,
                "swift_step weight changed: " + definition.weight());
        helper.assertTrue(definition.anvilCost() == 1,
                "swift_step anvil cost changed: " + definition.anvilCost());
        helper.assertTrue(definition.slots().contains(EquipmentSlotGroup.ARMOR),
                "swift_step must apply to armor slots, got " + definition.slots());
        helper.assertTrue(
                definition.supportedItems().contains(new ItemStack(Items.DIAMOND_CHESTPLATE).getItemHolder()),
                "swift_step must be applicable to armor");
        helper.assertTrue(
                !definition.supportedItems().contains(new ItemStack(Items.DIAMOND_SWORD).getItemHolder()),
                "swift_step must not be applicable to weapons");
        helper.assertTrue(swiftStep.effects().isEmpty(),
                "swift_step must not declare data-driven effects, the tick handler applies the Speed");
        helper.assertTrue(swiftStep.exclusiveSet().size() == 0,
                "swift_step should stay combinable with other armor enchantments");
        helper.succeed();
    }

    /** The tupas_wrath datapack definition keeps its weapon slots, level 5 and lightning effect. */
    @GameTest(template = TEMPLATE)
    public static void tupasWrathEnchantmentDefinitionIsLoaded(GameTestHelper helper) {
        Enchantment tupasWrath = enchantmentHolder(helper, ModEnchantments.TUPAS_WRATH).value();
        var definition = tupasWrath.definition();

        helper.assertTrue(definition.maxLevel() == 5,
                "tupas_wrath max level changed: " + definition.maxLevel());
        helper.assertTrue(definition.weight() == 5,
                "tupas_wrath weight changed: " + definition.weight());
        helper.assertTrue(definition.anvilCost() == 2,
                "tupas_wrath anvil cost changed: " + definition.anvilCost());
        helper.assertTrue(definition.slots().contains(EquipmentSlotGroup.MAINHAND),
                "tupas_wrath must apply to the main hand, got " + definition.slots());
        helper.assertTrue(definition.primaryItems().isPresent()
                        && definition.primaryItems().get()
                        .contains(new ItemStack(Items.DIAMOND_SWORD).getItemHolder()),
                "tupas_wrath should be primary on swords");
        helper.assertTrue(tupasWrath.exclusiveSet().size() > 0,
                "tupas_wrath should stay exclusive with the vanilla damage enchantments");
        helper.assertTrue(tupasWrath.effects().keySet().contains(EnchantmentEffectComponents.POST_ATTACK),
                "tupas_wrath lost its post_attack effect");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void enchantmentsAreAvailableAtTheEnchantingTable(GameTestHelper helper) {
        var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var tableTag = enchantments.get(EnchantmentTags.IN_ENCHANTING_TABLE);

        helper.assertTrue(tableTag.isPresent(),
                "the minecraft:in_enchanting_table enchantment tag is missing");
        helper.assertTrue(tableTag.get().contains(enchantments.getOrThrow(ModEnchantments.TUPAS_WRATH)),
                "tupas_wrath is missing from minecraft:in_enchanting_table");
        helper.assertTrue(tableTag.get().contains(enchantments.getOrThrow(ModEnchantments.SWIFT_STEP)),
                "swift_step is missing from minecraft:in_enchanting_table");
        helper.succeed();
    }

    /**
     * End-to-end behaviour of swift_step: the Speed amplifier follows the worn pieces, drops again when
     * pieces are removed, and a stronger Speed from a potion is never removed by the enchantment.
     */
    @GameTest(template = TEMPLATE)
    public static void swiftStepAppliesAndKeepsForeignSpeed(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        Holder<Enchantment> swiftStep = enchantmentHolder(helper, ModEnchantments.SWIFT_STEP);

        helper.assertTrue(tick(player) == null,
                "a player without an enchanted piece should not get Speed");

        player.setItemSlot(EquipmentSlot.HEAD, swiftStepArmor(Items.DIAMOND_HELMET, swiftStep));
        MobEffectInstance speed = tick(player);
        helper.assertTrue(speed != null && speed.getAmplifier() == 0,
                "1 enchanted piece should grant Speed I, got " + speed);

        // The intermediate 2- and 3-piece steps are covered by swiftStepScalesWithArmorPieces.
        player.setItemSlot(EquipmentSlot.CHEST, swiftStepArmor(Items.DIAMOND_CHESTPLATE, swiftStep));
        player.setItemSlot(EquipmentSlot.LEGS, swiftStepArmor(Items.DIAMOND_LEGGINGS, swiftStep));
        player.setItemSlot(EquipmentSlot.FEET, swiftStepArmor(Items.DIAMOND_BOOTS, swiftStep));
        speed = tick(player);
        helper.assertTrue(speed != null && speed.getAmplifier() == 2,
                "4 enchanted pieces should grant Speed III, got " + speed);

        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        speed = tick(player);
        helper.assertTrue(speed != null && speed.getAmplifier() == 0,
                "removing enchanted pieces should lower Speed back to I, got " + speed);

        // A stronger Speed from another source (a potion) must survive, even with a single piece worn.
        player.removeEffect(MobEffects.MOVEMENT_SPEED);
        SwiftStepHandler.clearTracking(player.getUUID());
        tick(player);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1, false, false, true));
        speed = tick(player);
        helper.assertTrue(speed != null && speed.getAmplifier() == 1,
                "a potion Speed II must not be removed or weakened by 1 enchanted piece, got " + speed);
        helper.assertTrue(speed.getDuration() > 500,
                "the potion duration must be preserved, got " + speed.getDuration());

        player.removeAllEffects();
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        tick(player);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void chiselTransformsBlockAndWearsDown(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(0, 1, 0, Blocks.STONE);
        BlockPos absolutePos = helper.absolutePos(new BlockPos(0, 1, 0));

        Player player = FakePlayerFactory.getMinecraft(level);
        ItemStack chisel = new ItemStack(ModItems.CHISEL.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, chisel);

        InteractionResult result = chisel.getItem()
                .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(absolutePos)));

        helper.assertTrue(result.consumesAction(), "useOn should report a handled interaction, got " + result);
        helper.assertBlockPresent(Blocks.STONE_BRICKS, 0, 1, 0);
        helper.assertTrue(chisel.getDamageValue() == 1,
                "chisel should lose exactly 1 durability, damage value is " + chisel.getDamageValue());
        helper.succeed();
    }

    /**
     * Regression for the NullPointerException that happened when the chisel was used without a
     * player (dispenser, automation, fake player less contexts).
     */
    @GameTest(template = TEMPLATE)
    public static void chiselWorksWithoutPlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(1, 1, 0, Blocks.NETHERRACK);
        BlockPos absolutePos = helper.absolutePos(new BlockPos(1, 1, 0));

        ItemStack chisel = new ItemStack(ModItems.CHISEL.get());
        UseOnContext context = new UseOnContext(level, null, InteractionHand.MAIN_HAND, chisel, hit(absolutePos));

        InteractionResult result = chisel.getItem().useOn(context);

        helper.assertTrue(result.consumesAction(), "useOn should succeed without a player, got " + result);
        helper.assertBlockPresent(Blocks.NETHER_BRICKS, 1, 1, 0);
        helper.assertTrue(chisel.getDamageValue() == 1,
                "the chisel should still wear down without a player, damage value is " + chisel.getDamageValue());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void chiselIgnoresUnknownBlocks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(2, 1, 0, Blocks.DIRT);
        BlockPos absolutePos = helper.absolutePos(new BlockPos(2, 1, 0));

        ItemStack chisel = new ItemStack(ModItems.CHISEL.get());
        chisel.getItem().useOn(new UseOnContext(level, null, InteractionHand.MAIN_HAND, chisel, hit(absolutePos)));

        helper.assertBlockPresent(Blocks.DIRT, 2, 1, 0);
        helper.assertTrue(chisel.getDamageValue() == 0,
                "an unmapped block must not damage the chisel, damage value is " + chisel.getDamageValue());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void magicalBlockConvertsTransformableItems(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Block magicalBlock = ModBlocks.MAGICAL_BLOCK.get();
        helper.setBlock(0, 1, 0, magicalBlock);
        BlockPos absolutePos = helper.absolutePos(new BlockPos(0, 1, 0));
        BlockState state = level.getBlockState(absolutePos);

        ItemEntity itemEntity = new ItemEntity(level,
                absolutePos.getX() + 0.5, absolutePos.getY() + 1.0, absolutePos.getZ() + 0.5,
                new ItemStack(ModItems.VOHASARITE.get(), 3));

        magicalBlock.stepOn(level, absolutePos, state, itemEntity);

        helper.assertTrue(itemEntity.getItem().is(Items.NETHERITE_SCRAP),
                "a transformable item should become netherite scrap, got " + itemEntity.getItem());
        helper.assertTrue(itemEntity.getItem().getCount() == 3,
                "the stack size must be preserved, got " + itemEntity.getItem().getCount());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void magicalBlockLeavesOtherItemsAlone(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Block magicalBlock = ModBlocks.MAGICAL_BLOCK.get();
        helper.setBlock(1, 1, 0, magicalBlock);
        BlockPos absolutePos = helper.absolutePos(new BlockPos(1, 1, 0));
        BlockState state = level.getBlockState(absolutePos);

        ItemEntity itemEntity = new ItemEntity(level,
                absolutePos.getX() + 0.5, absolutePos.getY() + 1.0, absolutePos.getZ() + 0.5,
                new ItemStack(Items.DIRT, 2));

        magicalBlock.stepOn(level, absolutePos, state, itemEntity);

        helper.assertTrue(itemEntity.getItem().is(Items.DIRT),
                "an item outside the transformable tag must not change, got " + itemEntity.getItem());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void magicalBlockHealsPlayers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Block magicalBlock = ModBlocks.MAGICAL_BLOCK.get();
        helper.setBlock(2, 1, 0, magicalBlock);
        BlockPos absolutePos = helper.absolutePos(new BlockPos(2, 1, 0));
        BlockState state = level.getBlockState(absolutePos);

        Player player = FakePlayerFactory.getMinecraft(level);
        player.setHealth(5.0F);

        magicalBlock.stepOn(level, absolutePos, state, player);

        helper.assertTrue(player.getHealth() == 10.0F,
                "the magical block should heal 5 health points, health is " + player.getHealth());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void lampTogglesAndEmitsLight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Block lamp = ModBlocks.VOHASARITE_LAMP.get();
        helper.setBlock(0, 1, 0, lamp);
        BlockPos absolutePos = helper.absolutePos(new BlockPos(0, 1, 0));

        Player player = FakePlayerFactory.getMinecraft(level);
        BlockState before = level.getBlockState(absolutePos);
        boolean initialState = before.getValue(VohasarLampBlock.CHANGED);

        before.useWithoutItem(level, player, hit(absolutePos));

        BlockState after = level.getBlockState(absolutePos);
        helper.assertTrue(after.getValue(VohasarLampBlock.CHANGED) != initialState,
                "using the lamp should toggle CHANGED, it stayed " + initialState);
        helper.assertTrue(after.getLightEmission(level, absolutePos) == 13,
                "a lit lamp should emit light level 13, got " + after.getLightEmission(level, absolutePos));
        helper.succeed();
    }

    /**
     * The açaí is a sweet berry style food: 2 hunger points, 4 saturation points, a 64 stack and the
     * same eating sound as sweet berries.
     */
    @GameTest(template = TEMPLATE)
    public static void acaiIsASweetBerryTastingFood(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        ItemStack acai = new ItemStack(ModItems.ACAI.get());

        FoodProperties food = acai.get(DataComponents.FOOD);
        helper.assertTrue(food != null, "the açaí should be registered as food");
        helper.assertTrue(food.nutrition() == 2,
                "the açaí should restore 2 hunger points, it restores " + food.nutrition());
        helper.assertTrue(food.saturation() == 4.0F,
                "the açaí should give 4 saturation points, it gives " + food.saturation());
        helper.assertTrue(acai.getMaxStackSize() == 64,
                "the açaí should stack to 64, it stacks to " + acai.getMaxStackSize());
        helper.assertTrue(player.getEatingSound(acai).equals(
                        player.getEatingSound(new ItemStack(Items.SWEET_BERRIES))),
                "the açaí should be eaten with the sweet berries sound, it uses "
                        + player.getEatingSound(acai).getLocation());
        helper.succeed();
    }

    /** A real enchanted book: the game keeps book enchantments in {@code stored_enchantments}, not in the
     * enchantments component an enchanted tool uses, so the filter has to see it there. */
    private static ItemStack enchantedBook(GameTestHelper helper, ResourceKey<Enchantment> key) {
        ItemEnchantments.Mutable stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        stored.set(enchantmentHolder(helper, key), 1);
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        book.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());
        return book;
    }

    /** Posts the anvil event the game posts before charging an enchantment and returns the new cost. */
    private static long anvilCost(ItemStack left, ItemStack right, ServerPlayer player, int cost) {
        AnvilUpdateEvent event = new AnvilUpdateEvent(left, right, "", cost, player);
        NeoForge.EVENT_BUS.post(event);
        return event.getCost();
    }

    /** Asserts the anvil charges {@code expected} levels for an operation that starts at {@code cost}. */
    private static void assertAnvilCost(GameTestHelper helper, ItemStack left, ItemStack right,
            ServerPlayer player, int cost, long expected) {
        long charged = anvilCost(left, right, player, cost);
        helper.assertTrue(charged == expected,
                "an anvil cost of " + cost + " should become " + expected + ", it became " + charged);
    }

    /**
     * Adding an enchantment to a vohasarite item costs half the levels in the anvil, rounded down and
     * never below one. Repairs, renames and items outside the tag keep the full cost.
     */
    @GameTest(template = TEMPLATE)
    public static void vohasariteAnvilCostIsHalved(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        ItemStack vohasarite = new ItemStack(ModItems.VOHASARITE.get());
        ItemStack book = enchantedBook(helper, ModEnchantments.SWIFT_STEP);
        helper.assertTrue(!book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()
                        && book.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty(),
                "the test book should hold its enchantment in stored_enchantments, like a real book");

        helper.assertTrue(vohasarite.is(ModTags.Items.VOHASARITE_ITEMS),
                "vohasarite should be in the vohasarite_items tag");
        helper.assertTrue(new ItemStack(ModItems.RAW_VOHASARITE.get()).is(ModTags.Items.VOHASARITE_ITEMS),
                "raw vohasarite should be in the vohasarite_items tag");

        // Adding an enchantment: half, rounded down (3 -> 1, 11 -> 5, 99 -> 49), with one level as floor.
        assertAnvilCost(helper, vohasarite, book, player, 10, 5);
        assertAnvilCost(helper, vohasarite, book, player, 50, 25);
        assertAnvilCost(helper, vohasarite, book, player, 3, 1);
        assertAnvilCost(helper, vohasarite, book, player, 11, 5);
        assertAnvilCost(helper, vohasarite, book, player, 99, 49);
        assertAnvilCost(helper, vohasarite, book, player, 1, 1);

        // Repairing with another vohasarite and renaming bring no enchantment, so they keep their cost,
        // and a free operation stays free instead of starting to cost one level.
        ItemStack repair = new ItemStack(ModItems.VOHASARITE.get());
        assertAnvilCost(helper, vohasarite, repair, player, 8, 8);
        assertAnvilCost(helper, vohasarite, ItemStack.EMPTY, player, 5, 5);
        assertAnvilCost(helper, vohasarite, ItemStack.EMPTY, player, 0, 0);

        // Not in the tag: the anvil charges what it would charge without the mod, odd costs included.
        assertAnvilCost(helper, new ItemStack(Items.DIAMOND_SWORD), book, player, 11, 11);
        helper.succeed();
    }

    /**
     * The same rule through a real {@link AnvilMenu}: a rename of a vohasarite item still costs its one
     * level, and an enchantment book the item cannot take leaves the anvil at no cost and no output
     * instead of being discounted into a charge.
     */
    @GameTest(template = TEMPLATE)
    public static void vohasariteAnvilMenuKeepsNonEnchantmentCosts(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        ContainerLevelAccess access = ContainerLevelAccess.create(helper.getLevel(),
                helper.absolutePos(BlockPos.ZERO));

        AnvilMenu rename = new AnvilMenu(1, player.getInventory(), access);
        rename.getSlot(0).set(new ItemStack(ModItems.VOHASARITE.get()));
        rename.setItemName("Vohasarita Renomeada");
        helper.assertTrue(rename.getCost() == 1,
                "renaming a vohasarite item should still cost its one level, the anvil asks "
                        + rename.getCost());

        AnvilMenu incompatible = new AnvilMenu(2, player.getInventory(), access);
        incompatible.getSlot(0).set(new ItemStack(ModItems.VOHASARITE.get()));
        incompatible.getSlot(1).set(enchantedBook(helper, ModEnchantments.SWIFT_STEP));
        helper.assertTrue(incompatible.getCost() == 0,
                "an operation the anvil cannot complete should stay free, the anvil asks "
                        + incompatible.getCost());
        helper.assertTrue(incompatible.getSlot(2).getItem().isEmpty(),
                "an enchantment the item cannot take should produce no output");
        helper.succeed();
    }

    /** The loot table of a mod id, resolved through the server's reloaded registry. */
    private static LootTable lootTable(GameTestHelper helper, ResourceKey<LootTable> key) {
        return helper.getLevel().getServer().reloadableRegistries().lookup()
                .lookupOrThrow(Registries.LOOT_TABLE)
                .getOrThrow(key)
                .value();
    }

    /** The loot table of a vanilla id, resolved through the server's reloaded registry. */
    private static LootTable lootTable(GameTestHelper helper, String id) {
        return helper.getLevel().getServer().reloadableRegistries().lookup()
                .lookupOrThrow(Registries.LOOT_TABLE)
                .getOrThrow(ResourceKey.create(Registries.LOOT_TABLE,
                        ResourceLocation.withDefaultNamespace(id)))
                .value();
    }

    /**
     * Village house chests are the only survival source of the fruit and of the two new crops: all five
     * food tables hold each of the four items, one chest in four, one or two per find, and no other table
     * hands them out (the creeper is the control).
     */
    @GameTest(template = TEMPLATE)
    public static void villageHouseChestsAreTheOnlySourceOfFruitAndCrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        LootParams chestParams = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .create(LootContextParamSets.CHEST);
        List<Item> finds = List.of(ModItems.ACAI.get(), ModItems.GUARANA.get(),
                ModItems.SWEET_POTATO.get(), ModItems.CASSAVA.get());

        int rollsPerHouse = 96;
        int[] found = new int[finds.size()];
        for (String house : List.of("plains", "desert", "savanna", "snowy", "taiga")) {
            LootTable houseTable = lootTable(helper, "chests/village/village_" + house + "_house");
            int[] foundHere = new int[finds.size()];
            for (int roll = 0; roll < rollsPerHouse; roll++) {
                for (ItemStack stack : houseTable.getRandomItems(chestParams)) {
                    int index = finds.indexOf(stack.getItem());
                    if (index < 0) {
                        continue;
                    }
                    helper.assertTrue(stack.getCount() >= 1 && stack.getCount() <= 2,
                            "a " + house + " house chest gave " + stack.getCount() + " " + stack.getItem()
                                    + ", a find is one or two");
                    foundHere[index]++;
                }
            }
            // Every house table is wired, not just the first one that happens to match.
            for (int index = 0; index < finds.size(); index++) {
                found[index] += foundHere[index];
                helper.assertTrue(foundHere[index] >= 5, "the " + house + " house chests should hold "
                        + id(finds.get(index)) + ", they held " + foundHere[index] + " in " + rollsPerHouse
                        + " rolls");
            }
        }

        // 25% of the chests hold each find; the band rejects "every chest" and "never" alike.
        int rolls = rollsPerHouse * 5;
        for (int index = 0; index < finds.size(); index++) {
            assertFindChance(helper, id(finds.get(index)), found[index], rolls);
        }

        assertCreeperLootExcludes(helper, finds);
        helper.succeed();
    }

    /** Control for the village finds: the creeper table must never hand any of {@code items} out. */
    private static void assertCreeperLootExcludes(GameTestHelper helper, List<Item> items) {
        ServerLevel level = helper.getLevel();
        Creeper creeper = EntityType.CREEPER.create(level);
        helper.assertTrue(creeper != null, "the test needs a creeper to roll its loot table");

        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, creeper)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .create(LootContextParamSets.ENTITY);
        LootTable creeperTable = lootTable(helper, "entities/creeper");

        for (int roll = 0; roll < 200; roll++) {
            for (ItemStack stack : creeperTable.getRandomItems(params)) {
                helper.assertTrue(!items.contains(stack.getItem()), "a creeper dropped " + stack.getItem()
                        + ", the village finds only come from village chests");
            }
        }
    }

    /** A quarter of {@code rolls} finds, with a band that still catches "never" and "always". */
    private static void assertFindChance(GameTestHelper helper, String item, int finds, int rolls) {
        double expected = rolls * 0.25;
        helper.assertTrue(finds >= expected * 0.7 && finds <= expected * 1.35,
                item + " should be found in about a quarter of " + rolls + " chests (" + expected
                        + "), it was found " + finds + " times");
    }

    /**
     * The held sprite alternates between the two dash frames every
     * {@link BlinkWandItem#DASH_FRAME_TICKS} ticks of the dash, and falls back to the idle sprite once
     * the dash is over. The dash is also pinned as long enough to show both frames.
     */
    @GameTest(template = TEMPLATE)
    public static void blinkWandSpriteAlternatesDuringTheDash(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        ItemStack wand = blinkWandInHand(player);
        long now = helper.getLevel().getGameTime();
        int frameTicks = BlinkWandItem.DASH_FRAME_TICKS;

        helper.assertTrue(BlinkWandItem.DASH_TICKS / frameTicks >= 2,
                "the " + BlinkWandItem.DASH_TICKS + " tick dash must show both frames of "
                        + frameTicks + " ticks");
        helper.assertTrue(BlinkWandItem.dashFrame(wand, now) == 0.0F,
                "an unused wand should show its idle sprite, got frame " + BlinkWandItem.dashFrame(wand, now));

        useBlinkWand(player);
        Long startedAt = wand.get(ModDataComponents.DASH_STARTED_AT.get());
        helper.assertTrue(startedAt != null && startedAt == now,
                "a use should stamp the dash start at game time " + now + ", got " + startedAt);

        helper.assertTrue(BlinkWandItem.dashFrame(wand, now) == 1.0F,
                "the dash should start on the first frame, got " + BlinkWandItem.dashFrame(wand, now));
        helper.assertTrue(BlinkWandItem.dashFrame(wand, now + frameTicks - 1) == 1.0F,
                "the first frame should still be showing at tick " + (frameTicks - 1) + " of the dash, got "
                        + BlinkWandItem.dashFrame(wand, now + frameTicks - 1));
        helper.assertTrue(BlinkWandItem.dashFrame(wand, now + frameTicks) == 2.0F,
                "the sprite should flip to the second frame after " + frameTicks + " ticks, got "
                        + BlinkWandItem.dashFrame(wand, now + frameTicks));
        helper.assertTrue(BlinkWandItem.dashFrame(wand, now + BlinkWandItem.DASH_TICKS - 1) == 2.0F,
                "the second frame should cover the rest of the dash, got "
                        + BlinkWandItem.dashFrame(wand, now + BlinkWandItem.DASH_TICKS - 1));
        helper.assertTrue(BlinkWandItem.dashFrame(wand, now + BlinkWandItem.DASH_TICKS) == 0.0F,
                "the idle sprite should be back when the dash ends, got "
                        + BlinkWandItem.dashFrame(wand, now + BlinkWandItem.DASH_TICKS));
        helper.succeed();
    }

    /**
     * The wand carries three charges that are spent one after another: every use costs exactly one
     * charge and exactly one durability point, and using an empty wand changes nothing.
     */
    @GameTest(template = TEMPLATE)
    public static void blinkWandSpendsChargesInSequence(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        ItemStack wand = blinkWandInHand(player);
        long now = helper.getLevel().getGameTime();
        int perUse = Config.BLINK_WAND_DURABILITY_PER_USE.get();
        int rechargeTicks = BlinkWandItem.rechargeTicks();

        helper.assertTrue(wand.getMaxDamage() == BlinkWandItem.DURABILITY,
                "the wand should last " + BlinkWandItem.DURABILITY + " uses, max damage is " + wand.getMaxDamage());
        helper.assertTrue(BlinkWandItem.availableCharges(wand, now) == BlinkWandItem.MAX_CHARGES,
                "a fresh wand should start with all charges ready, got "
                        + BlinkWandItem.availableCharges(wand, now));

        for (int use = 1; use <= BlinkWandItem.MAX_CHARGES; use++) {
            InteractionResultHolder<ItemStack> result = useBlinkWand(player);

            helper.assertTrue(result.getResult().consumesAction(),
                    "use " + use + " should be accepted, got " + result.getResult());
            helper.assertTrue(wand.getDamageValue() == use * perUse,
                    "use " + use + " should cost exactly " + perUse + " durability, damage value is "
                            + wand.getDamageValue());
            helper.assertTrue(BlinkWandItem.availableCharges(wand, now) == BlinkWandItem.MAX_CHARGES - use,
                    "use " + use + " should leave " + (BlinkWandItem.MAX_CHARGES - use)
                            + " ready charges, got " + BlinkWandItem.availableCharges(wand, now));
        }

        // Every spent charge got its own recharge stamp, 10 s ahead of the use.
        List<Long> times = BlinkWandItem.rechargeTimes(wand);
        helper.assertTrue(times.size() == BlinkWandItem.MAX_CHARGES,
                "the wand should track one recharge per charge, got " + times);
        for (long readyAt : times) {
            helper.assertTrue(readyAt == now + rechargeTicks,
                    "each charge should recharge after " + rechargeTicks
                            + " ticks, expected " + (now + rechargeTicks) + " but got " + readyAt);
        }

        InteractionResultHolder<ItemStack> denied = useBlinkWand(player);
        helper.assertTrue(denied.getResult() == InteractionResult.FAIL,
                "using a fully recharging wand must fail, got " + denied.getResult());
        helper.assertTrue(wand.getDamageValue() == BlinkWandItem.MAX_CHARGES * perUse,
                "a denied use must not wear the wand down, damage value is " + wand.getDamageValue());
        helper.succeed();
    }

    /**
     * The charges recharge independently: with three different timers each charge comes back on its
     * own, instead of the whole wand waiting for three staggered cooldowns.
     */
    @GameTest(template = TEMPLATE)
    public static void blinkWandChargesRechargeIndependently(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        ItemStack wand = blinkWandInHand(player);
        for (int use = 0; use < BlinkWandItem.MAX_CHARGES; use++) {
            useBlinkWand(player);
        }

        long now = helper.getLevel().getGameTime();
        int rechargeTicks = BlinkWandItem.rechargeTicks();
        helper.assertTrue(BlinkWandItem.availableCharges(wand, now) == 0,
                "a wand used three times should have no charge left, got "
                        + BlinkWandItem.availableCharges(wand, now));

        // Three staggered timers, 5, 15 and 25 ticks away: the gaps are wide enough that a tick of
        // drift in the test clock cannot make two charges appear to return together.
        wand.set(ModDataComponents.DASH_RECHARGES.get(), List.of(now + 5, now + 15, now + 25));
        helper.assertTrue(BlinkWandItem.availableCharges(wand, now) == 0,
                "no charge should be ready right after spending all three, got "
                        + BlinkWandItem.availableCharges(wand, now));
        helper.assertTrue(BlinkWandItem.availableCharges(wand, now + 14) == 1,
                "only the first charge should be back before the second timer, got "
                        + BlinkWandItem.availableCharges(wand, now + 14));
        helper.assertTrue(BlinkWandItem.availableCharges(wand, now + 24) == 2,
                "the second charge should be back before the third timer, got "
                        + BlinkWandItem.availableCharges(wand, now + 24));
        helper.assertTrue(BlinkWandItem.availableCharges(wand, now + 3L * rechargeTicks)
                        == BlinkWandItem.MAX_CHARGES,
                "waiting the full " + (3 * rechargeTicks / 20) + " s should restore all charges");

        GameTestSequence sequence = helper.startSequence();
        sequence.thenIdle(5).thenExecute(() -> assertCharges(helper, wand, 1,
                "5 ticks after spending, only the first charge should be back"));
        sequence.thenIdle(10).thenExecute(() -> assertCharges(helper, wand, 2,
                "10 ticks later, the second charge returns on its own timer"));
        sequence.thenIdle(10).thenExecute(() -> assertCharges(helper, wand, 3,
                "10 ticks later, the third charge returns too"));
        sequence.thenSucceed();
    }

    /**
     * A use really moves the player 25 blocks: the test sums the displacement produced by the game's own
     * movement and collision code instead of only comparing the velocity the handler sets. Looking
     * straight up keeps the path free of terrain, so nothing can shorten the dash.
     */
    @GameTest(template = TEMPLATE)
    public static void blinkWandDashCoversConfiguredDistance(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        blinkWandInHand(player);
        Vec3 origin = Vec3.atBottomCenterOf(helper.absolutePos(BlockPos.ZERO));
        player.setPos(origin.x, origin.y + 100.0, origin.z);
        player.setXRot(-90.0F);
        player.setYRot(0.0F);

        long now = helper.getLevel().getGameTime();
        InteractionResultHolder<ItemStack> result = useBlinkWand(player);

        helper.assertTrue(result.getResult().consumesAction(),
                "the dash should be accepted, got " + result.getResult());
        helper.assertTrue(BlinkWandHandler.isFallImmune(player.getUUID(), now),
                "using the wand should open the fall immunity window");

        double travelled = 0.0;
        boolean synced = false;
        for (int tick = 1; tick <= BlinkWandItem.DASH_TICKS; tick++) {
            tickBlinkWand(player);
            Vec3 motion = player.getDeltaMovement();
            helper.assertTrue(motion.y > 0.0,
                    "tick " + tick + " of the dash should push the player up, delta movement is " + motion);
            helper.assertTrue(motion.normalize().dot(player.getLookAngle()) > 0.99,
                    "the dash should follow the look direction, tick " + tick + " moves " + motion);
            synced |= player.hurtMarked;

            Vec3 before = player.position();
            player.move(MoverType.SELF, motion);
            travelled += player.position().subtract(before).length();
        }

        helper.assertTrue(synced,
                "the dash must mark the player for a velocity sync, otherwise the client never moves");
        helper.assertTrue(Math.abs(travelled - BlinkWandItem.DASH_DISTANCE_BLOCKS) < 0.05,
                "one use should move the player " + BlinkWandItem.DASH_DISTANCE_BLOCKS
                        + " blocks, it moved " + travelled);
        helper.assertTrue(player.position().subtract(origin).horizontalDistance() < 0.05,
                "a dash straight up should not drift sideways, the player ended at " + player.position());
        helper.assertTrue(player.fallDistance == 0.0F,
                "the dash must leave no fall distance, it is " + player.fallDistance);
        helper.assertTrue(!BlinkWandHandler.isDashing(player.getUUID()),
                "the dash should end after " + BlinkWandItem.DASH_TICKS + " ticks");
        helper.succeed();
    }

    /**
     * The advancement is earned by a use of the wand while the player is at least 100 blocks high: a use
     * just below that height grants nothing, and reaching the height inside the window the use opened
     * grants it. That is how a dash upwards can earn it even though the rise happens after the click.
     */
    @GameTest(template = TEMPLATE)
    public static void blinkWandHighAltitudeAwardsAdvancement(GameTestHelper helper) {
        // PlayerAdvancements#award refuses fake players, so this test needs a real one; it is never added
        // to the level, it only carries an inventory and the advancement progress the game reads.
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "HighAltitude"), ClientInformation.createDefault());
        blinkWandInHand(player);
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements()
                .get(ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "voahassando_alto"));
        helper.assertTrue(advancement != null, "the voahassando_alto advancement should be loaded");
        helper.assertTrue(advancement.value().criteria().containsKey("height"),
                "the advancement should keep its height criterion, it has " + advancement.value().criteria().keySet());

        Vec3 origin = Vec3.atBottomCenterOf(helper.absolutePos(BlockPos.ZERO));
        double minHeight = Config.HIGH_ALTITUDE_Y.get();
        player.setPos(origin.x, minHeight - 1.0, origin.z);
        useBlinkWand(player);
        tickBlinkWand(player);
        helper.assertTrue(!player.getAdvancements().getOrStartProgress(advancement).isDone(),
                "a use just below " + minHeight + " should not grant the advancement");

        player.setPos(origin.x, minHeight, origin.z);
        tickBlinkWand(player);
        helper.assertTrue(player.getAdvancements().getOrStartProgress(advancement).isDone(),
                "reaching " + minHeight
                        + " blocks inside the window opened by a use should grant the advancement");
        helper.succeed();
    }

    /**
     * Every use grants 5 s of fall immunity counted from that use. The fall distance is built up by the
     * game's own movement code (the value vanilla turns into fall damage), and the window is driven by
     * the game time, so an expired entry cannot keep a player immune.
     */
    @GameTest(template = TEMPLATE)
    public static void blinkWandFallImmunityRunsFromTheLastUse(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        blinkWandInHand(player);

        long firstUse = helper.getLevel().getGameTime();
        useBlinkWand(player);
        helper.assertTrue(BlinkWandHandler.isFallImmune(player.getUUID(), firstUse),
                "the use should open the fall immunity window");
        helper.assertTrue(BlinkWandHandler.isFallImmune(player.getUUID(),
                        firstUse + BlinkWandItem.FALL_IMMUNITY_TICKS - 1),
                "the immunity should last " + BlinkWandItem.FALL_IMMUNITY_TICKS + " ticks");
        helper.assertTrue(!BlinkWandHandler.isFallImmune(player.getUUID(),
                        firstUse + BlinkWandItem.FALL_IMMUNITY_TICKS),
                "the immunity should end " + BlinkWandItem.FALL_IMMUNITY_TICKS + " ticks after the use");

        // The handler runs after the game has already moved the player, so the fall distance it has to
        // clear is the one the game accumulated during that tick. That field is exactly the value vanilla
        // turns into fall damage on landing, and the fake player is invulnerable, so it cannot be hurt.
        player.fallDistance = 12.0F;
        tickBlinkWand(player);
        helper.assertTrue(player.fallDistance == 0.0F,
                "a tick inside the window must clear the fall distance, it is " + player.fallDistance);

        // The same window, five seconds old: it is over, so the accumulated distance has to survive the
        // tick and make the landing hurt again. The dash itself must not clear it either.
        BlinkWandHandler.startDash(player, player.getLookAngle(),
                firstUse - BlinkWandItem.FALL_IMMUNITY_TICKS);
        helper.assertTrue(!BlinkWandHandler.isFallImmune(player.getUUID(),
                        helper.getLevel().getGameTime()),
                "a use older than the window must not leave the player immune");
        player.fallDistance = 12.0F;
        tickBlinkWand(player);
        helper.assertTrue(player.fallDistance == 12.0F,
                "outside the window the fall distance must survive the tick, it is " + player.fallDistance);

        // A real later use opens the window again, counted from that use.
        helper.assertTrue(player.getMainHandItem().is(ModItems.BLINK_WAND.get()),
                "the wand should still be in the fake player's hand, health is " + player.getHealth());
        long secondUse = helper.getLevel().getGameTime();
        InteractionResultHolder<ItemStack> again = useBlinkWand(player);
        helper.assertTrue(again.getResult().consumesAction(),
                "a later use should still be accepted, got " + again.getResult());
        helper.assertTrue(BlinkWandHandler.isFallImmune(player.getUUID(),
                        secondUse + BlinkWandItem.FALL_IMMUNITY_TICKS - 1),
                "a later use should restart the window from that use");
        helper.assertTrue(!BlinkWandHandler.isFallImmune(player.getUUID(),
                        secondUse + BlinkWandItem.FALL_IMMUNITY_TICKS),
                "the restarted window should last exactly " + BlinkWandItem.FALL_IMMUNITY_TICKS + " ticks");
        player.fallDistance = 8.0F;
        tickBlinkWand(player);
        helper.assertTrue(player.fallDistance == 0.0F,
                "the restarted window must clear the fall distance again, it is " + player.fallDistance);
        helper.succeed();
    }

    /**
     * A fall that lands at terminal speed must not hurt inside the window. The game moves the player and
     * deals the landing damage before the handler's tick clears the fall distance, so the landing can
     * carry more than the three blocks that start to hurt within that single tick. The fake player is
     * invulnerable, so what is checked here is the fall damage event the game consults before hurting.
     */
    @GameTest(template = TEMPLATE)
    public static void blinkWandFallImmunityCancelsFastLandingDamage(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        blinkWandInHand(player);

        long use = helper.getLevel().getGameTime();
        useBlinkWand(player);
        helper.assertTrue(BlinkWandHandler.isFallImmune(player.getUUID(), use),
                "the use should open the fall immunity window");

        // Terminal velocity is 3.92 blocks per tick: a landing inside one tick can already be past the
        // three blocks that start to hurt, even with the distance cleared at the end of every tick.
        player.fallDistance = 3.9F;
        LivingFallEvent fastLanding = new LivingFallEvent(player, player.fallDistance, 1.0F);
        NeoForge.EVENT_BUS.post(fastLanding);
        helper.assertTrue(fastLanding.isCanceled(),
                "a terminal speed landing inside the window must not deal damage");

        // The same landing outside the window has to hurt, so the guard follows the window and not the
        // mere presence of a wand state.
        BlinkWandHandler.startDash(player, player.getLookAngle(), use - BlinkWandItem.FALL_IMMUNITY_TICKS);
        helper.assertTrue(!BlinkWandHandler.isFallImmune(player.getUUID(), helper.getLevel().getGameTime()),
                "a use older than the window must not leave the player immune");
        LivingFallEvent afterWindow = new LivingFallEvent(player, 3.9F, 1.0F);
        NeoForge.EVENT_BUS.post(afterWindow);
        helper.assertTrue(!afterWindow.isCanceled(),
                "a landing after the window must still deal damage");

        // Logging out drops the window, so a landing right after it hurts too.
        useBlinkWand(player);
        BlinkWandHandler.onPlayerLoggedOut(new PlayerEvent.PlayerLoggedOutEvent(player));
        LivingFallEvent afterLogout = new LivingFallEvent(player, 3.9F, 1.0F);
        NeoForge.EVENT_BUS.post(afterLogout);
        helper.assertTrue(!afterLogout.isCanceled(),
                "a landing after logging out must still deal damage");
        helper.succeed();
    }

    /**
     * A fall that starts inside the window stays immune until the landing: a dash from high enough can
     * fall for longer than the window lasts, and the height the dash itself bought must not kill the
     * player. Touching the ground ends the protection.
     */
    @GameTest(template = TEMPLATE)
    public static void blinkWandFallStartedInTheWindowSurvivesTheWindow(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        blinkWandInHand(player);

        long use = helper.getLevel().getGameTime();
        useBlinkWand(player);
        for (int tick = 0; tick < BlinkWandItem.DASH_TICKS; tick++) {
            tickBlinkWand(player);
        }
        long afterWindow = use + BlinkWandItem.FALL_IMMUNITY_TICKS + 600;
        helper.assertTrue(!BlinkWandHandler.isFallImmune(player.getUUID(), afterWindow),
                "with no fall in progress nothing should outlive the window");

        // The fall begins inside the window: the player is airborne and moving down.
        player.setOnGround(false);
        player.setDeltaMovement(0.0, -0.5, 0.0);
        tickBlinkWand(player);
        helper.assertTrue(BlinkWandHandler.isFallImmune(player.getUUID(), afterWindow),
                "a fall started inside the window must stay immune after the window closes");

        player.fallDistance = 40.0F;
        tickBlinkWand(player);
        helper.assertTrue(player.fallDistance == 0.0F,
                "the protected fall must keep clearing the distance, it is " + player.fallDistance);
        LivingFallEvent protectedLanding = new LivingFallEvent(player, 40.0F, 1.0F);
        NeoForge.EVENT_BUS.post(protectedLanding);
        helper.assertTrue(protectedLanding.isCanceled(),
                "the landing of a protected fall must not deal damage");

        // Touching the ground ends the protected fall, so the next one is not covered.
        player.setOnGround(true);
        tickBlinkWand(player);
        helper.assertTrue(!BlinkWandHandler.isFallImmune(player.getUUID(), afterWindow),
                "landing must end the protected fall");
        helper.succeed();
    }

    /**
     * An upward dash ends below the build limit: a dash that would pass the top of the world stops
     * there instead of carrying the player out of the world, while a dash with room above it runs its
     * full length.
     */
    @GameTest(template = TEMPLATE)
    public static void blinkWandDashStopsBelowTheBuildLimit(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        blinkWandInHand(player);
        player.setXRot(-90.0F);
        player.setYRot(0.0F);
        double ceiling = helper.getLevel().getMaxBuildHeight() - BlinkWandHandler.CEILING_MARGIN;

        // One step below the limit: the very next step would pass it, so the dash ends at once.
        player.setPos(player.getX(), ceiling - 0.5, player.getZ());
        useBlinkWand(player);
        tickBlinkWand(player);
        helper.assertTrue(!BlinkWandHandler.isDashing(player.getUUID()),
                "an upward dash at the build limit must end instead of pushing the player out of the world");
        helper.assertTrue(player.getDeltaMovement().y == 0.0,
                "the dash must not keep pushing up at the ceiling, velocity is " + player.getDeltaMovement());
        helper.assertTrue(player.getY() < helper.getLevel().getMaxBuildHeight(),
                "the player must stay inside the world, y is " + player.getY());

        // Clear of the ceiling: the same dash runs its full length.
        BlinkWandHandler.clear(player.getUUID());
        player.setPos(player.getX(), ceiling - 20.0, player.getZ());
        useBlinkWand(player);
        tickBlinkWand(player);
        helper.assertTrue(BlinkWandHandler.isDashing(player.getUUID()),
                "a dash with room above it must keep going");
        helper.succeed();
    }

    /** Leaving the game must drop the dash and the immunity window of that player. */
    @GameTest(template = TEMPLATE)
    public static void blinkWandStateIsDroppedOnLogout(GameTestHelper helper) {
        ServerPlayer player = freshPlayer(helper);
        blinkWandInHand(player);
        useBlinkWand(player);

        helper.assertTrue(BlinkWandHandler.isDashing(player.getUUID()),
                "the use should start a dash");
        helper.assertTrue(BlinkWandHandler.isFallImmune(player.getUUID(), helper.getLevel().getGameTime()),
                "the use should open the fall immunity window");

        BlinkWandHandler.onPlayerLoggedOut(new PlayerEvent.PlayerLoggedOutEvent(player));

        helper.assertTrue(!BlinkWandHandler.isDashing(player.getUUID()),
                "logging out must drop the dash");
        helper.assertTrue(!BlinkWandHandler.isFallImmune(player.getUUID(), helper.getLevel().getGameTime()),
                "logging out must drop the immunity window");
        player.fallDistance = 12.0F;
        tickBlinkWand(player);
        helper.assertTrue(player.fallDistance == 12.0F,
                "a player without a tracked window keeps the fall distance, it is " + player.fallDistance);
        helper.succeed();
    }

    // ------------------------------------------------------------------ batata-doce e mandioca

    /** A batata-doce tem que espelhar a batata vanilla: mesmas idades, mesmo crescimento, mesma silhueta. */
    @GameTest(template = TEMPLATE)
    public static void sweetPotatoGrowsExactlyLikeVanillaPotatoes(GameTestHelper helper) {
        assertRootCropMirrors(helper, ModBlocks.SWEET_POTATOES.get(), Blocks.POTATOES, "sweet potato", "potatoes");
        helper.succeed();
    }

    /** A mandioca tem que espelhar a cenoura vanilla: mesmas idades, mesmo crescimento, mesma silhueta. */
    @GameTest(template = TEMPLATE)
    public static void cassavaGrowsExactlyLikeVanillaCarrots(GameTestHelper helper) {
        assertRootCropMirrors(helper, ModBlocks.CASSAVAS.get(), Blocks.CARROTS, "cassava", "carrots");
        helper.succeed();
    }

    /**
     * Both new crops are {@link CropBlock}s with the vanilla 8 ages, so the growth is driven by the same
     * random-tick code the old world crops use. The trace runs the real {@code randomTick} of both blocks in
     * the same spot, with the same light and the same seeded random, and compares the age after every tick:
     * equal traces mean the same growth sequence and the same growth time, not just the same max age.
     */
    private static void assertRootCropMirrors(GameTestHelper helper, Block crop, Block reference,
            String name, String referenceName) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(crop instanceof CropBlock, "the " + name + " should be a CropBlock, it is " + crop);
        CropBlock block = (CropBlock) crop;
        CropBlock vanilla = (CropBlock) reference;

        helper.assertTrue(block.getMaxAge() == vanilla.getMaxAge(),
                "the " + name + " should age up to " + vanilla.getMaxAge() + " like vanilla " + referenceName
                        + ", it goes to " + block.getMaxAge());
        helper.assertTrue(crop.getStateDefinition().getPossibleStates().size() == 8,
                "the " + name + " should have the eight vanilla crop ages, it has "
                        + crop.getStateDefinition().getPossibleStates().size());

        BlockPos shapePos = helper.absolutePos(new BlockPos(0, 2, 0));
        for (int age = 0; age <= block.getMaxAge(); age++) {
            var ourShape = block.getStateForAge(age).getShape(level, shapePos).bounds();
            var vanillaShape = vanilla.getStateForAge(age).getShape(level, shapePos).bounds();
            helper.assertTrue(ourShape.equals(vanillaShape),
                    "the " + name + " at age " + age + " should stand " + vanillaShape + " tall like the "
                            + referenceName + ", it stands " + ourShape);
        }

        BlockPos plot = helper.absolutePos(new BlockPos(1, 2, 1));
        List<Integer> ourTrace = growthTrace(level, crop, plot, 400, 0x5EEDL);
        List<Integer> vanillaTrace = growthTrace(level, reference, plot, 400, 0x5EEDL);

        helper.assertTrue(ourTrace.equals(vanillaTrace),
                "the " + name + " should grow on the same ticks as the " + referenceName
                        + ": " + summarizeGrowth(ourTrace) + " against " + summarizeGrowth(vanillaTrace));
        helper.assertTrue(ourTrace.get(ourTrace.size() - 1) > 0,
                "the " + name + " never grew during the test, the parity check would prove nothing");
        helper.assertTrue(ourTrace.contains(block.getMaxAge()),
                "the " + name + " should reach age " + block.getMaxAge() + " within 400 random ticks, it stopped at "
                        + summarizeGrowth(ourTrace));
    }

    /** Real random ticks in a lit plot, recording the age after each one. */
    private static List<Integer> growthTrace(ServerLevel level, Block crop, BlockPos pos, int ticks, long seed) {
        level.setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState());
        level.setBlockAndUpdate(pos.above(), Blocks.GLOWSTONE.defaultBlockState());
        level.setBlockAndUpdate(pos, crop.defaultBlockState());

        CropBlock block = (CropBlock) crop;
        RandomSource random = RandomSource.create(seed);
        List<Integer> ages = new ArrayList<>();
        for (int tick = 0; tick < ticks; tick++) {
            level.getBlockState(pos).randomTick(level, pos, random);
            ages.add(block.getAge(level.getBlockState(pos)));
        }
        return ages;
    }

    /** "0,0,1,1,2,3,4,4,..." trimmed to the meaningful part of a growth trace. */
    private static String summarizeGrowth(List<Integer> ages) {
        int last = ages.size() - 1;
        int firstGrowth = ages.indexOf(ages.get(last));
        return "final " + ages.get(last) + " after " + ages.size() + " ticks (age " + ages.get(0) + " at tick 0, "
                + ages.get(Math.min(firstGrowth, last)) + " at tick " + Math.min(firstGrowth, last) + ")";
    }

    /**
     * The four new foods: the sweet potato is carrot tier, raw cassava is the poisonous-potato tier with a
     * 60% chance of Poison I for 3 s, and baking gives each root its own job - the sweet one saturates,
     * the cassava fills. Both baked roots stay on whole numbers of hunger and saturation.
     */
    @GameTest(template = TEMPLATE)
    public static void newFoodsMatchTheVanillaLadder(GameTestHelper helper) {
        assertFoodValues(helper, ModItems.SWEET_POTATO.get(), 3, 0.6F);
        assertPlainFood(helper, ModItems.SWEET_POTATO.get());
        assertFoodValues(helper, ModItems.CASSAVA.get(), 2, 0.3F);
        assertPoison(helper, ModItems.CASSAVA.get(), 60, 0.6F);
        assertFoodValues(helper, ModItems.BAKED_SWEET_POTATO.get(), 5, 0.8F);
        assertPlainFood(helper, ModItems.BAKED_SWEET_POTATO.get());
        assertFoodValues(helper, ModItems.BAKED_CASSAVA.get(), 7, 0.5F);
        assertPlainFood(helper, ModItems.BAKED_CASSAVA.get());

        // The pair has to answer different needs, and neither may drift back into a fractional value.
        FoodProperties sweet = new ItemStack(ModItems.BAKED_SWEET_POTATO.get()).get(DataComponents.FOOD);
        FoodProperties cassava = new ItemStack(ModItems.BAKED_CASSAVA.get()).get(DataComponents.FOOD);
        helper.assertTrue(sweet != null && cassava != null, "both baked roots should be food");
        helper.assertTrue(cassava.nutrition() > sweet.nutrition() && sweet.saturation() > cassava.saturation(),
                "the baked roots should differ: cassava fills more (" + cassava.nutrition()
                        + " hunger) and the sweet potato saturates more (" + sweet.saturation() + " against "
                        + cassava.saturation() + ")");
        helper.assertTrue(sweet.saturation() == Math.round(sweet.saturation())
                        && cassava.saturation() == Math.round(cassava.saturation()),
                "baked saturation should be a whole number, it is " + sweet.saturation() + " and "
                        + cassava.saturation());
        helper.succeed();
    }

    /**
     * Being food is not the same as being edible: raw cassava must start the eating animation and pay out
     * hunger in the air, and also when the click lands on a block the crop cannot be planted on - the
     * case where the item has to fall back from planting to eating. An item that only plants fails here.
     */
    @GameTest(template = TEMPLATE)
    public static void rawCassavaIsEdibleInAirAndOnBlocksItCannotPlant(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = hungryPlayerWithCassava(level);

        InteractionResultHolder<ItemStack> inAir = player.getItemInHand(InteractionHand.MAIN_HAND)
                .use(level, player, InteractionHand.MAIN_HAND);
        assertStartedEating(helper, inAir.getResult(), player, "used in the air");
        player.stopUsingItem();

        BlockPos stone = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(stone, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(stone.above(), Blocks.AIR.defaultBlockState());

        InteractionResult clicked = player.getItemInHand(InteractionHand.MAIN_HAND)
                .useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(stone)));
        assertStartedEating(helper, clicked, player, "clicked on stone, where it cannot plant");
        helper.assertBlockPresent(Blocks.STONE, 2, 2, 2);
        helper.assertBlockPresent(Blocks.AIR, 2, 3, 2);
        player.stopUsingItem();

        player.getItemInHand(InteractionHand.MAIN_HAND).copy().finishUsingItem(level, player);
        int hunger = player.getFoodData().getFoodLevel();
        helper.assertTrue(hunger == 12, "eating " + id(ModItems.CASSAVA.get())
                + " should restore 2 hunger points, it left " + hunger + " from 10");
        helper.succeed();
    }

    /** A fake player at 10 hunger holding two raw cassavas, so there is room for the root to feed. */
    private static Player hungryPlayerWithCassava(ServerLevel level) {
        Player player = FakePlayerFactory.getMinecraft(level);
        player.stopUsingItem();
        player.getFoodData().setFoodLevel(10);
        player.getFoodData().setSaturation(0.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CASSAVA.get(), 2));
        return player;
    }

    private static void assertStartedEating(GameTestHelper helper, InteractionResult result, Player player,
            String where) {
        helper.assertTrue(result.consumesAction() && player.isUsingItem(),
                id(ModItems.CASSAVA.get()) + " should be edible " + where + ", it gave " + result
                        + (player.isUsingItem() ? "" : " without starting to eat"));
    }

    /**
     * "Sabor brasileiro" is written by hand, so nothing forces a new food into it. Every item this mod
     * registers with a food component must have its own criterion there, otherwise the advancement would
     * quietly stop meaning "every variety".
     */
    @GameTest(template = TEMPLATE)
    public static void everyModFoodCountsTowardsBrazilianTaste(GameTestHelper helper) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "sabor_brasileiro");
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(id);
        helper.assertTrue(advancement != null, "advancement " + id + " should be loaded");
        Set<String> criteria = advancement.value().criteria().keySet();

        List<String> foods = modFoods().stream()
                .map(item -> BuiltInRegistries.ITEM.getKey(item).getPath())
                .toList();

        helper.assertTrue(foods.size() == 7, "the mod should register 7 foods, it registers " + foods);
        for (String food : foods) {
            helper.assertTrue(criteria.contains(food),
                    id + " should have a criterion for eating " + food + ", it has " + criteria);
        }
        helper.succeed();
    }

    /**
     * Every registered food has to actually go down. A food component alone does not prove the item can be
     * used - a seed that only plants, or a drink that never fills the stomach, would still carry one - so
     * each food is eaten here and has to raise the player's hunger from zero.
     */
    @GameTest(template = TEMPLATE)
    public static void everyModFoodCanBeEaten(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<String> eaten = new ArrayList<>();

        for (Item item : modFoods()) {
            ServerPlayer player = freshPlayer(helper);
            player.getFoodData().setFoodLevel(0);
            player.getFoodData().setSaturation(0.0F);

            ItemStack stack = new ItemStack(item);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            InteractionResultHolder<ItemStack> used = stack.use(level, player, InteractionHand.MAIN_HAND);

            helper.assertTrue(used.getResult().consumesAction() && player.isUsingItem(),
                    id(item) + " should be edible, using it gave " + used.getResult()
                            + (player.isUsingItem() ? "" : " without starting to eat"));
            player.stopUsingItem();

            stack.copy().finishUsingItem(level, player);
            helper.assertTrue(player.getFoodData().getFoodLevel() > 0,
                    "eating " + id(item) + " should restore hunger, it left the player at 0");
            eaten.add(id(item));
            player.removeAllEffects();
        }

        helper.assertTrue(eaten.size() == 7, "all seven foods should be eaten, only " + eaten + " were");
        helper.succeed();
    }

    /**
     * docs/comidas.md promises that every food has a survival source, and a hand-written document rots.
     * A food is sourced when some recipe outputs it or when its id shows up in loot data (global loot
     * modifiers, block, entity or chest tables). Both sets are read from the datapacks the server loaded,
     * so this follows the game instead of re-reading the source tree.
     */
    @GameTest(template = TEMPLATE)
    public static void everyModFoodHasASource(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Set<String> obtainable = craftedItems(jsonFiles(level, "recipe"));
        obtainable.addAll(stringsIn(level, "loot_modifiers"));
        obtainable.addAll(stringsIn(level, "loot_table"));

        List<String> missing = modFoods().stream().map(ModGameTests::id)
                .filter(food -> !obtainable.contains(food))
                .toList();
        helper.assertTrue(missing.isEmpty(), "every food needs a survival source (a recipe, a global loot "
                + "modifier or a loot table), but " + missing + " have none");
        helper.succeed();
    }

    /** Parses every JSON file under one datapack directory, keyed by its id. */
    private static Map<ResourceLocation, JsonElement> jsonFiles(ServerLevel level, String directory) {
        Map<ResourceLocation, Resource> found = level.getServer().getResourceManager()
                .listResources(directory, path -> path.getPath().endsWith(".json"));
        Map<ResourceLocation, JsonElement> files = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, Resource> entry : found.entrySet()) {
            try (Reader reader = entry.getValue().openAsReader()) {
                files.put(entry.getKey(), JsonParser.parseReader(reader));
            } catch (IOException | RuntimeException e) {
                throw new AssertionError("cannot read " + entry.getKey(), e);
            }
        }
        return files;
    }

    /** The item ids some recipe outputs; a 1.21 recipe always writes its result as {@code {"id": ...}}. */
    private static Set<String> craftedItems(Map<ResourceLocation, JsonElement> recipes) {
        Set<String> crafted = new TreeSet<>();
        for (JsonElement recipe : recipes.values()) {
            JsonElement result = recipe.getAsJsonObject().get("result");
            JsonElement id = result != null && result.isJsonObject()
                    ? result.getAsJsonObject().get("id")
                    : null;
            if (id != null && id.isJsonPrimitive()) {
                crafted.add(id.getAsString());
            }
        }
        return crafted;
    }

    /** Every string value in a datapack directory: loot data names an item by writing its id. */
    private static Set<String> stringsIn(ServerLevel level, String directory) {
        Set<String> strings = new TreeSet<>();
        for (JsonElement file : jsonFiles(level, directory).values()) {
            collectStrings(file, strings);
        }
        return strings;
    }

    private static void collectStrings(JsonElement element, Set<String> into) {
        if (element.isJsonObject()) {
            element.getAsJsonObject().asMap().values().forEach(child -> collectStrings(child, into));
        } else if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(child -> collectStrings(child, into));
        } else if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            into.add(element.getAsString());
        }
    }

    /** Every item this mod registers with a food component, in id order. */
    private static List<Item> modFoods() {
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> Vohasar.MOD_ID.equals(BuiltInRegistries.ITEM.getKey(item).getNamespace()))
                .filter(item -> new ItemStack(item).has(DataComponents.FOOD))
                .sorted(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).getPath()))
                .toList();
    }

    private static void assertFoodValues(GameTestHelper helper, Item item, int nutrition, float saturationModifier) {
        String name = id(item);
        ItemStack stack = new ItemStack(item);
        FoodProperties food = stack.get(DataComponents.FOOD);

        helper.assertTrue(food != null, name + " should be registered as food");
        helper.assertTrue(food.nutrition() == nutrition,
                name + " should restore " + nutrition + " hunger points, it restores " + food.nutrition());
        float saturation = nutrition * saturationModifier * 2.0F;
        helper.assertTrue(food.saturation() == saturation,
                name + " should give " + saturation + " saturation points, it gives " + food.saturation());
        helper.assertTrue(stack.getMaxStackSize() == 64,
                name + " should stack to 64, it stacks to " + stack.getMaxStackSize());
    }

    private static void assertPlainFood(GameTestHelper helper, Item item) {
        FoodProperties food = new ItemStack(item).get(DataComponents.FOOD);
        helper.assertTrue(food != null && food.effects().isEmpty(),
                id(item) + " should be a plain food, it grants " + (food == null ? "nothing" : food.effects()));
    }

    /** One Poison effect, level I, for {@code duration} ticks, at {@code chance}. */
    private static void assertPoison(GameTestHelper helper, Item item, int duration, float chance) {
        FoodProperties food = new ItemStack(item).get(DataComponents.FOOD);
        helper.assertTrue(food != null && food.effects().size() == 1,
                id(item) + " should have exactly one effect, it has " + (food == null ? 0 : food.effects().size()));

        FoodProperties.PossibleEffect possible = food.effects().get(0);
        helper.assertTrue(possible.probability() == chance,
                id(item) + " should poison " + chance + " of the time, it poisons " + possible.probability());

        MobEffectInstance poison = possible.effect();
        helper.assertTrue(poison.getEffect().value() == MobEffects.POISON.value(),
                id(item) + " should grant Poison, it grants " + poison.getEffect());
        helper.assertTrue(poison.getDuration() == duration,
                id(item) + " should poison for " + duration + " ticks, it poisons for " + poison.getDuration());
        helper.assertTrue(poison.getAmplifier() == 0,
                id(item) + " should poison at level I, it poisons at level " + (poison.getAmplifier() + 1));
    }

    private static String id(ItemLike item) {
        return String.valueOf(BuiltInRegistries.ITEM.getKey(item.asItem()));
    }

    /** The raw crop is its own seed: using it on farmland plants the crop at age 0. */
    @GameTest(template = TEMPLATE)
    public static void rawCropsPlantThemselvesOnFarmland(GameTestHelper helper) {
        assertPlantsOnFarmland(helper, ModItems.SWEET_POTATO.get(), ModBlocks.SWEET_POTATOES.get(),
                new BlockPos(3, 2, 1));
        assertPlantsOnFarmland(helper, ModItems.CASSAVA.get(), ModBlocks.CASSAVAS.get(),
                new BlockPos(4, 2, 1));
        helper.succeed();
    }

    private static void assertPlantsOnFarmland(GameTestHelper helper, Item seed, Block crop, BlockPos relativePlot) {
        ServerLevel level = helper.getLevel();
        BlockPos farmland = helper.absolutePos(relativePlot);
        level.setBlockAndUpdate(farmland, Blocks.FARMLAND.defaultBlockState());
        level.setBlockAndUpdate(farmland.above(), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(farmland.above(2), Blocks.GLOWSTONE.defaultBlockState());

        Player player = FakePlayerFactory.getMinecraft(level);
        ItemStack stack = new ItemStack(seed);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        InteractionResult planted = seed.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(farmland), Direction.UP, farmland, false)));

        helper.assertTrue(planted.consumesAction(), id(seed) + " should plant on farmland, got " + planted);
        helper.assertBlockPresent(crop, relativePlot.getX(), relativePlot.getY() + 1, relativePlot.getZ());

        int age = ((CropBlock) crop).getAge(level.getBlockState(farmland.above()));
        helper.assertTrue(age == 0, "a freshly planted " + id(seed) + " should start at age 0, it started at " + age);
    }

    /** A mature harvest out-earns the vanilla crop it mirrors by about a quarter; young plants give one. */
    @GameTest(template = TEMPLATE)
    public static void newCropsOutHarvestTheirVanillaReferences(GameTestHelper helper) {
        assertCropDrops(helper, ModBlocks.SWEET_POTATOES.get(), ModItems.SWEET_POTATO.get(),
                Blocks.POTATOES, Items.POTATO);
        assertCropDrops(helper, ModBlocks.CASSAVAS.get(), ModItems.CASSAVA.get(), Blocks.CARROTS, Items.CARROT);
        helper.succeed();
    }

    private static void assertCropDrops(GameTestHelper helper, Block crop, Item food, Block reference,
            Item referenceFood) {
        ServerLevel level = helper.getLevel();
        BlockPos harvest = helper.absolutePos(new BlockPos(6, 2, 1));
        level.setBlockAndUpdate(harvest.below(), Blocks.FARMLAND.defaultBlockState());
        level.setBlockAndUpdate(harvest.above(), Blocks.AIR.defaultBlockState());

        CropBlock block = (CropBlock) crop;
        String name = id(food);
        String referenceName = id(referenceFood);
        LootTable table = lootTable(helper, crop.getLootTable());

        BlockState young = block.getStateForAge(0);
        level.setBlockAndUpdate(harvest, young);
        List<ItemStack> youngDrops = rollCropDrops(level, table, young, harvest);
        helper.assertTrue(youngDrops.size() == 1 && youngDrops.get(0).is(food) && youngDrops.get(0).getCount() == 1,
                "an immature " + name + " should drop exactly one, it dropped " + youngDrops);

        BlockState mature = block.getStateForAge(block.getMaxAge());
        level.setBlockAndUpdate(harvest, mature);
        Harvest ours = sampleHarvest(helper, table, cropParams(level, mature, harvest), food, true);

        // The vanilla potato also throws the odd poisonous potato, so the reference is counted, not policed.
        CropBlock vanillaBlock = (CropBlock) reference;
        BlockState vanillaMature = vanillaBlock.getStateForAge(vanillaBlock.getMaxAge());
        Harvest vanilla = sampleHarvest(helper, lootTable(helper, reference.getLootTable()),
                cropParams(level, vanillaMature, harvest), referenceFood, false);

        // Canary for a Minecraft update: the vanilla reference is one item plus its mature bonus pool.
        helper.assertTrue(vanilla.smallest() == 2 && vanilla.largest() == 5,
                "the vanilla " + referenceName + " loot should still give 2 to 5, it gave "
                        + vanilla.smallest() + " to " + vanilla.largest());
        helper.assertTrue(ours.smallest() == 3 && ours.largest() == 6,
                "a mature " + name + " should give 3 to 6, it gave " + ours.smallest() + " to " + ours.largest());

        double ratio = ours.mean() / vanilla.mean();
        helper.assertTrue(ratio >= 1.2 && ratio <= 1.32,
                "a mature " + name + " should average about a quarter more than vanilla " + referenceName
                        + ", it averages " + ours.mean() + " against " + vanilla.mean());
    }

    /**
     * The new crops and roots carry the tags of the vanilla crops they mirror: crops for datapacks and
     * sword harvesting, farmland kept under them, and the seed tag the village farmer plants from.
     */
    @GameTest(template = TEMPLATE)
    public static void newCropsCarryTheVanillaCropTags(GameTestHelper helper) {
        List<TagKey<Block>> blockTags = List.of(BlockTags.CROPS, BlockTags.MAINTAINS_FARMLAND,
                BlockTags.SWORD_EFFICIENT);
        for (Block crop : List.of(ModBlocks.SWEET_POTATOES.get(), ModBlocks.CASSAVAS.get())) {
            String name = String.valueOf(BuiltInRegistries.BLOCK.getKey(crop));
            for (TagKey<Block> tag : blockTags) {
                helper.assertTrue(crop.defaultBlockState().is(tag),
                        name + " should be in #" + tag.location() + ", it is not");
            }
        }

        for (Item root : List.of(ModItems.SWEET_POTATO.get(), ModItems.CASSAVA.get())) {
            helper.assertTrue(new ItemStack(root).is(ItemTags.VILLAGER_PLANTABLE_SEEDS),
                    id(root) + " should be in #" + ItemTags.VILLAGER_PLANTABLE_SEEDS.location()
                            + ", a village farmer cannot plant it");
        }

        // Canary for a Minecraft update: the vanilla potato is the crop these tags are asserted against.
        helper.assertTrue(Blocks.POTATOES.defaultBlockState().is(BlockTags.CROPS),
                "vanilla potatoes should still be in #minecraft:crops");
        helper.succeed();
    }

    /**
     * The roots feed the four vanilla farm animals their food tags describe and compost at the same
     * chances as the carrot and the potato they mirror: 0.65 raw, 0.85 baked.
     */
    @GameTest(template = TEMPLATE)
    public static void newRootsFeedVanillaAnimalsAndCompost(GameTestHelper helper) {
        List<TagKey<Item>> animalFood = List.of(ItemTags.PIG_FOOD, ItemTags.CHICKEN_FOOD, ItemTags.RABBIT_FOOD,
                ItemTags.COW_FOOD);
        for (Item root : List.of(ModItems.SWEET_POTATO.get(), ModItems.CASSAVA.get())) {
            for (TagKey<Item> tag : animalFood) {
                helper.assertTrue(new ItemStack(root).is(tag),
                        id(root) + " should be in #" + tag.location() + ", the animal cannot be fed with it");
            }
        }

        assertCompostChance(helper, ModItems.SWEET_POTATO.get(), 0.65F);
        assertCompostChance(helper, ModItems.CASSAVA.get(), 0.65F);
        assertCompostChance(helper, ModItems.BAKED_SWEET_POTATO.get(), 0.85F);
        assertCompostChance(helper, ModItems.BAKED_CASSAVA.get(), 0.85F);

        // Canary for a NeoForge update: the vanilla potato keeps its compost chance.
        assertCompostChance(helper, Items.POTATO, 0.65F);
        helper.succeed();
    }

    /** The compost data map entry of {@code item}, which also drives the composter block. */
    private static void assertCompostChance(GameTestHelper helper, Item item, float chance) {
        Holder.Reference<Item> holder = helper.getLevel().registryAccess().lookupOrThrow(Registries.ITEM)
                .getOrThrow(ResourceKey.create(Registries.ITEM, BuiltInRegistries.ITEM.getKey(item)));
        Compostable compostable = holder.getData(NeoForgeDataMaps.COMPOSTABLES);
        helper.assertTrue(compostable != null && compostable.chance() == chance,
                id(item) + " should compost at " + chance + ", it is "
                        + (compostable == null ? "not compostable" : "at " + compostable.chance()));
    }

    /** One sweet potato crafts the sugar of one sugarcane, but twice: a single root gives two sugar. */
    @GameTest(template = TEMPLATE)
    public static void sweetPotatoMakesTwoSugar(GameTestHelper helper) {
        CraftingInput input = CraftingInput.of(1, 1, List.of(new ItemStack(ModItems.SWEET_POTATO.get())));
        Optional<RecipeHolder<CraftingRecipe>> found = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());

        helper.assertTrue(found.isPresent(), "one sweet potato in a crafting table should make sugar");
        ItemStack result = found.get().value().assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(Items.SUGAR) && result.getCount() == 2,
                "one sweet potato should give two sugar, it gives " + result);
        helper.succeed();
    }

    /**
     * Chocolate milk is sugar on top, cocoa on both sides and the milk bucket in the middle. The milk bucket
     * is a container ingredient (the same rule the cake recipe uses), so the grid gives back exactly one
     * empty bucket and nothing else - the milk itself is spent, the bucket is not.
     */
    @GameTest(template = TEMPLATE)
    public static void chocolatedMilkCraftsFromSugarCocoaAndMilk(GameTestHelper helper) {
        CraftingInput input = CraftingInput.of(3, 2, List.of(
                ItemStack.EMPTY, new ItemStack(Items.SUGAR), ItemStack.EMPTY,
                new ItemStack(Items.COCOA_BEANS), new ItemStack(Items.MILK_BUCKET),
                new ItemStack(Items.COCOA_BEANS)));
        Optional<RecipeHolder<CraftingRecipe>> found = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());

        ResourceLocation expectedId = ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "chocolated_milk");
        helper.assertTrue(found.isPresent(), "sugar over milk with cocoa on both sides should craft "
                + id(ModItems.CHOCOLATED_MILK.get()));
        helper.assertTrue(found.get().id().equals(expectedId),
                "the shaped recipe should be " + expectedId + ", it is " + found.get().id());

        CraftingRecipe recipe = found.get().value();
        ItemStack result = recipe.assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ModItems.CHOCOLATED_MILK.get()) && result.getCount() == 1,
                "the recipe should give one " + id(ModItems.CHOCOLATED_MILK.get()) + ", it gives " + result);

        List<ItemStack> remaining = recipe.getRemainingItems(input);
        long buckets = remaining.stream().filter(stack -> stack.is(Items.BUCKET)).count();
        helper.assertTrue(buckets == 1, "the milk bucket is a container, so the recipe should return one "
                + "empty bucket, it returns " + remaining);
        helper.assertTrue(remaining.stream().allMatch(stack -> stack.isEmpty() || stack.is(Items.BUCKET)),
                "nothing but the empty bucket should come back, the recipe returns " + remaining);
        helper.succeed();
    }

    /** Cooking both raw crops mirrors the vanilla baked potato: furnace, smoker and campfire. */
    @GameTest(template = TEMPLATE)
    public static void bakedCropsHaveTheVanillaCookingRecipes(GameTestHelper helper) {
        assertCookingRecipes(helper, ModItems.SWEET_POTATO.get(), ModItems.BAKED_SWEET_POTATO.get());
        assertCookingRecipes(helper, ModItems.CASSAVA.get(), ModItems.BAKED_CASSAVA.get());
        helper.succeed();
    }

    private static void assertCookingRecipes(GameTestHelper helper, Item raw, Item baked) {
        assertCooking(helper, RecipeType.SMELTING, raw, baked, 200, 0.35F);
        assertCooking(helper, RecipeType.SMOKING, raw, baked, 100, 0.35F);
        assertCooking(helper, RecipeType.CAMPFIRE_COOKING, raw, baked, 600, 0.35F);
    }

    private static <T extends AbstractCookingRecipe> void assertCooking(GameTestHelper helper, RecipeType<T> type,
            Item raw, Item baked, int ticks, float experience) {
        SingleRecipeInput input = new SingleRecipeInput(new ItemStack(raw));
        Optional<RecipeHolder<T>> found = helper.getLevel().getRecipeManager()
                .getRecipeFor(type, input, helper.getLevel());

        helper.assertTrue(found.isPresent(),
                "there should be a " + type + " recipe turning " + id(raw) + " into " + id(baked));

        T recipe = found.get().value();
        ItemStack result = recipe.assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(baked) && result.getCount() == 1,
                "the " + type + " recipe should give one " + id(baked) + ", it gives " + result);
        helper.assertTrue(recipe.getCookingTime() == ticks,
                "the " + type + " recipe should take " + ticks + " ticks, it takes " + recipe.getCookingTime());
        helper.assertTrue(recipe.getExperience() == experience,
                "the " + type + " recipe should give " + experience + " xp, it gives " + recipe.getExperience());
    }

    /** Bounds and average of 2000 harvests of {@code item}; an {@code exclusive} table must drop nothing else. */
    private static Harvest sampleHarvest(GameTestHelper helper, LootTable table, LootParams params, Item item,
            boolean exclusive) {
        int rolls = 2000;
        int smallest = Integer.MAX_VALUE;
        int largest = 0;
        int total = 0;
        for (int roll = 0; roll < rolls; roll++) {
            int count = 0;
            for (ItemStack drop : table.getRandomItems(params)) {
                if (drop.is(item)) {
                    count += drop.getCount();
                } else {
                    helper.assertTrue(!exclusive, "a harvest of " + id(item) + " also dropped " + drop);
                }
            }
            smallest = Math.min(smallest, count);
            largest = Math.max(largest, count);
            total += count;
        }
        return new Harvest(smallest, largest, (double) total / rolls);
    }

    private record Harvest(int smallest, int largest, double mean) {}

    private static List<ItemStack> rollCropDrops(ServerLevel level, LootTable table, BlockState state, BlockPos pos) {
        return table.getRandomItems(cropParams(level, state, pos));
    }

    private static LootParams cropParams(ServerLevel level, BlockState state, BlockPos pos) {
        return new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, new ItemStack(Items.DIAMOND_HOE))
                .create(LootContextParamSets.BLOCK);
    }
}
