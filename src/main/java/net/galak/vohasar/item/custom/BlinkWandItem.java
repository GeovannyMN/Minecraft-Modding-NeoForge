package net.galak.vohasar.item.custom;

import net.galak.vohasar.Config;
import net.galak.vohasar.Vohasar;
import net.galak.vohasar.component.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A wand that dashes the player along the direction they are looking.
 *
 * <p>The wand holds {@link #MAX_CHARGES} independent charges. Every use spends one charge and gives
 * that single charge its own recharge ({@link #rechargeTicks()}, from
 * {@link Config#BLINK_WAND_RECHARGE_SECONDS}), so waiting the full recharge of every charge always
 * restores all of them, while using one charge early only delays that one. Recharge times are stored
 * as absolute game times in a synced item data component, which keeps the state on the stack (and
 * readable by the client HUD).
 *
 * <p>Every use also opens a {@value #FALL_IMMUNITY_TICKS} tick fall damage immunity, counted from the
 * last charge spent; see {@link BlinkWandHandler}, which runs both the dash and the immunity.
 */
public class BlinkWandItem extends Item {

    /** How many dashes can be chained before the wand needs to recharge. */
    public static final int MAX_CHARGES = 3;

    /** Durability asked for in the item registration. */
    public static final int DURABILITY = 963;
    /** Distance the dash covers in blocks at the reference movement speed. */
    public static final double DASH_DISTANCE_BLOCKS = 25.0;
    /**
     * Ticks the dash is sustained for. The game drags velocity differently on the ground and in the
     * air, so the dash is re-applied every tick instead of relying on a single impulse.
     */
    public static final int DASH_TICKS = 20;
    /** Fall damage immunity granted by every use, 5 seconds counted from the last charge spent. */
    public static final int FALL_IMMUNITY_TICKS = 100;

    /** Item model predicate the client raises while the dash runs: 1 for the first frame, 2 for the second. */
    public static final ResourceLocation DASH_FRAME_PREDICATE =
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "dashing_frame");
    /** Ticks each dash sprite is shown: the two frames swap every 5 ticks of the 20 tick dash. */
    public static final int DASH_FRAME_TICKS = 5;

    /** Hand travel of an unmodified player in blocks/tick, used as the dash reference speed. */
    private static final double REFERENCE_MOVEMENT_SPEED = 0.1;
    private static final List<Long> ALL_CHARGES_READY = List.of(0L, 0L, 0L);

    public BlinkWandItem(Properties properties) {
        super(properties);
    }

    /** Ticks a spent charge takes to come back, read from the config (10 s by default). */
    public static int rechargeTicks() {
        return Config.BLINK_WAND_RECHARGE_SECONDS.get() * 20;
    }

    /** Ready game time of each charge; a value at or below the current game time means "ready". */
    public static List<Long> rechargeTimes(ItemStack stack) {
        List<Long> times = stack.get(ModDataComponents.DASH_RECHARGES.get());
        if (times == null || times.size() != MAX_CHARGES) {
            return ALL_CHARGES_READY;
        }
        return times;
    }

    public static int availableCharges(ItemStack stack, long gameTime) {
        int available = 0;
        for (long readyAt : rechargeTimes(stack)) {
            if (readyAt <= gameTime) {
                available++;
            }
        }
        return available;
    }

    /**
     * Dash sprite of {@code stack} at {@code gameTime}, read by the client item model predicate: 0 for
     * the idle sprite, 1 for the first dash frame and 2 for the second. Every
     * {@link #DASH_FRAME_TICKS} ticks the frame flips until the dash is over.
     */
    public static float dashFrame(ItemStack stack, long gameTime) {
        Long startedAt = stack.get(ModDataComponents.DASH_STARTED_AT.get());
        if (startedAt == null) {
            return 0.0F;
        }

        long elapsed = gameTime - startedAt;
        if (elapsed < 0L || elapsed >= DASH_TICKS) {
            return 0.0F;
        }
        return elapsed / DASH_FRAME_TICKS % 2L == 0L ? 1.0F : 2.0F;
    }

    /**
     * Blocks the dash covers per tick for {@code player}: the reference distance scaled by movement
     * speed, split over {@link #DASH_TICKS} ticks.
     */
    public static double dashBlocksPerTick(Player player) {
        double movementSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        double speedFactor = Mth.clamp(movementSpeed / REFERENCE_MOVEMENT_SPEED, 0.5, 2.0);
        if (player.isSprinting()) {
            speedFactor *= 1.15;
        }
        return DASH_DISTANCE_BLOCKS * speedFactor / DASH_TICKS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }

        long now = level.getGameTime();
        List<Long> times = new ArrayList<>(rechargeTimes(stack));

        int spent = -1;
        for (int i = 0; i < times.size(); i++) {
            if (times.get(i) <= now) {
                spent = i;
                break;
            }
        }
        if (spent < 0) {
            // Every charge is still recharging: keep the wand silent and untouched.
            return InteractionResultHolder.fail(stack);
        }

        times.set(spent, now + rechargeTicks());
        stack.set(ModDataComponents.DASH_RECHARGES.get(), List.copyOf(times));
        stack.set(ModDataComponents.DASH_STARTED_AT.get(), now);

        BlinkWandHandler.startDash(player, player.getLookAngle(), now);
        stack.hurtAndBreak(Config.BLINK_WAND_DURABILITY_PER_USE.get(), (ServerLevel) level, player,
                item -> player.onEquippedItemBroken(item,
                        hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));

        return InteractionResultHolder.success(stack);
    }

    /** Prints whole numbers without a decimal part, so tooltips read "25" and "5" instead of "25.0". */
    private static String formatNumber(double value) {
        return value == Math.floor(value)
                ? String.valueOf((long) value)
                : String.format(Locale.ROOT, "%.1f", value);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents,
            TooltipFlag tooltipFlag) {
        long gameTime = context.level() == null ? 0L : context.level().getGameTime();
        int available = availableCharges(stack, gameTime);
        tooltipComponents.add(Component.translatable("tooltip.vohasarpro.blink_wand.charges", available, MAX_CHARGES)
                .withStyle(available > 0 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.DARK_GRAY));
        tooltipComponents.add(Component.translatable("tooltip.vohasarpro.blink_wand")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("tooltip.vohasarpro.blink_wand.distance",
                        formatNumber(DASH_DISTANCE_BLOCKS))
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("tooltip.vohasarpro.blink_wand.fall_immunity")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("tooltip.vohasarpro.blink_wand.recharge",
                        formatNumber(rechargeTicks() / 20.0))
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("tooltip.vohasarpro.blink_wand.durability_cost",
                        Config.BLINK_WAND_DURABILITY_PER_USE.get())
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
