package net.galak.vohasar.tool;

import net.galak.vohasar.item.ModItems;
import net.galak.vohasar.util.ModTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/**
 * Tool tiers of the mod.
 *
 * <p>{@link Tier} is an interface, not a registry entry (vanilla implements it with the {@code Tiers}
 * enum), so the tier is a plain constant.
 *
 * <p>Vohassaryte is the tier above netherite and repeats the diamond to netherite step as a
 * percentage over netherite, rounded up to the next whole number so every attribute stays an
 * integer: durability 1561 -> 2031 (+30.1%) becomes 2031 -> 2643, mining speed 8 -> 9 (+12.5%)
 * becomes 9 -> 11, damage bonus 3 -> 4 (+33.3%) becomes 4 -> 6, and enchantability 10 -> 15 (+50%)
 * becomes 15 -> 23.
 *
 * <p>Drops are gated the vanilla way: the tier only declares the tag it refuses, and the top tier
 * refuses nothing. Blocks that should require vohassaryte go into
 * {@link ModTags.Blocks#NEEDS_VOHASSARYTE_TOOL}, which is referenced by the diamond and netherite
 * incorrect tags.
 */
public final class ModToolTiers {

    public static final Tier VOHASSARYTE = new Tier() {
        @Override
        public int getUses() {
            return 2643;
        }

        @Override
        public float getSpeed() {
            return 11.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 6.0F;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return ModTags.Blocks.INCORRECT_FOR_VOHASSARYTE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 23;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.VOHASARITE);
        }
    };

    private ModToolTiers() {
    }
}
