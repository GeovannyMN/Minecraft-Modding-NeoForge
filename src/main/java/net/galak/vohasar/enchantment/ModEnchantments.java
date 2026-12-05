package net.galak.vohasar.enchantment;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.enchantment.custom.TupasWrathEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentTarget;

public class ModEnchantments {
    /**
     * Tupã's Wrath: every attack calls a lightning bolt down on the victim, one per level. Named
     * after the Tupi-Guarani god of thunder.
     */
    public static final ResourceKey<Enchantment> TUPAS_WRATH = ResourceKey.create(Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "tupas_wrath"));

    /**
     * Armor enchantment that grants Speed: 1 piece = Speed I, 2 or 3 pieces = Speed II,
     * all 4 pieces = Speed III. The levels are applied by {@link SwiftStepHandler}.
     */
    public static final ResourceKey<Enchantment> SWIFT_STEP = ResourceKey.create(Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "swift_step"));

    public static void bootstrap (BootstrapContext<Enchantment> context) {
        var enchantments = context.lookup(Registries.ENCHANTMENT);
        var items = context.lookup(Registries.ITEM);

        register(context, TUPAS_WRATH, Enchantment.enchantment(Enchantment.definition(
                items.getOrThrow(ItemTags.WEAPON_ENCHANTABLE),
                items.getOrThrow(ItemTags.SWORD_ENCHANTABLE),
                5,
                5,
                Enchantment.dynamicCost(3,5),
                Enchantment.dynamicCost(23, 5),
                2,
                EquipmentSlotGroup.MAINHAND
        ))
                        .exclusiveWith(enchantments.getOrThrow(EnchantmentTags.DAMAGE_EXCLUSIVE))
                        .withEffect(EnchantmentEffectComponents.POST_ATTACK,
                                EnchantmentTarget.ATTACKER, EnchantmentTarget.VICTIM,
                                new TupasWrathEffect())
        );

        // max_level 1: a single level per armor piece, the strength comes from how many pieces are worn.
        register(context, SWIFT_STEP, Enchantment.enchantment(Enchantment.definition(
                items.getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                items.getOrThrow(ItemTags.ARMOR_ENCHANTABLE),
                5,
                1,
                Enchantment.dynamicCost(5, 10),
                Enchantment.dynamicCost(25, 10),
                1,
                EquipmentSlotGroup.ARMOR
        )));
    }


    public static void register(BootstrapContext<Enchantment> registry, ResourceKey<Enchantment> key,
                                Enchantment.Builder builder)
    {
        registry.register(key, builder.build(key.location()));
    }
}
