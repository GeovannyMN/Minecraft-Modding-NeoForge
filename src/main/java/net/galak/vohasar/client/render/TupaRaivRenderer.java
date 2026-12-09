package net.galak.vohasar.client.render;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.client.model.TupaRaivAnimations;
import net.galak.vohasar.client.model.TupaRaivModel;
import net.galak.vohasar.entity.custom.TupaRaivMob;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class TupaRaivRenderer extends HumanoidVohasarRenderer<TupaRaivMob> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "textures/entity/tupa_raiv.png");

    public TupaRaivRenderer(EntityRendererProvider.Context context) {
        super(context, TEXTURE, 0.5F,
                new TupaRaivModel<>(context.bakeLayer(TupaRaivModel.LAYER_LOCATION),
                        TupaRaivAnimations.create()));
    }
}
