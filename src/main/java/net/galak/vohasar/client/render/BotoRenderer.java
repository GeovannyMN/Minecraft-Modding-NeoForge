package net.galak.vohasar.client.render;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.client.model.BotoAnimations;
import net.galak.vohasar.client.model.BotoModel;
import net.galak.vohasar.entity.custom.BotoMob;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BotoRenderer extends MobRenderer<BotoMob, BotoModel<BotoMob>> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "textures/entity/boto.png");

    public BotoRenderer(EntityRendererProvider.Context context) {
        super(context,
                new BotoModel<>(context.bakeLayer(BotoModel.LAYER_LOCATION), BotoAnimations.create()),
                0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(BotoMob entity) {
        return TEXTURE;
    }
}
