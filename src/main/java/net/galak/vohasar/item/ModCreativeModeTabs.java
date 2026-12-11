package net.galak.vohasar.item;


import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Vohasar.MOD_ID);
    
    public static final Supplier<CreativeModeTab> VOHASAR_ITEMS_TAB = CREATIVE_MODE_TAB.register("vohasar_items_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.VOHASARITE.get()))
                    .title(Component.translatable("creativetab.vohasarpro.vohasar_items"))
                    .displayItems(
                            (itemDisplayParameters, output) -> {
                                output.accept(ModItems.VOHASARITE);
                                output.accept(ModItems.RAW_VOHASARITE);
                                output.accept(ModItems.VOHASAR_CHARCOAL);
                                output.accept(ModItems.VOHASAR_ASHES);

                                output.accept(ModItems.CHISEL);
                                output.accept(ModItems.BLINK_WAND);

                                output.accept(ModItems.CAPIVARA_SPAWN_EGG);
                                output.accept(ModItems.TUPA_RAIV_SPAWN_EGG);
                                output.accept(ModItems.CURUPIRA_SPAWN_EGG);
                                output.accept(ModItems.ARARA_SPAWN_EGG);
                                output.accept(ModItems.BOTO_SPAWN_EGG);
                                output.accept(ModItems.MAPINGUARI_SPAWN_EGG);

                                output.accept(ModItems.VOHASSARYTE_PICKAXE);
                                output.accept(ModItems.VOHASSARYTE_AXE);
                                output.accept(ModItems.VOHASSARYTE_SHOVEL);
                                output.accept(ModItems.VOHASSARYTE_HOE);
                                output.accept(ModItems.VOHASSARYTE_SWORD);

                                output.accept(ModItems.VOHASSARYTE_HELMET);
                                output.accept(ModItems.VOHASSARYTE_CHESTPLATE);
                                output.accept(ModItems.VOHASSARYTE_LEGGINGS);
                                output.accept(ModItems.VOHASSARYTE_BOOTS);

                                output.accept(ModItems.SWEET_POTATO);
                                output.accept(ModItems.BAKED_SWEET_POTATO);
                                output.accept(ModItems.CASSAVA);
                                output.accept(ModItems.BAKED_CASSAVA);
                                output.accept(ModItems.ACAI);
                                output.accept(ModItems.GUARANA);
                                output.accept(ModItems.CHOCOLATED_MILK);
                            }
                    )
                    .build());

    public static final Supplier<CreativeModeTab> VOHASAR_BLOCKS_TAB = CREATIVE_MODE_TAB.register("vohasar_blocks_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.VOHASARITE_BLOCK.get()))
                    .withTabsBefore(ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "vohasar_items_tab"))
                    .title(Component.translatable("creativetab.vohasarpro.vohasar_blocks"))
                    .displayItems(
                            (itemDisplayParameters, output) -> {
                                output.accept(ModBlocks.VOHASARITE_ORE);
                                output.accept(ModBlocks.VOHASARITE_DEEPSLATE_ORE);
                                output.accept(ModBlocks.VOHASARITE_NETHER_ORE);
                                output.accept(ModBlocks.VOHASARITE_END_ORE);
                                output.accept(ModBlocks.RAW_VOHASARITE_BLOCK);
                                output.accept(ModBlocks.VOHASARITE_BLOCK);

                                output.accept(ModBlocks.VOHASARITE_STAIR);
                                output.accept(ModBlocks.VOHASARITE_SLAB);
                                output.accept(ModBlocks.VOHASARITE_WALL);
                                output.accept(ModBlocks.VOHASARITE_FENCE);
                                output.accept(ModBlocks.VOHASARITE_FENCE_GATE);
                                output.accept(ModBlocks.VOHASARITE_DOOR);
                                output.accept(ModBlocks.VOHASARITE_TRAPDOOR);
                                output.accept(ModBlocks.VOHASARITE_PRESSURE_PLATE);
                                output.accept(ModBlocks.VOHASARITE_BUTTON);

                                output.accept(ModBlocks.VOHASAR_LOG);
                                output.accept(ModBlocks.STRIPPED_VOHASAR_LOG);
                                output.accept(ModBlocks.VOHASAR_PLANKS);
                                output.accept(ModBlocks.VOHASAR_LEAVES);
                                output.accept(ModBlocks.VOHASAR_SAPLING);

                                output.accept(ModBlocks.SWEET_POTATOES);
                                output.accept(ModBlocks.CASSAVAS);

                                output.accept(ModBlocks.MAGICAL_BLOCK);
                                output.accept(ModBlocks.VOHASARITE_LAMP);

                            }
                    )
                    .build());
    
    public static void register(IEventBus eventBus)
    {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
