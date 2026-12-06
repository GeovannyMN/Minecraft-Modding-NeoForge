package net.galak.vohasar.entity;

import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

/**
 * Trade interaction of a Vohasar mob (unified mob plan, §2.4). Only the mob that trades implements
 * it; the 30% rule exists once, in the default below.
 */
public interface BarteringMob {

    int BARTER_CHANCE_PERCENT = 30;

    InteractionResult barter(Player player, InteractionHand hand);

    /** True when the offer succeeds. Pure, so a seeded {@link RandomSource} can pin it in a test. */
    default boolean rollBarter(RandomSource random) {
        return random.nextInt(100) < BARTER_CHANCE_PERCENT; // 30%
    }
}
