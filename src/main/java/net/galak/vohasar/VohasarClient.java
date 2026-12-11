package net.galak.vohasar;

import net.galak.vohasar.client.model.AraraModel;
import net.galak.vohasar.client.model.BotoModel;
import net.galak.vohasar.client.model.CurupiraModel;
import net.galak.vohasar.client.model.HumanoidVohasarModel;
import net.galak.vohasar.client.model.MapinguariModel;
import net.galak.vohasar.client.model.QuadrupedVohasarModel;
import net.galak.vohasar.client.model.TupaRaivModel;
import net.galak.vohasar.client.render.AraraRenderer;
import net.galak.vohasar.client.render.BotoRenderer;
import net.galak.vohasar.client.render.CapivaraRenderer;
import net.galak.vohasar.client.render.CurupiraRenderer;
import net.galak.vohasar.client.render.MapinguariRenderer;
import net.galak.vohasar.client.render.TupaRaivRenderer;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.item.ModItems;
import net.galak.vohasar.item.custom.BlinkWandItem;
import net.galak.vohasar.item.custom.ChiselItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = Vohasar.MOD_ID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = Vohasar.MOD_ID, value = Dist.CLIENT)
public class VohasarClient {
    public VohasarClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(QuadrupedVohasarModel.LAYER_LOCATION,
                QuadrupedVohasarModel::createBodyLayer);
        event.registerLayerDefinition(HumanoidVohasarModel.LAYER_LOCATION,
                HumanoidVohasarModel::createBodyLayer);
        event.registerLayerDefinition(CurupiraModel.LAYER_LOCATION, CurupiraModel::createBodyLayer);
        event.registerLayerDefinition(TupaRaivModel.LAYER_LOCATION, TupaRaivModel::createBodyLayer);
        event.registerLayerDefinition(AraraModel.LAYER_LOCATION, AraraModel::createBodyLayer);
        event.registerLayerDefinition(BotoModel.LAYER_LOCATION, BotoModel::createBodyLayer);
        event.registerLayerDefinition(MapinguariModel.LAYER_LOCATION, MapinguariModel::createBodyLayer);
    }

    @SubscribeEvent
    static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CAPIVARA.get(), CapivaraRenderer::new);
        event.registerEntityRenderer(ModEntities.TUPA_RAIV.get(), TupaRaivRenderer::new);
        event.registerEntityRenderer(ModEntities.CURUPIRA.get(), CurupiraRenderer::new);
        event.registerEntityRenderer(ModEntities.ARARA.get(), AraraRenderer::new);
        event.registerEntityRenderer(ModEntities.BOTO.get(), BotoRenderer::new);
        event.registerEntityRenderer(ModEntities.MAPINGUARI.get(), MapinguariRenderer::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Swaps the chisel sprite for the worn one once its durability runs low.
        event.enqueueWork(() -> ItemProperties.register(ModItems.CHISEL.get(), ChiselItem.WORN_MODEL_PREDICATE,
                (stack, level, entity, seed) -> ChiselItem.isWorn(stack) ? 1.0F : 0.0F));
        // Flips the wand between its two dash sprites while the dash runs.
        event.enqueueWork(() -> ItemProperties.register(ModItems.BLINK_WAND.get(),
                BlinkWandItem.DASH_FRAME_PREDICATE,
                (stack, level, entity, seed) -> BlinkWandItem.dashFrame(stack,
                        level == null ? 0L : level.getGameTime())));
    }
}
