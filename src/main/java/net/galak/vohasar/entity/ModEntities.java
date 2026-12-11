package net.galak.vohasar.entity;

import java.util.ArrayList;
import java.util.List;
import net.galak.vohasar.Vohasar;
import net.galak.vohasar.entity.custom.AraraMob;
import net.galak.vohasar.entity.custom.BotoMob;
import net.galak.vohasar.entity.custom.CapivaraMob;
import net.galak.vohasar.entity.custom.CurupiraMob;
import net.galak.vohasar.entity.custom.MapinguariMob;
import net.galak.vohasar.entity.custom.TupaRaivMob;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Entity registration, derived from the specs (unified mob plan, §7.1).
 *
 * <p>Each mob is one constant declared in this class, built from its {@code SPEC}; the same list
 * feeds the registry, spawn eggs, the attribute listener, the loot provider and the entity tags.</p>
 *
 * <p>Everything happens in this class' static initializer, so there is no cross-class load order to
 * get wrong: the mod constructor touching {@code ModEntities} defines every mob before any registry
 * event fires. The constants must stay declared below {@link #ENTITY_TYPES}, since static fields
 * initialize in textual order.</p>
 */
public final class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Vohasar.MOD_ID);

    /** Concrete mobs in declaration order. */
    private static final List<Entry<?>> ALL = new ArrayList<>();

    public static final DeferredHolder<EntityType<?>, EntityType<CapivaraMob>> CAPIVARA =
            define("capivara", CapivaraMob::new, CapivaraMob.SPEC);

    public static final DeferredHolder<EntityType<?>, EntityType<TupaRaivMob>> TUPA_RAIV =
            define("tupa_raiv", TupaRaivMob::new, TupaRaivMob.SPEC);

    public static final DeferredHolder<EntityType<?>, EntityType<CurupiraMob>> CURUPIRA =
            define("curupira", CurupiraMob::new, CurupiraMob.SPEC);

    public static final DeferredHolder<EntityType<?>, EntityType<AraraMob>> ARARA =
            define("arara", AraraMob::new, AraraMob.SPEC);

    public static final DeferredHolder<EntityType<?>, EntityType<BotoMob>> BOTO =
            define("boto", BotoMob::new, BotoMob.SPEC);

    public static final DeferredHolder<EntityType<?>, EntityType<MapinguariMob>> MAPINGUARI =
            define("mapinguari", MapinguariMob::new, MapinguariMob.SPEC);

    private ModEntities() {
    }

    /** A registered mob: the deferred type built from its spec, plus the spec itself. */
    public record Entry<T extends Mob & VohasarMob>(
            DeferredHolder<EntityType<?>, EntityType<T>> type, MobSpec spec) {
    }

    /** The only place a spec becomes an {@code EntityType}; hitbox and category come from it. */
    private static <T extends Mob & VohasarMob> DeferredHolder<EntityType<?>, EntityType<T>> define(
            String id, EntityType.EntityFactory<T> factory, MobSpec spec) {
        DeferredHolder<EntityType<?>, EntityType<T>> holder = ENTITY_TYPES.register(id,
                () -> EntityType.Builder.of(factory, spec.category())
                        .sized(spec.width(), spec.height())
                        .build(id));
        ALL.add(new Entry<>(holder, spec));
        return holder;
    }

    public static List<Entry<?>> all() {
        return List.copyOf(ALL);
    }

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }

    /** Every mob gets the attributes of its spec; registered once from {@code Vohasar}. */
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        for (Entry<?> entry : ALL) {
            event.put(entry.type().get(), entry.spec().attributes().toSupplier());
        }
    }

    /**
     * Spawn placements for natural spawn (§7.2). The hostile branch only gets one in phase 9, together
     * with its biome modifier; the spawn egg does not consult placements.
     */
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(CAPIVARA.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ARARA.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // Water branch: the dolphin-like rule, which keeps the spawn inside the top 13 blocks of water.
        event.register(BOTO.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
