package net.galak.vohasar;

import net.galak.vohasar.armor.ModArmorMaterials;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.client.BlinkWandHud;
import net.galak.vohasar.component.ModDataComponents;
import net.galak.vohasar.enchantment.ModEnchantmentEffects;
import net.galak.vohasar.enchantment.ModEnchantments;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.item.ModCreativeModeTabs;
import net.galak.vohasar.item.ModItems;
import net.galak.vohasar.loot.ModLootModifiers;
import net.galak.vohasar.particle.ModParticles;
import net.galak.vohasar.particle.VohasarParticles;
import net.galak.vohasar.worldgen.ModFeatures;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Vohasar.MOD_ID)
public class Vohasar {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "vohasarpro";
    // Directly reference a slf4j logger

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public Vohasar(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (Vohasar) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        ModCreativeModeTabs.register(modEventBus);

        ModArmorMaterials.register(modEventBus);

        ModItems.register(modEventBus);

        ModDataComponents.register(modEventBus);

        ModBlocks.register(modEventBus);

        ModParticles.register(modEventBus);

        ModLootModifiers.register(modEventBus);

        ModEnchantmentEffects.register(modEventBus);

        ModFeatures.register(modEventBus);

        ModEntities.register(modEventBus);
        modEventBus.addListener(ModEntities::registerAttributes);
        modEventBus.addListener(ModEntities::registerSpawnPlacements);

        // Register the item to a creative tab  
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
    }


    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {

    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    @SuppressWarnings("removal")
    @EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents{
        @SubscribeEvent
        public static void registerParticleFactories(RegisterParticleProvidersEvent event){
            event.registerSpriteSet(ModParticles.VOHASAR_PARTICLES.get(), VohasarParticles.Provider::new);
        }

        @SubscribeEvent
        public static void registerGuiLayers(RegisterGuiLayersEvent event){
            event.registerAbove(VanillaGuiLayers.EXPERIENCE_LEVEL,
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, "blink_wand_charges"),
                    BlinkWandHud::render);
        }
    }

}
