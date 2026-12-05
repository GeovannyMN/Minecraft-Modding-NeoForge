package net.galak.vohasar.gametest;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.block.custom.VohasarLeavesBlock;
import net.galak.vohasar.worldgen.ModConfiguredFeatures;
import net.galak.vohasar.worldgen.feature.VohasarPalmFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Game tests das folhas de vohasar: a copa fica de pé enquanto existe tronco, cai quando o tronco some,
 * e o teto de suporte é de fato maior que a haste mais longa da palmeira.
 * <p>
 * Usa a estrutura vazia {@code data/vohasarpro/structure/empty.nbt} (32x32x32 de ar).
 */
@GameTestHolder(Vohasar.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VohasarLeavesGameTests {

    private static final String BATCH = "vohasar_leaves";
    private static final int TEMPLATE_SIZE = 32;

    /** Raiz do tronco de teste; as folhas seguem em +x até {@link #CHAIN_LENGTH}. */
    private static final BlockPos TRUNK = new BlockPos(1, 2, 1);

    /** Corrente do tamanho da haste mais longa: se o teto de suporte encolher, este teste quebra. */
    private static final int CHAIN_LENGTH = VohasarPalmFeature.MAX_FROND_REACH;

    private VohasarLeavesGameTests() {
    }

    @GameTest(template = "empty", batch = BATCH, timeoutTicks = 200)
    public static void longest_frond_keeps_support(GameTestHelper helper) {
        buildFrond(helper);

        helper.runAfterDelay(2 * CHAIN_LENGTH, () -> {
            for (int distance = 1; distance <= CHAIN_LENGTH; distance++) {
                helper.assertBlockProperty(TRUNK.offset(distance, 0, 0), VohasarLeavesBlock.SUPPORT, distance);
            }

            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = BATCH, timeoutTicks = 200)
    public static void frond_decays_when_trunk_removed(GameTestHelper helper) {
        buildFrond(helper);

        helper.runAfterDelay(CHAIN_LENGTH, () -> {
            helper.setBlock(TRUNK, Blocks.AIR);

            // Sem apoio cada folha sobe 1 de suporte por tick até o sentinela, e aí cai.
            helper.runAfterDelay(VohasarLeavesBlock.UNSUPPORTED + CHAIN_LENGTH, () -> {
                for (int distance = 1; distance <= CHAIN_LENGTH; distance++) {
                    helper.assertBlockNotPresent(ModBlocks.VOHASAR_LEAVES.get(), TRUNK.offset(distance, 0, 0));
                }

                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty", batch = BATCH, timeoutTicks = 40)
    public static void isolated_leaf_decays(GameTestHelper helper) {
        BlockPos pos = new BlockPos(5, 6, 5);
        helper.setBlock(pos, ModBlocks.VOHASAR_LEAVES.get());
        helper.assertBlockProperty(pos, VohasarLeavesBlock.SUPPORT, VohasarLeavesBlock.UNSUPPORTED);

        // Nasce no sentinela e o tick agendado pelo onPlace já a remove.
        helper.runAfterDelay(5, () -> {
            helper.assertBlockNotPresent(ModBlocks.VOHASAR_LEAVES.get(), pos);
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = BATCH, timeoutTicks = 200)
    public static void generated_palm_does_not_decay(GameTestHelper helper) {
        BlockPos base = new BlockPos(16, 1, 16);
        helper.setBlock(base.below(), Blocks.DIRT);
        helper.setBlock(base, Blocks.AIR);

        ServerLevel level = helper.getLevel();
        ConfiguredFeature<?, ?> palm = level.registryAccess()
                .registryOrThrow(Registries.CONFIGURED_FEATURE)
                .getHolderOrThrow(ModConfiguredFeatures.VOHASAR_PALM)
                .value();

        if (!palm.place(level, level.getChunkSource().getGenerator(), level.getRandom(), helper.absolutePos(base))) {
            helper.fail("a palmeira não cresceu no teste");
            return;
        }

        List<BlockPos> leaves = findLeaves(helper);

        if (leaves.size() < 32) {
            helper.fail("esperava uma copa cheia, mas achei só " + leaves.size() + " folhas");
            return;
        }

        // Tempo de sobra para os suportes se assentarem; qualquer folha sem caminho já teria caído.
        helper.runAfterDelay(2 * CHAIN_LENGTH, () -> {
            for (BlockPos pos : leaves) {
                helper.assertBlockPresent(ModBlocks.VOHASAR_LEAVES.get(), pos);
            }

            helper.succeed();
        });
    }

    private static void buildFrond(GameTestHelper helper) {
        helper.setBlock(TRUNK, ModBlocks.VOHASAR_LOG.get());

        for (int distance = 1; distance <= CHAIN_LENGTH; distance++) {
            helper.setBlock(TRUNK.offset(distance, 0, 0), ModBlocks.VOHASAR_LEAVES.get());
        }
    }

    private static List<BlockPos> findLeaves(GameTestHelper helper) {
        List<BlockPos> found = new ArrayList<>();

        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0,
                TEMPLATE_SIZE - 1, TEMPLATE_SIZE - 1, TEMPLATE_SIZE - 1)) {
            if (helper.getBlockState(pos).is(ModBlocks.VOHASAR_LEAVES.get())) {
                found.add(pos.immutable());
            }
        }

        return found;
    }
}
