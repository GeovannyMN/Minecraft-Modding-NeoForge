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

        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -12.0F, -8.0F, 10, 8, 16),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Ears are children of the head so they follow its look. Each one is half a pixel out of the
        // head and half a pixel up: flush at x = +-4 and y = 21 they shared both head planes and
        // flickered, and the ear had no face outside the head at all.
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-4.0F, -8.0F, -8.0F, 8, 8, 8),
                PartPose.offset(0.0F, 21.0F, -7.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.0F, -3.0F, -1.0F, 2, 3, 2),
                PartPose.offset(-3.5F, -0.5F, -4.0F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1.0F, -3.0F, -1.0F, 2, 3, 2),
                PartPose.offset(3.5F, -0.5F, -4.0F));

        // Legs pivot at the hips, so walking swings the foot. They sit half a pixel in from the body
        // side: at x = +-3.5 the outer face landed exactly on the body plane (x = +-5) and the two
        // faces z-fought along the seam, which flickers while the mob walks.
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create()
                        .texOffs(40, 28).addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3),
                PartPose.offset(-3.0F, 18.0F, 5.0F));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create()
                        .texOffs(40, 28).addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3),
                PartPose.offset(3.0F, 18.0F, 5.0F));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create()
                        .texOffs(40, 28).addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3),
                PartPose.offset(-3.0F, 18.0F, -5.0F));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create()
                        .texOffs(40, 28).addBox(-1.5F, 0.0F, -1.5F, 3, 6, 3),
                PartPose.offset(3.0F, 18.0F, -5.0F));

        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-1.0F, -1.0F, 0.0F, 2, 2, 3),
                PartPose.offset(0.0F, 20.0F, 8.0F));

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
