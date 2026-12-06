package net.galak.vohasar.regression;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regression guard for the datagen output of the enchantments shipped by the mod.
 *
 * Only facts that the game registries cannot observe are asserted here: the cost formulas and the
 * description key written by the data generator, the lang entries those keys resolve to, the
 * {@code post_attack} wiring, and the additive flag of the enchanting table tag. Everything the
 * game resolves at load time (level, weight, slots, exclusive set, supported items, the effective
 * tag contents) is asserted once, in {@code net.galak.vohasar.gametest.ModGameTests}.
 */
class EnchantmentDatapackTest {

    private static final Path GENERATED = Path.of("src/generated/resources");
    private static final Path LANG = Path.of("src/main/resources/assets/vohasarpro/lang");
    private static final Path ENCHANTING_TABLE_TAG = Path.of(
            "src/main/resources/data/minecraft/tags/enchantment/in_enchanting_table.json");
    private static final String MOD_ID = "vohasarpro";
    private static final String[] ENCHANTMENT_IDS = {"tupas_wrath", "swift_step"};

    private static JsonObject readJson(Path path) throws IOException {
        assertTrue(Files.isRegularFile(path), "missing file: " + path.toAbsolutePath());
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static JsonObject enchantment(String id) throws IOException {
        return readJson(GENERATED.resolve("data/" + MOD_ID + "/enchantment/" + id + ".json"));
    }

    private static String descriptionKey(JsonObject enchantment) {
        return enchantment.getAsJsonObject("description").get("translate").getAsString();
    }

    private static void assertCost(JsonObject enchantment, String field, int base, int perLevel) {
        JsonObject cost = enchantment.getAsJsonObject(field);
        assertTrue(cost != null, "missing " + field + " in " + enchantment.get("description"));
        assertEquals(base, cost.get("base").getAsInt(), field + ".base");
        assertEquals(perLevel, cost.get("per_level_above_first").getAsInt(), field + ".per_level_above_first");
    }

    private static void assertCosts(String id, int minBase, int minPerLevel, int maxBase, int maxPerLevel)
            throws IOException {
        JsonObject enchantment = enchantment(id);
        assertCost(enchantment, "min_cost", minBase, minPerLevel);
        assertCost(enchantment, "max_cost", maxBase, maxPerLevel);
    }

    @Test
    @DisplayName("the generated enchantments keep their cost formulas")
    void costFormulas() throws IOException {
        assertCosts("tupas_wrath", 3, 5, 23, 5);
        assertCosts("swift_step", 5, 10, 25, 10);
    }

    @Test
    @DisplayName("tupas_wrath still fires its post_attack effect on the victim")
    void tupasWrathPostAttackEffect() throws IOException {
        JsonObject tupasWrath = enchantment("tupas_wrath");

        JsonArray postAttack = tupasWrath.getAsJsonObject("effects").getAsJsonArray("minecraft:post_attack");
        assertEquals(1, postAttack.size(), "tupas_wrath should declare exactly one post_attack effect");

        JsonObject effect = postAttack.get(0).getAsJsonObject();
        assertEquals("attacker", effect.get("enchanted").getAsString(), "enchanted side");
        assertEquals("victim", effect.get("affected").getAsString(), "affected side");
        assertEquals(MOD_ID + ":tupas_wrath", effect.getAsJsonObject("effect").get("type").getAsString(),
                "tupas_wrath effect type");
    }

    /**
     * The tag values are resolved in game (see {@code ModGameTests}); what only the raw JSON can
     * prove is that the tag extends the vanilla table enchantments instead of replacing them.
     */
    @Test
    @DisplayName("the enchanting table tag extends the vanilla one")
    void enchantingTableTagExtendsVanilla() throws IOException {
        JsonObject tag = readJson(ENCHANTING_TABLE_TAG);
        assertFalse(tag.get("replace").getAsBoolean(),
                "the in_enchanting_table tag must extend the vanilla table enchantments, not replace them");
    }

    @Test
    @DisplayName("every enchantment description is translated in both languages")
    void descriptionsAreTranslated() throws IOException {
        JsonObject en = readJson(LANG.resolve("en_us.json"));
        JsonObject ptBr = readJson(LANG.resolve("pt_br.json"));

        for (String id : ENCHANTMENT_IDS) {
            String key = descriptionKey(enchantment(id));
            assertTrue(en.has(key), "missing translation " + key + " in en_us.json");
            assertTrue(ptBr.has(key), "missing translation " + key + " in pt_br.json");
        }
    }
}
