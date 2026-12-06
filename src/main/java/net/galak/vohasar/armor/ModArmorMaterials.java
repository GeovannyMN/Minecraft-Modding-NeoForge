package net.galak.vohasar.armor;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.item.ModItems;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

/**
 * Armor materials of the mod.
 *
 * <p>Vohassaryte is the tier above netherite and repeats the diamond to netherite step as a
 * percentage: durability multiplier 33 -> 37 (+12.1%) becomes 37 -> 41, enchantability 10 -> 15
 * (+50%) becomes 15 -> 23, and toughness 2 -> 3 (+50%) becomes 3 -> 4.5. Two values step further
 * instead of copying that scaling, as designed: total defense 20 -> 25 (+25%) and knockback
 * resistance 40% -> 70%.
 *
 * <p>Defense is 4 (helmet) / 10 (chestplate) / 7 (leggings) / 4 (boots) = 25, which is the netherite
 * spread of 3 / 8 / 6 / 3 scaled by 25/20 and rounded. Durability is the type's base (13 / 15 / 16 /
 * 11) times {@link #DURABILITY_MULTIPLIER}: 533 / 615 / 656 / 451. Knockback resistance is 0.175 per
 * piece, 0.7 on a full set.
 *
 * <p>The worn textures are {@code assets/vohasarpro/textures/models/armor/vohassaryte_layer_1.png}
 * and {@code _layer_2.png}, the names {@link ArmorMaterial.Layer} resolves from the registered id.
 */
public class ModArmorMaterials {

    /** Durability factor shared by every vohassaryte piece, applied to the slot's base durability. */
    public static final int DURABILITY_MULTIPLIER = 41;

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Vohasar.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> VOHASSARYTE =
            ARMOR_MATERIALS.register("vohassaryte", ModArmorMaterials::vohassaryte);

    /** Durability an item of this slot gets from the vohassaryte material. */
    public static int durability(ArmorItem.Type type) {
        return type.getDurability(DURABILITY_MULTIPLIER);
    }

    private static ArmorMaterial vohassaryte() {
        return new ArmorMaterial(
                Util.make(new EnumMap<>(ArmorItem.Type.class), defense -> {
                    defense.put(ArmorItem.Type.BOOTS, 4);
                    defense.put(ArmorItem.Type.LEGGINGS, 7);
                    defense.put(ArmorItem.Type.CHESTPLATE, 10);
                    defense.put(ArmorItem.Type.HELMET, 4);
                }),
                23,
                SoundEvents.ARMOR_EQUIP_NETHERITE,
                () -> Ingredient.of(ModItems.VOHASARITE),
                List.of(new ArmorMaterial.Layer(
                        ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "vohassaryte"))),
                4.5F,
                0.175F);
    }

    public static void register(IEventBus eventBus) {
        ARMOR_MATERIALS.register(eventBus);
    }
}
