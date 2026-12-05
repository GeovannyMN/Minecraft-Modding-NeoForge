package net.galak.vohasar.regression;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.galak.vohasar.advancement.AchievementTab;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Static guard for the mod's own advancements tab, run without a game.
 *
 * <p>Everything here is about the hand-written JSON: one root, every other file under it, a display on each
 * one, its translations in both languages and the declared plan matching the files. The runtime view (does
 * the game really load and lay out the tab) lives in
 * {@code net.galak.vohasar.gametest.AchievementTabGameTests}.
 */
class AchievementTabAssetsTest {

    private static final Path ADVANCEMENTS = Path.of("src/main/resources/data/vohasarpro/advancement");
    private static final Path ASSETS = Path.of("src/main/resources/assets/vohasarpro");
    private static final String ROOT = "conquistas/root";
    private static final String NAMESPACE = "vohasarpro";

    private static JsonObject readJson(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    /** The advancement id of a file, relative to the advancement directory and without the extension. */
    private static String id(Path path) {
        String relative = ADVANCEMENTS.relativize(path).toString().replace('\\', '/');
        return relative.substring(0, relative.length() - ".json".length());
    }

    private static Map<String, Path> files() {
        try (var paths = Files.walk(ADVANCEMENTS)) {
            Map<String, Path> files = new TreeMap<>();
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .forEach(path -> files.put(id(path), path));
            assertTrue(!files.isEmpty(), "no advancement files found in " + ADVANCEMENTS.toAbsolutePath());
            return files;
        } catch (IOException e) {
            throw new AssertionError("cannot list " + ADVANCEMENTS.toAbsolutePath(), e);
        }
    }

    /** The parent as a path inside this mod, or the foreign id untouched so the chain check fails on it. */
    private static String parentOf(Path path) {
        try {
            JsonElement parent = readJson(path).get("parent");
            if (parent == null) {
                return null;
            }
            String parentId = parent.getAsString();
            return parentId.startsWith(NAMESPACE + ":")
                    ? parentId.substring(NAMESPACE.length() + 1)
                    : parentId;
        } catch (IOException e) {
            throw new AssertionError("cannot read " + path.toAbsolutePath(), e);
        }
    }

    private static Map<String, String> parents() {
        Map<String, String> parents = new TreeMap<>();
        files().forEach((id, path) -> parents.put(id, parentOf(path)));
        return parents;
    }

    private static String tabId(String path) {
        return NAMESPACE + ":" + path;
    }

    @Test
    @DisplayName("the mod has exactly one advancement root and it is the tab root")
    void exactlyOneRoot() {
        List<String> roots = parents().entrySet().stream()
                .filter(entry -> entry.getValue() == null)
                .map(Map.Entry::getKey)
                .toList();
        assertEquals(List.of(ROOT), roots,
                "the mod must have a single root advancement, the tab, and it must be " + ROOT);
    }

    @Test
    @DisplayName("every mod advancement hangs from the tab root")
    void everyAdvancementReachesTheTabRoot() {
        Map<String, String> parents = parents();
        for (String advancement : parents.keySet()) {
            Set<String> visited = new TreeSet<>();
            String current = advancement;
            while (current != null && visited.add(current)) {
                if (ROOT.equals(current)) {
                    break;
                }
                current = parents.get(current);
            }
            assertTrue(ROOT.equals(current),
                    advancement + " must be in the " + ROOT + " tab, its parent chain is " + visited);
        }
    }

    @Test
    @DisplayName("AchievementTab.DECLARED matches the advancement files")
    void declaredAchievementsMatchTheFiles() {
        Set<String> declared = new TreeSet<>();
        AchievementTab.DECLARED.forEach(location -> declared.add(location.getPath()));

        Set<String> files = new TreeSet<>(parents().keySet());
        files.remove(ROOT);

        assertEquals(declared, files,
                "AchievementTab.DECLARED is the plan of the tab and must list every advancement file");
    }

    /**
     * The declared list is edited by hand, and the equality test compares sets: a duplicated entry, a foreign
     * namespace or the root slipped into the list would hide there. This checks the list itself.
     */
    @Test
    @DisplayName("AchievementTab.DECLARED is a well-formed list")
    void declaredListIsWellFormed() {
        Set<String> seen = new TreeSet<>();
        for (ResourceLocation location : AchievementTab.DECLARED) {
            String id = location.toString();

            assertTrue(seen.add(id), "duplicate entry in AchievementTab.DECLARED: " + id);
            assertEquals(NAMESPACE, location.getNamespace(),
                    id + " must live in the " + NAMESPACE + " namespace");
            assertNotEquals(AchievementTab.ROOT, location,
                    "AchievementTab.DECLARED must not list the tab root");
            assertTrue(Files.isRegularFile(ADVANCEMENTS.resolve(location.getPath() + ".json")),
                    "AchievementTab.DECLARED lists " + id + " but there is no "
                            + location.getPath() + ".json");
        }
    }

    @Test
    @DisplayName("every advancement has a display, and only the root has a background")
    void displays() throws IOException {
        Map<String, Path> files = files();
        for (Map.Entry<String, Path> entry : files.entrySet()) {
            JsonObject json = readJson(entry.getValue());
            JsonObject display = json.getAsJsonObject("display");
            assertNotNull(display, entry.getKey() + " has no display, so it is invisible in the tab");
            assertNotNull(display.get("title"), entry.getKey() + " has no display.title");
            assertNotNull(display.get("description"), entry.getKey() + " has no display.description");
            assertNotNull(display.get("icon"), entry.getKey() + " has no display.icon");

            JsonElement background = display.get("background");
            if (ROOT.equals(entry.getKey())) {
                assertNotNull(background, "the tab root must declare a background");
            } else {
                assertTrue(background == null,
                        entry.getKey() + " declares a background, only the tab root may");
            }
        }
    }

    @Test
    @DisplayName("the tab background is a real PNG with a 16-pixel grid")
    void backgroundTexture() throws IOException {
        JsonObject root = readJson(files().get(ROOT));
        String background = root.getAsJsonObject("display").get("background").getAsString();
        assertTrue(background.startsWith(NAMESPACE + ":"),
                "the tab background should live in this mod, it points to " + background);

        Path texture = ASSETS.resolve(background.substring((NAMESPACE + ":").length()));
        assertTrue(Files.isRegularFile(texture),
                "missing tab background texture: " + texture.toAbsolutePath());

        // A file that exists is not an image: read the PNG header the client needs (signature + IHDR + size).
        byte[] header = new byte[24];
        try (InputStream input = Files.newInputStream(texture)) {
            assertEquals(header.length, input.readNBytes(header, 0, header.length),
                    "the tab background PNG is truncated: " + texture.toAbsolutePath());
        }

        byte[] signature = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        for (int index = 0; index < signature.length; index++) {
            assertEquals(signature[index], header[index],
                    "the tab background is not a PNG (bad signature at byte " + index + "): "
                            + texture.toAbsolutePath());
        }
        assertEquals("IHDR", new String(header, 12, 4, StandardCharsets.US_ASCII),
                "the tab background PNG must start with an IHDR chunk: " + texture.toAbsolutePath());

        int width = readBigEndianInt(header, 16);
        int height = readBigEndianInt(header, 20);
        assertTrue(width > 0 && height > 0,
                "invalid tab background size " + width + "x" + height);
        assertEquals(0, width % 16,
                "the tab background width must be a multiple of 16, it is " + width);
        assertEquals(0, height % 16,
                "the tab background height must be a multiple of 16, it is " + height);
    }

    private static int readBigEndianInt(byte[] bytes, int offset) {
        return ((bytes[offset] & 0xFF) << 24)
                | ((bytes[offset + 1] & 0xFF) << 16)
                | ((bytes[offset + 2] & 0xFF) << 8)
                | (bytes[offset + 3] & 0xFF);
    }

    @Test
    @DisplayName("every advancement is translated in both languages")
    void translations() throws IOException {
        // The key comes from the JSON, not from the file name: conquistas/root uses conquistas.root.
        Set<String> keys = new TreeSet<>();
        for (Map.Entry<String, Path> entry : files().entrySet()) {
            JsonObject display = readJson(entry.getValue()).getAsJsonObject("display");
            for (String field : List.of("title", "description")) {
                JsonElement key = display.getAsJsonObject(field).get("translate");
                assertNotNull(key, entry.getKey() + " has a literal display." + field + " instead of a key");
                keys.add(key.getAsString());
            }
        }

        for (String language : List.of("en_us", "pt_br")) {
            JsonObject lang = readJson(ASSETS.resolve("lang/" + language + ".json"));
            for (String key : keys) {
                assertTrue(lang.has(key), "missing translation key '" + key + "' in " + language + ".json");
            }
        }
    }

    /** The root id used by the tab also has to be a real file, not just a constant. */
    @Test
    @DisplayName("the tab root file exists where the code expects it")
    void tabRootFile() {
        assertEquals(tabId(ROOT), AchievementTab.ROOT.toString(),
                "AchievementTab.ROOT and the advancement file name drifted apart");
        assertTrue(files().containsKey(ROOT), "missing " + ROOT + ".json");
    }
}
