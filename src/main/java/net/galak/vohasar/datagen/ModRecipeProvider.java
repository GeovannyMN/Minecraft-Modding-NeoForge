package net.galak.vohasar.datagen;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    /**
     * The three ways vanilla makes a baked potato: furnace, smoker and campfire, with the same cooking
     * time and experience (200 / 100 / 600 ticks, 0.35).
     */
    private void bakedFood(RecipeOutput output, ItemLike raw, ItemLike baked, String id) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(raw), RecipeCategory.FOOD, baked, 0.35F, 200)
                .unlockedBy("has_" + id, has(raw)).save(output, modRecipe(id));
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(raw), RecipeCategory.FOOD, baked, 0.35F, 100)
                .unlockedBy("has_" + id, has(raw)).save(output, modRecipe(id + "_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(raw), RecipeCategory.FOOD, baked, 0.35F, 600)
                .unlockedBy("has_" + id, has(raw)).save(output, modRecipe(id + "_from_campfire_cooking"));
    }

    /** Recipe ids belong to this mod, not to minecraft, which is what the String overload would use. */
    private static ResourceLocation modRecipe(String id) {
        return ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, id);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {

        bakedFood(recipeOutput, ModItems.SWEET_POTATO.get(), ModItems.BAKED_SWEET_POTATO.get(), "baked_sweet_potato");
        bakedFood(recipeOutput, ModItems.CASSAVA.get(), ModItems.BAKED_CASSAVA.get(), "baked_cassava");

        // Leite achocolatado: acucar por cima, cacau dos dois lados e o leite no centro. Como no bolo,
        // o balde de leite entra como ingrediente e nao volta.
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.CHOCOLATED_MILK.get())
                .pattern(" A ")
                .pattern("CLC")
                .define('A', Items.SUGAR)
                .define('C', Items.COCOA_BEANS)
                .define('L', Items.MILK_BUCKET)
                .unlockedBy("has_cocoa_beans", has(Items.COCOA_BEANS))
                .save(recipeOutput, modRecipe("chocolated_milk"));

        // Acucar como o da cana, so que rendendo o dobro: uma batata-doce vira dois acucares.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.SUGAR, 2)
                .requires(ModItems.SWEET_POTATO.get())
                .unlockedBy("has_sweet_potato", has(ModItems.SWEET_POTATO.get()))
                .save(recipeOutput, modRecipe("sugar_from_sweet_potato"));

        // Blink wand: an ender pearl tip, two feathers and two blaze rods, in either of the two
        // mirror-image layouts the shape was designed with.
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.BLINK_WAND.get())
                .pattern("EP ")
                .pattern("PB ")
                .pattern("  B")
                .define('E', Items.ENDER_PEARL)
                .define('P', Items.FEATHER)
                .define('B', Items.BLAZE_ROD)
                .unlockedBy("has_blaze_rod", has(Items.BLAZE_ROD))
                .save(recipeOutput, ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "blink_wand"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.BLINK_WAND.get())
                .pattern(" PE")
                .pattern(" BP")
                .pattern("B  ")
                .define('E', Items.ENDER_PEARL)
                .define('P', Items.FEATHER)
                .define('B', Items.BLAZE_ROD)
                .unlockedBy("has_blaze_rod", has(Items.BLAZE_ROD))
                .save(recipeOutput, ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "blink_wand_mirrored"));

        List<ItemLike> VOHASARITE_SMEALTABLES = List.of(ModItems.RAW_VOHASARITE,
                ModBlocks.VOHASARITE_ORE, ModBlocks.VOHASARITE_DEEPSLATE_ORE, ModBlocks.VOHASARITE_NETHER_ORE, ModBlocks.VOHASARITE_END_ORE);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.VOHASARITE_BLOCK.get())
                .pattern("V V")
                .pattern("V V")
                .pattern(" V ")
                .define('V', ModItems.VOHASARITE.get())
                .unlockedBy("has_vohasar", has(ModItems.VOHASARITE)).save(recipeOutput);
        ;

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RAW_VOHASARITE_BLOCK.get())
                .pattern("V V")
                .pattern("V V")
                .pattern(" V ")
                .define('V', ModItems.RAW_VOHASARITE.get())
                .unlockedBy("has_raw_vohasar", has(ModItems.VOHASARITE)).save(recipeOutput);
        ;

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.VOHASAR_CHARCOAL.get(), 9)
                .requires(ModItems.VOHASAR_ASHES)
                .unlockedBy("has_vohasar_ashes", has(ModItems.VOHASAR_ASHES)).save(recipeOutput);
        ;

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.VOHASARITE.get(), 5)
                .requires(ModBlocks.VOHASARITE_BLOCK)
                .unlockedBy("has_vohasar_block", has(ModItems.VOHASARITE)).save(recipeOutput);
        ;

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.RAW_VOHASARITE.get(), 5)
                .requires(ModBlocks.RAW_VOHASARITE_BLOCK)
                .unlockedBy("has_vohasar_block", has(ModBlocks.RAW_VOHASARITE_BLOCK)).save(recipeOutput);
        ;

        oreSmelting(recipeOutput, VOHASARITE_SMEALTABLES, RecipeCategory.MISC,
                ModItems.VOHASARITE.get(), 0.25f, 250, "vohasarite");

        oreBlasting(recipeOutput, VOHASARITE_SMEALTABLES, RecipeCategory.MISC,
                ModItems.VOHASARITE.get(), 0.5f, 125, "vohasarite");

        stairBuilder(ModBlocks.VOHASARITE_STAIR.get(), Ingredient.of(ModItems.VOHASARITE))
                .group("vohasarite").unlockedBy("has_vohasarite", has(ModItems.VOHASARITE)).save(recipeOutput);

        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, ModBlocks.VOHASARITE_SLAB.get(), ModItems.VOHASARITE.get());

        buttonBuilder(ModBlocks.VOHASARITE_BUTTON.get(), Ingredient.of(ModItems.VOHASARITE.get())).group("vohasarite")
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE.get())).save(recipeOutput);
        pressurePlate(recipeOutput, ModBlocks.VOHASARITE_PRESSURE_PLATE.get(), ModItems.VOHASARITE.get());

        fenceBuilder(ModBlocks.VOHASARITE_FENCE.get(), Ingredient.of(ModItems.VOHASARITE.get())).group("vohasarite")
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE.get())).save(recipeOutput);
        fenceGateBuilder(ModBlocks.VOHASARITE_FENCE_GATE.get(), Ingredient.of(ModItems.VOHASARITE.get())).group("vohasarite")
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE.get())).save(recipeOutput);
        wall(recipeOutput, RecipeCategory.BUILDING_BLOCKS, ModBlocks.VOHASARITE_WALL.get(), ModItems.VOHASARITE.get());

        doorBuilder(ModBlocks.VOHASARITE_DOOR.get(), Ingredient.of(ModItems.VOHASARITE.get())).group("vohasarite")
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE.get())).save(recipeOutput);
        trapdoorBuilder(ModBlocks.VOHASARITE_TRAPDOOR.get(), Ingredient.of(ModItems.VOHASARITE.get())).group("vohasarite")
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE.get())).save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.VOHASAR_PLANKS.get(), 4)
                .requires(ModBlocks.VOHASAR_LOG)
                .group("vohasar_planks")
                .unlockedBy("has_vohasar_log", has(ModBlocks.VOHASAR_LOG))
                .save(recipeOutput, ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID,
                        "vohasar_planks_from_vohasar_log"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.VOHASAR_PLANKS.get(), 4)
                .requires(ModBlocks.STRIPPED_VOHASAR_LOG)
                .group("vohasar_planks")
                .unlockedBy("has_vohasar_log", has(ModBlocks.VOHASAR_LOG))
                .save(recipeOutput, ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID,
                        "vohasar_planks_from_stripped_vohasar_log"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.VOHASSARYTE_HELMET.get())
                .pattern("VVV")
                .pattern("V V")
                .define('V', ModItems.VOHASARITE.get())
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.VOHASSARYTE_CHESTPLATE.get())
                .pattern("V V")
                .pattern("VVV")
                .pattern("VVV")
                .define('V', ModItems.VOHASARITE.get())
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.VOHASSARYTE_LEGGINGS.get())
                .pattern("VVV")
                .pattern("V V")
                .pattern("V V")
                .define('V', ModItems.VOHASARITE.get())
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.VOHASSARYTE_BOOTS.get())
                .pattern("V V")
                .pattern("V V")
                .define('V', ModItems.VOHASARITE.get())
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.VOHASSARYTE_PICKAXE.get())
                .pattern("VVV")
                .pattern(" S ")
                .pattern(" S ")
                .define('V', ModItems.VOHASARITE.get())
                .define('S', Items.STICK)
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.VOHASSARYTE_AXE.get())
                .pattern("VV")
                .pattern("VS")
                .pattern(" S")
                .define('V', ModItems.VOHASARITE.get())
                .define('S', Items.STICK)
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.VOHASSARYTE_SHOVEL.get())
                .pattern("V")
                .pattern("S")
                .pattern("S")
                .define('V', ModItems.VOHASARITE.get())
                .define('S', Items.STICK)
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.VOHASSARYTE_SWORD.get())
                .pattern("V")
                .pattern("V")
                .pattern("S")
                .define('V', ModItems.VOHASARITE.get())
                .define('S', Items.STICK)
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.VOHASSARYTE_HOE.get())
                .pattern("VV")
                .pattern(" S")
                .pattern(" S")
                .define('V', ModItems.VOHASARITE.get())
                .define('S', Items.STICK)
                .unlockedBy("has_vohasarite", has(ModItems.VOHASARITE))
                .save(recipeOutput);
    }
}
