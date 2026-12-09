package net.galak.vohasar.regression;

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
import net.galak.vohasar.client.model.AraraModel;
import net.galak.vohasar.client.model.BotoModel;
import net.galak.vohasar.client.model.CurupiraModel;
import net.galak.vohasar.client.model.HumanoidVohasarModel;
import net.galak.vohasar.client.model.QuadrupedVohasarModel;
import net.galak.vohasar.client.model.TupaRaivModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
 */
class ModelGeometryTest {

    private static final float EPSILON = 1.0E-4F;
    private static final String[] AXES = {"x", "y", "z"};
    private static final Path ENTITY_TEXTURES = Path.of("src/main/resources/assets/vohasarpro/textures/entity");

    private static final Field MESH = accessible(LayerDefinition.class, "mesh");
    private static final Field PART_POSE = accessible(PartDefinition.class, "partPose");
    private static final Field PART_CUBES = accessible(PartDefinition.class, "cubes");
    private static final Field PART_CHILDREN = accessible(PartDefinition.class, "children");
    private static final Field CUBE_ORIGIN = accessible(CubeDefinition.class, "origin");
    private static final Field CUBE_DIMENSIONS = accessible(CubeDefinition.class, "dimensions");

    /** Texture name (without .png) to the rig that draws it. */
    private static Map<String, LayerDefinition> rigsByTexture() {
        Map<String, LayerDefinition> rigs = new LinkedHashMap<>();
        rigs.put("arara", AraraModel.createBodyLayer());
        rigs.put("boto", BotoModel.createBodyLayer());
        rigs.put("capivara", QuadrupedVohasarModel.createBodyLayer());
        rigs.put("curupira", CurupiraModel.createBodyLayer());
        rigs.put("curupira_glow", CurupiraModel.createBodyLayer());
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
}
