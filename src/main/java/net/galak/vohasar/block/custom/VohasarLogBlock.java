package net.galak.vohasar.block.custom;

import net.galak.vohasar.block.ModBlocks;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;

/**
 * Log que pode ser descascado com machado.
 * <p>
 * O {@code AxeItem} do NeoForge não usa mais um mapa interno fixo para descobrir o resultado do
 * descascamento: ele chama {@link net.neoforged.neoforge.common.extensions.IBlockExtension#getToolModifiedState}
 * com {@link ItemAbilities#AXE_STRIP}. Sobrescrever esse método é a forma suportada de ensinar o
 * machado a descascar um bloco novo, sem access transformer e sem mixin.
 */
public class VohasarLogBlock extends RotatedPillarBlock {

    public VohasarLogBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockState getToolModifiedState(BlockState state, UseOnContext context,
                                                     ItemAbility itemAbility, boolean simulate) {
        if (itemAbility == ItemAbilities.AXE_STRIP
                && context.getItemInHand().canPerformAction(ItemAbilities.AXE_STRIP)) {
            return ModBlocks.STRIPPED_VOHASAR_LOG.get().defaultBlockState()
                    .setValue(AXIS, state.getValue(AXIS));
        }

        return super.getToolModifiedState(state, context, itemAbility, simulate);
    }
}
