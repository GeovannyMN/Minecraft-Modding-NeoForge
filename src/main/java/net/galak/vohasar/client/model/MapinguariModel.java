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
 * Mapinguari rig (unified mob plan, §6): the tank of the hostile branch, built wide and hunched. The
 * part names match the shared humanoid rig, so idle, walk and attack come from
 * {@link HumanoidAnimations}.
 *
 * <p>Ground at y=24 like the other land rigs, so the renderer's standard 1.501 lift puts the feet on
 * the block, and the top of the head at y=-8: the rig is exactly 32 units, the 2.0 blocks of the
 * hitbox, so the renderer needs no scale of its own. A 128x128 sheet holds the fur, the back hump,
 * the mane, the claws and the broad feet.</p>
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

        // Torso: a broad chest, the back hump and the mane around the neck. Every extra box overlaps
        // the box it sits on and shares no face plane with it (ModelGeometryTest).
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.0F, 0.0F, -5.0F, 16, 14, 10)
                        .texOffs(0, 26).addBox(-6.0F, 2.0F, 4.5F, 12, 8, 3)
                        .texOffs(54, 30).addBox(-6.5F, 7.0F, -1.0F, 13, 4, 4),
                PartPose.offset(0.0F, -2.0F, 0.0F));

        // Head: long snout in front, low between the shoulders.
        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(54, 0).addBox(-5.0F, -8.0F, -6.0F, 10, 8, 9)
                        .texOffs(54, 20).addBox(-4.0F, -5.0F, -8.0F, 8, 4, 3),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // Arms are long enough to reach the floor: the mob walks knuckles down, and the fist ends in
        // three claws.
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-3.0F, 0.0F, -3.0F, 6, 18, 6)
                        .texOffs(26, 40).addBox(-3.5F, 17.0F, -4.0F, 7, 3, 8),
                PartPose.offset(-11.0F, 1.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-3.0F, 0.0F, -3.0F, 6, 18, 6)
                        .texOffs(26, 40).addBox(-3.5F, 17.0F, -4.0F, 7, 3, 8),
                PartPose.offset(11.0F, 1.0F, 0.0F));

        // Short legs end in a broad foot that reaches the ground at y=24.
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(0, 66).addBox(-3.0F, 0.0F, -3.0F, 6, 12, 6)
                        .texOffs(26, 55).addBox(-3.5F, 11.0F, -5.0F, 7, 3, 10),
                PartPose.offset(-4.0F, 10.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(0, 66).addBox(-3.0F, 0.0F, -3.0F, 6, 12, 6)
                        .texOffs(26, 55).addBox(-3.5F, 11.0F, -5.0F, 7, 3, 10),
                PartPose.offset(4.0F, 10.0F, 0.0F));

        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(60, 40).addBox(-1.5F, -1.5F, 0.0F, 3, 3, 8),
                PartPose.offset(0.0F, 10.0F, 4.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
