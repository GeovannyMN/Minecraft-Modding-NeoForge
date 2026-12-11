package net.galak.vohasar.datagen;

import java.util.stream.Stream;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/**
 * Entity loot tables of the Vohasar mobs (unified mob plan, §7.3).
 *
 * <p>{@code getKnownEntityTypes()} is overridden on purpose: the vanilla default is every entity of
 * the game, and the provider throws for each known type without a table. With the mob list as the
 * known set, a new mob fails {@code runData} until its table is declared here instead of demanding
 * tables for all of vanilla.</p>
 */
public class ModEntityLootTableProvider extends EntityLootSubProvider {

    public ModEntityLootTableProvider(HolderLookup.Provider registries) {
        // allFlags(), not FeatureFlagSet.of(): the provider skips entities the flag set does not
        // enable and then rejects the tables it generated for them.
        super(FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    public void generate() {
        // The capybara trades instead of dropping (§4.3); the empty table still counts as declared.
        this.add(ModEntities.CAPIVARA.get(), LootTable.lootTable());
        // Hostile drop closed in phase 2 (§11): zero to two vohasarite per kill.
        this.add(ModEntities.TUPA_RAIV.get(), hostileDrop());
        this.add(ModEntities.CURUPIRA.get(), hostileDrop());
        this.add(ModEntities.MAPINGUARI.get(), hostileDrop());
                // Arara drops its feathers (§5).
        this.add(ModEntities.ARARA.get(), featherDrop());
        // The boto drops nothing, only XP (§5); the empty table still counts as declared.
        this.add(ModEntities.BOTO.get(), LootTable.lootTable());
    }

    /** One to three feathers per bird (unified mob plan, §5). */
    private static LootTable.Builder featherDrop() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(1.0F, 3.0F))
                        .add(LootItem.lootTableItem(Items.FEATHER)));
    }

    /** A builder per call: each {@code add} builds its own table. */
    private static LootTable.Builder hostileDrop() {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(0.0F, 2.0F))
                        .add(LootItem.lootTableItem(ModItems.VOHASARITE.get())));
    }

    @Override
    protected Stream<EntityType<?>> getKnownEntityTypes() {
        return ModEntities.all().stream().map(entry -> (EntityType<?>) entry.type().get());
    }
}
