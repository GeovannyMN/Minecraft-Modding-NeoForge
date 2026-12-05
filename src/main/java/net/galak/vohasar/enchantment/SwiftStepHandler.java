package net.galak.vohasar.enchantment;

import net.galak.vohasar.Vohasar;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Applies the {@code vohasarpro:swift_step} armor enchantment: the Speed level depends on how many
 * of the four armor slots are enchanted, not on the level written on a single piece.
 * <p>
 * 1 piece = Speed I (amplifier 0), 2 or 3 pieces = Speed II (amplifier 1), 4 pieces = Speed III (amplifier 2).
 */
@EventBusSubscriber(modid = Vohasar.MOD_ID)
public final class SwiftStepHandler {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    /** Long enough to survive a few missed ticks, short enough to fade quickly once the armor is removed. */
    private static final int EFFECT_DURATION = 100;
    private static final int REFRESH_THRESHOLD = 40;
    /**
     * Amplifier each player last had applied by this enchantment. A Speed effect whose amplifier does
     * not match the tracked value came from somewhere else (a potion, a beacon, ...) and is left alone.
     */
    private static final Map<UUID, Integer> APPLIED_AMPLIFIERS = new ConcurrentHashMap<>();

    private SwiftStepHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        int amplifier = speedAmplifier(countEnchantedPieces(player));
        if (amplifier < 0) {
            clearTracking(player.getUUID());
            return;
        }

        applySpeed(player, amplifier);
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        clearTracking(event.getEntity().getUUID());
    }

    /** Forgets which amplifier was last applied to {@code playerId}, so a stale entry cannot outlive its effect. */
    public static void clearTracking(UUID playerId) {
        APPLIED_AMPLIFIERS.remove(playerId);
    }

    private static int countEnchantedPieces(ServerPlayer player) {
        Holder<Enchantment> enchantment = player.serverLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.SWIFT_STEP);

        int pieces = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack) > 0) {
                pieces++;
            }
        }
        return pieces;
    }

    /** Speed amplifier (0 = Speed I) granted by the given number of enchanted armor pieces, -1 for none. */
    public static int speedAmplifier(int enchantedPieces) {
        if (enchantedPieces <= 0) {
            return -1;
        }
        if (enchantedPieces >= 4) {
            return 2;
        }
        if (enchantedPieces >= 2) {
            return 1;
        }
        return 0;
    }

    /** True when the tracked amplifier identifies {@code current} as an effect this enchantment applied. */
    public static boolean isOwnEffect(MobEffectInstance current, Integer appliedAmplifier) {
        return current != null && appliedAmplifier != null && current.getAmplifier() == appliedAmplifier;
    }

    private static void applySpeed(ServerPlayer player, int amplifier) {
        UUID playerId = player.getUUID();
        MobEffectInstance current = player.getEffect(MobEffects.MOVEMENT_SPEED);
        boolean ours = isOwnEffect(current, APPLIED_AMPLIFIERS.get(playerId));

        if (current != null) {
            if (current.getAmplifier() > amplifier) {
                if (!ours) {
                    // A stronger Speed from another source must not be removed or weakened.
                    APPLIED_AMPLIFIERS.remove(playerId);
                    return;
                }
                // MobEffectInstance#update only ever strengthens an effect, so a lower amplifier has to clear it first.
                player.removeEffect(MobEffects.MOVEMENT_SPEED);
            } else if (current.getAmplifier() == amplifier && current.getDuration() > REFRESH_THRESHOLD) {
                return;
            }
        }

        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, EFFECT_DURATION, amplifier,
                false, false, true));

        // A weaker effect from another source is upgraded, but the merged instance is not ours to take away later.
        if (current == null || ours) {
            APPLIED_AMPLIFIERS.put(playerId, amplifier);
        } else {
            APPLIED_AMPLIFIERS.remove(playerId);
        }
    }
}
