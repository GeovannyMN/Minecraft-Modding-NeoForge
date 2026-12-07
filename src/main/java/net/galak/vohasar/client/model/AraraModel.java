package net.galak.vohasar.client.model;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.entity.custom.AraraMob;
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

/**
 * Arara rig (unified mob plan, §8.5): a bird with body, head, beak, tail, two wings and two legs on a
 * 64x64 sheet. As with the other rigs, the renderer owns the definitions and this class only picks
 * the state: {@code perch} while perched, {@code idle} on the ground, and in the air {@code fly} when
 * beating up or sideways, {@code glide} while losing altitude.
 */
public class AraraModel<T extends AraraMob> extends HierarchicalModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "arara"), "main");

    public static final String IDLE_STATE = "idle";
    public static final String FLY_STATE = "fly";
    public static final String PERCH_STATE = "perch";
    public static final String GLIDE_STATE = "glide";

    private final ModelPart root;
    private final ModelPart head;
    private final AnimationSet animations;
    private final AnimationState state = new AnimationState();
    private String currentState = "";

    public AraraModel(ModelPart root, AnimationSet animations) {
        this.root = root;
        this.head = root.getChild("head");
        this.animations = animations;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Feet end at y=24, the ground in model units (the renderer lifts the model by 1.501 blocks).
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -3.0F, -5.0F, 6, 6, 10),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        // The beak is a child of the head so it turns with the look. It has to overlap the head by a
        // pixel instead of starting on its front plane (z = -10): flush, the beak's front face and the
        // face of the head occupy the same depth and flicker, and the whole beak sat inside the head.
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-3.0F, -4.0F, -6.0F, 6, 6, 6),
                // Base em y = 13, o topo do corpo: a cabeça tem a mesma largura do corpo e, um pixel
                // mais baixa, as laterais x = +-3 se sobrepunham e piscavam.
                PartPose.offset(0.0F, 11.0F, -4.0F));
        head.addOrReplaceChild("beak", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-1.0F, -1.0F, 0.0F, 2, 2, 3),
                PartPose.offset(0.0F, 0.0F, -8.0F));

        // The tail starts one pixel inside the body: at z = 5 its back face sat exactly on the body's
        // back plane and flickered.
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(12, 16).addBox(-2.0F, -1.0F, 0.0F, 4, 2, 8),
                PartPose.offset(0.0F, 17.0F, 4.0F));

        // Wings pivot at the shoulder (the body side), so flapping swings the tip. Each wing is half a
        // pixel into the body: flush at x = +-3 its inner face shared the body plane and flickered.
        root.addOrReplaceChild("right_wing", CubeListBuilder.create()
                        .texOffs(38, 16).addBox(-1.0F, -3.0F, -4.0F, 1, 6, 8),
                PartPose.offset(-2.5F, 18.0F, 0.0F));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create()
                        .texOffs(38, 16).addBox(0.0F, -3.0F, -4.0F, 1, 6, 8),
                PartPose.offset(2.5F, 18.0F, 0.0F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-1.0F, 0.0F, -1.0F, 2, 4, 2),
                PartPose.offset(-1.5F, 20.0F, 1.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(10, 32).addBox(-1.0F, 0.0F, -1.0F, 2, 4, 2),
                PartPose.offset(1.5F, 20.0F, 1.0F));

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

        String wanted = this.stateOf(entity);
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

    /**
     * Wings beat while the bird climbs or pushes sideways and rest while it descends: a descent is
     * flown as a glide, so the flap must not follow the airborne flag alone. A hover reads as level
     * flight (vertical speed near zero) and keeps beating.
     */
    private String stateOf(T entity) {
        if (entity.isPerched()) {
            return PERCH_STATE;
        }
        if (entity.onGround()) {
            return IDLE_STATE;
        }
        return entity.getDeltaMovement().y < -0.02 ? GLIDE_STATE : FLY_STATE;
    }
}
