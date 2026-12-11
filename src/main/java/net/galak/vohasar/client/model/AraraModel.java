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
 * Arara rig (unified mob plan, §8.5): a blue-and-yellow macaw with body, head, hooked beak, long
 * layered tail, two layered wings and two zygodactyl legs on a 128x128 sheet. The part names are the
 * ones {@link AraraAnimations} animates ({@code body}, {@code head}, {@code tail}, {@code right_wing},
 * {@code left_wing}), so changing the geometry does not touch the keyframes.
 *
 * <p>The head is a child of the body since the 2026-12-10 repaint: the fly bob and the glide/perch
 * pitch now carry the head with the chest instead of leaving it floating. The beak is a child of the
 * head so the look turns it too. Ground is y=24 in model units and the crown reaches y=2.5, so the rig
 * is 21.5 units tall; {@code AraraRenderer} scales it to the 0.7-block hitbox.</p>
 *
 * <p>As with the other rigs, the renderer owns the definitions and this class only picks the state:
 * {@code perch} while perched, {@code idle} on the ground, and in the air {@code fly} when beating up
 * or sideways, {@code glide} while losing altitude.</p>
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
        this.head = root.getChild("body").getChild("head");
        this.animations = animations;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Chest, rump and neck: the rump overlaps the back of the chest by half a pixel and rises a
        // little above it, and the neck bridges the chest to the head so the turn does not show a gap.
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(2, 2).addBox(-4.0F, -3.0F, -5.0F, 8, 7, 10)
                        .texOffs(28, 21).addBox(-3.0F, 0.0F, 1.5F, 6, 5, 4)
                        .texOffs(50, 21).addBox(-2.0F, -6.0F, -7.0F, 4, 4, 5),
                PartPose.offset(0.0F, 15.0F, 0.0F));

        // Skull and crown. The crown sits on the top plane overlapping half a pixel, so the head reads
        // round instead of being a plain cube.
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(2, 21).addBox(-3.0F, -6.0F, -6.0F, 6, 6, 6)
                        .texOffs(50, 35).addBox(-2.5F, -7.5F, -5.0F, 5, 2, 4),
                PartPose.offset(0.0F, -5.0F, -4.0F));

        // Macaw beak: the upper mandible runs into the head by half a pixel; the hook droops in front
        // of it and the lower mandible tucks under, one pixel narrower so no face is flush with the
        // upper one (the z-fighting rule).
        head.addOrReplaceChild("beak", CubeListBuilder.create()
                        .texOffs(70, 35).addBox(-1.0F, -2.0F, -3.5F, 2, 3, 4)
                        .texOffs(14, 47).addBox(-1.1F, 0.0F, -4.0F, 2, 2, 2)
                        .texOffs(84, 35).addBox(-1.2F, 0.5F, -2.4F, 2, 1, 3),
                PartPose.offset(0.0F, -2.0F, -6.0F));

        // Tail: the two side feathers are shorter and start on the centre feather's x planes back to
        // back, so the long blue tail keeps a visible centre line.
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(40, 2).addBox(-1.0F, -1.5F, 0.0F, 2, 2, 14)
                        .texOffs(74, 2).addBox(-2.0F, -1.5F, 0.0F, 1, 2, 11)
                        .texOffs(100, 2).addBox(1.0F, -1.5F, 0.0F, 1, 2, 11),
                PartPose.offset(0.0F, 19.0F, 4.5F));

        // Wings: shoulder coverts, mid coverts and primaries, each layer half a pixel further out and
        // back, so the folded wing shows feather steps instead of one flat slab.
        root.addOrReplaceChild("right_wing", CubeListBuilder.create()
                        .texOffs(106, 21).addBox(-1.0F, -1.0F, -3.0F, 1, 4, 6)
                        .texOffs(2, 35).addBox(-1.5F, 2.0F, -2.0F, 1, 4, 6)
                        .texOffs(70, 21).addBox(-2.0F, 4.5F, 1.0F, 1, 3, 7),
                PartPose.offset(-3.5F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create()
                        .texOffs(18, 35).addBox(0.0F, -1.0F, -3.0F, 1, 4, 6)
                        .texOffs(34, 35).addBox(0.5F, 2.0F, -2.0F, 1, 4, 6)
                        .texOffs(88, 21).addBox(1.0F, 4.5F, 1.0F, 1, 3, 7),
                PartPose.offset(3.5F, 12.0F, 0.0F));

        // Legs: tarsus, foot pad and four toes (two forward, two back) as a parrot's zygodactyl foot.
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(96, 35).addBox(-1.0F, 0.0F, -1.0F, 2, 3, 2)
                        .texOffs(106, 35).addBox(-1.0F, 3.0F, -1.0F, 2, 1, 3)
                        .texOffs(24, 47).addBox(-1.0F, 3.0F, -3.0F, 1, 1, 2)
                        .texOffs(32, 47).addBox(0.0F, 3.0F, -3.0F, 1, 1, 2)
                        .texOffs(40, 47).addBox(-1.0F, 3.0F, 2.0F, 1, 1, 2)
                        .texOffs(48, 47).addBox(0.0F, 3.0F, 2.0F, 1, 1, 2),
                PartPose.offset(-1.5F, 20.0F, 1.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(118, 35).addBox(-1.0F, 0.0F, -1.0F, 2, 3, 2)
                        .texOffs(2, 47).addBox(-1.0F, 3.0F, -1.0F, 2, 1, 3)
                        .texOffs(56, 47).addBox(-1.0F, 3.0F, -3.0F, 1, 1, 2)
                        .texOffs(64, 47).addBox(0.0F, 3.0F, -3.0F, 1, 1, 2)
                        .texOffs(72, 47).addBox(-1.0F, 3.0F, 2.0F, 1, 1, 2)
                        .texOffs(80, 47).addBox(0.0F, 3.0F, 2.0F, 1, 1, 2),
                PartPose.offset(1.5F, 20.0F, 1.0F));

        return LayerDefinition.create(mesh, 128, 128);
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
