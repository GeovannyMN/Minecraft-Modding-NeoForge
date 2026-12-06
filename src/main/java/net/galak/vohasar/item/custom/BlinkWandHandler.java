package net.galak.vohasar.item.custom;

import net.galak.vohasar.Config;
import net.galak.vohasar.Vohasar;
import net.galak.vohasar.advancement.AdvancementAwards;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runs the dash and the fall damage immunity granted by the {@link BlinkWandItem}.
 *
 * <p>A single velocity impulse would not cover a fixed distance: the game drags the velocity
 * differently on the ground and in the air, so the same impulse travels a different number of
 * blocks in each case. The dash is therefore sustained for {@link BlinkWandItem#DASH_TICKS} ticks,
 * re-applying the velocity every tick so the player always covers the same distance per tick.
 *
 * <p>Every successful charge also opens a {@link BlinkWandItem#FALL_IMMUNITY_TICKS} tick window,
 * counted from that use. The window is stored as the game time it ends at, never as a boolean, so a
 * missed tick, a death or a reconnect can only leave an entry that has already expired: the entry is
 * dropped on the first tick that finds both the dash and the window over.
 *
 * <p>The immunity is enforced in two places. Clearing the fall distance every tick keeps the window
 * from being charged for falling done inside it, and cancelling the fall damage itself covers a
 * landing that happens in the same tick as the movement: the game moves the player and applies the
 * landing damage before the player tick event runs, so a terminal speed landing can carry more than
 * the three blocks that start to hurt even though the distance was cleared one tick earlier.
 *
 * <p>A fall that starts inside the window keeps the immunity until the landing, however long the fall
 * takes: a dash high enough can fall for longer than the window lasts, and cutting the protection at
 * the window's end would kill the player with the height the dash itself bought.
 *
 * <p>An upward dash ends when its next step would pass the world's build limit, so a dash near the top
 * of the world parks the player just below the ceiling instead of pushing them out of it.
 */
@EventBusSubscriber(modid = Vohasar.MOD_ID)
public final class BlinkWandHandler {

    /** Blocks kept below the world ceiling, so an upward dash cannot push the player out of it. */
    public static final double CEILING_MARGIN = 3.0;

    private static final ResourceLocation HIGH_ALTITUDE_ADVANCEMENT =
            ResourceLocation.fromNamespaceAndPath(Vohasar.MOD_ID, "voahassando_alto");

    /** Dash and immunity window of each player, in a single entry that lives as long as either is needed. */
    private static final Map<UUID, WandState> STATES = new ConcurrentHashMap<>();

    private BlinkWandHandler() {
    }

    /** One player's dash and immunity window; {@code ticksLeft} counts down as the server ticks the player. */
    private static final class WandState {
        private final Vec3 direction;
        private final double blocksPerTick;
        private final long immuneUntil;
        private int ticksLeft;
        /** Set once a fall starts inside the window; keeps the fall immune until the landing. */
        private boolean fallProtected;

        private WandState(Vec3 direction, double blocksPerTick, int ticksLeft, long immuneUntil) {
            this.direction = direction;
            this.blocksPerTick = blocksPerTick;
            this.ticksLeft = ticksLeft;
            this.immuneUntil = immuneUntil;
        }

        private boolean immuneAt(long gameTime) {
            return fallProtected || gameTime < immuneUntil;
        }
    }

    /** Starts a dash and opens the fall immunity window for {@code gameTime}. */
    public static void startDash(Player player, Vec3 direction, long gameTime) {
        Vec3 heading = direction.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : direction.normalize();
        STATES.put(player.getUUID(), new WandState(heading, BlinkWandItem.dashBlocksPerTick(player),
                BlinkWandItem.DASH_TICKS, gameTime + BlinkWandItem.FALL_IMMUNITY_TICKS));
        player.resetFallDistance();
        emitStartEffect(player);
    }

    /** True while a dash started by this wand is still being pushed. */
    public static boolean isDashing(UUID playerId) {
        WandState state = STATES.get(playerId);
        return state != null && state.ticksLeft > 0;
    }

    /** True while the window opened by the last use is still open at {@code gameTime}. */
    public static boolean isFallImmune(UUID playerId, long gameTime) {
        WandState state = STATES.get(playerId);
        return state != null && state.immuneAt(gameTime);
    }

    /** Forgets the dash and the immunity window of a player. */
    public static void clear(UUID playerId) {
        STATES.remove(playerId);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        WandState state = STATES.get(player.getUUID());
        if (state == null) {
            return;
        }

        long gameTime = player.level().getGameTime();
        if (state.fallProtected && player.onGround()) {
            // The protected fall is over; the next one has to hurt again.
            state.fallProtected = false;
        }
        if (gameTime < state.immuneUntil) {
            awardHighAltitude(player);
        }
        if (state.immuneAt(gameTime)) {
            // The engine accumulates fall distance while the player falls, before this event runs;
            // clearing it every tick leaves nothing for the landing to hurt with.
            player.resetFallDistance();
            if (!player.onGround() && player.getDeltaMovement().y < 0.0) {
                // The fall started inside the window, so it stays immune until the landing.
                state.fallProtected = true;
            }
        }
        if (state.ticksLeft > 0) {
            if (reachesCeiling(player, state)) {
                // Ends the dash below the build limit instead of pushing the player out of the world.
                state.ticksLeft = 0;
                player.setDeltaMovement(Vec3.ZERO);
            } else {
                player.setDeltaMovement(state.direction.scale(state.blocksPerTick));
                // Required for the server to push the new velocity to the owning client.
                player.hurtMarked = true;
                state.ticksLeft--;
            }
        }
        if (state.ticksLeft <= 0 && !state.immuneAt(gameTime)) {
            STATES.remove(player.getUUID(), state);
        }
    }

    /**
     * True when the next step of an upward dash would pass the build limit. Only the vertical part
     * matters: a horizontal dash under the ceiling is harmless.
     */
    private static boolean reachesCeiling(ServerPlayer player, WandState state) {
        if (state.direction.y <= 0.0) {
            return false;
        }
        double ceiling = player.level().getMaxBuildHeight() - CEILING_MARGIN;
        return player.getY() + state.direction.y * state.blocksPerTick >= ceiling;
    }

    /**
     * Vetoes the fall damage of a landing inside the window. This has to be done on the damage event
     * rather than on the player tick: the game moves the player and hurts them before
     * {@link #onPlayerTick} sees the tick, so clearing the distance there is always one movement late.
     */
    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && isFallImmune(player.getUUID(), player.level().getGameTime())) {
            event.setCanceled(true);
        }
    }

    /**
     * Grants the advancement when the player is at least {@link Config#HIGH_ALTITUDE_Y} high during a
     * window opened by a use, so the height has to come together with a use of the wand.
     */
    private static void awardHighAltitude(ServerPlayer player) {
        if (player.getY() < Config.HIGH_ALTITUDE_Y.get()) {
            return;
        }
        AdvancementAwards.award(player, HIGH_ALTITUDE_ADVANCEMENT, "height");
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        clear(event.getEntity().getUUID());
    }

    private static void emitStartEffect(Player player) {
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    player.getX(), player.getY() + 0.8, player.getZ(),
                    24, 0.35, 0.5, 0.35, 0.02);
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_PEARL_THROW, SoundSource.PLAYERS, 0.8F, 1.4F);
    }
}
