package net.galak.vohasar.client.render;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.client.model.HumanoidVohasarModel;
import net.galak.vohasar.entity.custom.CurupiraMob;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Full-brightness pass that makes the Curupira's hair read as fire. The glow sheet reuses the rig
 * UVs, so only the flames and the eyes are opaque and the rest of the model adds nothing.
 */
public class CurupiraFlameLayer extends EyesLayer<CurupiraMob, HumanoidVohasarModel<CurupiraMob>> {

    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID,
            "textures/entity/curupira_glow.png");

    public CurupiraFlameLayer(RenderLayerParent<CurupiraMob, HumanoidVohasarModel<CurupiraMob>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return RenderType.eyes(GLOW);
    }
}
