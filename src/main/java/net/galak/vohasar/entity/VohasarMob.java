package net.galak.vohasar.entity;

/**
 * Contract shared by every Vohasar mob (unified mob plan, §2.1).
 *
 * <p>Registration data lives in a single {@link MobSpec}, so entity registration, spawn eggs and the
 * loot provider all read the same source instead of repeating attributes per class.</p>
 *
 * <p>Animations are deliberately not part of this contract: {@code AnimationDefinition} is
 * {@code @OnlyIn(Dist.CLIENT)}, so referencing it from a class the dedicated server loads would
 * strip the class at runtime. Each renderer resolves its own
 * {@code net.galak.vohasar.client.model.AnimationSet} instead.</p>
 */
public interface VohasarMob {

    MobSpec spec();
}
