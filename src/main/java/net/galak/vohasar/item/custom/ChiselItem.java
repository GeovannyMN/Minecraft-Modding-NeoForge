package net.galak.vohasar.item.custom;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.particle.ModParticles;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public class ChiselItem extends Item {
    /** Item model predicate the client raises when the chisel is nearly worn out. */
    public static final ResourceLocation WORN_MODEL_PREDICATE =
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "worn");

    /** The worn sprite shows up once this fraction of the durability is left. */
    private static final float WORN_REMAINING_FRACTION = 0.25F;

    private static final Map<Block, Block> CHISEL_MAP =
            Map.of(
                    Blocks.STONE, Blocks.STONE_BRICKS,
                    Blocks.NETHERRACK, Blocks.NETHER_BRICKS,
                    Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_STONE_BRICKS,
                    Blocks.DEEPSLATE, Blocks.DEEPSLATE_BRICKS,
                    Blocks.IRON_BLOCK, ModBlocks.VOHASARITE_BLOCK.get()
            );


    public ChiselItem(Properties properties) {
        super(properties);
    }


    /** True when the given chisel has at most a quarter of its durability left. */
    public static boolean isWorn(ItemStack stack) {
        int maxDamage = stack.getMaxDamage();
        if (maxDamage <= 0 || !stack.isDamaged()) {
            return false;
        }

        int remaining = maxDamage - stack.getDamageValue();
        return remaining <= Math.max(1, Math.round(maxDamage * WORN_REMAINING_FRACTION));
    }


    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        Block block = level.getBlockState(clicked).getBlock();

        if (CHISEL_MAP.containsKey(block))
        {
            if (!level.isClientSide())
            {
                level.setBlockAndUpdate(context.getClickedPos(),
                        CHISEL_MAP.get(block).defaultBlockState());

                Player player = context.getPlayer();
                context.getItemInHand().hurtAndBreak(1, ((ServerLevel) level), player,
                        item -> {
                            if (player != null) {
                                player.onEquippedItemBroken(item, EquipmentSlot.MAINHAND);
                            }
                        });

                level.playSound(null, context.getClickedPos(), SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS);

                ((ServerLevel) level).sendParticles(
                        ModParticles.VOHASAR_PARTICLES.get(),
                        context.getClickedPos().getX() + 0.5,
                        context.getClickedPos().getY() + 1.0,
                        context.getClickedPos().getZ() + 0.5,
                        5, 0 , 0, 0, 3
                );

            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (Screen.hasShiftDown()) {
            tooltipComponents.add(Component.translatable("tooltip.vohasarpro.chisel.shift_down"));
        } else {
            tooltipComponents.add(Component.translatable("tooltip.vohasarpro.chisel", stack.getMaxDamage()));
        }

        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
