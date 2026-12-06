package net.galak.vohasar.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.galak.vohasar.Vohasar;
import net.galak.vohasar.advancement.AchievementTab;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Guards the mod's own advancements tab: every {@code vohasarpro} achievement must be reachable from
 * {@link AchievementTab#ROOT}, the tab must have room for the ten achievements it was planned for, and the
 * declared list must match what is actually loaded.
 *
 * <p>The recipe book is not part of the tab. {@code RecipeProvider} writes one unlock node per recipe into
 * {@code advancement/recipes/} (hanging from {@code minecraft:recipes/root}, with no display), so those are
 * excluded by shape, not by folder, and checked separately to stay out of the tab.
 */
@GameTestHolder(Vohasar.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AchievementTabGameTests {
    private static final String TEMPLATE = "empty";

    private AchievementTabGameTests() {
    }

    /**
     * A recipe unlock node: it grants a recipe through {@code rewards.recipes} and has no display, so the tab
     * never draws it. Classified by shape instead of folder, so a real achievement that happens to live under
     * {@code recipes/} is still an achievement.
     */
    private static boolean isRecipeBook(AdvancementHolder holder) {
        return holder.value().display().isEmpty() && !holder.value().rewards().recipes().isEmpty();
    }

    /** Every advancement of this mod, recipe unlock nodes included. */
    private static List<AdvancementHolder> allModAdvancements(GameTestHelper helper) {
        return helper.getLevel().getServer().getAdvancements().getAllAdvancements().stream()
                .filter(holder -> Vohasar.MOD_ID.equals(holder.id().getNamespace()))
                .toList();
    }

    /** The mod's advancements that are not datagen recipe unlock nodes. */
    private static List<AdvancementHolder> modAdvancements(GameTestHelper helper) {
        return allModAdvancements(helper).stream()
                .filter(holder -> !isRecipeBook(holder))
                .toList();
    }

    /** The achievements the tab shows: everything with a display, which is what the game draws. */
    private static List<AdvancementHolder> tabAchievements(GameTestHelper helper) {
        return modAdvancements(helper).stream()
                .filter(holder -> !AchievementTab.ROOT.equals(holder.id()))
                .filter(holder -> holder.value().display().isPresent())
                .toList();
    }

    /** Walks the parent chain of {@code id} looking for the tab root. */
    private static boolean reachesTabRoot(GameTestHelper helper, ResourceLocation id) {
        var advancements = helper.getLevel().getServer().getAdvancements();
        Set<ResourceLocation> visited = new HashSet<>();
        ResourceLocation current = id;
        while (current != null && visited.add(current)) {
            if (AchievementTab.ROOT.equals(current)) {
                return true;
            }
            AdvancementHolder holder = advancements.get(current);
            if (holder == null) {
                return false;
            }
            current = holder.value().parent().orElse(null);
        }
        return false;
    }

    /** Keeps failure messages short: the test framework copies them into a book, which caps a page at 1024. */
    private static String shortList(Collection<ResourceLocation> ids) {
        List<String> shown = ids.stream().limit(5).map(String::valueOf).toList();
        return shown + (ids.size() > shown.size() ? " (+" + (ids.size() - shown.size()) + " more)" : "");
    }

    private static String summarise(List<String> problems) {
        int shown = Math.min(problems.size(), 6);
        String message = String.join("; ", problems.subList(0, shown));
        return problems.size() > shown ? message + " (+" + (problems.size() - shown) + " more)" : message;
    }

    private static JsonObject readJson(Resource resource) {
        try (Reader reader = resource.openAsReader()) {
            JsonElement root = JsonParser.parseReader(reader);
            return root.isJsonObject() ? root.getAsJsonObject() : null;
        } catch (IOException | JsonParseException e) {
            return null;
        }
    }

    /** The same recipe unlock classification, applied to the JSON before the game loads it as an advancement. */
    private static boolean isRecipeBook(JsonObject json) {
        if (json.has("display")) {
            return false;
        }
        JsonElement rewards = json.get("rewards");
        if (rewards == null || !rewards.isJsonObject()) {
            return false;
        }
        JsonElement recipes = rewards.getAsJsonObject().get("recipes");
        return recipes != null && recipes.isJsonArray() && !recipes.getAsJsonArray().isEmpty();
    }

    /** The ids a JSON names, grouped by the registry each key belongs to. */
    private static final class References {
        private final Set<String> items = new TreeSet<>();
        private final Set<String> blocks = new TreeSet<>();
        private final Set<String> entities = new TreeSet<>();
        private final Set<String> recipes = new TreeSet<>();
        private final Set<String> translationKeys = new TreeSet<>();

        private static void collect(JsonElement element, Set<String> out) {
            if (element == null) {
                return;
            }
            if (element.isJsonPrimitive()) {
                out.add(element.getAsString());
            } else if (element.isJsonArray()) {
                for (JsonElement child : element.getAsJsonArray()) {
                    collect(child, out);
                }
            }
        }

        /**
         * Walks the whole JSON. The key is the only schema hint available here: {@code items} and
         * {@code blocks} are predicate holder sets, {@code type} names the entity type inside an entity
         * predicate, and {@code recipe}/{@code recipes} name recipe ids (criteria and rewards).
         */
        private void walk(JsonElement element) {
            if (element == null) {
                return;
            }
            if (element.isJsonObject()) {
                for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                    JsonElement value = entry.getValue();
                    switch (entry.getKey()) {
                        case "items" -> collect(value, items);
                        case "blocks" -> collect(value, blocks);
                        case "type" -> collect(value, entities);
                        case "recipe", "recipes" -> collect(value, recipes);
                        case "translate" -> {
                            if (value.isJsonPrimitive()) {
                                translationKeys.add(value.getAsString());
                            }
                        }
                        default -> {
                        }
                    }
                    walk(value);
                }
            } else if (element.isJsonArray()) {
                for (JsonElement child : element.getAsJsonArray()) {
                    walk(child);
                }
            }
        }
    }

    /** Reports every id of {@code ids} that is not in {@code registry}; a leading {@code #} names a tag. */
    private static <T> void validateIds(Set<String> ids, String what, Registry<T> registry,
            ResourceKey<Registry<T>> registryKey, List<String> problems) {
        for (String raw : ids) {
            boolean tag = raw.startsWith("#");
            ResourceLocation id = ResourceLocation.tryParse(tag ? raw.substring(1) : raw);
            if (id == null) {
                problems.add("invalid " + what + " id `" + raw + "`");
                continue;
            }
            boolean exists = tag
                    ? registry.getTag(TagKey.create(registryKey, id)).isPresent()
                    : registry.containsKey(id);
            if (!exists) {
                problems.add(tag ? "unknown " + what + " tag `#" + id + "`" : "unknown " + what + " `" + id + "`");
            }
        }
    }

    /** Recipe ids come from the recipe manager, which is where datapack recipes live too. */
    private static void validateRecipes(GameTestHelper helper, Set<String> ids, List<String> problems) {
        var recipes = helper.getLevel().getServer().getRecipeManager();
        for (String raw : ids) {
            ResourceLocation id = ResourceLocation.tryParse(raw);
            if (id == null) {
                problems.add("invalid recipe id `" + raw + "`");
            } else if (recipes.byKey(id).isEmpty()) {
                problems.add("unknown recipe `" + id + "`");
            }
        }
    }

    /**
     * The keys of a mod language file as the game sees it, or {@code null} when the file is missing.
     *
     * <p>The server's own resource manager is scoped to {@link PackType#SERVER_DATA}, so {@code assets/} is
     * invisible through it (this is why NeoForge's own language loader builds a client-scoped manager over the
     * same packs). The manager is deliberately not closed: closing it would close the server's packs.
     */
    private static Set<String> languageKeys(GameTestHelper helper, String language, List<String> problems) {
        ResourceManager clientResources = new MultiPackResourceManager(PackType.CLIENT_RESOURCES,
                helper.getLevel().getServer().getServerResources().resourceManager().listPacks().toList());
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "lang/" + language + ".json");
        Resource resource = clientResources.getResource(file).orElse(null);
        if (resource == null) {
            problems.add("missing language file " + language);
            return null;
        }
        JsonObject lang = readJson(resource);
        if (lang == null) {
            problems.add("language file " + language + " is not readable JSON");
            return null;
        }
        return lang.keySet();
    }

    /**
     * The test the tab exists for: every advancement the mod loads, however it was authored, is a child of
     * the mod root. It also pins the shape of the tab (one root, a visible display and its background),
     * because a hidden or displayless root silently removes the tab from the screen.
     */
    @GameTest(template = TEMPLATE)
    public static void everyModAdvancementIsInTheDedicatedTab(GameTestHelper helper) {
        List<AdvancementHolder> mod = modAdvancements(helper);
        helper.assertTrue(!mod.isEmpty(), "no vohasarpro advancement is loaded");

        List<ResourceLocation> roots = mod.stream()
                .filter(holder -> holder.value().parent().isEmpty())
                .map(AdvancementHolder::id)
                .toList();
        helper.assertTrue(roots.size() == 1,
                "the mod must have exactly one root advancement, one tab each, it has " + shortList(roots));
        helper.assertTrue(AchievementTab.ROOT.equals(roots.get(0)),
                "the mod root should be " + AchievementTab.ROOT + ", it is " + roots.get(0));

        AdvancementHolder root = helper.getLevel().getServer().getAdvancements().get(AchievementTab.ROOT);
        helper.assertTrue(root != null, "the tab root " + AchievementTab.ROOT + " should be loaded");
        var display = root.value().display().orElse(null);
        helper.assertTrue(display != null,
                "the tab root must have a display, without one the game creates no tab");
        helper.assertTrue(display.getBackground().isPresent(),
                "the tab root must declare a background, it has none");
        helper.assertTrue(!display.isHidden(),
                "the tab root must not be hidden, a hidden root is not shown as a tab");

        List<ResourceLocation> outside = mod.stream()
                .map(AdvancementHolder::id)
                .filter(id -> !reachesTabRoot(helper, id))
                .toList();
        helper.assertTrue(outside.isEmpty(),
                "every vohasarpro advancement must hang from " + AchievementTab.ROOT
                        + ", these do not: " + shortList(outside));
        helper.succeed();
    }

    /**
     * {@link AchievementTab#DECLARED} is the plan of the tab, so it has to keep matching its content: a new
     * achievement is only in the tab once it is declared, and a declaration without a file is a broken tab.
     */
    @GameTest(template = TEMPLATE)
    public static void declaredAchievementsMatchTheTab(GameTestHelper helper) {
        Set<ResourceLocation> inTab = tabAchievements(helper).stream()
                .map(AdvancementHolder::id)
                .collect(Collectors.toCollection(TreeSet::new));
        Set<ResourceLocation> declared = new TreeSet<>(AchievementTab.DECLARED);

        Set<ResourceLocation> undeclared = new TreeSet<>(inTab);
        undeclared.removeAll(declared);
        Set<ResourceLocation> missing = new TreeSet<>(declared);
        missing.removeAll(inTab);

        helper.assertTrue(undeclared.isEmpty(),
                "these achievements are in the tab but missing from AchievementTab.DECLARED: "
                        + shortList(undeclared));
        helper.assertTrue(missing.isEmpty(),
                "AchievementTab.DECLARED lists achievements that are not loaded: " + shortList(missing));
        helper.succeed();
    }

    /** The tab was planned for ten achievements; the eleventh must grow the plan instead of squeezing in. */
    @GameTest(template = TEMPLATE)
    public static void tabReservesSpaceForAtLeastTenAchievements(GameTestHelper helper) {
        helper.assertTrue(AchievementTab.CAPACITY >= 10,
                "the tab should reserve at least 10 achievements, it reserves " + AchievementTab.CAPACITY);

        int inTab = tabAchievements(helper).size();
        helper.assertTrue(inTab <= AchievementTab.CAPACITY,
                "the tab holds " + inTab + " achievements but only " + AchievementTab.CAPACITY
                        + " spaces were planned: raise AchievementTab.CAPACITY");
        helper.succeed();
    }

    /**
     * A node without criteria can never be earned. An impossible-only node is only legitimate when the code
     * awards it, as the blink wand does.
     */
    @GameTest(template = TEMPLATE)
    public static void tabAchievementsAreEarnable(GameTestHelper helper) {
        for (AdvancementHolder holder : tabAchievements(helper)) {
            helper.assertTrue(!holder.value().criteria().isEmpty(),
                    holder.id() + " has no criterion, so it can never be earned");

            boolean onlyImpossible = holder.value().criteria().values().stream()
                    .allMatch(criterion -> criterion.trigger() == CriteriaTriggers.IMPOSSIBLE);
            helper.assertTrue(!onlyImpossible || AchievementTab.CODE_GRANTED.contains(holder.id()),
                    holder.id() + " only has impossible criteria, so the code has to award it: add it to"
                            + " AchievementTab.CODE_GRANTED or give it a real trigger");
        }
        helper.succeed();
    }

    /**
     * The other direction of {@link AchievementTab#CODE_GRANTED}: a stale entry (a removed or renamed
     * advancement) would make the award helper silently do nothing, so every listed id has to be loaded and
     * to be one of the tab's achievements.
     */
    @GameTest(template = TEMPLATE)
    public static void codeGrantedEntriesExistInTheTab(GameTestHelper helper) {
        Set<ResourceLocation> inTab = tabAchievements(helper).stream()
                .map(AdvancementHolder::id)
                .collect(Collectors.toCollection(TreeSet::new));

        List<ResourceLocation> unknown = AchievementTab.CODE_GRANTED.stream()
                .filter(id -> helper.getLevel().getServer().getAdvancements().get(id) == null)
                .toList();
        helper.assertTrue(unknown.isEmpty(),
                "AchievementTab.CODE_GRANTED lists advancements that are not loaded: " + shortList(unknown));

        List<ResourceLocation> outside = AchievementTab.CODE_GRANTED.stream()
                .filter(id -> !inTab.contains(id))
                .toList();
        helper.assertTrue(outside.isEmpty(),
                "AchievementTab.CODE_GRANTED lists achievements outside the tab: " + shortList(outside));
        helper.succeed();
    }

    /**
     * Recipe unlock nodes are excluded from the tab checks, which would also hide one that was mistakenly
     * parented to the tab root or declared as an achievement. This looks at them directly.
     */
    @GameTest(template = TEMPLATE)
    public static void recipeUnlockNodesStayOutOfTheTab(GameTestHelper helper) {
        List<ResourceLocation> inTab = new ArrayList<>();
        List<ResourceLocation> declared = new ArrayList<>();
        for (AdvancementHolder holder : allModAdvancements(helper)) {
            if (!isRecipeBook(holder)) {
                continue;
            }
            if (AchievementTab.ROOT.equals(holder.value().parent().orElse(null))) {
                inTab.add(holder.id());
            }
            if (AchievementTab.DECLARED.contains(holder.id())) {
                declared.add(holder.id());
            }
        }
        helper.assertTrue(inTab.isEmpty(),
                "recipe unlock nodes must not hang from the tab root: " + shortList(inTab));
        helper.assertTrue(declared.isEmpty(),
                "recipe unlock nodes are not achievements and must not be declared: " + shortList(declared));
        helper.succeed();
    }

    /**
     * The ids a hand-written JSON can get wrong without the game complaining: the icon item, the items,
     * blocks, entity types and recipes named by the criteria and rewards, and the translation keys. A bad id
     * makes the advancement unreadable (the loader drops it with only a log line) or impossible to earn, and a
     * missing translation key shows the raw key in the tab.
     *
     * <p>The files are read from the server's resource manager rather than from the loaded advancements, so a
     * file that exists but was rejected is reported by id instead of silently disappearing.
     */
    @GameTest(template = TEMPLATE)
    public static void referencedIdsResolve(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var advancements = server.getAdvancements();

        Map<ResourceLocation, Resource> files = server.getResourceManager().listResources(
                "advancement",
                id -> Vohasar.MOD_ID.equals(id.getNamespace()) && id.getPath().endsWith(".json"));
        helper.assertTrue(!files.isEmpty(), "no vohasarpro advancement file found");

        References refs = new References();
        List<String> problems = new ArrayList<>();

        for (Map.Entry<ResourceLocation, Resource> entry : files.entrySet()) {
            ResourceLocation file = entry.getKey();
            String path = file.getPath();
            String advancementPath = path.substring("advancement/".length(), path.length() - ".json".length());
            ResourceLocation advancementId =
                    ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, advancementPath);

            JsonObject json = readJson(entry.getValue());
            if (json == null) {
                problems.add(file + " is not readable JSON");
                continue;
            }
            if (isRecipeBook(json)) {
                continue;   // datagen recipe unlock node: it grants a recipe and the tab never draws it
            }
            if (advancements.get(advancementId) == null) {
                problems.add(advancementId + " has a file but was not loaded");
            }

            JsonElement displayElement = json.get("display");
            JsonObject display = displayElement != null && displayElement.isJsonObject()
                    ? displayElement.getAsJsonObject()
                    : null;
            if (display == null) {
                problems.add(advancementId + " has no display");
            } else {
                JsonElement iconElement = display.get("icon");
                JsonObject icon = iconElement != null && iconElement.isJsonObject()
                        ? iconElement.getAsJsonObject()
                        : null;
                if (icon == null || icon.get("id") == null || !icon.get("id").isJsonPrimitive()) {
                    problems.add(advancementId + " has no display.icon.id");
                } else {
                    refs.items.add(icon.get("id").getAsString());
                }
            }

            refs.walk(json);
        }

        validateIds(refs.items, "item", BuiltInRegistries.ITEM, Registries.ITEM, problems);
        validateIds(refs.blocks, "block", BuiltInRegistries.BLOCK, Registries.BLOCK, problems);
        validateIds(refs.entities, "entity type", BuiltInRegistries.ENTITY_TYPE, Registries.ENTITY_TYPE, problems);
        validateRecipes(helper, refs.recipes, problems);

        for (String language : List.of("en_us", "pt_br")) {
            Set<String> known = languageKeys(helper, language, problems);
            if (known == null) {
                continue;
            }
            for (String key : refs.translationKeys) {
                if (!known.contains(key)) {
                    problems.add("missing " + language + " key `" + key + "`");
                }
            }
        }

        helper.assertTrue(problems.isEmpty(), summarise(problems));
        helper.succeed();
    }
}
