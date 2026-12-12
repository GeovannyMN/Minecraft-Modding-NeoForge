package net.galak.vohasar.client.model;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.entity.custom.MapinguariMob;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Mapinguari rig (unified mob plan, §6): the tank of the hostile branch, built as a hunched,
 * knuckle-walking brute. The part names match the shared humanoid rig, so idle, walk and attack come
 * from {@link HumanoidAnimations}.
 *
 * <p>Ground at y=24 like the other land rigs, and the top of the back hump at y=-8: the rig is
 * exactly 32 units, the 2.0 blocks of the hitbox, so the renderer needs no scale of its own. The
 * head sits low between the shoulders, a long muzzle and a loose jaw hang in front of a broad chest,
 * the long arms hang almost to the floor and the short legs end in broad clawed feet.</p>
 *
 * <p>A 128x128 sheet holds the fur, the mane over the hump and the shoulders, the bone (brow, fangs,
 * claws) and the two maws. The eyes also have a full-brightness mask in
 * {@code mapinguari_glow.png}, drawn by {@code MapinguariEyesLayer}.</p>
 *
 * <p>The shared idle also animates the humanoid {@code crest} bone. This rig has none, and
 * {@code KeyframeAnimations} skips bones that are absent, so no extra box is needed.</p>
 */
public class MapinguariModel<T extends MapinguariMob> extends HumanoidVohasarModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "mapinguari"), "main");

    public MapinguariModel(ModelPart root, AnimationSet animations) {
        super(root, animations);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Torso: broad chest, back hump and mane over the shoulders, plus the maw on the belly. Every
        // extra box overlaps the box it sits on by half a pixel or shares only a back-to-back plane.
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-8.0F, 6.0F, -5.0F, 16, 11, 10)
                        .texOffs(0, 0).addBox(-9.0F, 0.0F, -5.5F, 18, 10, 11)
                        .texOffs(28, 39).addBox(-7.0F, -8.0F, 0.0F, 14, 10, 5)
                        .texOffs(66, 39).addBox(-12.0F, -6.0F, -4.0F, 4, 7, 8)
                        .texOffs(90, 39).addBox(8.0F, -6.0F, -4.0F, 4, 7, 8)
                        .texOffs(96, 82).addBox(-4.0F, 12.0F, -6.0F, 8, 4, 1),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // Head: heavy brow over wide-set eyes, a long muzzle and a loose jaw that hangs below it.
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 21).addBox(-6.0F, -7.0F, -13.0F, 12, 10, 8)
                        .texOffs(0, 95).addBox(-5.5F, -9.0F, -14.5F, 11, 2, 2)
                        .texOffs(26, 82).addBox(-4.5F, -3.0F, -17.0F, 9, 5, 5)
                        .texOffs(104, 95).addBox(-4.0F, 2.0F, -16.0F, 1, 1, 1)
                        .texOffs(108, 95).addBox(3.0F, 2.0F, -16.0F, 1, 1, 1),
                PartPose.offset(0.0F, 3.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                        .texOffs(72, 82).addBox(-4.0F, 0.0F, -2.0F, 8, 3, 4)
                        .texOffs(86, 95).addBox(-3.5F, 3.0F, -0.5F, 7, 1, 2)
                        .texOffs(112, 95).addBox(-2.0F, -1.0F, -1.0F, 1, 1, 1)
                        .texOffs(116, 95).addBox(1.0F, -1.0F, -1.0F, 1, 1, 1),
                PartPose.offset(0.0F, 3.5F, -14.5F));

        // Arms hang almost to the floor: knuckle-walking, with a heavy forearm, an oversized fist and
        // three claws. The right and left arm share the same boxes, mirrored by their pivots.
        CubeListBuilder rightArm = CubeListBuilder.create()
                .texOffs(40, 21).addBox(-3.0F, -1.0F, -3.0F, 6, 12, 6)
                .texOffs(88, 21).addBox(-3.5F, 9.0F, -3.5F, 7, 9, 7)
                .texOffs(36, 69).addBox(-4.0F, 17.0F, -4.5F, 8, 4, 9)
                .texOffs(62, 95).addBox(-3.5F, 19.0F, -5.5F, 1, 3, 1)
                .texOffs(66, 95).addBox(-0.5F, 19.0F, -5.5F, 1, 3, 1)
                .texOffs(70, 95).addBox(2.5F, 19.0F, -5.5F, 1, 3, 1);
        root.addOrReplaceChild("right_arm", rightArm,
                PartPose.offset(-10.5F, 0.0F, 0.0F));

        CubeListBuilder leftArm = CubeListBuilder.create()
                .texOffs(64, 21).addBox(-3.0F, -1.0F, -3.0F, 6, 12, 6)
                .texOffs(0, 39).addBox(-3.5F, 9.0F, -3.5F, 7, 9, 7)
                .texOffs(70, 69).addBox(-4.0F, 17.0F, -4.5F, 8, 4, 9)
                .texOffs(74, 95).addBox(-3.5F, 19.0F, -5.5F, 1, 3, 1)
                .texOffs(78, 95).addBox(-0.5F, 19.0F, -5.5F, 1, 3, 1)
                .texOffs(82, 95).addBox(2.5F, 19.0F, -5.5F, 1, 3, 1);
        root.addOrReplaceChild("left_arm", leftArm,
                PartPose.offset(10.5F, 0.0F, 0.0F));

        // Legs are short and heavy; the foot is wider than the shin and the toes reach the ground.
        CubeListBuilder rightLeg = CubeListBuilder.create()
                .texOffs(0, 55).addBox(-3.5F, 0.0F, -4.0F, 7, 6, 8)
                .texOffs(60, 55).addBox(-4.0F, 4.0F, -5.0F, 8, 3, 10)
                .texOffs(26, 95).addBox(-3.5F, 6.0F, -7.0F, 1, 2, 2)
                .texOffs(32, 95).addBox(-0.5F, 6.0F, -7.0F, 1, 2, 2)
                .texOffs(38, 95).addBox(2.5F, 6.0F, -7.0F, 1, 2, 2);
        root.addOrReplaceChild("right_leg", rightLeg,
                PartPose.offset(-5.0F, 16.0F, 0.0F));

        CubeListBuilder leftLeg = CubeListBuilder.create()
                .texOffs(30, 55).addBox(-3.5F, 0.0F, -4.0F, 7, 6, 8)
                .texOffs(0, 69).addBox(-4.0F, 4.0F, -5.0F, 8, 3, 10)
                .texOffs(44, 95).addBox(-3.5F, 6.0F, -7.0F, 1, 2, 2)
                .texOffs(50, 95).addBox(-0.5F, 6.0F, -7.0F, 1, 2, 2)
                .texOffs(56, 95).addBox(2.5F, 6.0F, -7.0F, 1, 2, 2);
        root.addOrReplaceChild("left_leg", leftLeg,
                PartPose.offset(5.0F, 16.0F, 0.0F));

        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(0, 82).addBox(-2.0F, 0.0F, 0.5F, 4, 4, 9)
                        .texOffs(54, 82).addBox(-2.5F, -0.5F, 8.5F, 5, 5, 4),
                PartPose.offset(0.0F, 12.0F, 4.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
