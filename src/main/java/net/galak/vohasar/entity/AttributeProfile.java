package net.galak.vohasar.entity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Attributes of a Vohasar mob written as integers (unified mob plan, §2.2).
 *
 * <p>This record is the only place in the mod that converts an integer into a double attribute
 * value. {@code movementSpeedPerMille} is a fraction of blocks per tick expressed in per mille;
 * {@code attackKnockback} and {@code knockbackResistance} only have 0 or 1 as useful values.</p>
 */
public record AttributeProfile(int maxHealth, int attackDamage, int armor, int armorToughness,
                               int followRange, int movementSpeedPerMille,
                               int attackKnockback, int knockbackResistance) {

    public AttributeProfile {
        if (maxHealth < 1) {
            throw new IllegalArgumentException("maxHealth must be at least 1: " + maxHealth);
        }
        if (followRange < 1) {
            throw new IllegalArgumentException("followRange must be at least 1: " + followRange);
        }
        if (movementSpeedPerMille < 1) {
            throw new IllegalArgumentException(
                    "movementSpeedPerMille must be at least 1: " + movementSpeedPerMille);
        }
    }

    /** Movement speed in blocks per tick, the unit {@code Attributes.MOVEMENT_SPEED} expects. */
    public double movementSpeed() {
        return this.movementSpeedPerMille / 1000.0;
    }

    public AttributeSupplier toSupplier() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, this.maxHealth)
                .add(Attributes.ATTACK_DAMAGE, this.attackDamage)
                .add(Attributes.ARMOR, this.armor)
                .add(Attributes.ARMOR_TOUGHNESS, this.armorToughness)
                .add(Attributes.FOLLOW_RANGE, this.followRange)
                .add(Attributes.MOVEMENT_SPEED, this.movementSpeed())
                // FlyingMoveControl reads FLYING_SPEED while airborne, and vanilla only adds that
                // attribute per flying mob (bee, parrot, allay); without this line the first take-off
                // of a flying Vohasar mob dies with "Can't find attribute ... flying_speed". The spec
                // has a single speed column, so flight and walking share the same value.
                .add(Attributes.FLYING_SPEED, this.movementSpeed())
                .add(Attributes.ATTACK_KNOCKBACK, this.attackKnockback)
                .add(Attributes.KNOCKBACK_RESISTANCE, this.knockbackResistance)
                .build();
    }
}
