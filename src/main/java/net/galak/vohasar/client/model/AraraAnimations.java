package net.galak.vohasar.client.model;

import java.util.Map;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import static net.galak.vohasar.client.model.AnimationKeys.channel;
import static net.galak.vohasar.client.model.AnimationKeys.key;
import static net.galak.vohasar.client.model.AnimationKeys.pos;
import static net.galak.vohasar.client.model.AnimationKeys.rot;

/**
 * Animation set of the arara (unified mob plan, §6): idle, fly, glide and perch. The {@code eat} definition of
 * the plan is not here because nothing would play it — the bird has no feeding state yet, same note as
 * the capybara's grazing animation.
 */
@OnlyIn(Dist.CLIENT)
public final class AraraAnimations {

    private AraraAnimations() {
    }

    public static AnimationSet create() {
        return new AnimationSet(Map.of(
                AraraModel.IDLE_STATE, idle(),
                AraraModel.FLY_STATE, fly(),
                AraraModel.GLIDE_STATE, glide(),
                AraraModel.PERCH_STATE, perch()));
    }

    /** Grounded breathing: the chest rises and the tail counterbalances. */
    private static AnimationDefinition idle() {
        return AnimationDefinition.Builder.withLength(2.4F)
                .looping()
                .addAnimation("body", channel(AnimationChannel.Targets.POSITION,
                        key(0.0F, pos(0.0F, 0.0F)),
                        key(1.2F, pos(0.0F, 0.25F)),
                        key(2.4F, pos(0.0F, 0.0F))))
                .addAnimation("tail", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(1.2F, rot(-3.0F, 0.0F)),
                        key(2.4F, rot(0.0F, 0.0F))))
                .build();
    }

    /** Wingbeat: the wings sweep from raised to level in 0.5 s, the body bobbing with each stroke. */
    private static AnimationDefinition fly() {
        return AnimationDefinition.Builder.withLength(0.5F)
                .looping()
                .addAnimation("right_wing", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 42.0F)),
                        key(0.25F, rot(0.0F, -18.0F)),
                        key(0.5F, rot(0.0F, 42.0F))))
                .addAnimation("left_wing", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, -42.0F)),
                        key(0.25F, rot(0.0F, 18.0F)),
                        key(0.5F, rot(0.0F, -42.0F))))
                .addAnimation("body", channel(AnimationChannel.Targets.POSITION,
                        key(0.0F, pos(0.0F, 0.0F)),
                        key(0.25F, pos(0.0F, 0.35F)),
                        key(0.5F, pos(0.0F, 0.0F))))
                .addAnimation("tail", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(-8.0F, 0.0F)),
                        key(0.25F, rot(-2.0F, 0.0F)),
                        key(0.5F, rot(-8.0F, 0.0F))))
                .build();
    }

    /**
     * Glide: the wings stay out and still, the body tips forward and the tail follows. Played while the
     * bird loses altitude, when a wingbeat would be the wrong picture.
     */
    private static AnimationDefinition glide() {
        return AnimationDefinition.Builder.withLength(1.0F)
                .looping()
                .addAnimation("right_wing", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 22.0F)),
                        key(1.0F, rot(0.0F, 22.0F))))
                .addAnimation("left_wing", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, -22.0F)),
                        key(1.0F, rot(0.0F, -22.0F))))
                .addAnimation("body", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(6.0F, 0.0F)),
                        key(1.0F, rot(6.0F, 0.0F))))
                .addAnimation("tail", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(2.0F, 0.0F)),
                        key(1.0F, rot(2.0F, 0.0F))))
                .build();
    }

    /** Wings folded against the body, chest up: the resting pose on a trunk or a branch. */
    private static AnimationDefinition perch() {
        return AnimationDefinition.Builder.withLength(3.0F)
                .looping()
                .addAnimation("right_wing", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 6.0F)),
                        key(1.5F, rot(0.0F, 9.0F)),
                        key(3.0F, rot(0.0F, 6.0F))))
                .addAnimation("left_wing", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, -6.0F)),
                        key(1.5F, rot(0.0F, -9.0F)),
                        key(3.0F, rot(0.0F, -6.0F))))
                .addAnimation("tail", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(12.0F, 0.0F)),
                        key(3.0F, rot(12.0F, 0.0F))))
                .addAnimation("body", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(-5.0F, 0.0F)),
                        key(3.0F, rot(-5.0F, 0.0F))))
                .build();
    }
}
