package net.galak.vohasar.worldgen;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.worldgen.feature.VohasarPalmFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, Vohasar.MOD_ID);

    public static final DeferredHolder<Feature<?>, VohasarPalmFeature> VOHASAR_PALM =
            FEATURES.register("vohasar_palm", () -> new VohasarPalmFeature(NoneFeatureConfiguration.CODEC));

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}
