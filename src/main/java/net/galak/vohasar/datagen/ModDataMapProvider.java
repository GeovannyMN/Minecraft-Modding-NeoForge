package net.galak.vohasar.datagen;

import net.galak.vohasar.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.concurrent.CompletableFuture;

public class ModDataMapProvider extends DataMapProvider {
    protected ModDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        this.builder(NeoForgeDataMaps.FURNACE_FUELS)
                .add(ModItems.VOHASAR_ASHES.getId(), new FurnaceFuel(1200), false)
                .add(ModItems.VOHASAR_CHARCOAL.getId(), new FurnaceFuel(3600), false)
                ;

        // As chances do compostor sao as mesmas da batata e da cenoura (0,65 cru, 0,85 assado), para a
        // raiz nova se comportar como a cultura da qual ela e irma. Nenhuma delas alimenta o compostor
        // do fazendeiro: no vanilla so sementes tem can_villager_compost.
        this.builder(NeoForgeDataMaps.COMPOSTABLES)
                .add(ModItems.SWEET_POTATO.getId(), new Compostable(0.65F), false)
                .add(ModItems.CASSAVA.getId(), new Compostable(0.65F), false)
                .add(ModItems.BAKED_SWEET_POTATO.getId(), new Compostable(0.85F), false)
                .add(ModItems.BAKED_CASSAVA.getId(), new Compostable(0.85F), false);
    }
}
