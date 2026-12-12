package net.galak.vohasar.regression;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.galak.vohasar.client.model.AraraModel;
import net.galak.vohasar.client.model.BotoModel;
import net.galak.vohasar.client.model.CurupiraModel;
import net.galak.vohasar.client.model.HumanoidVohasarModel;
import net.galak.vohasar.client.model.MapinguariModel;
import net.galak.vohasar.client.model.QuadrupedVohasarModel;
import net.galak.vohasar.client.model.TupaRaivModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MaterialDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.UVPair;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Geometry regression for the mob rigs: two boxes whose faces sit on the same plane, pointing the
 * same way, z-fight — that is the flicker seen where parts meet.
 *
 * <p>This is a {@code src/test} test and not a gametest on purpose: {@code LayerDefinition} and the
 * model builders are {@code @OnlyIn(Dist.CLIENT)}, and the gametest server refuses to load them
 * ({@code Attempted to load class ... for invalid dist DEDICATED_SERVER}). The geometry is still pure
 * data, so a plain JVM test reads it without a rendering context.</p>
 *
 * <p>Only same-facing planes fight: a box ending on a plane and another starting there face away from
 * each other (back to back) and are fine. Boxes must not use {@code CubeDeformation} or rotation for
 * this check to describe what the renderer draws; the test fails loudly instead of guessing.</p>
 *
 * <p>A new entity texture fails {@link #everyEntityTextureHasACheckedRig()} until its rig is added
 * here, so a mob cannot be declared finished with its seams unchecked.</p>
 *
 * <p>{@link #capybaraEyesClearTheMuzzle()} covers the texture side of the same idea: an eye painted on
 * the part of the head face that another box stands in front of is hidden by that box — a defect no
 * z-fighting check sees. It reads the pixels, so a repaint that drops the eyes into the muzzle fails
 * here instead of showing up in game.</p>
 */
class ModelGeometryTest {

    private static final float EPSILON = 1.0E-4F;
    private static final String[] AXES = {"x", "y", "z"};
    private static final Path ENTITY_TEXTURES = Path.of("src/main/resources/assets/vohasarpro/textures/entity");

    private static final Field MESH = accessible(LayerDefinition.class, "mesh");
    private static final Field MATERIAL = accessible(LayerDefinition.class, "material");
    private static final Field TEX_WIDTH = accessible(MaterialDefinition.class, "xTexSize");
    private static final Field TEX_HEIGHT = accessible(MaterialDefinition.class, "yTexSize");
    private static final Field PART_POSE = accessible(PartDefinition.class, "partPose");
    private static final Field PART_CUBES = accessible(PartDefinition.class, "cubes");
    private static final Field PART_CHILDREN = accessible(PartDefinition.class, "children");
    private static final Field CUBE_ORIGIN = accessible(CubeDefinition.class, "origin");
    private static final Field CUBE_DIMENSIONS = accessible(CubeDefinition.class, "dimensions");
    private static final Field CUBE_TEX_COORD = accessible(CubeDefinition.class, "texCoord");

    /** How much darker or lighter than the face a pixel must be to count as a marking (the eyes). */
    private static final float MARKING_DARKER = 0.6F;
    private static final float MARKING_LIGHTER = 1.4F;

    /** Texture name (without .png) to the rig that draws it. */
    private static Map<String, LayerDefinition> rigsByTexture() {
        Map<String, LayerDefinition> rigs = new LinkedHashMap<>();
        rigs.put("arara", AraraModel.createBodyLayer());
        rigs.put("boto", BotoModel.createBodyLayer());
        rigs.put("capivara", QuadrupedVohasarModel.createBodyLayer());
        rigs.put("curupira", CurupiraModel.createBodyLayer());
        rigs.put("curupira_glow", CurupiraModel.createBodyLayer());
        rigs.put("mapinguari", MapinguariModel.createBodyLayer());
        rigs.put("mapinguari_glow", MapinguariModel.createBodyLayer());
        rigs.put("tupa_raiv", TupaRaivModel.createBodyLayer());
        return rigs;
    }

    @Test
    @DisplayName("no rig has two boxes sharing a face plane (z-fighting)")
    void noCoplanarFaces() throws Exception {
        for (Map.Entry<String, LayerDefinition> rig : rigsByTexture().entrySet()) {
            assertNoCoplanarFaces(rig.getKey(), rig.getValue());
        }
    }

    @Test
    @DisplayName("every box UV region fits the sheet and no two regions overlap")
    void uvRegionsFitTheSheet() throws Exception {
        for (Map.Entry<String, LayerDefinition> rig : rigsByTexture().entrySet()) {
            LayerDefinition layer = rig.getValue();
            Object material = MATERIAL.get(layer);
            int texWidth = (int) TEX_WIDTH.get(material);
            int texHeight = (int) TEX_HEIGHT.get(material);
            List<UvRect> rects = new ArrayList<>();
            collectUv(((MeshDefinition) MESH.get(layer)).getRoot(), rects);

            List<String> problems = new ArrayList<>();
            for (UvRect rect : rects) {
                if (rect.u() < 0 || rect.v() < 0
                        || rect.u() + rect.width() > texWidth
                        || rect.v() + rect.height() > texHeight) {
                    problems.add(rect.describe() + " runs past the " + texWidth + "x" + texHeight + " sheet");
                }
            }
            for (int a = 0; a < rects.size(); a++) {
                for (int b = a + 1; b < rects.size(); b++) {
                    UvRect first = rects.get(a);
                    UvRect second = rects.get(b);
                    if (first.sameRegion(second)) {
                        continue;
                    }
                    String clash = first.overlap(second);
                    if (clash != null) {
                        problems.add(clash);
                    }
                }
            }
            assertTrue(problems.isEmpty(), rig.getKey() + ".png has an ambiguous UV layout (boxes would"
                    + " share pixels): " + problems + " — a texOffs only moves a box; it does not shrink"
                    + " the face region that the box dimensions demand");
        }
    }

    @Test
    @DisplayName("every entity texture has a rig checked above")
    void everyEntityTextureHasACheckedRig() throws IOException {
        Set<String> textures;
        try (Stream<Path> files = Files.list(ENTITY_TEXTURES)) {
            textures = files
                    .filter(path -> path.getFileName().toString().endsWith(".png"))
                    .map(path -> path.getFileName().toString().replace(".png", ""))
                    .collect(Collectors.toCollection(TreeSet::new));
        }
        assertEquals(new TreeSet<>(rigsByTexture().keySet()), textures,
                "add the new texture's rig to rigsByTexture() in " + ModelGeometryTest.class.getSimpleName());
    }

    @Test
    @DisplayName("capybara eye pixels stay outside the muzzle footprint (the muzzle would hide them)")
    void capybaraEyesClearTheMuzzle() throws Exception {
        PartDefinition headPart = childrenOf(
                ((MeshDefinition) MESH.get(QuadrupedVohasarModel.createBodyLayer())).getRoot()).get("head");
        assertNotNull(headPart, "the quadruped rig must keep a part named head");

        // Same limitation as the z-fighting check: an unrotated part is what the UV maths below assumes.
        PartPose pose = (PartPose) PART_POSE.get(headPart);
        assertEquals(0.0F, pose.xRot, "rotated head is not covered by this check");
        assertEquals(0.0F, pose.yRot, "rotated head is not covered by this check");
        assertEquals(0.0F, pose.zRot, "rotated head is not covered by this check");

        // The head is one head box plus one muzzle box; the bigger one is the skull.
        List<CubeDefinition> cubes = cubesOf(headPart);
        assertEquals(2, cubes.size(), "the head must stay one head box plus one muzzle box, or "
                + getClass().getSimpleName() + " cannot tell which box is the muzzle");
        CubeDefinition first = cubes.get(0);
        CubeDefinition second = cubes.get(1);
        boolean firstIsHead = volume(first) >= volume(second);
        CubeDefinition headCube = firstIsHead ? first : second;
        CubeDefinition muzzleCube = firstIsHead ? second : first;

        Box head = bounds("head", pose, headCube);
        Box muzzle = bounds("muzzle", pose, muzzleCube);
        assertTrue(muzzle.minZ() < head.minZ() - EPSILON,
                "the muzzle must stand in front of the head's front face (z=" + head.minZ() + ")");

        // What the muzzle hides: its footprint on the head's front plane, clipped to the face.
        float left = Math.max(head.minX(), muzzle.minX());
        float right = Math.min(head.maxX(), muzzle.maxX());
        float top = Math.max(head.minY(), muzzle.minY());
        float bottom = Math.min(head.maxY(), muzzle.maxY());
        assertTrue(right - left > EPSILON && bottom - top > EPSILON,
                "the muzzle must cover part of the head front face, or there is nothing to check");

        // Front (-z) face of a box: u down as x rises, v down as y rises, starting after a depth margin.
        UVPair texCoord = (UVPair) CUBE_TEX_COORD.get(headCube);
        Vector3f headSize = dimensions(headCube);
        int depth = Math.round(headSize.z());
        int uFace = Math.round(texCoord.u()) + depth;
        int vFace = Math.round(texCoord.v()) + depth;
        int uFrom = uFace + Math.round(head.maxX() - right);
        int uTo = uFace + Math.round(head.maxX() - left);
        int vFrom = vFace + Math.round(top - head.minY());
        int vTo = vFace + Math.round(bottom - head.minY());

        BufferedImage texture = readTexture("capivara");
        assertEquals(64, texture.getWidth(), "capivara.png is a 64x64 sheet");
        assertEquals(64, texture.getHeight(), "capivara.png is a 64x64 sheet");
        assertTrue(uTo <= texture.getWidth() && vTo <= texture.getHeight(),
                "head front face runs past the texture: u=" + uFrom + ".." + uTo
                        + " v=" + vFrom + ".." + vTo);

        int face = mostCommonColour(texture, uFace, uFace + Math.round(headSize.x()),
                vFace, vFace + Math.round(headSize.y()));
        float faceLuma = luma(face);

        List<String> hidden = new ArrayList<>();
        for (int u = uFrom; u < uTo; u++) {
            for (int v = vFrom; v < vTo; v++) {
                int argb = texture.getRGB(u, v);
                if ((argb >>> 24) == 0) {
                    continue;
                }
                float pixelLuma = luma(argb);
                if (pixelLuma < faceLuma * MARKING_DARKER || pixelLuma > faceLuma * MARKING_LIGHTER) {
                    hidden.add(String.format("u=%d v=%d #%06X", u, v, argb & 0xFFFFFF));
                }
            }
        }
        assertTrue(hidden.isEmpty(), "capivara.png paints marking pixels inside the muzzle footprint"
                + " (u=" + uFrom + ".." + (uTo - 1) + " v=" + vFrom + ".." + (vTo - 1)
                + "), where the muzzle box hides them: " + hidden
                + " — move the eyes above or beside the muzzle");
    }

    @Test
    @DisplayName("boto texture stays five flat colours")
    void botoTextureUsesFiveFlatColours() throws IOException {
        BufferedImage texture = readTexture("boto");
        assertEquals(64, texture.getWidth(), "boto.png is a 64x64 sheet");
        assertEquals(64, texture.getHeight(), "boto.png is a 64x64 sheet");

        Set<Integer> colours = new TreeSet<>();
        for (int u = 0; u < texture.getWidth(); u++) {
            for (int v = 0; v < texture.getHeight(); v++) {
                int argb = texture.getRGB(u, v);
                if ((argb >>> 24) != 0) {
                    colours.add(argb & 0xFFFFFF);
                }
            }
        }
        assertEquals(5, colours.size(), "boto.png must stay flat: five opaque colours, no shading,"
                + " no dithering. Found " + colours.stream()
                        .map(colour -> String.format("#%06X", colour))
                        .collect(Collectors.joining(", ")));
    }

    private static float volume(CubeDefinition cube) throws Exception {
        Vector3f size = dimensions(cube);
        return size.x() * size.y() * size.z();
    }

    private static Vector3f dimensions(CubeDefinition cube) throws Exception {
        return (Vector3f) CUBE_DIMENSIONS.get(cube);
    }

    /** Box of one cube in model space, with the pivot of its part applied. */
    private static Box bounds(String part, PartPose pose, CubeDefinition cube) throws Exception {
        Vector3f origin = (Vector3f) CUBE_ORIGIN.get(cube);
        Vector3f size = (Vector3f) CUBE_DIMENSIONS.get(cube);
        float minX = pose.x + origin.x();
        float minY = pose.y + origin.y();
        float minZ = pose.z + origin.z();
        return new Box(part, minX, minY, minZ, minX + size.x(), minY + size.y(), minZ + size.z());
    }

    private static BufferedImage readTexture(String name) throws IOException {
        Path path = ENTITY_TEXTURES.resolve(name + ".png");
        assertTrue(Files.isRegularFile(path), "missing texture " + path);
        BufferedImage image = ImageIO.read(path.toFile());
        assertNotNull(image, "cannot read " + path + " as a PNG");
        return image;
    }

    /** Most frequent opaque colour of a rectangle: the unpainted face a marking stands out against. */
    private static int mostCommonColour(BufferedImage texture, int uFrom, int uTo, int vFrom, int vTo) {
        Map<Integer, Integer> counts = new LinkedHashMap<>();
        for (int u = uFrom; u < uTo; u++) {
            for (int v = vFrom; v < vTo; v++) {
                int argb = texture.getRGB(u, v);
                if ((argb >>> 24) != 0) {
                    counts.merge(argb, 1, Integer::sum);
                }
            }
        }
        assertTrue(!counts.isEmpty(), "the head front face has no opaque pixel");
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElseThrow()
                .getKey();
    }

    private static float luma(int argb) {
        return 0.299F * ((argb >> 16) & 0xFF) + 0.587F * ((argb >> 8) & 0xFF) + 0.114F * (argb & 0xFF);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, PartDefinition> childrenOf(PartDefinition part) throws Exception {
        return (Map<String, PartDefinition>) PART_CHILDREN.get(part);
    }

    @SuppressWarnings("unchecked")
    private static List<CubeDefinition> cubesOf(PartDefinition part) throws Exception {
        return (List<CubeDefinition>) PART_CUBES.get(part);
    }

    private static void assertNoCoplanarFaces(String texture, LayerDefinition layer) throws Exception {
        List<Box> boxes = new ArrayList<>();
        collect("root", ((MeshDefinition) MESH.get(layer)).getRoot(), 0.0F, 0.0F, 0.0F, boxes);

        List<String> clashes = new ArrayList<>();
        for (int a = 0; a < boxes.size(); a++) {
            for (int b = a + 1; b < boxes.size(); b++) {
                String clash = coplanarClash(boxes.get(a), boxes.get(b));
                if (clash != null) {
                    clashes.add(clash);
                }
            }
        }
        assertTrue(clashes.isEmpty(),
                texture + ".png has z-fighting seams (give one box a half-pixel overlap): " + clashes);
    }

    /** Null when the two boxes are fine, otherwise the shared plane and the parts involved. */
    private static String coplanarClash(Box first, Box second) {
        for (int axis = 0; axis < 3; axis++) {
            int otherA = (axis + 1) % 3;
            int otherB = (axis + 2) % 3;
            if (!overlaps(first, second, otherA) || !overlaps(first, second, otherB)) {
                continue;
            }
            if (same(first.min(axis), second.min(axis))) {
                return first.part() + "/" + second.part() + " share the -" + AXES[axis]
                        + " face at " + first.min(axis);
            }
            if (same(first.max(axis), second.max(axis))) {
                return first.part() + "/" + second.part() + " share the +" + AXES[axis]
                        + " face at " + first.max(axis);
            }
        }
        return null;
    }

    private static boolean overlaps(Box first, Box second, int axis) {
        return Math.min(first.max(axis), second.max(axis))
                - Math.max(first.min(axis), second.min(axis)) > EPSILON;
    }

    private static boolean same(float a, float b) {
        return Math.abs(a - b) < EPSILON;
    }

    private static void collectUv(PartDefinition part, List<UvRect> rects) throws Exception {
        @SuppressWarnings("unchecked")
        List<CubeDefinition> cubes = (List<CubeDefinition>) PART_CUBES.get(part);
        for (CubeDefinition cube : cubes) {
            UVPair texCoord = (UVPair) CUBE_TEX_COORD.get(cube);
            Vector3f size = dimensions(cube);
            rects.add(new UvRect(
                    Math.round(texCoord.u()),
                    Math.round(texCoord.v()),
                    Math.round(2.0F * (size.x() + size.z())),
                    Math.round(size.y() + size.z())));
        }

        for (PartDefinition child : childrenOf(part).values()) {
            collectUv(child, rects);
        }
    }

    private static void collect(String name, PartDefinition part, float x, float y, float z,
                                List<Box> boxes) throws Exception {
        PartPose pose = (PartPose) PART_POSE.get(part);
        assertEquals(0.0F, pose.xRot, "rotated part is not covered by this check: " + name);
        assertEquals(0.0F, pose.yRot, "rotated part is not covered by this check: " + name);
        assertEquals(0.0F, pose.zRot, "rotated part is not covered by this check: " + name);

        float originX = x + pose.x;
        float originY = y + pose.y;
        float originZ = z + pose.z;

        @SuppressWarnings("unchecked")
        List<CubeDefinition> cubes = (List<CubeDefinition>) PART_CUBES.get(part);
        for (CubeDefinition cube : cubes) {
            Vector3f origin = (Vector3f) CUBE_ORIGIN.get(cube);
            Vector3f size = (Vector3f) CUBE_DIMENSIONS.get(cube);
            float minX = originX + origin.x();
            float minY = originY + origin.y();
            float minZ = originZ + origin.z();
            boxes.add(new Box(name, minX, minY, minZ,
                    minX + size.x(), minY + size.y(), minZ + size.z()));
        }

        @SuppressWarnings("unchecked")
        Map<String, PartDefinition> children = (Map<String, PartDefinition>) PART_CHILDREN.get(part);
        for (Map.Entry<String, PartDefinition> child : children.entrySet()) {
            collect(name + "/" + child.getKey(), child.getValue(), originX, originY, originZ, boxes);
        }
    }

    private static Field accessible(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("cannot read " + owner.getSimpleName() + "." + name, e);
        }
    }

    /** Axis-aligned box in model space, after the pivots of its parents are applied. */
    private record Box(String part, float minX, float minY, float minZ,
                       float maxX, float maxY, float maxZ) {

        float min(int axis) {
            return switch (axis) {
                case 0 -> this.minX;
                case 1 -> this.minY;
                default -> this.minZ;
            };
        }

        float max(int axis) {
            return switch (axis) {
                case 0 -> this.maxX;
                case 1 -> this.maxY;
                default -> this.maxZ;
            };
        }
    }

    /** UV footprint of one box on the sheet: the faces tile 2(w+d) by (h+d) texels. */
    private record UvRect(int u, int v, int width, int height) {

        boolean sameRegion(UvRect other) {
            return this.u == other.u && this.v == other.v
                    && this.width == other.width && this.height == other.height;
        }

        String overlap(UvRect other) {
            int horizontal = Math.min(this.u + this.width, other.u + other.width)
                    - Math.max(this.u, other.u);
            int vertical = Math.min(this.v + this.height, other.v + other.height)
                    - Math.max(this.v, other.v);
            if (horizontal <= 0 || vertical <= 0) {
                return null;
            }
            return describe() + " overlaps " + other.describe();
        }

        String describe() {
            return "u=" + this.u + ".." + (this.u + this.width - 1)
                    + " v=" + this.v + ".." + (this.v + this.height - 1);
        }
    }
}
