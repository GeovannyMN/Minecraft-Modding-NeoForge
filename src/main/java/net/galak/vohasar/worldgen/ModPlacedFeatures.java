package net.galak.vohasar.worldgen;

import net.galak.vohasar.Vohasar;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;

public class ModPlacedFeatures {
    public static final ResourceKey<PlacedFeature> VOHASAR_PALM = ResourceKey.create(Registries.PLACED_FEATURE,
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "vohasar_palm"));

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        // Sem modificadores de posicionamento: a posição vem da muda (TreeGrower), não da geração de mundo.
        context.register(VOHASAR_PALM, new PlacedFeature(configured.getOrThrow(ModConfiguredFeatures.VOHASAR_PALM),
                List.of()));
    }
}
