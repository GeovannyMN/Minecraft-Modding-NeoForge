package net.galak.vohasar.client.model;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.entity.custom.BotoMob;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;

/**
 * Boto rig (unified mob plan, §8.5): a pink river dolphin built from three tapering body boxes, a
 * melon with a stepped brow, a long rostrum, a swept dorsal fin, two swept pectoral fins and a
 * horizontal fluke, on a 64x64 sheet. The silhouette follows the vanilla dolphin: body and head are
 * longest along z, the fluke is a wide, thin horizontal box, and the fins step backwards instead of
 * rotating because {@code ModelGeometryTest} models every part unrotated.
 *
 * <p>The whole animal hangs off {@code body}, so the body pitch in {@link #setupAnim} carries the
 * head, the fins and the fluke together. In model space the entity's feet sit at y = 24, so the body
 * occupies y = 17 to 24 (the 0.5-block hitbox) and the dorsal reaches y = 12.5; no renderer scale is
 * needed. The texture is flat: five colours, hard bands on the flank and a pale belly. Three states:
 * {@code swim}, {@code surface} and {@code jump}.</p>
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
        this.head = this.body.getChild("head");
        this.animations = animations;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Three boxes taper from the chest to the tail stock; each one starts half a pixel inside the
        // previous, and no two share a same-facing face plane (ModelGeometryTest). The pivot sits one
        // pixel below the belly (y = 25) so the 7-pixel body covers y = 17..24, the 0.5-block hitbox.
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -8.0F, 8, 7, 9)
                        .texOffs(34, 0).addBox(-3.5F, -7.5F, 0.5F, 7, 6, 7)
                        .texOffs(26, 16).addBox(-2.0F, -6.0F, 7.0F, 4, 4, 7),
                PartPose.offset(0.0F, 25.0F, 0.0F));

        // Melon, brow and rostrum: the brow sits on the melon and the rostrum starts inside it, flush
        // with the melon's lower edge, so the head reads as a dolphin forehead with a long beak.
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-3.5F, -2.5F, -5.5F, 7, 6, 6)
                        .texOffs(36, 36).addBox(-2.5F, -3.5F, -4.5F, 5, 1, 3)
                        .texOffs(48, 28).addBox(-1.5F, 1.5F, -10.5F, 3, 2, 5),
                PartPose.offset(0.0F, -5.0F, -8.0F));

        // Fluke: one wide, one-pixel-thick horizontal box, pivoting where it meets the tail stock.
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(12, 28).addBox(-6.0F, -0.5F, 0.0F, 12, 1, 6),
                PartPose.offset(0.0F, -4.0F, 14.0F));

        // Dorsal fin: the base sinks half a pixel into the back (bottom at y = 17.5, the mid box's
        // top) and the one-pixel tip is pushed back, so the fin sweeps without rotating the part.
        body.addOrReplaceChild("dorsal", CubeListBuilder.create()
                        .texOffs(0, 36).addBox(-1.0F, -2.0F, -2.0F, 2, 2, 4)
                        .texOffs(12, 36).addBox(-0.5F, -4.0F, 1.0F, 1, 2, 3),
                PartPose.offset(0.0F, -7.5F, 1.5F));

        // Pectoral fins: a thin blade plus a lower, rearward tip, mirrored on both sides.
        body.addOrReplaceChild("right_fin", CubeListBuilder.create()
                        .texOffs(48, 16).addBox(-1.0F, -1.0F, -2.0F, 1, 3, 5)
                        .texOffs(20, 36).addBox(-1.5F, 1.5F, 3.0F, 1, 2, 3),
                PartPose.offset(-4.0F, -4.0F, -3.0F));
        body.addOrReplaceChild("left_fin", CubeListBuilder.create()
                        .texOffs(0, 28).addBox(0.0F, -1.0F, -2.0F, 1, 3, 5)
                        .texOffs(28, 36).addBox(0.5F, 1.5F, 3.0F, 1, 2, 3),
                PartPose.offset(4.0F, -4.0F, -3.0F));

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
        // The body already carries the pitch and the head is inside it, like the vanilla dolphin:
        // applying headPitch here too would bend the neck twice on a dive or a leap.
        this.head.xRot = 0.0F;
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
