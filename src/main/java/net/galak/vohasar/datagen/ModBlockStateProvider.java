package net.galak.vohasar.datagen;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.block.custom.VohasarLampBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Vohasar.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        blockWithItem(ModBlocks.VOHASARITE_BLOCK);
        blockWithItem(ModBlocks.RAW_VOHASARITE_BLOCK);

        blockWithItem(ModBlocks.VOHASARITE_ORE);
        blockWithItem(ModBlocks.VOHASARITE_DEEPSLATE_ORE);
        blockWithItem(ModBlocks.VOHASARITE_END_ORE);
        blockWithItem(ModBlocks.VOHASARITE_NETHER_ORE);

        blockWithItem(ModBlocks.MAGICAL_BLOCK);

        // axisBlock(block) procuraria <nome>_side/<nome>_top; nossas texturas de lado não têm o sufixo.
        axisBlock(ModBlocks.VOHASAR_LOG.get(), modLoc("block/vohasar_log"), modLoc("block/vohasar_log_top"));
        axisBlock(ModBlocks.STRIPPED_VOHASAR_LOG.get(), modLoc("block/stripped_vohasar_log"),
                modLoc("block/stripped_vohasar_log_top"));
        blockItem(ModBlocks.VOHASAR_LOG);
        blockItem(ModBlocks.STRIPPED_VOHASAR_LOG);

        blockWithItem(ModBlocks.VOHASAR_PLANKS);

        leavesBlock(ModBlocks.VOHASAR_LEAVES);
        saplingBlock(ModBlocks.VOHASAR_SAPLING);

        stairsBlock(ModBlocks.VOHASARITE_STAIR.get(), blockTexture(ModBlocks.VOHASARITE_BLOCK.get()));
        slabBlock(ModBlocks.VOHASARITE_SLAB.get(), blockTexture(ModBlocks.VOHASARITE_BLOCK.get()), blockTexture(ModBlocks.VOHASARITE_BLOCK.get()));
        buttonBlock(ModBlocks.VOHASARITE_BUTTON.get(), blockTexture(ModBlocks.VOHASARITE_BLOCK.get()));
        pressurePlateBlock(ModBlocks.VOHASARITE_PRESSURE_PLATE.get(), blockTexture(ModBlocks.VOHASARITE_BLOCK.get()));

        fenceBlock(ModBlocks.VOHASARITE_FENCE.get(), blockTexture(ModBlocks.VOHASARITE_BLOCK.get()));
        fenceGateBlock(ModBlocks.VOHASARITE_FENCE_GATE.get(), blockTexture(ModBlocks.VOHASARITE_BLOCK.get()));
        wallBlock(ModBlocks.VOHASARITE_WALL.get(), blockTexture(ModBlocks.VOHASARITE_BLOCK.get()));

        doorBlockWithRenderType(ModBlocks.VOHASARITE_DOOR.get(),
                modLoc("block/vohasarite_door_bottom"), modLoc("block/vohasarite_door_top"), "cutout");
        trapdoorBlockWithRenderType(ModBlocks.VOHASARITE_TRAPDOOR.get(),
                modLoc("block/vohasarite_trapdoor"), true, "cutout");

        blockItem(ModBlocks.VOHASARITE_STAIR);
        blockItem(ModBlocks.VOHASARITE_SLAB);
        blockItem(ModBlocks.VOHASARITE_PRESSURE_PLATE);
        blockItem(ModBlocks.VOHASARITE_FENCE_GATE);
        blockItem(ModBlocks.VOHASARITE_TRAPDOOR, "_bottom");

        customLamp(ModBlocks.VOHASARITE_LAMP.get(), "vohasarite");

        rootCrop(ModBlocks.SWEET_POTATOES, "sweet_potato");
        rootCrop(ModBlocks.CASSAVAS, "cassava");
    }

    /**
     * Vanilla crops: eight ages shown with four sprites, ages 0-1, 2-3, 4-6 and 7. This is the exact
     * mapping carrots and potatoes use in 1.21, so both new crops follow it.
     */
    private void rootCrop(DeferredBlock<? extends CropBlock> crop, String texturePrefix) {
        String modelBase = crop.getId().getPath();
        VariantBlockStateBuilder builder = getVariantBuilder(crop.get());

        for (int age = 0; age <= CropBlock.MAX_AGE; age++) {
            int stage = cropStage(age);
            ModelFile model = models().crop(modelBase + "_stage" + stage,
                    modLoc("block/" + texturePrefix + "_stage" + stage)).renderType("cutout");
            builder.partialState().with(CropBlock.AGE, age).modelForState().modelFile(model).addModel();
        }
    }

    private static int cropStage(int age) {
        if (age <= 1) {
            return 0;
        }
        if (age <= 3) {
            return 1;
        }
        return age <= 6 ? 2 : 3;
    }

    private void customLamp(Block block,String appendix) {
        getVariantBuilder(block).forAllStates(state -> {
            if (state.getValue(VohasarLampBlock.CHANGED)) {
                return new ConfiguredModel[]{
                        new ConfiguredModel(models().cubeAll(appendix + "_lamp_on",
                                ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "block/" + appendix + "_lamp_on")))};
            }else{
                return new ConfiguredModel[]{
                        new ConfiguredModel(models().cubeAll(appendix + "_lamp_off",
                                ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "block/" + appendix + "_lamp_off")))};
            }
        }
        );

        simpleBlockItem(block, models().cubeAll(appendix + "_lamp_on",
                ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "block/" + appendix + "_lamp_on")
        ));
    }


    private void saplingBlock(DeferredBlock<?> deferredBlock) {
        simpleBlockWithItem(deferredBlock.get(),
                models().cross(deferredBlock.getId().getPath(), blockTexture(deferredBlock.get()))
                        .renderType("cutout"));
    }

    private void leavesBlock(DeferredBlock<?> deferredBlock) {
        simpleBlockWithItem(deferredBlock.get(),
                models().cubeAll(deferredBlock.getId().getPath(), blockTexture(deferredBlock.get()))
                        .renderType("cutout_mipped"));
    }

    private void blockWithItem(DeferredBlock<?> deferredBlock){
        simpleBlockWithItem(deferredBlock.get(), cubeAll(deferredBlock.get()));
    }

    private void blockItem(DeferredBlock<?> deferredBlock) {
        simpleBlockItem(deferredBlock.get(), new ModelFile.UncheckedModelFile("vohasarpro:block/" + deferredBlock.getId().getPath()));
    }

    private void blockItem(DeferredBlock<?> deferredBlock, String appendix) {
        simpleBlockItem(deferredBlock.get(), new ModelFile.UncheckedModelFile("vohasarpro:block/" + deferredBlock.getId().getPath() + appendix));
    }
}
