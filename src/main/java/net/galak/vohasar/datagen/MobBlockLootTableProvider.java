package net.galak.vohasar.datagen;

import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Set;

public class MobBlockLootTableProvider extends BlockLootSubProvider {
    protected MobBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.VOHASARITE_BLOCK.get());
        dropSelf(ModBlocks.MAGICAL_BLOCK.get());
        dropSelf(ModBlocks.RAW_VOHASARITE_BLOCK.get());

        dropSelf(ModBlocks.VOHASARITE_STAIR.get());

        add(ModBlocks.VOHASARITE_SLAB.get(),
                block -> createSlabItemTable(ModBlocks.VOHASARITE_SLAB.get()));

        dropSelf(ModBlocks.VOHASARITE_PRESSURE_PLATE.get());
        dropSelf(ModBlocks.VOHASARITE_BUTTON.get());

        dropSelf(ModBlocks.VOHASARITE_FENCE.get());
        dropSelf(ModBlocks.VOHASARITE_FENCE_GATE.get());
        dropSelf(ModBlocks.VOHASARITE_WALL.get());
        dropSelf(ModBlocks.VOHASARITE_TRAPDOOR.get());

        add(ModBlocks.VOHASARITE_ORE.get(),
                block -> createOreDrop(ModBlocks.VOHASARITE_ORE.get(),
                        ModItems.RAW_VOHASARITE.get()));

        add(ModBlocks.VOHASARITE_DOOR.get()
        , block -> createDoorTable(ModBlocks.VOHASARITE_DOOR.get()));

        add(ModBlocks.VOHASARITE_DEEPSLATE_ORE.get(),
                block -> createMultipleOreDrop(ModBlocks.VOHASARITE_DEEPSLATE_ORE.get(),
                        ModItems.RAW_VOHASARITE.get(), 3, 6));

        add(ModBlocks.VOHASARITE_NETHER_ORE.get(),
                block -> createMultipleOreDrop(ModBlocks.VOHASARITE_NETHER_ORE.get(),
                        ModItems.RAW_VOHASARITE.get(), 5, 9));

        add(ModBlocks.VOHASARITE_END_ORE.get(),
                block -> createMultipleOreDrop(ModBlocks.VOHASARITE_END_ORE.get(),
                        ModItems.RAW_VOHASARITE.get(), 8, 12));

        dropSelf(ModBlocks.VOHASARITE_LAMP.get());

        dropSelf(ModBlocks.VOHASAR_LOG.get());
        dropSelf(ModBlocks.STRIPPED_VOHASAR_LOG.get());
        dropSelf(ModBlocks.VOHASAR_PLANKS.get());
        dropSelf(ModBlocks.VOHASAR_SAPLING.get());

        add(ModBlocks.SWEET_POTATOES.get(),
                block -> createRootCropDrops(block, ModItems.SWEET_POTATO.get()));
        add(ModBlocks.CASSAVAS.get(),
                block -> createRootCropDrops(block, ModItems.CASSAVA.get()));

        add(ModBlocks.VOHASAR_LEAVES.get(),
                block -> createLeavesDrops(block, ModBlocks.VOHASAR_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
    }

    /**
     * The vanilla carrot/potato loot with a heavier mature harvest: one root at any age, then two plus the
     * vanilla binomial bonus (0.5714286, three extra rounds) once mature. A mature plant averages
     * 1 + 2 + 3 * 4/7 = 4.71 roots against vanilla's 3.71, about a quarter more, and it gives 3 to 6 where
     * vanilla gives 2 to 5. Every quantity is a whole number; no fractional item count enters the table.
     */
    protected LootTable.Builder createRootCropDrops(Block block, Item item){
        HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        LootItemCondition.Builder mature = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, 7));

        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add((LootPoolEntryContainer.Builder<?>) this.applyExplosionDecay(item,
                                LootItem.lootTableItem(item))))
                .withPool(LootPool.lootPool().when(mature)
                        .add((LootPoolEntryContainer.Builder<?>) this.applyExplosionDecay(item,
                                LootItem.lootTableItem(item)
                                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F)))
                                        .apply(ApplyBonusCount.addBonusBinomialDistributionCount(
                                                registryLookup.getOrThrow(Enchantments.FORTUNE), 0.5714286F, 3)))));
    }

    protected LootTable.Builder createMultipleOreDrop(Block block, Item item, float minDrops, float maxDrops){
        HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);

        return this.createSilkTouchDispatchTable(block,
                this.applyExplosionDecay(block, LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(minDrops, maxDrops)))
                        .apply(ApplyBonusCount.addOreBonusCount(registryLookup.getOrThrow(Enchantments.FORTUNE)))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
