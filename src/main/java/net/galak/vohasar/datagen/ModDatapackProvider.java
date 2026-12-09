package net.galak.vohasar.datagen;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.enchantment.ModEnchantments;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.worldgen.ModConfiguredFeatures;
import net.galak.vohasar.worldgen.ModPlacedFeatures;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ModDatapackProvider extends DatapackBuiltinEntriesProvider {
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.ENCHANTMENT, ModEnchantments::bootstrap)
            .add(Registries.CONFIGURED_FEATURE, ModConfiguredFeatures::bootstrap)
            .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModDatapackProvider::bootstrapBiomeModifiers);

    public ModDatapackProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(Vohasar.MOD_ID));
    }

    /**
     * Natural spawns of the passive branch (§7.2): the capybara along rivers and the arara in the
     * jungle. 1.21.1 has no {@code minecraft:is_swamp} tag, so the river tag is the only one available
     * for the herd.
     */
    private static void bootstrapBiomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderSet.Named<Biome> rivers = context.lookup(Registries.BIOME).getOrThrow(BiomeTags.IS_RIVER);
        context.register(
                ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                        ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "spawn_capivara")),
                BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(rivers,
                        new MobSpawnSettings.SpawnerData(ModEntities.CAPIVARA.get(), 10, 3, 5)));

        context.register(
                ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                        ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "spawn_boto")),
                BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(rivers,
                        new MobSpawnSettings.SpawnerData(ModEntities.BOTO.get(), 8, 1, 2)));

        HolderSet.Named<Biome> jungles = context.lookup(Registries.BIOME).getOrThrow(BiomeTags.IS_JUNGLE);
        context.register(
                ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                        ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "spawn_arara")),
                BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(jungles,
                        new MobSpawnSettings.SpawnerData(ModEntities.ARARA.get(), 8, 1, 3)));
    }
}
