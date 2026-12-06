package net.galak.vohasar.util;

import net.galak.vohasar.Vohasar;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModTags {

    public static class Blocks {
        /** Blocks only a vohassaryte tool can harvest; every other tier refuses to drop them. */
        public static final TagKey<Block> NEEDS_VOHASSARYTE_TOOL = createTag("needs_vohassaryte_tool");
        /** Blocks the vohassaryte tier itself refuses to drop. Like netherite, the top tier refuses none. */
        public static final TagKey<Block> INCORRECT_FOR_VOHASSARYTE_TOOL = createTag("incorrect_for_vohassaryte_tool");

        private static TagKey<Block> createTag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, name));
        }
    }

    public static class EntityTypes {
        /** Hostile branch: classes that extend {@code AbstractVohasarMonster}. */
        public static final TagKey<EntityType<?>> HOSTILE_MOBS = createTag("hostile_mobs");
        /** Passive branch: classes that extend the animal or water animal bases. */
        public static final TagKey<EntityType<?>> PASSIVE_MOBS = createTag("passive_mobs");

        private static TagKey<EntityType<?>> createTag(String name) {
            return TagKey.create(Registries.ENTITY_TYPE,
                    ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, name));
        }
    }

    public static class Items {
        public static final TagKey<Item> TRANSFORMABLE_ITEMS = createTag("transformable_items");
        /** Items made of vohasarite; anvil enchantments on them cost half the levels. */
        public static final TagKey<Item> VOHASARITE_ITEMS = createTag("vohasarite_items");

        private static TagKey<Item> createTag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, name));
        }
    }
}
