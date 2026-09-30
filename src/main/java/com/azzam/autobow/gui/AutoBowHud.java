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
        int durColor = 0xFFFFFF;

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
                durColor = 0xFF5555; // Red
            } else if (curDur <= config.durabilityThreshold * 2) {
                durColor = 0xFFAA00; // Gold
            } else {
                durColor = 0x55FF55; // Green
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

        int height = 12;
        if (durabilityText != null) height += 11;
        if (ammoText != null) height += 11;

        // Dark background box
        context.fill(x - 3, y - 3, x + width + 3, y + height, 0x80000000);

        int curY = y;
        // Status Line
        context.drawTextWithShadow(textRenderer, Text.literal(statusText), x, curY, 0xFFFFFF);
        curY += 11;

        // Durability Line
        if (durabilityText != null) {
            context.drawTextWithShadow(textRenderer, Text.literal(durabilityText), x, curY, durColor);
            curY += 11;
        }

        // Ammo Line
        if (ammoText != null) {
            context.drawTextWithShadow(textRenderer, Text.literal(ammoText), x, curY, 0xFFFFFF);
        }
    }
}
