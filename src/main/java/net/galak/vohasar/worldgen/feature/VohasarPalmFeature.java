package net.galak.vohasar.worldgen.feature;

import com.mojang.serialization.Codec;
import net.galak.vohasar.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Palmeira de vohasar: um tronco alto que sobe em trechos retos e faz um degrau de um bloco para o lado
 * entre eles, com as folhas no topo do tronco em oito hastes que descem ao se afastar do centro. As quatro
 * direções retas compartilham um comprimento sorteado, e as quatro diagonais compartilham outro.
 */
public class VohasarPalmFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MIN_HEIGHT = 15;
    private static final int MAX_HEIGHT = 20;

    // Comprimentos (mínimo, máximo) dos trechos retos, repetidos em ciclo: 3-4, 2-3, 4-5, 3-4, ...
    private static final int[][] STRAIGHT_SEGMENTS = {{3, 4}, {2, 3}, {4, 5}};

    // Comprimentos (mínimo, máximo) dos dois trechos horizontais sorteados de cada grupo de hastes de folhas.
    private static final int[] FIRST_FROND_RUN = {2, 3};
    private static final int[] SECOND_FROND_RUN = {1, 2};

    // As oito direções horizontais da copa, como deslocamento (x, z): as quatro retas e as quatro diagonais.
    private static final int[][] FROND_DIRECTIONS = {
            {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}
    };

    /**
     * Passos de vizinho de face do topo do tronco até a folha mais distante de uma haste. A haste corre
     * FIRST, SECOND + 1, 3 e 1 na horizontal (soma FIRST + SECOND + 5) e desce 1 + 2 + 1; na diagonal
     * cada passo horizontal vira dois de face. As folhas usam este número como base do teto de suporte,
     * então ele acompanha os comprimentos sorteados acima.
     */
    public static final int MAX_FROND_REACH =
            2 * (FIRST_FROND_RUN[1] + SECOND_FROND_RUN[1] + 5) + 4;

    public VohasarPalmFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        if (!canGrowInto(level, origin) || !isDirt(level.getBlockState(origin.below()))) {
            return false;
        }

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        List<BlockPos> trunk = buildTrunk(origin, lean, Mth.nextInt(random, MIN_HEIGHT, MAX_HEIGHT), random);

        // Nada é colocado se algum bloco do tronco estiver ocupado, para não substituir construções.
        for (BlockPos pos : trunk) {
            if (!canGrowInto(level, pos)) {
                return false;
            }
        }

        BlockState log = ModBlocks.VOHASAR_LOG.get().defaultBlockState();
        for (BlockPos pos : trunk) {
            setBlock(level, pos, log);
        }

        placeCanopy(level, random, trunk.get(trunk.size() - 1));
        return true;
    }

    private static List<BlockPos> buildTrunk(BlockPos origin, Direction lean, int height, RandomSource random) {
        List<BlockPos> trunk = new ArrayList<>(height);
        BlockPos.MutableBlockPos cursor = origin.mutable();
        trunk.add(cursor.immutable());

        for (int segment = 0; trunk.size() < height; segment++) {
            int[] bounds = STRAIGHT_SEGMENTS[segment % STRAIGHT_SEGMENTS.length];
            int length = Mth.nextInt(random, bounds[0], bounds[1]);

            for (int i = 0; i < length && trunk.size() < height; i++) {
                trunk.add(cursor.move(Direction.UP).immutable());
            }

            if (trunk.size() < height) {
                // O degrau usa dois blocos na mesma altura: um em cima da posição atual e outro na diagonal.
                trunk.add(cursor.move(Direction.UP).immutable());
            }

            if (trunk.size() < height) {
                trunk.add(cursor.move(lean).immutable());
            }
        }

        return trunk;
    }

    private void placeCanopy(WorldGenLevel level, RandomSource random, BlockPos top) {
        BlockState leaves = ModBlocks.VOHASAR_LEAVES.get().defaultBlockState();

        // Um sorteio por grupo: as quatro retas usam A e as quatro diagonais usam B.
        int straightFirst = Mth.nextInt(random, FIRST_FROND_RUN[0], FIRST_FROND_RUN[1]);
        int straightSecond = Mth.nextInt(random, SECOND_FROND_RUN[0], SECOND_FROND_RUN[1]);
        int diagonalFirst = Mth.nextInt(random, FIRST_FROND_RUN[0], FIRST_FROND_RUN[1]);
        int diagonalSecond = Mth.nextInt(random, SECOND_FROND_RUN[0], SECOND_FROND_RUN[1]);

        for (int[] direction : FROND_DIRECTIONS) {
            // Direção reta tem um dos eixos zerado; diagonal tem os dois.
            boolean straight = direction[0] == 0 || direction[1] == 0;

            placeFrond(level, top, direction[0], direction[1],
                    straight ? straightFirst : diagonalFirst, straight ? straightSecond : diagonalSecond, leaves);
        }
    }

    /**
     * Haste de folhas a partir do topo do tronco: 2-3 na horizontal, altura -1, 1-2 na horizontal mais 1,
     * 2 na vertical, 1 e 2 na horizontal, altura -1 e 1 na horizontal. Todo bloco do caminho recebe folha,
     * então os passos seguidos na mesma altura formam trechos contínuos.
     */
    private void placeFrond(WorldGenLevel level, BlockPos top, int dx, int dz, int firstRun, int secondRun,
                            BlockState leaves) {
        BlockPos.MutableBlockPos cursor = top.mutable();

        advance(level, cursor, dx, dz, firstRun, leaves);      // 2-3 na horizontal
        descend(level, cursor, 1, leaves);                     // altura -1
        advance(level, cursor, dx, dz, secondRun + 1, leaves); // 1-2 na horizontal e avança 1
        descend(level, cursor, 2, leaves);                     // 2 na vertical
        advance(level, cursor, dx, dz, 3, leaves);             // avança 1 e 2 na horizontal
        descend(level, cursor, 1, leaves);                     // altura -1
        advance(level, cursor, dx, dz, 1, leaves);             // 1 na horizontal
    }

    /**
     * Anda {@code steps} blocos na horizontal pondo folha no caminho. Na diagonal cada passo move um eixo
     * por vez, preenchendo a quina: a folha só se apoia em vizinho de face, então sem a quina a haste
     * diagonal ficaria pendurada. O contorno e o alcance não mudam.
     */
    private void advance(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int dx, int dz, int steps,
                         BlockState leaves) {
        for (int i = 0; i < steps; i++) {
            if (dx != 0) {
                place(level, cursor.move(dx, 0, 0), leaves);
            }

            if (dz != 0) {
                place(level, cursor.move(0, 0, dz), leaves);
            }
        }
    }

    private void descend(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int steps, BlockState leaves) {
        for (int i = 0; i < steps; i++) {
            place(level, cursor.move(Direction.DOWN), leaves);
        }
    }

    private void place(WorldGenLevel level, BlockPos pos, BlockState leaves) {
        if (canGrowInto(level, pos)) {
            setBlock(level, pos, leaves);
        }
    }

    private static boolean canGrowInto(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        // A muda ainda está na base quando a árvore cresce, então o que o vanilla permite substituir vale aqui.
        return state.canBeReplaced() || state.is(BlockTags.REPLACEABLE_BY_TREES) || state.is(BlockTags.SAPLINGS);
    }
}
