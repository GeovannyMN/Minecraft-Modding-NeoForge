package net.galak.vohasar.datagen;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.item.ModItems;
import net.galak.vohasar.loot.AddLootModifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.concurrent.CompletableFuture;

public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Vohasar.MOD_ID);
    }

    @Override
    protected void start() {
        this.add("vohasar_charcoal_to_coal_ore",
                new AddLootModifier(new LootItemCondition[]{
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(Blocks.COAL_ORE).build(),
                        LootItemRandomChanceCondition.randomChance(0.25f).build()
                }, ModItems.VOHASAR_CHARCOAL.get()));

        this.add("vohasar_ashes_to_coal_block",
                new AddLootModifier(new LootItemCondition[]{
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(Blocks.COAL_BLOCK).build(),
                        LootItemRandomChanceCondition.randomChance(0.75f).build()
                }, ModItems.VOHASAR_ASHES.get()));

        this.add("vohasarite_from_jungle_temple",
                new AddLootModifier(new LootItemCondition[]{
                        new LootTableIdCondition.Builder(ResourceLocation.withDefaultNamespace("chests/jungle_temple")).build()
                }, ModItems.VOHASARITE.get()));

        // The five village house chests are the village tables that also hold food (bread, potatoes,
        // wheat, sweet berries). One chest in four holds a small bunch of a fruit or of a crop root,
        // which is the only survival source of the two new crops.
        this.add("acai_from_village_houses",
                new AddLootModifier(villageHouseFind(), ModItems.ACAI.get(),
                        UniformGenerator.between(1.0F, 2.0F)));
        this.add("guarana_from_village_houses",
                new AddLootModifier(villageHouseFind(), ModItems.GUARANA.get(),
                        UniformGenerator.between(1.0F, 2.0F)));
        this.add("sweet_potato_from_village_houses",
                new AddLootModifier(villageHouseFind(), ModItems.SWEET_POTATO.get(),
                        UniformGenerator.between(1.0F, 2.0F)));
        this.add("cassava_from_village_houses",
                new AddLootModifier(villageHouseFind(), ModItems.CASSAVA.get(),
                        UniformGenerator.between(1.0F, 2.0F)));
    }

    /** A 25% find in any of the five village house chests, shared by the fruit and the new crops. */
    private static LootItemCondition[] villageHouseFind() {
        return new LootItemCondition[]{
                AnyOfCondition.anyOf(
                        villageHouse("plains"), villageHouse("desert"), villageHouse("savanna"),
                        villageHouse("snowy"), villageHouse("taiga")).build(),
                LootItemRandomChanceCondition.randomChance(0.25F).build()
        };
    }

    private static LootItemCondition.Builder villageHouse(String house) {
        return new LootTableIdCondition.Builder(
                ResourceLocation.withDefaultNamespace("chests/village/village_" + house + "_house"));
    }
}
