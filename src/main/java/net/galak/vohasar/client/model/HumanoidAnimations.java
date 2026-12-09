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
 * Animation set of the humanoid rig (unified mob plan, §6): idle, walk and attack are written once.
 * The Curupira uses the three as-is; the Tupã-Raiv reuses {@link #idle()} and {@link #walk()} but
 * overrides the attack in {@link TupaRaivAnimations}.
 */
@OnlyIn(Dist.CLIENT)
public final class HumanoidAnimations {

    private HumanoidAnimations() {
    }

    public static AnimationSet create() {
        return new AnimationSet(Map.of(
                HumanoidVohasarModel.IDLE_STATE, idle(),
                HumanoidVohasarModel.WALK_STATE, walk(),
                HumanoidVohasarModel.ATTACK_STATE, attack()));
    }

    /** Breathing: the chest rises a little, the arms sway and the crest moves with the head. */
    static AnimationDefinition idle() {
        return AnimationDefinition.Builder.withLength(3.0F)
                .looping()
                .addAnimation("body", channel(AnimationChannel.Targets.POSITION,
                        key(0.0F, pos(0.0F, 0.0F)),
                        key(1.5F, pos(0.0F, 0.3F)),
                        key(3.0F, pos(0.0F, 0.0F))))
                .addAnimation("right_arm", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 2.0F)),
                        key(1.5F, rot(0.0F, 5.0F)),
                        key(3.0F, rot(0.0F, 2.0F))))
                .addAnimation("left_arm", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, -2.0F)),
                        key(1.5F, rot(0.0F, -5.0F)),
                        key(3.0F, rot(0.0F, -2.0F))))
                .addAnimation("crest", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(1.5F, rot(-4.0F, 0.0F)),
                        key(3.0F, rot(0.0F, 0.0F))))
                .build();
    }

    /** Contralateral gait: right arm with left leg, the other pair a half cycle later. */
    static AnimationDefinition walk() {
        return AnimationDefinition.Builder.withLength(0.6F)
                .looping()
                .addAnimation("right_leg", legSwing(30.0F))
                .addAnimation("left_leg", legSwing(-30.0F))
                .addAnimation("right_arm", legSwing(-22.0F))
                .addAnimation("left_arm", legSwing(22.0F))
                .addAnimation("body", channel(AnimationChannel.Targets.POSITION,
                        key(0.0F, pos(0.0F, 0.0F)),
                        key(0.15F, pos(0.0F, 0.2F)),
                        key(0.3F, pos(0.0F, 0.0F)),
                        key(0.45F, pos(0.0F, 0.2F)),
                        key(0.6F, pos(0.0F, 0.0F))))
                .build();
    }

    /** Right arm comes down from overhead in 0.35 s; the effect lands on the contact frame. */
    private static AnimationDefinition attack() {
        return AnimationDefinition.Builder.withLength(0.35F)
                .addAnimation("right_arm", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.12F, rot(-100.0F, 0.0F)),
                        key(0.25F, rot(35.0F, 0.0F)),
                        key(0.35F, rot(0.0F, 0.0F))))
                .addAnimation("body", channel(AnimationChannel.Targets.ROTATION,
                        key(0.0F, rot(0.0F, 0.0F)),
                        key(0.25F, rot(6.0F, 0.0F)),
                        key(0.35F, rot(0.0F, 0.0F))))
                .build();
    }

    private static AnimationChannel legSwing(float degrees) {
        return channel(AnimationChannel.Targets.ROTATION,
                key(0.0F, rot(degrees, 0.0F)),
                key(0.3F, rot(-degrees, 0.0F)),
                key(0.6F, rot(degrees, 0.0F)));
    }
}
