package net.galak.vohasar.client;

import net.galak.vohasar.item.ModItems;
import net.galak.vohasar.item.custom.BlinkWandItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Draws the blink wand charges just above the hotbar while the wand is held.
 *
 * <p>Each pip fills up as its own charge recharges; a full bright pip means the dash is available.
 */
public final class BlinkWandHud {

    private static final int PIP_WIDTH = 9;
    private static final int PIP_HEIGHT = 3;
    private static final int PIP_GAP = 3;
    private static final int BACKGROUND = 0xFF140F1E;
    private static final int BORDER = 0xC0000000;
    private static final int RECHARGING = 0xFF6B4FA0;
    private static final int READY = 0xFFC9A6F2;

    private BlinkWandHud() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        if (!stack.is(ModItems.BLINK_WAND.get())) {
            stack = player.getOffhandItem();
            if (!stack.is(ModItems.BLINK_WAND.get())) {
                return;
            }
        }

        long gameTime = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        List<Long> readyAt = BlinkWandItem.rechargeTimes(stack);

        int totalWidth = BlinkWandItem.MAX_CHARGES * PIP_WIDTH + (BlinkWandItem.MAX_CHARGES - 1) * PIP_GAP;
        int x = graphics.guiWidth() / 2 - totalWidth / 2;
        int y = graphics.guiHeight() - 49;

        for (int i = 0; i < BlinkWandItem.MAX_CHARGES; i++) {
            int pipX = x + i * (PIP_WIDTH + PIP_GAP);
            graphics.fill(pipX - 1, y - 1, pipX + PIP_WIDTH + 1, y + PIP_HEIGHT + 1, BORDER);
            graphics.fill(pipX, y, pipX + PIP_WIDTH, y + PIP_HEIGHT, BACKGROUND);

            long remaining = Math.max(0L, readyAt.get(i) - gameTime);
            int rechargeTicks = BlinkWandItem.rechargeTicks();
            float progress = rechargeTicks <= 0 ? 1.0F
                    : 1.0F - (float) remaining / rechargeTicks;
            int filled = Math.round(PIP_WIDTH * Mth.clamp(progress, 0.0F, 1.0F));
            if (filled > 0) {
                graphics.fill(pipX, y, pipX + filled, y + PIP_HEIGHT, remaining <= 0L ? READY : RECHARGING);
            }
        }
    }
}
