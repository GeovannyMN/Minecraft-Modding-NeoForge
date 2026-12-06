package net.galak.vohasar.datagen;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.item.ModItems;
import net.galak.vohasar.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                              CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper fileHelper) {
        super(output, lookupProvider, blockTags, Vohasar.MOD_ID, fileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(ModTags.Items.VOHASARITE_ITEMS)
                .add(ModItems.VOHASARITE.get())
                .add(ModItems.RAW_VOHASARITE.get())
                .add(ModItems.VOHASSARYTE_HELMET.get())
                .add(ModItems.VOHASSARYTE_CHESTPLATE.get())
                .add(ModItems.VOHASSARYTE_LEGGINGS.get())
                .add(ModItems.VOHASSARYTE_BOOTS.get())
                .add(ModItems.VOHASSARYTE_PICKAXE.get())
                .add(ModItems.VOHASSARYTE_AXE.get())
                .add(ModItems.VOHASSARYTE_SHOVEL.get())
                .add(ModItems.VOHASSARYTE_SWORD.get())
                .add(ModItems.VOHASSARYTE_HOE.get());

        this.tag(ItemTags.TRIMMABLE_ARMOR)
                .add(ModItems.VOHASSARYTE_HELMET.get())
                .add(ModItems.VOHASSARYTE_CHESTPLATE.get())
                .add(ModItems.VOHASSARYTE_LEGGINGS.get())
                .add(ModItems.VOHASSARYTE_BOOTS.get());

        this.tag(ItemTags.ARMOR_ENCHANTABLE)
                .add(ModItems.VOHASSARYTE_HELMET.get())
                .add(ModItems.VOHASSARYTE_CHESTPLATE.get())
                .add(ModItems.VOHASSARYTE_LEGGINGS.get())
                .add(ModItems.VOHASSARYTE_BOOTS.get());

        this.tag(ItemTags.HEAD_ARMOR_ENCHANTABLE)
                .add(ModItems.VOHASSARYTE_HELMET.get());

        this.tag(ItemTags.CHEST_ARMOR_ENCHANTABLE)
                .add(ModItems.VOHASSARYTE_CHESTPLATE.get());

        this.tag(ItemTags.LEG_ARMOR_ENCHANTABLE)
                .add(ModItems.VOHASSARYTE_LEGGINGS.get());

        copy(BlockTags.LOGS, ItemTags.LOGS);
        copy(BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN);
        copy(BlockTags.PLANKS, ItemTags.PLANKS);
        copy(BlockTags.LEAVES, ItemTags.LEAVES);
        copy(BlockTags.SAPLINGS, ItemTags.SAPLINGS);

        this.tag(ItemTags.FOOT_ARMOR_ENCHANTABLE)
                .add(ModItems.VOHASSARYTE_BOOTS.get());

        // minecraft:pickaxes is what every other vanilla pickaxe tag is built on: enchantable/mining,
        // mining_loot, durability, vanishing, breaks_decorated_pots and c:enchantables all reach the
        // item through it. cluster_max_harvestables and c:tools/mining_tool list the vanilla pickaxes
        // one by one instead, so they need the entry here.
        this.tag(ItemTags.PICKAXES)
                .add(ModItems.VOHASSARYTE_PICKAXE.get());

        this.tag(ItemTags.CLUSTER_MAX_HARVESTABLES)
                .add(ModItems.VOHASSARYTE_PICKAXE.get());

        this.tag(Tags.Items.MINING_TOOL_TOOLS)
                .add(ModItems.VOHASSARYTE_PICKAXE.get());

        // The axe, the shovel and the sword follow the same split: the type tag carries every other
        // vanilla tag, and only the tags that list items one by one need an explicit entry
        // (c:tools/melee_weapon for the axe and the sword).
        this.tag(ItemTags.AXES)
                .add(ModItems.VOHASSARYTE_AXE.get());

        this.tag(ItemTags.SHOVELS)
                .add(ModItems.VOHASSARYTE_SHOVEL.get());

        this.tag(ItemTags.SWORDS)
                .add(ModItems.VOHASSARYTE_SWORD.get());

        this.tag(Tags.Items.MELEE_WEAPON_TOOLS)
                .add(ModItems.VOHASSARYTE_AXE.get())
                .add(ModItems.VOHASSARYTE_SWORD.get());

        // The hoe is the same story: minecraft:hoes carries every other vanilla tag (enchantable/mining,
        // mining_loot, durability, vanishing, breaks_decorated_pots, c:enchantables, c:tools) and no
        // other tag lists hoes one by one.
        this.tag(ItemTags.HOES)
                .add(ModItems.VOHASSARYTE_HOE.get());

        // A raiz crua e a propria semente: sem esta tag o fazendeiro da vila nunca planta as duas
        // culturas novas, mesmo elas sendo CropBlock como a batata.
        this.tag(ItemTags.VILLAGER_PLANTABLE_SEEDS)
                .add(ModItems.SWEET_POTATO.get())
                .add(ModItems.CASSAVA.get());

        // As duas raizes alimentam os quatro animais de fazenda do vanilla. E o mesmo caminho que a
        // cenoura e a batata ja fazem no #minecraft:pig_food: sem a tag o animal nao entra em amor.
        this.tag(ItemTags.PIG_FOOD)
                .add(ModItems.SWEET_POTATO.get())
                .add(ModItems.CASSAVA.get());

        this.tag(ItemTags.CHICKEN_FOOD)
                .add(ModItems.SWEET_POTATO.get())
                .add(ModItems.CASSAVA.get());

        this.tag(ItemTags.RABBIT_FOOD)
                .add(ModItems.SWEET_POTATO.get())
                .add(ModItems.CASSAVA.get());

        this.tag(ItemTags.COW_FOOD)
                .add(ModItems.SWEET_POTATO.get())
                .add(ModItems.CASSAVA.get());
    }
}
