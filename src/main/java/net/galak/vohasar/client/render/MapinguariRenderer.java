package net.galak.vohasar.client.render;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.client.model.HumanoidAnimations;
import net.galak.vohasar.client.model.MapinguariModel;
import net.galak.vohasar.entity.custom.MapinguariMob;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class MapinguariRenderer extends HumanoidVohasarRenderer<MapinguariMob> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "textures/entity/mapinguari.png");

    public MapinguariRenderer(EntityRendererProvider.Context context) {
        super(context, TEXTURE, 0.9F,
                new MapinguariModel<>(context.bakeLayer(MapinguariModel.LAYER_LOCATION),
                        HumanoidAnimations.create()));
        this.addLayer(new MapinguariEyesLayer(this));
    }
}
