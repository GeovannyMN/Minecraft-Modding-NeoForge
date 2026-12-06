package net.galak.vohasar.datagen;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {
    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Vohasar.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.VOHASARITE_BLOCK.get())
                .add(ModBlocks.VOHASARITE_ORE.get())
                .add(ModBlocks.VOHASARITE_DEEPSLATE_ORE.get())
                .add(ModBlocks.VOHASARITE_NETHER_ORE.get())
                .add(ModBlocks.VOHASARITE_END_ORE.get())
                .add(ModBlocks.MAGICAL_BLOCK.get())
                .add(ModBlocks.RAW_VOHASARITE_BLOCK.get())
                .add(ModBlocks.VOHASARITE_STAIR.get())
                .add(ModBlocks.VOHASARITE_SLAB.get())
                .add(ModBlocks.VOHASARITE_PRESSURE_PLATE.get())
                .add(ModBlocks.VOHASARITE_BUTTON.get())
                .add(ModBlocks.VOHASARITE_FENCE.get())
                .add(ModBlocks.VOHASARITE_FENCE_GATE.get())
                .add(ModBlocks.VOHASARITE_WALL.get())
                .add(ModBlocks.VOHASARITE_DOOR.get())
                .add(ModBlocks.VOHASARITE_TRAPDOOR.get())
                .add(ModBlocks.VOHASARITE_LAMP.get());

        // As pecas do conjunto sao recortes do bloco cheio, entao seguem o tier dele: pedem ferro.
        // Sem isso uma picareta de madeira dropa a escada mas nao o bloco de onde ela sai.
        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(ModBlocks.RAW_VOHASARITE_BLOCK.get())
                .add(ModBlocks.VOHASARITE_BLOCK.get())
                .add(ModBlocks.VOHASARITE_STAIR.get())
                .add(ModBlocks.VOHASARITE_SLAB.get())
                .add(ModBlocks.VOHASARITE_PRESSURE_PLATE.get())
                .add(ModBlocks.VOHASARITE_BUTTON.get())
                .add(ModBlocks.VOHASARITE_FENCE.get())
                .add(ModBlocks.VOHASARITE_FENCE_GATE.get())
                .add(ModBlocks.VOHASARITE_WALL.get())
                .add(ModBlocks.VOHASARITE_DOOR.get())
                .add(ModBlocks.VOHASARITE_TRAPDOOR.get())
                .add(ModBlocks.VOHASARITE_LAMP.get());

        // O minerio de pedra e o ponto de entrada da progressao: pede diamante, e e dele que sai a
        // vohasarita inicial. Os outros tres estao em needs_vohassaryte_tool e pedem o tier acima.
        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(ModBlocks.VOHASARITE_ORE.get());

        tag(BlockTags.FENCES)
                .add(ModBlocks.VOHASARITE_FENCE.get());

        tag(BlockTags.FENCE_GATES)
                .add(ModBlocks.VOHASARITE_FENCE_GATE.get());

        tag(BlockTags.WALLS)
                .add(ModBlocks.VOHASARITE_WALL.get());

        // Estes tres minerios so caem com ferramenta de vohassaryte: ficam no incorrect das tags
        // de diamante e netherita (abaixo), entao exigem o tier acima. O minerio de pedra fica de
        // fora para a progressao ter como comecar com ferro.
        tag(ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL)
                .add(ModBlocks.VOHASARITE_DEEPSLATE_ORE.get())
                .add(ModBlocks.VOHASARITE_NETHER_ORE.get())
                .add(ModBlocks.VOHASARITE_END_ORE.get());

        // needs_vohassaryte_tool precisa ser recusada por TODO tier abaixo de vohassaryte. Se entrar
        // so no incorrect de diamante e netherita, ferro, pedra, madeira e ouro continuam dropando o
        // bloco - pior que nao ter gate nenhum, porque inverte a progressao.
        tag(BlockTags.INCORRECT_FOR_WOODEN_TOOL)
                .addTag(ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL);

        tag(BlockTags.INCORRECT_FOR_STONE_TOOL)
                .addTag(ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL);

        tag(BlockTags.INCORRECT_FOR_IRON_TOOL)
                .addTag(ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL);

        tag(BlockTags.INCORRECT_FOR_GOLD_TOOL)
                .addTag(ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL);

        tag(BlockTags.INCORRECT_FOR_DIAMOND_TOOL)
                .addTag(ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL);

        tag(BlockTags.INCORRECT_FOR_NETHERITE_TOOL)
                .addTag(ModTags.Blocks.NEEDS_VOHASSARYTE_TOOL);

        // mineable/axe já inclui #logs, #planks e #saplings; sword_efficient já inclui #leaves.
        // Só as folhas precisam de entrada própria em mineable/hoe.
        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(ModBlocks.VOHASAR_LEAVES.get());

        tag(BlockTags.LOGS)
                .add(ModBlocks.VOHASAR_LOG.get())
                .add(ModBlocks.STRIPPED_VOHASAR_LOG.get());

        tag(BlockTags.LOGS_THAT_BURN)
                .add(ModBlocks.VOHASAR_LOG.get())
                .add(ModBlocks.STRIPPED_VOHASAR_LOG.get());

        tag(BlockTags.PLANKS)
                .add(ModBlocks.VOHASAR_PLANKS.get());

        tag(BlockTags.LEAVES)
                .add(ModBlocks.VOHASAR_LEAVES.get());

        tag(BlockTags.SAPLINGS)
                .add(ModBlocks.VOHASAR_SAPLING.get());

        // As raizes novas entram nas mesmas tags das batatas e cenouras: crops/sword_efficient dao a
        // colheita acelerada com espada e a visibilidade para datapacks, e maintains_farmland impede a
        // terra de virar dirt com a planta ainda em cima.
        tag(BlockTags.CROPS)
                .add(ModBlocks.SWEET_POTATOES.get())
                .add(ModBlocks.CASSAVAS.get());

        tag(BlockTags.MAINTAINS_FARMLAND)
                .add(ModBlocks.SWEET_POTATOES.get())
                .add(ModBlocks.CASSAVAS.get());

        tag(BlockTags.SWORD_EFFICIENT)
                .add(ModBlocks.SWEET_POTATOES.get())
                .add(ModBlocks.CASSAVAS.get());
    }
}
