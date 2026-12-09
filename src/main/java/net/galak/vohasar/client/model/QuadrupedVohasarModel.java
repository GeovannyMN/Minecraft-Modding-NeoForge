package net.galak.vohasar.client.model;

import net.galak.vohasar.Vohasar;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;

/**
 * Quadruped rig shared by the passive land mobs (unified mob plan, §8.5); the capybara is the first
 * user and the golden lion tamarin will reuse it. Boxes are laid out on a 64x64 sheet, and the
 * texture paints exactly these offsets.
 *
 * <p>Motion is keyframed: the renderer passes the {@link AnimationSet} of the mob (§6) and this class
 * only decides which state plays — {@code walk} from the stride, {@code idle} when standing still,
 * {@code sit} while {@link Pose#SITTING}. The head stays procedural because it follows the entity's
 * look every tick, which no keyframe can express.</p>
 */
public class QuadrupedVohasarModel<T extends Entity> extends HierarchicalModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "quadruped"), "main");

    /** State names of the shared quadruped rig, used by every mob that reuses it. */
    public static final String IDLE_STATE = "idle";
    public static final String WALK_STATE = "walk";
    public static final String SIT_STATE = "sit";

    private static final float IDLE_SPEED_THRESHOLD = 0.05F;
    private static final float SIT_HEAD_TILT = 0.15F;

    private final ModelPart root;
    private final ModelPart head;
    private final AnimationSet animations;
    private final AnimationState idleState = new AnimationState();
    private final AnimationState sitState = new AnimationState();

    public QuadrupedVohasarModel(ModelPart root, AnimationSet animations) {
        this.root = root;
        this.head = root.getChild("head");
        this.animations = animations;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Capybara proportions: 14 units wide and 7 tall (0.875 of the 0.9 hitbox), from y=11 to
        // y=18, with the top of the head at y=10. The ground is still y=24, the unit the renderer
        // lifts by -1.501. Width fits the 0.9 hitbox; depth does not: the rig is 1.5625 blocks long.
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0F, -13.0F, -8.0F, 14, 7, 16),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Head and snout are the same part so the look turns both. The snout starts half a pixel
        // inside the head instead of on its front plane, which would flicker.
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-5.0F, -7.0F, -4.0F, 10, 7, 8)
                        .texOffs(38, 24).addBox(-3.0F, -4.0F, -6.5F, 6, 3, 3),
                PartPose.offset(0.0F, 17.0F, -8.0F));

        // Ears are children of the head so they follow its look. Each one is half a pixel inside the
        // head top: flush, the two top planes would z-fight.
        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-1.0F, -0.5F, -1.0F, 2, 1, 2),
                PartPose.offset(-3.5F, -7.0F, -2.0F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-1.0F, -0.5F, -1.0F, 2, 1, 2),
                PartPose.offset(3.5F, -7.0F, -2.0F));

        // Legs pivot at the hips and end on y=24. They sit inside the body sides (body edge x=+-7,
        // outer leg face x=+-6.5) and half a pixel inside its bottom plane (leg top y=17, body
        // bottom y=18), so no two same-facing planes share a seam.
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create()
                        .texOffs(10, 40).addBox(-1.5F, 0.0F, -1.5F, 3, 7, 3),
                PartPose.offset(-5.0F, 17.0F, 6.0F));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create()
                        .texOffs(10, 40).addBox(-1.5F, 0.0F, -1.5F, 3, 7, 3),
                PartPose.offset(5.0F, 17.0F, 6.0F));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create()
                        .texOffs(10, 40).addBox(-1.5F, 0.0F, -1.5F, 3, 7, 3),
                PartPose.offset(-5.0F, 17.0F, -6.0F));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create()
                        .texOffs(10, 40).addBox(-1.5F, 0.0F, -1.5F, 3, 7, 3),
                PartPose.offset(5.0F, 17.0F, -6.0F));

        // The tail starts half a pixel inside the body's rear plane (body back z=8, tail z=7.5).
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(24, 40).addBox(-1.0F, -1.0F, -0.5F, 2, 2, 3),
                PartPose.offset(0.0F, 16.0F, 8.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // Keyframes offset from the rest pose, so every frame starts from it.
        this.root().getAllParts().forEach(ModelPart::resetPose);

        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;

        boolean sitting = entity.getPose() == Pose.SITTING;
        int tick = (int) ageInTicks;

        if (sitting) {
            this.head.xRot -= SIT_HEAD_TILT;
            AnimationDefinition sit = this.animations.state(SIT_STATE);
            this.sitState.startIfStopped(tick);
            if (sit != null) {
                this.animate(this.sitState, sit, ageInTicks);
            }
            return;
        }

        this.sitState.stop();

        AnimationDefinition walk = this.animations.state(WALK_STATE);
        if (walk != null) {
            this.animateWalk(walk, limbSwing, limbSwingAmount, 1.0F, 1.0F);
        }

        boolean idling = limbSwingAmount < IDLE_SPEED_THRESHOLD;
        AnimationDefinition idle = this.animations.state(IDLE_STATE);
        this.idleState.animateWhen(idling, tick);
        if (idling && idle != null) {
            this.animate(this.idleState, idle, ageInTicks);
        }
    }
}
