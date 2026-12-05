package net.galak.vohasar.client.model;

import java.util.Map;
import net.minecraft.client.animation.AnimationDefinition;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Animation definitions of one rig, keyed by state name ("idle", "walk", "attack", ...).
 *
 * <p>Client only: {@link AnimationDefinition} is annotated {@code @OnlyIn(Dist.CLIENT)}, so this
 * record must stay out of anything the dedicated server loads. The renderer owns it and the entity
 * only carries the state.</p>
 */
@OnlyIn(Dist.CLIENT)
public record AnimationSet(Map<String, AnimationDefinition> byState) {

    public AnimationSet {
        byState = Map.copyOf(byState);
    }

    /** Definition of the given state, or {@code null} when the rig does not animate it. */
    public AnimationDefinition state(String state) {
        return this.byState.get(state);
    }
}
