package net.galak.vohasar.item;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.armor.ModArmorMaterials;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.entity.custom.AraraMob;
import net.galak.vohasar.entity.custom.BotoMob;
import net.galak.vohasar.entity.custom.CapivaraMob;
import net.galak.vohasar.entity.custom.CurupiraMob;
import net.galak.vohasar.entity.custom.MapinguariMob;
import net.galak.vohasar.entity.custom.TupaRaivMob;
import net.galak.vohasar.item.custom.BlinkWandItem;
import net.galak.vohasar.item.custom.ChiselItem;
import net.galak.vohasar.item.custom.ChocolatedMilk;
import net.galak.vohasar.tool.ModToolTiers;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Vohasar.MOD_ID);

    public static final DeferredItem<Item> VOHASARITE = ITEMS.register("vohasarite",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> RAW_VOHASARITE = ITEMS.register("raw_vohasarite",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<ChiselItem> CHISEL = ITEMS.register("chisel",
            () -> new ChiselItem(new Item.Properties().durability(64)));

    public static final DeferredItem<BlinkWandItem> BLINK_WAND = ITEMS.register("blink_wand",
            () -> new BlinkWandItem(new Item.Properties().durability(BlinkWandItem.DURABILITY)));

    //OVOS DE SPAWN — cores do spec, modelo gerado pelo template_spawn_egg
    public static final DeferredItem<DeferredSpawnEggItem> CAPIVARA_SPAWN_EGG = ITEMS.register(
            "capivara_spawn_egg", () -> new DeferredSpawnEggItem(() -> ModEntities.CAPIVARA.get(),
                    CapivaraMob.SPEC.eggPrimary(), CapivaraMob.SPEC.eggSecondary(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> TUPA_RAIV_SPAWN_EGG = ITEMS.register(
            "tupa_raiv_spawn_egg", () -> new DeferredSpawnEggItem(() -> ModEntities.TUPA_RAIV.get(),
                    TupaRaivMob.SPEC.eggPrimary(), TupaRaivMob.SPEC.eggSecondary(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> CURUPIRA_SPAWN_EGG = ITEMS.register(
            "curupira_spawn_egg", () -> new DeferredSpawnEggItem(() -> ModEntities.CURUPIRA.get(),
                    CurupiraMob.SPEC.eggPrimary(), CurupiraMob.SPEC.eggSecondary(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> ARARA_SPAWN_EGG = ITEMS.register(
            "arara_spawn_egg", () -> new DeferredSpawnEggItem(() -> ModEntities.ARARA.get(),
                    AraraMob.SPEC.eggPrimary(), AraraMob.SPEC.eggSecondary(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> BOTO_SPAWN_EGG = ITEMS.register(
            "boto_spawn_egg", () -> new DeferredSpawnEggItem(() -> ModEntities.BOTO.get(),
                    BotoMob.SPEC.eggPrimary(), BotoMob.SPEC.eggSecondary(), new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> MAPINGUARI_SPAWN_EGG = ITEMS.register(
            "mapinguari_spawn_egg", () -> new DeferredSpawnEggItem(() -> ModEntities.MAPINGUARI.get(),
                    MapinguariMob.SPEC.eggPrimary(), MapinguariMob.SPEC.eggSecondary(),
                    new Item.Properties()));

    //COMIDAS
    public static final DeferredItem<Item> GUARANA = ITEMS.register("guarana",
            () -> new Item(new Item.Properties().food(ModFoodProperties.GUARANA)));

    public static final DeferredItem<ChocolatedMilk> CHOCOLATED_MILK = ITEMS.register("chocolated_milk",
            () -> new ChocolatedMilk(new Item.Properties().food(ModFoodProperties.CHOCOLATED_MILK)));

    public static final DeferredItem<Item> ACAI = ITEMS.register("acai",
            () -> new Item(new Item.Properties().food(ModFoodProperties.ACAI)));

    // O alimento tambem e a semente: usa-lo na terra plantada coloca a cultura, como a cenoura.
    public static final DeferredItem<ItemNameBlockItem> SWEET_POTATO = ITEMS.register("sweet_potato",
            () -> new ItemNameBlockItem(ModBlocks.SWEET_POTATOES.get(),
                    new Item.Properties().food(ModFoodProperties.SWEET_POTATO)));

    public static final DeferredItem<ItemNameBlockItem> CASSAVA = ITEMS.register("cassava",
            () -> new ItemNameBlockItem(ModBlocks.CASSAVAS.get(),
                    new Item.Properties().food(ModFoodProperties.CASSAVA)));

    public static final DeferredItem<Item> BAKED_SWEET_POTATO = ITEMS.register("baked_sweet_potato",
            () -> new Item(new Item.Properties().food(ModFoodProperties.BAKED_SWEET_POTATO)));

    public static final DeferredItem<Item> BAKED_CASSAVA = ITEMS.register("baked_cassava",
            () -> new Item(new Item.Properties().food(ModFoodProperties.BAKED_CASSAVA)));

    public static final DeferredItem<Item> VOHASAR_CHARCOAL = ITEMS.register("vohasar_charcoal",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> VOHASAR_ASHES = ITEMS.register("vohasar_ashes",
            () -> new Item(new Item.Properties()));

    //ARMADURA
    public static final DeferredItem<ArmorItem> VOHASSARYTE_HELMET = ITEMS.register("vohassaryte_helmet",
            () -> new ArmorItem(ModArmorMaterials.VOHASSARYTE, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ModArmorMaterials.durability(ArmorItem.Type.HELMET))));

    public static final DeferredItem<ArmorItem> VOHASSARYTE_CHESTPLATE = ITEMS.register("vohassaryte_chestplate",
            () -> new ArmorItem(ModArmorMaterials.VOHASSARYTE, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ModArmorMaterials.durability(ArmorItem.Type.CHESTPLATE))));

    public static final DeferredItem<ArmorItem> VOHASSARYTE_LEGGINGS = ITEMS.register("vohassaryte_leggings",
            () -> new ArmorItem(ModArmorMaterials.VOHASSARYTE, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ModArmorMaterials.durability(ArmorItem.Type.LEGGINGS))));

    public static final DeferredItem<ArmorItem> VOHASSARYTE_BOOTS = ITEMS.register("vohassaryte_boots",
            () -> new ArmorItem(ModArmorMaterials.VOHASSARYTE, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ModArmorMaterials.durability(ArmorItem.Type.BOOTS))));

    //FERRAMENTAS
    public static final DeferredItem<PickaxeItem> VOHASSARYTE_PICKAXE = ITEMS.register("vohassaryte_pickaxe",
            () -> new PickaxeItem(ModToolTiers.VOHASSARYTE,
                    new Item.Properties().attributes(PickaxeItem.createAttributes(ModToolTiers.VOHASSARYTE, 1.0F, -3.0F))));

    public static final DeferredItem<AxeItem> VOHASSARYTE_AXE = ITEMS.register("vohassaryte_axe",
            () -> new AxeItem(ModToolTiers.VOHASSARYTE,
                    new Item.Properties().attributes(AxeItem.createAttributes(ModToolTiers.VOHASSARYTE, 5.0F, -3.0F))));

    public static final DeferredItem<ShovelItem> VOHASSARYTE_SHOVEL = ITEMS.register("vohassaryte_shovel",
            () -> new ShovelItem(ModToolTiers.VOHASSARYTE,
                    new Item.Properties().attributes(ShovelItem.createAttributes(ModToolTiers.VOHASSARYTE, 2.0F, -3.0F))));

    public static final DeferredItem<SwordItem> VOHASSARYTE_SWORD = ITEMS.register("vohassaryte_sword",
            () -> new SwordItem(ModToolTiers.VOHASSARYTE,
                    new Item.Properties().attributes(SwordItem.createAttributes(ModToolTiers.VOHASSARYTE, 3, -2.0F))));

    // The hoe keeps netherite's damage constant, so the tier bonus is what raises its damage.
    public static final DeferredItem<HoeItem> VOHASSARYTE_HOE = ITEMS.register("vohassaryte_hoe",
            () -> new HoeItem(ModToolTiers.VOHASSARYTE,
                    new Item.Properties().attributes(HoeItem.createAttributes(ModToolTiers.VOHASSARYTE, -4.0F, 0.0F))));

    public static void register(IEventBus eventBus)
    {
        ITEMS.register(eventBus);
    }
}
