package net.galak.vohasar.entity;

import java.util.Objects;
import net.minecraft.world.entity.MobCategory;

/**
 * Registration data of a Vohasar mob (unified mob plan, §2.2).
 *
 * @param xp fixed experience reward; the abstract bases return it from
 *           {@code getBaseExperienceReward()}, which cancels the random 1-3 of
 *           {@code Animal}/{@code WaterAnimal} and the now unused {@code Mob.xpReward} field
 */
public record MobSpec(AttributeProfile attributes, int xp, float width, float height,
                      MobCategory category, int eggPrimary, int eggSecondary) {

    public MobSpec {
        Objects.requireNonNull(attributes, "attributes");
        Objects.requireNonNull(category, "category");
        if (xp < 0) {
            throw new IllegalArgumentException("xp must not be negative: " + xp);
        }
        if (width <= 0.0F || height <= 0.0F) {
            throw new IllegalArgumentException("hitbox must be positive: " + width + "x" + height);
        }
    }
}
