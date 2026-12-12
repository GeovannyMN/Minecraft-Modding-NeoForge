package net.galak.vohasar.client.render;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.client.model.HumanoidVohasarModel;
import net.galak.vohasar.entity.custom.MapinguariMob;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Full-brightness pass over the Mapinguari's eyes. The glow sheet reuses the rig UVs, so only the
 * amber eye pixels are opaque and the rest of the body adds nothing.
 */
public class MapinguariEyesLayer extends EyesLayer<MapinguariMob, HumanoidVohasarModel<MapinguariMob>> {

    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID,
            "textures/entity/mapinguari_glow.png");

    public MapinguariEyesLayer(RenderLayerParent<MapinguariMob, HumanoidVohasarModel<MapinguariMob>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return RenderType.eyes(GLOW);
    }
}
