package net.galak.vohasar.gametest;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.item.ModItems;
import net.galak.vohasar.tool.ModToolTiers;
import net.galak.vohasar.util.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * The five vohassaryte tools, checked against what the game actually reports: the tag membership of
 * the item registry, the integer stats the tier supplies, and the blocks each tool is the correct
 * tool for. The datagen JSON only proves a file was written, so every design number that matters is
 * pinned here instead.
 *
 * <p>Tags are only asserted where the mod has to do something. Each type tag (pickaxes, axes,
 * shovels, swords, hoes) carries the enchantment categories, {@code breaks_decorated_pots} and the
 * {@code c:} tags by nesting, so the explicit entries are the type tag itself, the two tags that
 * list their items one by one ({@code cluster_max_harvestables}, {@code c:tools/mining_tool}) and
 * {@code c:tools/melee_weapon}.
 */
@GameTestHolder(Vohasar.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ToolGameTests {

    /** Player base attack damage, the value the tool's attribute modifier is added to. */
    private static final double PLAYER_BASE_ATTACK_DAMAGE = 1.0;

    /** Player base attack speed, in attacks per second. */
    private static final double PLAYER_BASE_ATTACK_SPEED = 4.0;

    private ToolGameTests() {
    }

    private static List<Item> tools() {
        return List.of(
                ModItems.VOHASSARYTE_PICKAXE.get(),
                ModItems.VOHASSARYTE_AXE.get(),
                ModItems.VOHASSARYTE_SHOVEL.get(),
                ModItems.VOHASSARYTE_SWORD.get(),
                ModItems.VOHASSARYTE_HOE.get());
    }

    @GameTest(template = "empty")
    public static void toolsAreTagged(GameTestHelper helper) {
        Item pickaxe = ModItems.VOHASSARYTE_PICKAXE.get();
        Item axe = ModItems.VOHASSARYTE_AXE.get();
        Item shovel = ModItems.VOHASSARYTE_SHOVEL.get();
        Item sword = ModItems.VOHASSARYTE_SWORD.get();
        Item hoe = ModItems.VOHASSARYTE_HOE.get();

        // The type tag is the entry point: everything else in vanilla hangs off it.
        assertInTag(helper, pickaxe, ItemTags.PICKAXES);
        assertInTag(helper, axe, ItemTags.AXES);
        assertInTag(helper, shovel, ItemTags.SHOVELS);
        assertInTag(helper, sword, ItemTags.SWORDS);
        assertInTag(helper, hoe, ItemTags.HOES);

        // Categories that must reach every tool, asserted through the nesting vanilla uses instead of
        // through a duplicate entry of our own.
        for (Item tool : tools()) {
            assertInTag(helper, tool, ItemTags.DURABILITY_ENCHANTABLE);
            assertInTag(helper, tool, ItemTags.BREAKS_DECORATED_POTS);
            assertInTag(helper, tool, ModTags.Items.VOHASARITE_ITEMS);
        }

        // Efficiency and Fortune/Silk Touch: pickaxe, axe, shovel and hoe.
        for (Item miningTool : List.of(pickaxe, axe, shovel, hoe)) {
            assertInTag(helper, miningTool, ItemTags.MINING_ENCHANTABLE);
            assertInTag(helper, miningTool, ItemTags.MINING_LOOT_ENCHANTABLE);
        }

        // Sharpness for the axe and the sword; the sword alone takes Fire Aspect.
        assertInTag(helper, axe, ItemTags.SHARP_WEAPON_ENCHANTABLE);
        assertInTag(helper, sword, ItemTags.SHARP_WEAPON_ENCHANTABLE);
        assertInTag(helper, sword, ItemTags.SWORD_ENCHANTABLE);
        assertInTag(helper, sword, ItemTags.FIRE_ASPECT_ENCHANTABLE);

        // Tags that list their items one by one, so the mod's entries are what put the tools there.
        assertInTag(helper, pickaxe, ItemTags.CLUSTER_MAX_HARVESTABLES);
        assertInTag(helper, pickaxe, Tags.Items.MINING_TOOL_TOOLS);
        assertInTag(helper, axe, Tags.Items.MELEE_WEAPON_TOOLS);
        assertInTag(helper, sword, Tags.Items.MELEE_WEAPON_TOOLS);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void toolsHaveTheDesignedStats(GameTestHelper helper) {
        // The tier itself: the integer step over netherite.
        helper.assertTrue(ModToolTiers.VOHASSARYTE.getUses() == 2643,
                "tier durability should be 2643, it is " + ModToolTiers.VOHASSARYTE.getUses());
        helper.assertTrue(ModToolTiers.VOHASSARYTE.getSpeed() == 11.0F,
                "tier mining speed should be 11, it is " + ModToolTiers.VOHASSARYTE.getSpeed());
        helper.assertTrue(ModToolTiers.VOHASSARYTE.getAttackDamageBonus() == 6.0F,
                "tier damage bonus should be 6, it is " + ModToolTiers.VOHASSARYTE.getAttackDamageBonus());
        helper.assertTrue(ModToolTiers.VOHASSARYTE.getEnchantmentValue() == 23,
                "tier enchantment value should be 23, it is " + ModToolTiers.VOHASSARYTE.getEnchantmentValue());

        // Total damage (1 base + modifier) and attack speed per tool, all whole numbers.
        // The hoe keeps netherite's -4.0 damage constant, so 1 - 4 + 6 = 3.
        assertStats(helper, ModItems.VOHASSARYTE_PICKAXE.get(), 8.0, 1.0);
        assertStats(helper, ModItems.VOHASSARYTE_AXE.get(), 12.0, 1.0);
        assertStats(helper, ModItems.VOHASSARYTE_SHOVEL.get(), 9.0, 1.0);
        assertStats(helper, ModItems.VOHASSARYTE_SWORD.get(), 10.0, 2.0);
        assertStats(helper, ModItems.VOHASSARYTE_HOE.get(), 3.0, 4.0);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void toolsHarvestTheirVanillaBlocks(GameTestHelper helper) {
        assertHarvests(helper, ModItems.VOHASSARYTE_PICKAXE.get(), Blocks.DIAMOND_ORE, Blocks.DIRT);
        assertHarvests(helper, ModItems.VOHASSARYTE_AXE.get(), Blocks.OAK_LOG, Blocks.STONE);
        assertHarvests(helper, ModItems.VOHASSARYTE_SHOVEL.get(), Blocks.DIRT, Blocks.OAK_LOG);
        assertHarvests(helper, ModItems.VOHASSARYTE_SWORD.get(), Blocks.COBWEB, Blocks.STONE);
        assertHarvests(helper, ModItems.VOHASSARYTE_HOE.get(), Blocks.OAK_LEAVES, Blocks.STONE);

        // The pickaxe reaches the highest gate vanilla has.
        helper.assertTrue(new ItemStack(ModItems.VOHASSARYTE_PICKAXE.get())
                        .isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()),
                "the pickaxe must mine obsidian");

        // needs_vohassaryte_tool is empty, so wiring it into the incorrect tags must not have taken
        // anything away from the vanilla tiers.
        helper.assertTrue(new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()),
                "a diamond pickaxe must still mine obsidian");
        helper.assertTrue(new ItemStack(Items.NETHERITE_PICKAXE).isCorrectToolForDrops(Blocks.ANCIENT_DEBRIS.defaultBlockState()),
                "a netherite pickaxe must still mine ancient debris");
        helper.succeed();
    }

    /**
     * All five tools answer {@code #vohasarpro:needs_vohassaryte_tool} the same way.
     *
     * <p>That tag is a block tag, so an item cannot be added to it. The link between the tools and the
     * tag is the tier: it declares the blocks it refuses ({@code incorrect_for_vohassaryte_tool}), and
     * the diamond and netherite incorrect tags point at {@code needs_vohassaryte_tool}, so any block
     * put in it is dropped by a vohassaryte tool and by no lower tier.
     */
    @GameTest(template = "empty")
    public static void everyToolIsWiredToTheNeedsVohassaryteTag(GameTestHelper helper) {
        for (Item tool : tools()) {
            String name = BuiltInRegistries.ITEM.getKey(tool).toString();

            helper.assertTrue(tool instanceof TieredItem, name + " must be a tiered tool");
            Tier tier = ((TieredItem) tool).getTier();

            helper.assertTrue(tier == ModToolTiers.VOHASSARYTE,
                    name + " must use the vohassaryte tier");
            helper.assertTrue(tier.getIncorrectBlocksForDrops().equals(ModTags.Blocks.INCORRECT_FOR_VOHASSARYTE_TOOL),
                    name + " must refuse #" + ModTags.Blocks.INCORRECT_FOR_VOHASSARYTE_TOOL.location()
                            + ", it refuses #" + tier.getIncorrectBlocksForDrops().location());
            // A tier never refuses the blocks that demand it: that would make them unobtainable.
            helper.assertTrue(!tier.getIncorrectBlocksForDrops().equals(ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL),
                    name + " must not refuse #" + ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL.location());
        }

        helper.assertTrue(BuiltInRegistries.BLOCK.getTag(ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL).isPresent(),
                "#" + ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL.location()
                        + " must be published as a block tag, so datapacks can add blocks to it");

        // Empty today, so this loop asserts nothing yet and starts guarding the gate the day a block
        // lands in the tag: the vohassaryte tool of the block's type drops it and the diamond one does
        // not, which is what the incorrect tags wire up.
        for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL)) {
            BlockState state = holder.value().defaultBlockState();
            String name = BuiltInRegistries.BLOCK.getKey(holder.value()).toString();
            ToolPair pair = diamondCounterpartOf(helper, state, name);

            helper.assertTrue(new ItemStack(pair.vohassaryte()).isCorrectToolForDrops(state),
                    name + " is in #" + ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL.location() + ", so "
                            + BuiltInRegistries.ITEM.getKey(pair.vohassaryte()) + " must drop it");
            helper.assertTrue(!new ItemStack(pair.diamond()).isCorrectToolForDrops(state),
                    name + " is in #" + ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL.location() + ", so "
                            + BuiltInRegistries.ITEM.getKey(pair.diamond()) + " must not drop it");
        }
        helper.succeed();
    }

    /**
     * The vohassaryte tool of the block's type, paired with the diamond tool of the same type. The
     * mineable tag is the vanilla way of saying which tool a block belongs to.
     */
    private static ToolPair diamondCounterpartOf(GameTestHelper helper, BlockState state, String name) {
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            return new ToolPair(ModItems.VOHASSARYTE_PICKAXE.get(), Items.DIAMOND_PICKAXE);
        }
        if (state.is(BlockTags.MINEABLE_WITH_AXE)) {
            return new ToolPair(ModItems.VOHASSARYTE_AXE.get(), Items.DIAMOND_AXE);
        }
        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return new ToolPair(ModItems.VOHASSARYTE_SHOVEL.get(), Items.DIAMOND_SHOVEL);
        }
        if (state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return new ToolPair(ModItems.VOHASSARYTE_HOE.get(), Items.DIAMOND_HOE);
        }
        throw new GameTestAssertException(name + " is in #" + ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL.location()
                + " but in no mineable tag, so no tool is the correct tool for it");
    }

    /** A vohassaryte tool and the diamond tool that does the same job. */
    private record ToolPair(Item vohassaryte, Item diamond) {
    }

    private static void assertInTag(GameTestHelper helper, Item item, TagKey<Item> tag) {
        helper.assertTrue(new ItemStack(item).is(tag),
                "Missing tag membership: " + BuiltInRegistries.ITEM.getKey(item) + " is not in #" + tag.location());
    }

    private static void assertStats(GameTestHelper helper, Item item, double damage, double attackSpeed) {
        String name = BuiltInRegistries.ITEM.getKey(item).toString();
        ItemStack stack = new ItemStack(item);
        TieredItem tiered = (TieredItem) item;

        helper.assertTrue(tiered.getTier() == ModToolTiers.VOHASSARYTE,
                name + " must use the vohassaryte tier");
        helper.assertTrue(stack.getMaxDamage() == 2643,
                name + " durability should be 2643, it is " + stack.getMaxDamage());
        helper.assertTrue(tiered.getEnchantmentValue() == 23,
                name + " enchantment value should be 23, it is " + tiered.getEnchantmentValue());
        helper.assertTrue(stack.isEnchantable(), name + " must be enchantable");
        helper.assertTrue(item.isValidRepairItem(stack, new ItemStack(ModItems.VOHASARITE.get())),
                name + " must be repairable with vohasarite");

        double actualDamage = attributeWithBase(stack, Attributes.ATTACK_DAMAGE, PLAYER_BASE_ATTACK_DAMAGE);
        helper.assertTrue(actualDamage == damage,
                name + " should deal " + damage + " (1 base + modifier), it deals " + actualDamage);

        double actualSpeed = attributeWithBase(stack, Attributes.ATTACK_SPEED, PLAYER_BASE_ATTACK_SPEED);
        helper.assertTrue(actualSpeed == attackSpeed,
                name + " attack speed should be " + attackSpeed + ", it is " + actualSpeed);
    }

    private static void assertHarvests(GameTestHelper helper, Item item, Block harvests, Block rejected) {
        String name = BuiltInRegistries.ITEM.getKey(item).toString();
        ItemStack stack = new ItemStack(item);

        helper.assertTrue(stack.isCorrectToolForDrops(harvests.defaultBlockState()),
                name + " must be the correct tool for " + BuiltInRegistries.BLOCK.getKey(harvests));
        helper.assertTrue(!stack.isCorrectToolForDrops(rejected.defaultBlockState()),
                name + " must not be the correct tool for " + BuiltInRegistries.BLOCK.getKey(rejected));
    }

    /** A base attribute value plus every main hand modifier, the number the tooltip shows. */
    private static double attributeWithBase(ItemStack stack, Holder<Attribute> attribute, double base) {
        ItemAttributeModifiers modifiers =
                stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        double total = base;
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.attribute().value() == attribute.value()
                    && entry.slot() == EquipmentSlotGroup.MAINHAND) {
                total += entry.modifier().amount();
            }
        }
        return total;
    }
}
