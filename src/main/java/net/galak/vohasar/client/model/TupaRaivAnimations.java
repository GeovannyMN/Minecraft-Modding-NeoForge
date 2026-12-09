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
 * Animation set of the Tupã-Raiv. Idle and walk are the shared humanoid definitions, but the attack
 * is its own: the thunder god raises both fists overhead and slams them down, while the Curupira
 * keeps the one-arm swing of {@link HumanoidAnimations}.
 */
@OnlyIn(Dist.CLIENT)
public final class TupaRaivAnimations {

    private TupaRaivAnimations() {
    }

    public static AnimationSet create() {
        return new AnimationSet(Map.of(
                HumanoidVohasarModel.IDLE_STATE, HumanoidAnimations.idle(),
                HumanoidVohasarModel.WALK_STATE, HumanoidAnimations.walk(),
                HumanoidVohasarModel.ATTACK_STATE, attack()));
    }

    /** Both arms go up first, hold for a beat, then come down in front of the body. */
    private static AnimationDefinition attack() {
        return AnimationDefinition.Builder.withLength(0.35F)
                .addAnimation("right_arm", armSlam(10.0F))
                .addAnimation("left_arm", armSlam(-10.0F))
                .addAnimation("body", channel(AnimationChannel.Targets.POSITION,
                        key(0.0F, pos(0.0F, 0.0F)),
                        key(0.10F, pos(0.0F, 0.15F)),
                        key(0.24F, pos(0.0F, -0.15F)),
                        key(0.35F, pos(0.0F, 0.0F))))
                .addAnimation("body", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.10F, rot(6.0F, 0.0F)),
                        key(0.24F, rot(-10.0F, 0.0F)),
                        key(0.35F, rot(0.0F, 0.0F))))
                .addAnimation("head", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.10F, rot(-8.0F, 0.0F)),
                        key(0.24F, rot(12.0F, 0.0F)),
                        key(0.35F, rot(0.0F, 0.0F))))
                .addAnimation("tail", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.10F, rot(12.0F, 0.0F)),
                        key(0.24F, rot(-18.0F, 0.0F)),
                        key(0.35F, rot(0.0F, 0.0F))))
                .build();
    }

    /** Up and slightly outward, then down in front; {@code roll} keeps the fists clear of the head. */
    private static AnimationChannel armSlam(float roll) {
        return channel(AnimationChannel.Targets.ROTATION,
                key(0.0F, rot(0.0F, 0.0F)),
                key(0.10F, rot(-150.0F, roll)),
                key(0.16F, rot(-150.0F, roll)),
                key(0.24F, rot(-25.0F, roll * 0.5F)),
                key(0.29F, rot(-25.0F, roll * 0.5F)),
                key(0.35F, rot(0.0F, 0.0F)));
    }
}
