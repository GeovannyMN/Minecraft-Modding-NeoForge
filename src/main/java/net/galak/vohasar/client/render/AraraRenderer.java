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

    /** Feet at y=24 and top of the crown at y=2.5 in model units, so the rig is 21.5 units tall. */
    private static final float MODEL_HEIGHT_UNITS = 21.5F;
    /** Height in blocks the hitbox declares (0.7), so the model must end up the same size. */
    private static final float TARGET_HEIGHT_BLOCKS = 0.7F;
    private static final float ADULT_SCALE = TARGET_HEIGHT_BLOCKS * 16.0F / MODEL_HEIGHT_UNITS;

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

    /**
     * Same reason as the capybara: {@link MobRenderer} does not shrink babies by itself. The adult
     * scale makes the 21.5-unit rig 0.7 blocks tall. It scales about the feet — this hook runs before
     * the renderer's own -1.501 translate, so that offset is scaled with the model and never lifts it.
     */
    @Override
    protected void scale(AraraMob entity, PoseStack poseStack, float partialTick) {
        float scale = entity.getAgeScale() * ADULT_SCALE;
        if (scale != 1.0F) {
            poseStack.scale(scale, scale, scale);
        }
    }
}
