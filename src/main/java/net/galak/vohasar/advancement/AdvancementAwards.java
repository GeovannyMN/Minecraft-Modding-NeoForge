package net.galak.vohasar.advancement;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * The single door for achievements the code awards itself: the ones listed in
 * {@link AchievementTab#CODE_GRANTED}.
 *
 * <p>A code-granted achievement carries a {@code minecraft:impossible} criterion, so the game can never
 * complete it on its own; something on the server has to call this. Keeping the lookup and the award in one
 * place means every caller behaves the same when the advancement is missing.
 */
public final class AdvancementAwards {
    private AdvancementAwards() {
    }

    /**
     * Awards {@code advancement} to {@code player} for {@code criterion}.
     *
     * <p>Does nothing when the advancement is not loaded: a mistyped id or a disabled datapack drops the
     * award instead of throwing in the middle of a tick.
     */
    public static void award(ServerPlayer player, ResourceLocation advancement, String criterion) {
        AdvancementHolder holder = player.level().getServer().getAdvancements().get(advancement);
        if (holder != null) {
            player.getAdvancements().award(holder, criterion);
        }
    }
}
