package net.galak.vohasar.client.model;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.entity.custom.TupaRaivMob;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Tupã-Raiv rig, split from the shared humanoid so the thunder god can look heavier and more
 * threatening than the Curupira. The part names match the humanoid rig: idle and walk come from
 * {@link HumanoidAnimations}, and the two-arm slam is the Tupã's own
 * {@link TupaRaivAnimations}.
 *
 * <p>Top of the head at y=-6 and ground at y=24, so the rig is 30 units (1.875 blocks) tall against
 * the 1.8-block hitbox. A 128x128 sheet holds the extra armour, horns, claws and feet.</p>
 */
public class TupaRaivModel<T extends TupaRaivMob> extends HumanoidVohasarModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "tupa_raiv"), "main");

    public TupaRaivModel(ModelPart root, AnimationSet animations) {
        super(root, animations);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Torso and armour. Every extra box overlaps the part it sits on by half a pixel or shares
        // only a back-to-back plane, so no two same-facing planes meet (ModelGeometryTest).
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.0F, 10, 12, 6)
                        .texOffs(0, 20).addBox(-4.5F, 4.0F, -4.5F, 9, 6, 2)
                        .texOffs(24, 20).addBox(-4.0F, 0.0F, -4.0F, 8, 4, 1)
                        .texOffs(44, 20).addBox(4.0F, 2.0F, -3.5F, 4, 3, 7)
                        .texOffs(44, 20).addBox(-8.0F, 2.0F, -3.5F, 4, 3, 7)
                        .texOffs(68, 20).addBox(5.0F, 0.5F, -1.0F, 2, 2, 2)
                        .texOffs(68, 20).addBox(-7.0F, 0.5F, -1.0F, 2, 2, 2),
                PartPose.offset(0.0F, 2.0F, 0.0F));

        // Head: wide enough to sit over the torso without sharing its x planes. Brow, jaw, fangs,
        // horns and the golden crest are all children of the head so the look turns them together.
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(34, 0).addBox(-5.5F, -9.0F, -4.5F, 11, 9, 9)
                        .texOffs(78, 20).addBox(-5.0F, -8.0F, -5.5F, 10, 2, 1)
                        .texOffs(102, 20).addBox(-4.0F, -3.0F, -7.0F, 8, 2, 5)
                        .texOffs(0, 30).addBox(-2.5F, -1.0F, -6.5F, 1, 2, 1)
                        .texOffs(0, 30).addBox(1.5F, -1.0F, -6.5F, 1, 2, 1)
                        .texOffs(6, 30).addBox(4.0F, -11.0F, -2.0F, 2, 3, 3)
                        .texOffs(6, 30).addBox(-6.0F, -11.0F, -2.0F, 2, 3, 3),
                PartPose.offset(0.0F, 3.0F, 0.0F));
        head.addOrReplaceChild("crest", CubeListBuilder.create()
                        .texOffs(18, 30).addBox(-1.0F, -2.5F, 0.0F, 2, 5, 2),
                PartPose.offset(0.0F, -3.0F, 4.0F));

        // Arms end in a fist and three claws; the whole limb rotates from the shoulder.
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-2.0F, 0.0F, -2.0F, 4, 10, 4)
                        .texOffs(28, 30).addBox(-2.0F, 10.0F, -2.0F, 4, 3, 4)
                        .texOffs(46, 30).addBox(-1.5F, 13.0F, -3.0F, 1, 2, 1)
                        .texOffs(46, 30).addBox(-0.5F, 13.0F, -3.0F, 1, 2, 1)
                        .texOffs(46, 30).addBox(0.5F, 13.0F, -3.0F, 1, 2, 1),
                PartPose.offset(-6.5F, 3.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-2.0F, 0.0F, -2.0F, 4, 10, 4)
                        .texOffs(28, 30).addBox(-2.0F, 10.0F, -2.0F, 4, 3, 4)
                        .texOffs(46, 30).addBox(-1.5F, 13.0F, -3.0F, 1, 2, 1)
                        .texOffs(46, 30).addBox(-0.5F, 13.0F, -3.0F, 1, 2, 1)
                        .texOffs(46, 30).addBox(0.5F, 13.0F, -3.0F, 1, 2, 1),
                PartPose.offset(6.5F, 3.0F, 0.0F));

        // Legs are a shin plus a broad foot that reaches the ground; the foot is wider than the shin
        // so the two never share an x plane.
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-2.0F, 0.0F, -2.5F, 4, 9, 5)
                        .texOffs(52, 30).addBox(-3.0F, 8.0F, -4.0F, 6, 2, 6),
                PartPose.offset(-3.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-2.0F, 0.0F, -2.5F, 4, 9, 5)
                        .texOffs(52, 30).addBox(-3.0F, 8.0F, -4.0F, 6, 2, 6),
                PartPose.offset(3.0F, 14.0F, 0.0F));

        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(78, 30).addBox(-1.5F, -1.5F, -0.5F, 3, 3, 8),
                PartPose.offset(0.0F, 13.0F, 3.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
