package net.galak.vohasar.block.custom;

import com.mojang.serialization.MapCodec;
import net.galak.vohasar.worldgen.feature.VohasarPalmFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;

/**
 * Folhas de vohasar: contam os passos de vizinho de face até o log mais próximo, com um teto maior que
 * o do {@link LeavesBlock} vanilla (1 a 7), porque a copa da palmeira chega a
 * {@link VohasarPalmFeature#MAX_FROND_REACH} blocos do tronco.
 * <p>
 * Log vale 0, folha vale o próprio suporte, e o {@code tick} recalcula o menor vizinho mais 1 — a mesma
 * conta do vanilla. {@link #UNSUPPORTED} é o sentinela de "não achei caminho até um log": a folha nesse
 * estado é removida no próprio tick, então a copa cai em cascata quando o tronco some e uma folha
 * largada no ar some na hora, sem depender de tick aleatório.
 * <p>
 * O {@code DISTANCE} herdado do vanilla fica sempre em 7 e não é usado; o {@code PERSISTENT} continua
 * valendo para folhas colhidas com tesoura. Como ele fica em 7, o {@code randomTick} do
 * {@link LeavesBlock} derrubaria a copa inteira em poucos segundos, então o tick aleatório é desligado
 * nas duas pontas: o nível não sorteia a folha e o {@code randomTick} não faz nada.
 */
public class VohasarLeavesBlock extends LeavesBlock {

    /** Um acima da haste mais longa: toda folha da copa cabe na faixa 1..{@code UNSUPPORTED - 1}. */
    public static final int UNSUPPORTED = VohasarPalmFeature.MAX_FROND_REACH + 1;

    public static final IntegerProperty SUPPORT = IntegerProperty.create("vohasar_support", 1, UNSUPPORTED);

    private static final MapCodec<VohasarLeavesBlock> CODEC = simpleCodec(VohasarLeavesBlock::new);

    public VohasarLeavesBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(SUPPORT, UNSUPPORTED));
    }

    @Override
    public MapCodec<? extends LeavesBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SUPPORT);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        // A folha nasce no sentinela; o tick seguinte troca pelo suporte real (ou a remove).
        if (!state.getValue(PERSISTENT)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level,
                                     BlockPos currentPos, BlockPos facingPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        if (!state.getValue(PERSISTENT)) {
            level.scheduleTick(currentPos, this, 1);
        }

        return state;
    }

    /** O decaimento é só pelo tick agendado; sortear a folha para tick aleatório só gastaria trabalho. */
    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return false;
    }

    /**
     * O {@code randomTick} do vanilla usa o {@code DISTANCE} (aqui travado em 7) e derrubaria toda folha
     * não persistente. O decaimento deste bloco é o sentinela do {@link #tick}, então não há nada a fazer.
     */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int support = computeSupport(level, pos);

        if (support == UNSUPPORTED && !state.getValue(PERSISTENT)) {
            dropResources(state, level, pos);
            level.removeBlock(pos, false);
        } else if (support != state.getValue(SUPPORT)) {
            level.setBlock(pos, state.setValue(SUPPORT, support), 3);
        }
    }

    /** Menor suporte dos seis vizinhos de face mais 1; o teto é {@link #UNSUPPORTED}. */
    private static int computeSupport(LevelAccessor level, BlockPos pos) {
        int support = UNSUPPORTED;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (Direction direction : Direction.values()) {
            cursor.setWithOffset(pos, direction);
            support = Math.min(support, supportOf(level.getBlockState(cursor)) + 1);

            if (support == 1) {
                return 1;
            }
        }

        return support;
    }

    private static int supportOf(BlockState neighbour) {
        if (neighbour.is(BlockTags.LOGS)) {
            return 0;
        }

        if (neighbour.getBlock() instanceof VohasarLeavesBlock) {
            return neighbour.getValue(SUPPORT);
        }

        return UNSUPPORTED;
    }
}
