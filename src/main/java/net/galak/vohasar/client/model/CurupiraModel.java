package net.galak.vohasar.client.model;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.entity.custom.CurupiraMob;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Curupira rig: the agile hostile keeps the humanoid part names so idle/walk/attack stay in
 * {@link HumanoidAnimations}, but gets its own silhouette. The torso is built from a broad chest,
 * lats, pecs and a six-pack; the feet are attached behind the ankle, with the toes pointing back;
 * and the hair is a cluster of flame boxes on the {@code crest} part, lit by a separate emissive
 * sheet in the renderer.
 *
 * <p>Ground is at y=24 and the flames reach y=-12.3, so the mob is 29 units (1.81 blocks) tall up to
 * the head and 36.3 units (2.27 blocks) at the fire tips. The 128x128 sheet carries skin, the
 * leather belt and the fire; {@code curupira_glow.png} reuses the same UVs and keeps only the fire
 * and the eyes opaque.</p>
 */
public class CurupiraModel<T extends CurupiraMob> extends HumanoidVohasarModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "curupira"), "main");

    private final ModelPart crest;

    public CurupiraModel(ModelPart root, AnimationSet animations) {
        super(root, animations);
        this.crest = root.getChild("head").getChild("crest");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Torso: broad chest, narrow abdomen, lats, pecs and six ab blocks. Every extra box overlaps
        // the torso by half a pixel or shares only a back-to-back plane (ModelGeometryTest).
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(40, 2).addBox(-5.0F, 0.0F, -2.5F, 10, 7, 5)
                        .texOffs(32, 21).addBox(-3.5F, 6.0F, -2.0F, 7, 6, 4)
                        .texOffs(40, 57).addBox(-6.0F, 1.5F, -1.5F, 1, 5, 3)
                        .texOffs(50, 57).addBox(5.0F, 1.5F, -1.5F, 1, 5, 3)
                        .texOffs(110, 57).addBox(-4.5F, 1.0F, -3.1F, 4, 3, 1)
                        .texOffs(2, 68).addBox(0.5F, 1.0F, -3.1F, 4, 3, 1)
                        .texOffs(90, 68).addBox(-3.0F, 7.0F, -2.5F, 3, 1, 1)
                        .texOffs(100, 68).addBox(-3.0F, 9.0F, -2.5F, 3, 1, 1)
                        .texOffs(110, 68).addBox(-3.0F, 10.9F, -2.5F, 3, 1, 1)
                        .texOffs(2, 75).addBox(0.0F, 7.0F, -2.5F, 3, 1, 1)
                        .texOffs(12, 75).addBox(0.0F, 9.0F, -2.5F, 3, 1, 1)
                        .texOffs(22, 75).addBox(0.0F, 10.9F, -2.5F, 3, 1, 1)
                        .texOffs(72, 2).addBox(-4.5F, 11.9F, -3.0F, 9, 3, 6),
                PartPose.offset(0.0F, 2.0F, 0.0F));

        // Head: heavy brow, nose, jaw with fangs and pointed ears, all in the head cube list so the
        // look turns them together. The crest is a separate part because the animations move it.
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(2, 2).addBox(-4.5F, -8.0F, -4.5F, 9, 8, 9)
                        .texOffs(80, 57).addBox(-4.0F, -5.5F, -5.0F, 8, 2, 1)
                        .texOffs(34, 68).addBox(-1.0F, -3.5F, -5.0F, 2, 2, 1)
                        .texOffs(88, 46).addBox(-3.5F, -1.5F, -5.0F, 7, 2, 3)
                        .texOffs(14, 68).addBox(-6.0F, -4.0F, -1.0F, 2, 3, 2)
                        .texOffs(24, 68).addBox(4.0F, -4.0F, -1.0F, 2, 3, 2)
                        .texOffs(32, 75).addBox(-6.5F, -5.0F, -0.5F, 1, 2, 1)
                        .texOffs(38, 75).addBox(5.5F, -5.0F, -0.5F, 1, 2, 1),
                PartPose.offset(0.0F, 3.0F, 0.0F));
        head.addOrReplaceChild("crest", CubeListBuilder.create()
                        .texOffs(2, 21).addBox(-4.0F, -1.5F, -3.0F, 8, 2, 6)
                        .texOffs(74, 46).addBox(-1.5F, -6.5F, -1.5F, 3, 6, 3)
                        .texOffs(70, 57).addBox(-3.5F, -5.0F, -3.5F, 2, 5, 2)
                        .texOffs(110, 46).addBox(1.75F, -5.5F, 1.5F, 3, 5, 3)
                        .texOffs(100, 57).addBox(-4.5F, -4.0F, 0.5F, 2, 4, 2)
                        .texOffs(30, 57).addBox(-0.75F, -7.3F, 0.9F, 2, 7, 2)
                        .texOffs(60, 57).addBox(0.0F, -6.4F, 2.4F, 2, 6, 2),
                PartPose.offset(0.0F, -8.0F, 0.0F));

        // Arms: deltoid/bicep bulge, forearm and a broad hand with three long claws. The shoulder
        // overlaps the chest by half a unit so the seam is hidden.
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(90, 33).addBox(-2.0F, 0.0F, -2.0F, 4, 7, 4)
                        .texOffs(46, 33).addBox(-2.5F, 0.6F, -2.25F, 5, 4, 5)
                        .texOffs(2, 57).addBox(-1.5F, 6.0F, -1.5F, 3, 5, 3)
                        .texOffs(38, 46).addBox(-2.0F, 10.0F, -2.0F, 4, 3, 4)
                        .texOffs(44, 75).addBox(-1.5F, 12.5F, -2.4F, 1, 2, 1)
                        .texOffs(50, 75).addBox(-0.3F, 12.5F, -2.4F, 1, 2, 1)
                        .texOffs(56, 75).addBox(0.9F, 12.5F, -2.4F, 1, 2, 1),
                PartPose.offset(-6.5F, 3.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(108, 33).addBox(-2.0F, 0.0F, -2.0F, 4, 7, 4)
                        .texOffs(68, 33).addBox(-2.5F, 0.6F, -2.25F, 5, 4, 5)
                        .texOffs(16, 57).addBox(-1.5F, 6.0F, -1.5F, 3, 5, 3)
                        .texOffs(56, 46).addBox(-2.0F, 10.0F, -2.0F, 4, 3, 4)
                        .texOffs(62, 75).addBox(-1.5F, 12.5F, -2.4F, 1, 2, 1)
                        .texOffs(68, 75).addBox(-0.3F, 12.5F, -2.4F, 1, 2, 1)
                        .texOffs(74, 75).addBox(0.9F, 12.5F, -2.4F, 1, 2, 1),
                PartPose.offset(6.5F, 3.0F, 0.0F));

        // Legs: the shin stops just above the ground and a long foot sits at ground level, pointing
        // backwards (+Z). The three toe claws extend further back, which is the whole point of the
        // Curupira silhouette.
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(2, 33).addBox(-2.5F, 0.0F, -2.5F, 5, 5, 5)
                        .texOffs(2, 46).addBox(-2.0F, 4.0F, -2.0F, 4, 5, 4)
                        .texOffs(56, 21).addBox(-2.5F, 8.0F, -1.0F, 5, 2, 7)
                        .texOffs(42, 68).addBox(-2.4F, 8.5F, 5.0F, 1, 1, 2)
                        .texOffs(50, 68).addBox(-0.4F, 8.5F, 5.0F, 1, 1, 2)
                        .texOffs(58, 68).addBox(1.6F, 8.5F, 5.0F, 1, 1, 2),
                PartPose.offset(-3.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(24, 33).addBox(-2.5F, 0.0F, -2.5F, 5, 5, 5)
                        .texOffs(20, 46).addBox(-2.0F, 4.0F, -2.0F, 4, 5, 4)
                        .texOffs(82, 21).addBox(-2.5F, 8.0F, -1.0F, 5, 2, 7)
                        .texOffs(66, 68).addBox(-2.4F, 8.5F, 5.0F, 1, 1, 2)
                        .texOffs(74, 68).addBox(-0.4F, 8.5F, 5.0F, 1, 1, 2)
                        .texOffs(82, 68).addBox(1.6F, 8.5F, 5.0F, 1, 1, 2),
                PartPose.offset(3.0F, 14.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        // The fire keeps moving even when the idle keyframes are not playing.
        float flicker = Mth.sin(ageInTicks * 0.22F) * 0.08F + Mth.sin(ageInTicks * 0.13F + 1.7F) * 0.04F;
        this.crest.xRot += flicker;
        this.crest.zRot += Mth.cos(ageInTicks * 0.19F) * 0.05F;
        this.crest.xScale = 1.0F + Mth.sin(ageInTicks * 0.31F) * 0.03F;
        this.crest.zScale = 1.0F + Mth.cos(ageInTicks * 0.27F) * 0.03F;
    }
}
