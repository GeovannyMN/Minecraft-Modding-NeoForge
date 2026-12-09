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
import net.minecraft.world.entity.LivingEntity;

/**
 * Base humanoid rig shared by the hostile land mobs (unified mob plan, §8.5); the Curupira uses it
 * as-is and the Guardião will reuse it. Tupã-Raiv keeps the same part names and animations but has
 * its own heavier geometry in {@link TupaRaivModel}. Boxes are laid out on a 64x64 sheet, and the
 * texture paints exactly these offsets.
 *
 * <p>Motion is keyframed: the renderer passes the {@link AnimationSet} of the mob (§6) and this class
 * only decides which state plays — {@code walk} from the stride, {@code attack} while the vanilla
 * swing runs, {@code idle} when standing still. The head stays procedural because it follows the
 * entity's look every tick.</p>
 */
public class HumanoidVohasarModel<T extends LivingEntity> extends HierarchicalModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "humanoid"), "main");

    public static final String IDLE_STATE = "idle";
    public static final String WALK_STATE = "walk";
    public static final String ATTACK_STATE = "attack";

    private static final float IDLE_SPEED_THRESHOLD = 0.05F;
    private static final float ATTACK_ANIM_THRESHOLD = 0.05F;

    private final ModelPart root;
    private final ModelPart head;
    private final AnimationSet animations;
    private final AnimationState idleState = new AnimationState();
    private final AnimationState attackState = new AnimationState();

    public HumanoidVohasarModel(ModelPart root, AnimationSet animations) {
        this.root = root;
        this.head = root.getChild("head");
        this.animations = animations;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // The renderer lifts the model by 1.501 blocks, so y=24 is the ground in model units: the
        // legs must end there or the mob walks sunk into the block (6 pixels, in the first rig).
        // Head -6..2, body 2..14, legs 14..24.
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8),
                PartPose.offset(0.0F, 2.0F, 0.0F));
        head.addOrReplaceChild("crest", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-1.0F, -4.0F, -5.0F, 2, 4, 8),
                // z 0,5 em vez de 1: a crista ia de -4 a 4, as duas faces da cabeça, e piscava.
                PartPose.offset(0.0F, -6.0F, 0.5F));

        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4),
                PartPose.offset(0.0F, 2.0F, 0.0F));

        // Arms pivot at the shoulder and legs at the hip, so walking swings the far end.
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(40, 16).addBox(-2.0F, 0.0F, -2.0F, 4, 10, 4),
                PartPose.offset(-6.0F, 3.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(40, 16).addBox(-2.0F, 0.0F, -2.0F, 4, 10, 4),
                PartPose.offset(6.0F, 3.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4, 10, 4),
                PartPose.offset(-2.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4, 10, 4),
                PartPose.offset(2.0F, 14.0F, 0.0F));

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

        int tick = (int) ageInTicks;
        boolean attacking = entity.getAttackAnim(0.0F) > ATTACK_ANIM_THRESHOLD;

        AnimationDefinition walk = this.animations.state(WALK_STATE);
        if (walk != null) {
            this.animateWalk(walk, limbSwing, limbSwingAmount, 1.0F, 1.0F);
        }

        AnimationDefinition attack = this.animations.state(ATTACK_STATE);
        this.attackState.animateWhen(attacking, tick);
        if (attacking && attack != null) {
            this.animate(this.attackState, attack, ageInTicks);
        }

        boolean idling = limbSwingAmount < IDLE_SPEED_THRESHOLD && !attacking;
        AnimationDefinition idle = this.animations.state(IDLE_STATE);
        this.idleState.animateWhen(idling, tick);
        if (idling && idle != null) {
            this.animate(this.idleState, idle, ageInTicks);
        }
    }
}
