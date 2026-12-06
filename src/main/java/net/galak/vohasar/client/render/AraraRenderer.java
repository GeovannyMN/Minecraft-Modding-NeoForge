package net.galak.vohasar.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.galak.vohasar.Vohasar;
import net.galak.vohasar.client.model.AraraAnimations;
import net.galak.vohasar.client.model.AraraModel;
import net.galak.vohasar.entity.custom.AraraMob;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class AraraRenderer extends MobRenderer<AraraMob, AraraModel<AraraMob>> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "textures/entity/arara.png");

    public AraraRenderer(EntityRendererProvider.Context context) {
        super(context,
                new AraraModel<>(context.bakeLayer(AraraModel.LAYER_LOCATION),
                        AraraAnimations.create()),
                0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(AraraMob entity) {
        return TEXTURE;
    }

    /** Same reason as the capybara: {@link MobRenderer} does not shrink babies by itself. */
    @Override
    protected void scale(AraraMob entity, PoseStack poseStack, float partialTick) {
        float ageScale = entity.getAgeScale();
        if (ageScale != 1.0F) {
            poseStack.scale(ageScale, ageScale, ageScale);
        }
    }
}
