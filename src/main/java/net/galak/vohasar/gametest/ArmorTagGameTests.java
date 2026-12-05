package net.galak.vohasar.gametest;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.item.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Verifies at runtime, with the server's tags actually loaded, that the vohassaryte pieces are
 * members of the vanilla armor tags. The datagen JSON alone only proves the file was written;
 * this proves the item registry reports the membership.
 */
@GameTestHolder(Vohasar.MOD_ID)
@PrefixGameTestTemplate(false)
public class ArmorTagGameTests {

    @GameTest(template = "empty")
    public static void vohassaryte_pieces_are_trimmable(GameTestHelper helper) {
        assertInTag(helper, ItemTags.TRIMMABLE_ARMOR,
                ModItems.VOHASSARYTE_HELMET.get(),
                ModItems.VOHASSARYTE_CHESTPLATE.get(),
                ModItems.VOHASSARYTE_LEGGINGS.get(),
                ModItems.VOHASSARYTE_BOOTS.get());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void vohassaryte_pieces_are_enchantable(GameTestHelper helper) {
        assertInTag(helper, ItemTags.ARMOR_ENCHANTABLE,
                ModItems.VOHASSARYTE_HELMET.get(),
                ModItems.VOHASSARYTE_CHESTPLATE.get(),
                ModItems.VOHASSARYTE_LEGGINGS.get(),
                ModItems.VOHASSARYTE_BOOTS.get());

        assertInTag(helper, ItemTags.HEAD_ARMOR_ENCHANTABLE, ModItems.VOHASSARYTE_HELMET.get());
        assertInTag(helper, ItemTags.CHEST_ARMOR_ENCHANTABLE, ModItems.VOHASSARYTE_CHESTPLATE.get());
        assertInTag(helper, ItemTags.LEG_ARMOR_ENCHANTABLE, ModItems.VOHASSARYTE_LEGGINGS.get());
        assertInTag(helper, ItemTags.FOOT_ARMOR_ENCHANTABLE, ModItems.VOHASSARYTE_BOOTS.get());
        helper.succeed();
    }

    private static void assertInTag(GameTestHelper helper, TagKey<Item> tag, Item... items) {
        for (Item item : items) {
            helper.assertTrue(new ItemStack(item).is(tag),
                    "Missing tag membership: " + BuiltInRegistries.ITEM.getKey(item) + " is not in #" + tag.location());
        }
    }
}
