package net.galak.vohasar.client.model;

import java.util.Map;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import static net.galak.vohasar.client.model.AnimationKeys.channel;
import static net.galak.vohasar.client.model.AnimationKeys.key;
import static net.galak.vohasar.client.model.AnimationKeys.pos;
import static net.galak.vohasar.client.model.AnimationKeys.rot;

/**
 * Animation set of the boto (unified mob plan, §6): {@code swim} with the eyes under water,
 * {@code surface} for breathing at the top, and {@code jump} while the leap keeps it in the air.
 */
@OnlyIn(Dist.CLIENT)
public final class BotoAnimations {

    private BotoAnimations() {
    }

    public static AnimationSet create() {
        return new AnimationSet(Map.of(
                BotoModel.SWIM_STATE, swim(),
                BotoModel.SURFACE_STATE, surface(),
                BotoModel.JUMP_STATE, jump()));
    }

    /** Swimming: the fluke beats, the body rolls a little and the side fins follow the stroke. */
    private static AnimationDefinition swim() {
        return AnimationDefinition.Builder.withLength(0.8F)
                .looping()
                .addAnimation("tail", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.2F, rot(-22.0F, 0.0F)),
                        key(0.4F, rot(0.0F, 0.0F)),
                        key(0.6F, rot(22.0F, 0.0F)),
                        key(0.8F, rot(0.0F, 0.0F))))
                .addAnimation("body", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.2F, rot(0.0F, 3.0F)),
                        key(0.4F, rot(0.0F, 0.0F)),
                        key(0.6F, rot(0.0F, -3.0F)),
                        key(0.8F, rot(0.0F, 0.0F))))
                .addAnimation("right_fin", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.4F, rot(0.0F, 12.0F)),
                        key(0.8F, rot(0.0F, 0.0F))))
                .addAnimation("left_fin", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.4F, rot(0.0F, -12.0F)),
                        key(0.8F, rot(0.0F, 0.0F))))
                .build();
    }

    /**
     * The leap: the fluke kicks down once and the snout nods, once, without looping. The body pitch is
     * left to the entity, which already follows the arc of the jump.
     */
    private static AnimationDefinition jump() {
        return AnimationDefinition.Builder.withLength(0.6F)
                .addAnimation("tail", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.3F, rot(-30.0F, 0.0F)),
                        key(0.6F, rot(0.0F, 0.0F))))
                .addAnimation("head", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.3F, rot(8.0F, 0.0F)),
                        key(0.6F, rot(0.0F, 0.0F))))
                .build();
    }

    /** Breathing at the top: the body rises on the swell and the fluke barely moves. */
    private static AnimationDefinition surface() {
        return AnimationDefinition.Builder.withLength(2.4F)
                .looping()
                .addAnimation("body", channel(AnimationChannel.Targets.POSITION,
                        key(0.0F, pos(0.0F, 0.0F)),
                        key(1.2F, pos(0.0F, 0.3F)),
                        key(2.4F, pos(0.0F, 0.0F))))
                .addAnimation("tail", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(1.2F, rot(-6.0F, 0.0F)),
                        key(2.4F, rot(0.0F, 0.0F))))
                .build();
    }
}
