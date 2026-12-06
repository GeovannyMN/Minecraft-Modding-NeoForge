package net.galak.vohasar.client.model;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Vector3f;

/**
 * Keyframe helpers shared by the renderers (unified mob plan, §6).
 *
 * <p>Client only, like {@link AnimationSet}: {@code AnimationChannel} and {@code Keyframe} are
 * annotated {@code @OnlyIn(Dist.CLIENT)}.</p>
 */
@OnlyIn(Dist.CLIENT)
public final class AnimationKeys {

    private AnimationKeys() {
    }

    public static AnimationChannel channel(AnimationChannel.Target target, Keyframe... keyframes) {
        return new AnimationChannel(target, keyframes);
    }

    public static Keyframe key(float timestamp, Vector3f target) {
        return new Keyframe(timestamp, target, AnimationChannel.Interpolations.LINEAR);
    }

    /** Position offset in model units; {@code up} is positive, matching the rig's y-down space. */
    public static Vector3f pos(float sideways, float up) {
        return KeyframeAnimations.posVec(sideways, up, 0.0F);
    }

    /** Rotation offset: {@code pitch} is x, {@code roll} is z, in degrees. */
    public static Vector3f rot(float pitch, float roll) {
        return KeyframeAnimations.degreeVec(pitch, 0.0F, roll);
    }
}
