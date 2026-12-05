package net.galak.vohasar.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.galak.vohasar.Vohasar;
import net.galak.vohasar.client.model.AnimationSet;
import net.galak.vohasar.client.model.QuadrupedVohasarModel;
import net.galak.vohasar.entity.custom.CapivaraMob;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public class CapivaraRenderer extends MobRenderer<CapivaraMob, QuadrupedVohasarModel<CapivaraMob>> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "textures/entity/capivara.png");

    /**
     * Capybara states (unified mob plan, §6). The renderer owns the definitions and the rig only reads
     * them; {@code eat} waits for a grazing goal, since nothing would play it today.
     */
    private static final AnimationSet ANIMATIONS = new AnimationSet(Map.of(
            QuadrupedVohasarModel.IDLE_STATE, idleAnimation(),
            QuadrupedVohasarModel.WALK_STATE, walkAnimation(),
            QuadrupedVohasarModel.SIT_STATE, sitAnimation()));

    public CapivaraRenderer(EntityRendererProvider.Context context) {
        super(context,
                new QuadrupedVohasarModel<>(context.bakeLayer(QuadrupedVohasarModel.LAYER_LOCATION), ANIMATIONS),
                0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(CapivaraMob entity) {
        return TEXTURE;
    }

    /**
     * {@link MobRenderer} does not shrink babies on its own (vanilla does it per model), so the
     * renderer applies the age scale. It matches the shadow, which {@code MobRenderer} already scales
     * by {@link CapivaraMob#getAgeScale()}.
     */
    @Override
    protected void scale(CapivaraMob entity, PoseStack poseStack, float partialTick) {
        float ageScale = entity.getAgeScale();
        if (ageScale != 1.0F) {
            poseStack.scale(ageScale, ageScale, ageScale);
        }
    }

    // --- animations ---

    /** Breathing: the body rises a little and the tail sways. */
    private static AnimationDefinition idleAnimation() {
        return AnimationDefinition.Builder.withLength(3.0F)
                .looping()
                .addAnimation("body", channel(AnimationChannel.Targets.POSITION,
                        key(0.0F, pos(0.0F, 0.0F)),
                        key(1.5F, pos(0.0F, 0.35F)),
                        key(3.0F, pos(0.0F, 0.0F))))
                .addAnimation("tail", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(1.5F, rot(0.0F, 7.0F)),
                        key(3.0F, rot(0.0F, 0.0F))))
                .build();
    }

    /** Diagonal gait: front-right with hind-left, the other pair a half cycle later. */
    private static AnimationDefinition walkAnimation() {
        return AnimationDefinition.Builder.withLength(0.5F)
                .looping()
                .addAnimation("right_front_leg", legSwing(23.0F))
                .addAnimation("left_hind_leg", legSwing(23.0F))
                .addAnimation("left_front_leg", legSwing(-23.0F))
                .addAnimation("right_hind_leg", legSwing(-23.0F))
                .addAnimation("body", channel(AnimationChannel.Targets.POSITION,
                        key(0.0F, pos(0.0F, 0.0F)),
                        key(0.125F, pos(0.0F, 0.15F)),
                        key(0.25F, pos(0.0F, 0.0F)),
                        key(0.375F, pos(0.0F, 0.15F)),
                        key(0.5F, pos(0.0F, 0.0F))))
                .build();
    }

    /** Rear down and chest up, hind legs tucked, tail on the ground (§4.2, §13.2). */
    private static AnimationDefinition sitAnimation() {
        return AnimationDefinition.Builder.withLength(0.35F)
                .addAnimation("body", channel(AnimationChannel.Targets.POSITION,
                        key(0.0F, pos(0.0F, 0.0F)),
                        key(0.35F, pos(0.0F, -1.0F))))
                .addAnimation("body", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.35F, rot(-20.0F, 0.0F))))
                .addAnimation("right_hind_leg", hindLegTuck())
                .addAnimation("left_hind_leg", hindLegTuck())
                .addAnimation("right_front_leg", frontLegBrace())
                .addAnimation("left_front_leg", frontLegBrace())
                .addAnimation("tail", channel(AnimationChannel.Targets.POSITION,
                        key(0.0F, pos(0.0F, 0.0F)),
                        key(0.35F, pos(0.0F, 1.0F))))
                .addAnimation("tail", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.35F, rot(17.0F, 0.0F))))
                .build();
    }

    private static AnimationChannel legSwing(float degrees) {
        return channel(AnimationChannel.Targets.ROTATION,
                key(0.0F, rot(degrees, 0.0F)),
                key(0.25F, rot(-degrees, 0.0F)),
                key(0.5F, rot(degrees, 0.0F)));
    }

    private static AnimationChannel hindLegTuck() {
        return channel(AnimationChannel.Targets.ROTATION,
                key(0.0F, rot(0.0F, 0.0F)),
                key(0.35F, rot(-83.0F, 0.0F)));
    }

    private static AnimationChannel frontLegBrace() {
        return channel(AnimationChannel.Targets.ROTATION,
                key(0.0F, rot(0.0F, 0.0F)),
                key(0.35F, rot(-3.0F, 0.0F)));
    }

    private static AnimationChannel channel(AnimationChannel.Target target, Keyframe... keyframes) {
        return new AnimationChannel(target, keyframes);
    }

    private static Keyframe key(float timestamp, Vector3f target) {
        return new Keyframe(timestamp, target, AnimationChannel.Interpolations.LINEAR);
    }

    /** Position offset in model units; {@code up} is positive, matching the rig's y-down space. */
    private static Vector3f pos(float sideways, float up) {
        return KeyframeAnimations.posVec(sideways, up, 0.0F);
    }

    /** Rotation offset: {@code pitch} is x, {@code roll} is z, in degrees. */
    private static Vector3f rot(float pitch, float roll) {
        return KeyframeAnimations.degreeVec(pitch, 0.0F, roll);
    }
}
