package net.galak.vohasar.regression;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regression guard for the committed datagen output ({@code src/generated/resources}).
 *
 * These checks are deliberately free of Minecraft classes: initialising the game registries
 * outside of FML is not supported, so anything that needs real registries lives in
 * {@code net.galak.vohasar.gametest.ModGameTests} instead.
 *
 * What it protects: a new block or item whose datagen was never run is invisible in game,
 * and renaming an id silently breaks existing worlds and datapacks.
 */
class GeneratedAssetsTest {

    private static final Path GENERATED = Path.of("src/generated/resources");
    private static final Path RESOURCES = Path.of("src/main/resources/assets/vohasarpro");
    private static final String MOD_ID = "vohasarpro";

    /** Must stay identical to the ids registered by {@code ModItems}. */
    private static final Set<String> ITEM_IDS = ids(
            // regular items
            "vohasarite", "raw_vohasarite", "chisel", "guarana", "chocolated_milk", "acai",
            "vohasar_charcoal", "vohasar_ashes", "blink_wand",
            "vohassaryte_helmet", "vohassaryte_chestplate", "vohassaryte_leggings", "vohassaryte_boots",
            "vohassaryte_pickaxe", "vohassaryte_axe", "vohassaryte_shovel", "vohassaryte_sword",
            "vohassaryte_hoe",
            "capivara_spawn_egg", "tupa_raiv_spawn_egg", "curupira_spawn_egg", "arara_spawn_egg",
            "boto_spawn_egg", "mapinguari_spawn_egg",
            // the roots are food and seed at once, and their baked versions are food only
            "sweet_potato", "cassava", "baked_sweet_potato", "baked_cassava", "sweet_potatoes", "cassavas",
            // block items
            "vohasarite_block", "raw_vohasarite_block", "magical_block",
            "vohasarite_ore", "vohasarite_deepslate_ore", "vohasarite_nether_ore", "vohasarite_end_ore",
            "vohasarite_stair", "vohasarite_slab", "vohasarite_pressure_plate", "vohasarite_button",
            "vohasarite_fence", "vohasarite_fence_gate", "vohasarite_wall",
            "vohasarite_door", "vohasarite_trapdoor", "vohasarite_lamp",
            "vohasar_log", "stripped_vohasar_log", "vohasar_planks", "vohasar_leaves", "vohasar_sapling"
    );

    /** Must stay identical to the ids registered by {@code ModBlocks}. */
    private static final Set<String> BLOCK_IDS = ids(
            "sweet_potatoes", "cassavas",
            "vohasarite_block", "raw_vohasarite_block", "magical_block",
            "vohasarite_ore", "vohasarite_deepslate_ore", "vohasarite_nether_ore", "vohasarite_end_ore",
            "vohasarite_stair", "vohasarite_slab", "vohasarite_pressure_plate", "vohasarite_button",
            "vohasarite_fence", "vohasarite_fence_gate", "vohasarite_wall",
            "vohasarite_door", "vohasarite_trapdoor", "vohasarite_lamp",
            "vohasar_log", "stripped_vohasar_log", "vohasar_planks", "vohasar_leaves", "vohasar_sapling"
    );

    private static Set<String> ids(String... ids) {
        return new TreeSet<>(Set.of(ids));
    }

    private static void assertHasFile(Path path, String what) {
        assertTrue(Files.isRegularFile(path), "missing " + what + ": " + path.toAbsolutePath());
    }

    private static JsonObject readJson(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static Set<String> jsonNames(Path directory) {
        try (var files = Files.list(directory)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(".json"))
                    .map(name -> name.substring(0, name.length() - ".json".length()))
                    .collect(Collectors.toCollection(TreeSet::new));
        } catch (IOException e) {
            throw new AssertionError("cannot list " + directory.toAbsolutePath(), e);
        }
    }

    @Test
    @DisplayName("every block has a blockstate and a loot table")
    void blockResources() {
        for (String id : BLOCK_IDS) {
            assertHasFile(GENERATED.resolve("assets/" + MOD_ID + "/blockstates/" + id + ".json"),
                    "blockstate for block '" + id + "'");
            assertHasFile(GENERATED.resolve("data/" + MOD_ID + "/loot_table/blocks/" + id + ".json"),
                    "loot table for block '" + id + "'");
        }
    }

    @Test
    @DisplayName("every item has an item model")
    void itemModels() {
        for (String id : ITEM_IDS) {
            assertHasFile(GENERATED.resolve("assets/" + MOD_ID + "/models/item/" + id + ".json"),
                    "item model for item '" + id + "'");
        }
    }

    @Test
    @DisplayName("every item model belongs to a registered item or is an override target of one")
    void noOrphanModels() throws IOException {
        Path modelsDirectory = GENERATED.resolve("assets/" + MOD_ID + "/models/item");
        Set<String> models = jsonNames(modelsDirectory);
        Set<String> orphans = new TreeSet<>(models);
        orphans.removeAll(ITEM_IDS);
        // Variants like "chisel_used" are not items of their own: an item model picks them by predicate.
        orphans.removeAll(overrideTargets(modelsDirectory));
        assertTrue(orphans.isEmpty(), "generated item models nothing refers to: " + orphans);
    }

    /** Item model names referenced by an {@code overrides} entry, e.g. a damaged or worn sprite. */
    private static Set<String> overrideTargets(Path modelsDirectory) throws IOException {
        Set<String> targets = new TreeSet<>();
        for (String id : ITEM_IDS) {
            Path modelFile = modelsDirectory.resolve(id + ".json");
            if (!Files.isRegularFile(modelFile)) {
                continue;
            }

            JsonElement overrides = readJson(modelFile).get("overrides");
            if (overrides == null) {
                continue;
            }

            for (JsonElement override : overrides.getAsJsonArray()) {
                String model = override.getAsJsonObject().get("model").getAsString();
                String path = model.substring(model.indexOf(':') + 1);
                if (path.startsWith("item/")) {
                    targets.add(path.substring("item/".length()));
                }
            }
        }
        return targets;
    }

    @Test
    @DisplayName("translations cover every item and block and stay in sync between languages")
    void translations() throws IOException {
        JsonObject en = readJson(RESOURCES.resolve("lang/en_us.json"));
        JsonObject ptBr = readJson(RESOURCES.resolve("lang/pt_br.json"));

        assertEquals(en.keySet(), ptBr.keySet(),
                "en_us.json and pt_br.json must declare the same translation keys");

        for (String id : BLOCK_IDS) {
            assertTrue(en.has("block." + MOD_ID + "." + id), "missing translation block." + MOD_ID + "." + id);
        }
        for (String id : ITEM_IDS) {
            if (!BLOCK_IDS.contains(id)) {
                assertTrue(en.has("item." + MOD_ID + "." + id), "missing translation item." + MOD_ID + "." + id);
            }
        }

        List<String> fixedKeys = List.of(
                "creativetab." + MOD_ID + ".vohasar_items",
                "creativetab." + MOD_ID + ".vohasar_blocks",
                "tooltip." + MOD_ID + ".magical_block.tooltip",
                "tooltip." + MOD_ID + ".chisel",
                "tooltip." + MOD_ID + ".chisel.shift_down"
        );
        for (String key : fixedKeys) {
            assertTrue(en.has(key), "missing translation " + key);
        }
    }

    @Test
    @DisplayName("recipes and loot modifiers produced by datagen are kept")
    void recipesAndLootModifiers() {
        Set<String> expectedRecipes = ids(
                "blink_wand", "blink_wand_mirrored",
                "raw_vohasarite", "raw_vohasarite_block", "vohasar_charcoal", "vohasarite",
                "vohasarite_block", "vohasarite_button", "vohasarite_door", "vohasarite_fence",
                "vohasarite_fence_gate", "vohasarite_pressure_plate", "vohasarite_slab",
                "vohasarite_stair", "vohasarite_trapdoor", "vohasarite_wall",
                "vohasar_planks_from_vohasar_log", "vohasar_planks_from_stripped_vohasar_log",
                "vohassaryte_helmet", "vohassaryte_chestplate", "vohassaryte_leggings", "vohassaryte_boots",
                "vohassaryte_pickaxe", "vohassaryte_axe", "vohassaryte_shovel", "vohassaryte_sword",
                "vohassaryte_hoe",
                "baked_cassava", "baked_cassava_from_campfire_cooking", "baked_cassava_from_smoking",
                "baked_sweet_potato", "baked_sweet_potato_from_campfire_cooking",
                "baked_sweet_potato_from_smoking", "sugar_from_sweet_potato",
                "chocolated_milk"
        );
        assertEquals(expectedRecipes, jsonNames(GENERATED.resolve("data/" + MOD_ID + "/recipe")),
                "the set of generated recipes changed");

        Set<String> expectedLootModifiers = ids(
                "acai_from_village_houses", "guarana_from_village_houses",
                "sweet_potato_from_village_houses", "cassava_from_village_houses", "vohasar_ashes_to_coal_block",
                "vohasar_charcoal_to_coal_ore", "vohasarite_from_jungle_temple"
        );
        assertEquals(expectedLootModifiers, jsonNames(GENERATED.resolve("data/" + MOD_ID + "/loot_modifiers")),
                "the set of global loot modifiers changed");
    }

    /**
     * The fruit is a find, not a guarantee: one village house chest in four holds one or two, and only
     * the five house tables (the ones that also hold other food) are targeted. Nothing drops the fruit
     * from a mob, so the açaí and the guaraná share the same rules.
     */
    @Test
    @DisplayName("the fruit finds are small, random and limited to the village house chests")
    void villageFruitLoot() throws IOException {
        assertVillageFruitFind("acai");
        assertVillageFruitFind("guarana");
    }

    private static void assertVillageFruitFind(String fruit) throws IOException {
        JsonObject modifier = readJson(GENERATED.resolve(
                "data/" + MOD_ID + "/loot_modifiers/" + fruit + "_from_village_houses.json"));
        assertEquals(MOD_ID + ":" + fruit, modifier.get("item").getAsString(),
                "the modifier should add " + fruit);

        JsonObject count = modifier.getAsJsonObject("count");
        assertEquals("minecraft:uniform", count.get("type").getAsString(),
                "the " + fruit + " amount should be random");
        assertEquals(1.0, count.get("min").getAsDouble(), 0.0,
                "a find should hold at least one " + fruit);
        assertEquals(2.0, count.get("max").getAsDouble(), 0.0, "a find should stay small");

        Set<String> tables = new TreeSet<>();
        Set<Double> chances = new TreeSet<>();
        for (JsonElement element : modifier.getAsJsonArray("conditions")) {
            JsonObject condition = element.getAsJsonObject();
            if ("minecraft:random_chance".equals(condition.get("condition").getAsString())) {
                chances.add(condition.get("chance").getAsDouble());
            }
            collectLootTableIds(condition, tables);
        }
        assertEquals(Set.of(0.25), chances,
                "the " + fruit + " should appear by chance, not in every chest");
        assertEquals(ids("minecraft:chests/village/village_desert_house",
                        "minecraft:chests/village/village_plains_house",
                        "minecraft:chests/village/village_savanna_house",
                        "minecraft:chests/village/village_snowy_house",
                        "minecraft:chests/village/village_taiga_house"), tables,
                "the " + fruit + " should only fill the village house chests");
    }

    /** Collects every loot table id named by a condition tree, including the terms of an any_of. */
    private static void collectLootTableIds(JsonObject condition, Set<String> tables) {
        if (condition.has("loot_table_id")) {
            tables.add(condition.get("loot_table_id").getAsString());
        }
        if (condition.has("terms")) {
            for (JsonElement term : condition.getAsJsonArray("terms")) {
                collectLootTableIds(term.getAsJsonObject(), tables);
            }
        }
    }

    @Test
    @DisplayName("the gametest structure template used by the in-game tests exists")
    void gameTestTemplate() {
        assertHasFile(RESOURCES.getParent().getParent().resolve("data/" + MOD_ID + "/structure/empty.nbt"),
                "gametest structure template 'empty'");
    }
}
