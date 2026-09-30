package com.azzam.autobow.gui;

import com.azzam.autobow.AutoBowController;
import com.azzam.autobow.config.AutoBowConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class AutoBowHud {
    // Colors with full Alpha (0xFF) channel to ensure visibility in modern Minecraft DrawContext
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_GREEN = 0xFF55FF55;
    private static final int COLOR_GOLD  = 0xFFFFAA00;
    private static final int COLOR_RED   = 0xFFFF5555;
    private static final int COLOR_GRAY  = 0xFFAAAAAA;

    public static void render(DrawContext context, MinecraftClient client) {
        AutoBowConfig config = AutoBowConfig.getInstance();
        if (!config.showHud || client.options.hudHidden || client.player == null) {
            return;
        }

        boolean holdingBow = client.player.getMainHandStack().isOf(Items.BOW) || client.player.getOffHandStack().isOf(Items.BOW);
        if (!config.enabled && !holdingBow) {
            return;
        }

        TextRenderer textRenderer = client.textRenderer;
        int x = config.hudX;
        int y = config.hudY;

        String statusText = "AutoBow: " + (config.enabled ? "§a[ON]" : "§c[OFF]");
        String durabilityText = null;
        String ammoText = null;
        String assistText = config.compensateTrajectory ? "Trajectory: §b[Drop Assist ON]" : null;
        int durColor = COLOR_WHITE;

        ItemStack bow = null;
        if (client.player.getMainHandStack().isOf(Items.BOW)) {
            bow = client.player.getMainHandStack();
        } else if (client.player.getOffHandStack().isOf(Items.BOW)) {
            bow = client.player.getOffHandStack();
        }

        if (bow != null && bow.isDamageable()) {
            int maxDur = bow.getMaxDamage();
            int curDur = maxDur - bow.getDamage();
            boolean mending = AutoBowController.hasMending(bow);
            boolean infinity = AutoBowController.hasInfinity(bow);

            String enchTag = mending ? " §b[Mending]" : (infinity ? " §d[Infinity]" : "");
            durabilityText = "Bow: " + curDur + "/" + maxDur + enchTag;

            if (curDur <= config.durabilityThreshold) {
                durColor = COLOR_RED;
            } else if (curDur <= config.durabilityThreshold * 2) {
                durColor = COLOR_GOLD;
            } else {
                durColor = COLOR_GREEN;
            }

            int arrows = AutoBowController.getArrowCount(client.player);
            if (infinity) {
                boolean hasArrow = AutoBowController.hasRegularArrow(client.player);
                ammoText = "Ammo: " + (hasArrow ? "§a∞ (Ready)" : "§cNeed 1 Arrow");
            } else {
                ammoText = "Ammo: " + (arrows > 0 ? "§e" + arrows + " arrows" : "§c0 (Empty)");
            }
        }

        int width = textRenderer.getWidth(statusText);
        if (durabilityText != null) {
            width = Math.max(width, textRenderer.getWidth(durabilityText));
        }
        if (ammoText != null) {
            width = Math.max(width, textRenderer.getWidth(ammoText));
        }
        if (assistText != null && config.enabled) {
            width = Math.max(width, textRenderer.getWidth(assistText));
        }

        int lineCount = 1;
        if (durabilityText != null) lineCount++;
        if (ammoText != null) lineCount++;
        if (assistText != null && config.enabled) lineCount++;

        int height = lineCount * 11 + 2;

        // Dark background box
        context.fill(x - 4, y - 4, x + width + 4, y + height - 1, 0x80000000);

        int curY = y;
        // Status Line
        context.drawTextWithShadow(textRenderer, Text.literal(statusText), x, curY, COLOR_WHITE);
        curY += 11;

        // Durability Line
        if (durabilityText != null) {
            context.drawTextWithShadow(textRenderer, Text.literal(durabilityText), x, curY, durColor);
            curY += 11;
        }

        // Ammo Line
        if (ammoText != null) {
            context.drawTextWithShadow(textRenderer, Text.literal(ammoText), x, curY, COLOR_WHITE);
            curY += 11;
        }

        // Trajectory Assist Line
        if (assistText != null && config.enabled) {
            context.drawTextWithShadow(textRenderer, Text.literal(assistText), x, curY, COLOR_GRAY);
        }
    }
}
