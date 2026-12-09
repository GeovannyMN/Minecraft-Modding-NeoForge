package net.galak.vohasar.client.model;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.entity.custom.BotoMob;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.core.BlockPos;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;

/**
 * Boto rig (unified mob plan, §8.5): a river dolphin with body, long snout, fluke and three fins on a
 * 64x64 sheet. The body spans y = 8 to 16, so the rig is half a block tall and matches the hitbox
 * without a renderer scale. The head keeps the look procedural; the body pitch follows the entity, so
 * a dive reads as a dive. Three states: {@code swim}, {@code surface} and {@code jump}.
 */
public class BotoModel<T extends BotoMob> extends HierarchicalModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "boto"), "main");

    public static final String SWIM_STATE = "swim";
    public static final String SURFACE_STATE = "surface";
    public static final String JUMP_STATE = "jump";

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final AnimationSet animations;
    private final AnimationState state = new AnimationState();
    private String currentState = "";

    public BotoModel(ModelPart root, AnimationSet animations) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.animations = animations;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -8.0F, -9.0F, 10, 8, 18),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        // Head and snout share one part so the look turns both; the snout starts inside the head by
        // half a pixel so the two front planes never sit on each other.
        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-4.0F, -2.5F, -5.0F, 8, 6, 5)
                        .texOffs(28, 28).addBox(-1.5F, -1.5F, -10.5F, 3, 3, 6),
                PartPose.offset(0.0F, 11.0F, -8.0F));

        // The fluke and the fins start half a pixel inside the body for the same reason.
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(0, 44).addBox(-4.0F, -1.0F, 0.0F, 8, 2, 5),
                PartPose.offset(0.0F, 13.0F, 8.5F));
        root.addOrReplaceChild("right_fin", CubeListBuilder.create()
                        .texOffs(28, 44).addBox(-2.0F, -1.0F, -2.0F, 2, 2, 4),
                PartPose.offset(-4.5F, 13.0F, -3.0F));
        root.addOrReplaceChild("left_fin", CubeListBuilder.create()
                        .texOffs(40, 44).addBox(0.0F, -1.0F, -2.0F, 2, 2, 4),
                PartPose.offset(4.5F, 13.0F, -3.0F));
        root.addOrReplaceChild("dorsal", CubeListBuilder.create()
                        .texOffs(28, 52).addBox(-1.0F, -3.0F, -2.0F, 2, 3, 4),
                PartPose.offset(0.0F, 8.5F, 1.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.body.xRot = entity.getXRot() * Mth.DEG_TO_RAD;

        boolean eyesUnderWater = entity.level().getFluidState(
                BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ()))
                .is(FluidTags.WATER);
        // The entity opens the leap flag on the jump impulse and closes it on landing. Feet alone
        // would not do: the rise to breathe also lifts the body out of the top water block.
        String wanted = entity.isLeaping() ? JUMP_STATE : eyesUnderWater ? SWIM_STATE : SURFACE_STATE;
        if (!wanted.equals(this.currentState)) {
            this.currentState = wanted;
            this.state.stop();
        }
        this.state.startIfStopped((int) ageInTicks);
        AnimationDefinition definition = this.animations.state(wanted);
        if (definition != null) {
            this.animate(this.state, definition, ageInTicks);
        }
    }
}
