package net.galak.vohasar.datagen;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.item.ModItems;
import net.galak.vohasar.item.custom.BlinkWandItem;
import net.galak.vohasar.item.custom.ChiselItem;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Vohasar.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.VOHASARITE.get());
        basicItem(ModItems.RAW_VOHASARITE.get());
        wornItem(ModItems.CHISEL);
        dashFramesItem(ModItems.BLINK_WAND);

        spawnEggItem(ModItems.CAPIVARA_SPAWN_EGG.get());
        spawnEggItem(ModItems.TUPA_RAIV_SPAWN_EGG.get());
        spawnEggItem(ModItems.CURUPIRA_SPAWN_EGG.get());
        spawnEggItem(ModItems.ARARA_SPAWN_EGG.get());
        spawnEggItem(ModItems.BOTO_SPAWN_EGG.get());
        spawnEggItem(ModItems.MAPINGUARI_SPAWN_EGG.get());

        basicItem(ModItems.GUARANA.get());
        basicItem(ModItems.CHOCOLATED_MILK.get());
        basicItem(ModItems.ACAI.get());
        basicItem(ModItems.VOHASAR_ASHES.get());
        basicItem(ModItems.VOHASAR_CHARCOAL.get());

        basicItem(ModItems.SWEET_POTATO.get());
        basicItem(ModItems.CASSAVA.get());
        basicItem(ModItems.BAKED_SWEET_POTATO.get());
        basicItem(ModItems.BAKED_CASSAVA.get());

        cropBlockItem(ModBlocks.SWEET_POTATOES, ModItems.SWEET_POTATO);
        cropBlockItem(ModBlocks.CASSAVAS, ModItems.CASSAVA);

        basicItem(ModItems.VOHASSARYTE_HELMET.get());
        basicItem(ModItems.VOHASSARYTE_CHESTPLATE.get());
        basicItem(ModItems.VOHASSARYTE_LEGGINGS.get());
        basicItem(ModItems.VOHASSARYTE_BOOTS.get());
        basicItem(ModItems.VOHASSARYTE_PICKAXE.get());
        basicItem(ModItems.VOHASSARYTE_AXE.get());
        basicItem(ModItems.VOHASSARYTE_SHOVEL.get());
        basicItem(ModItems.VOHASSARYTE_SWORD.get());
        basicItem(ModItems.VOHASSARYTE_HOE.get());

        buttonItem(ModBlocks.VOHASARITE_BUTTON, ModBlocks.VOHASARITE_BLOCK);
        fenceItem(ModBlocks.VOHASARITE_FENCE, ModBlocks.VOHASARITE_BLOCK);
        wallItem(ModBlocks.VOHASARITE_WALL, ModBlocks.VOHASARITE_BLOCK);

        basicItem(ModBlocks.VOHASARITE_DOOR.asItem());
    }

    /**
     * Item whose sprite switches to its {@code <name>_used} texture once it is nearly broken,
     * following the {@link ChiselItem#WORN_MODEL_PREDICATE} the client raises.
     */
    public void wornItem(DeferredItem<?> item) {
        String path = item.getId().getPath();

        generatedModel(path)
                .override()
                .predicate(ChiselItem.WORN_MODEL_PREDICATE, 1.0F)
                .model(generatedModel(path + "_used"))
                .end();
    }

    /**
     * Item that alternates between its {@code <name>0} and {@code <name>1} textures while the dash it
     * grants runs, following the {@link BlinkWandItem#DASH_FRAME_PREDICATE} the client raises.
     */
    public void dashFramesItem(DeferredItem<?> item) {
        String path = item.getId().getPath();

        // Thresholds are ascending and the last matching override wins, so frame 2 needs the higher one.
        generatedModel(path)
                .override()
                .predicate(BlinkWandItem.DASH_FRAME_PREDICATE, 0.5F)
                .model(generatedModel(path + "0"))
                .end()
                .override()
                .predicate(BlinkWandItem.DASH_FRAME_PREDICATE, 1.5F)
                .model(generatedModel(path + "1"))
                .end();
    }

    /** Item model of the given name, drawn with the texture of the same name. */
    private ItemModelBuilder generatedModel(String name) {
        return this.withExistingParent(name, mcLoc("item/generated"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "item/" + name));
    }

    /** Crops have no block model of their own, so the block item shows the food sprite, like vanilla crops. */
    public void cropBlockItem(DeferredBlock<?> block, DeferredItem<?> item) {
        this.withExistingParent(block.getId().getPath(), mcLoc("item/generated"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID,
                        "item/" + item.getId().getPath()));
    }

    public void buttonItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) {
        this.withExistingParent(block.getId().getPath(), mcLoc("block/button_inventory"))
                .texture("texture",  ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID,
                        "block/" + baseBlock.getId().getPath()));
    }

    public void fenceItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) {
        this.withExistingParent(block.getId().getPath(), mcLoc("block/fence_inventory"))
                .texture("texture",  ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID,
                        "block/" + baseBlock.getId().getPath()));
    }

    public void wallItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) {
        this.withExistingParent(block.getId().getPath(), mcLoc("block/wall_inventory"))
                .texture("wall",  ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID,
                        "block/" + baseBlock.getId().getPath()));
    }
}
