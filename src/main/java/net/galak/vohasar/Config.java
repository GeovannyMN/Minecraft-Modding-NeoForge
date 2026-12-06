package net.galak.vohasar;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The mod's own settings, read by the mechanics that use them.
 *
 * <p>Every option here has a consumer: {@link #HALVE_VOHASARITE_ANVIL_COST} is checked by
 * {@code VohasariteAnvilHandler}, {@link #HIGH_ALTITUDE_Y} by {@code BlinkWandHandler},
 * {@link #BLINK_WAND_RECHARGE_SECONDS} and {@link #BLINK_WAND_DURABILITY_PER_USE} by
 * {@code BlinkWandItem} (the recharge also drives the HUD and the tooltip). The defaults are the values the
 * mechanics were tuned for, so a fresh install behaves as before the options existed.
 */
public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    /** Whether an anvil halves the experience that adding an enchantment to vohasarite gear costs. */
    public static final ModConfigSpec.BooleanValue HALVE_VOHASARITE_ANVIL_COST = BUILDER
            .comment("Halve the anvil experience cost of adding an enchantment to vohasarite items.")
            .define("halveVohasariteAnvilCost", true);

    /** Height from which a use of the blink wand earns the "Voahassando Alto" advancement. */
    public static final ModConfigSpec.DoubleValue HIGH_ALTITUDE_Y = BUILDER
            .comment("Height (Y) at which a blink wand use earns the high altitude advancement.")
            .defineInRange("highAltitudeY", 100.0, 0.0, 2048.0);

    /** Seconds a spent blink wand charge takes to come back. */
    public static final ModConfigSpec.IntValue BLINK_WAND_RECHARGE_SECONDS = BUILDER
            .comment("Seconds a spent blink wand charge takes to come back.")
            .defineInRange("blinkWandRechargeSeconds", 10, 0, 60);

    /** Durability a single blink wand use spends. */
    public static final ModConfigSpec.IntValue BLINK_WAND_DURABILITY_PER_USE = BUILDER
            .comment("Durability the blink wand spends per use.")
            .defineInRange("blinkWandDurabilityPerUse", 1, 1, 100);

    static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
    }
}
