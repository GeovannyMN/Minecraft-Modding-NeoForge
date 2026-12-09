package net.galak.vohasar.client.render;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.client.model.CurupiraModel;
import net.galak.vohasar.client.model.HumanoidAnimations;
import net.galak.vohasar.entity.custom.CurupiraMob;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class CurupiraRenderer extends HumanoidVohasarRenderer<CurupiraMob> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "textures/entity/curupira.png");

    public CurupiraRenderer(EntityRendererProvider.Context context) {
        super(context, TEXTURE, 0.5F,
                new CurupiraModel<>(context.bakeLayer(CurupiraModel.LAYER_LOCATION),
                        HumanoidAnimations.create()));
        this.addLayer(new CurupiraFlameLayer(this));
    }
}
