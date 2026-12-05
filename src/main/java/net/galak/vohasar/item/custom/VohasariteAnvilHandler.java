package net.galak.vohasar.item.custom;

import net.galak.vohasar.Config;
import net.galak.vohasar.Vohasar;
import net.galak.vohasar.util.ModTags;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

/**
 * Halves the experience an anvil asks to add an enchantment to an item made of vohasarite: a cost of
 * 10 becomes 5, 20 becomes 10 and 50 becomes 25.
 *
 * <p>Only an operation that brings enchantments counts (an enchanted book, or an enchanted item being
 * combined); a repair or a rename keeps the full cost, which is what the anvil asks for without the
 * mod. The floor is one level, so an operation that already costs one level keeps costing one, and a
 * free operation is left free instead of being turned into a charge. Which items count is decided by
 * {@link ModTags.Items#VOHASARITE_ITEMS}, so new vohasarite gear only has to be added to that tag. An
 * odd cost is rounded down, never above half.
 *
 * <p>The whole discount can be switched off with {@link Config#HALVE_VOHASARITE_ANVIL_COST}, which
 * restores the cost the anvil would ask for without the mod.
 */
@EventBusSubscriber(modid = Vohasar.MOD_ID)
public final class VohasariteAnvilHandler {

    private VohasariteAnvilHandler() {
    }

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        if (Config.HALVE_VOHASARITE_ANVIL_COST.get()
                && event.getCost() > 0
                && event.getLeft().is(ModTags.Items.VOHASARITE_ITEMS)
                && !EnchantmentHelper.getEnchantmentsForCrafting(event.getRight()).isEmpty()) {
            event.setCost(Math.max(1, event.getCost() / 2));
        }
    }
}
