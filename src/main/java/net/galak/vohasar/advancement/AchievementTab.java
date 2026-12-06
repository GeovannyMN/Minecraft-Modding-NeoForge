package net.galak.vohasar.advancement;

import net.galak.vohasar.Vohasar;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * The mod's own tab in the advancements screen.
 *
 * <p>The tab is a data property: {@link #ROOT} has a display and no parent, so the game renders it as a
 * tab, and every other {@code vohasarpro} advancement hangs from it. The game lays the tree out on its own,
 * which is why nothing here holds x/y coordinates.
 *
 * <p>Adding an achievement is one JSON file plus one line in {@link #DECLARED}; the gametests in
 * {@code net.galak.vohasar.gametest.AchievementTabGameTests} refuse a file that was never declared, a
 * declared file that is missing, and a tab that grew past {@link #CAPACITY}.
 */
public final class AchievementTab {
    /** Root of the tab: icon, title and background of the whole tab. */
    public static final ResourceLocation ROOT =
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "conquistas/root");

    /**
     * How many achievements the tab was planned to hold. A tab that reaches this many needs its plan and
     * this constant raised together; the gametest says so when it fails.
     */
    public static final int CAPACITY = 10;

    /**
     * The tab's declaration list: one entry per achievement the tab shows, in the order they were added.
     *
     * <p><strong>Source of truth.</strong> The advancement JSON file is what makes an achievement exist: its
     * id, icon, texts and trigger come from the file, and without it the game loads nothing. This list is the
     * declaration that the achievement belongs to the tab: it gives the order and claims one of the
     * {@link #CAPACITY} spaces. Neither side replaces the other — a file without a line here fails the checks,
     * and a line without a file fails too.
     */
    public static final List<ResourceLocation> DECLARED = List.of(
            id("sabor_brasileiro"),
            id("voahassando_alto"));

    /**
     * Advancements the code awards itself (like the blink wand's height check). Their criteria are
     * {@code minecraft:impossible}, so the game can never grant them on its own.
     */
    public static final List<ResourceLocation> CODE_GRANTED = List.of(
            id("voahassando_alto"));

    private AchievementTab() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, path);
    }
}
