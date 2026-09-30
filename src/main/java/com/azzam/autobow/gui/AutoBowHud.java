package com.azzam.autobow.gui;

import com.azzam.autobow.AutoBowController;
import com.azzam.autobow.config.AutoBowConfig;
import com.azzam.autobow.config.HudPosition;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class AutoBowHud {
    // 32-bit ARGB colors (full alpha 0xFF)
    public static final int COLOR_WHITE = 0xFFFFFFFF;
    public static final int COLOR_GREEN = 0xFF55FF55;
    public static final int COLOR_GOLD  = 0xFFFFAA00;
    public static final int COLOR_RED   = 0xFFFF5555;
    public static final int COLOR_AQUA  = 0xFF55FFFF;
    public static final int COLOR_GRAY  = 0xFFAAAAAA;

    public static void render(DrawContext context, MinecraftClient client) {
        AutoBowConfig config = AutoBowConfig.getInstance();
        if (!config.showHud || client.options.hudHidden || client.player == null) {
            return;
        }

        boolean holdingBow = client.player.getMainHandStack().isOf(Items.BOW) || client.player.getOffHandStack().isOf(Items.BOW);
        if (!config.enabled && !holdingBow) {
            return;
        }

        renderHudBox(context, client, config, -1, -1, false);
    }

    public static int[] renderHudBox(DrawContext context, MinecraftClient client, AutoBowConfig config, int overrideX, int overrideY, boolean isEditing) {
        TextRenderer textRenderer = client.textRenderer;

        String statusText = "AutoBow: " + (config.enabled ? "§a[ON]" : "§c[OFF]");
        String durabilityText = null;
        String ammoText = null;
        String assistText = config.compensateTrajectory ? "Trajectory: §b[Drop Assist ON]" : null;
        int durColor = COLOR_WHITE;

        ItemStack bow = null;
        if (client.player != null) {
            if (client.player.getMainHandStack().isOf(Items.BOW)) {
                bow = client.player.getMainHandStack();
            } else if (client.player.getOffHandStack().isOf(Items.BOW)) {
                bow = client.player.getOffHandStack();
            }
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
        } else if (isEditing) {
            // Preview lines for the edit screen
            durabilityText = "Bow: 350/384 §b[Mending]";
            ammoText = "Ammo: §e48 arrows";
            durColor = COLOR_GREEN;
        }

        int width = textRenderer.getWidth(statusText);
        if (durabilityText != null) {
            width = Math.max(width, textRenderer.getWidth(durabilityText));
        }
        if (ammoText != null) {
            width = Math.max(width, textRenderer.getWidth(ammoText));
        }
        if (assistText != null && (config.enabled || isEditing)) {
            width = Math.max(width, textRenderer.getWidth(assistText));
        }

        int lineCount = 1;
        if (durabilityText != null) lineCount++;
        if (ammoText != null) lineCount++;
        if (assistText != null && (config.enabled || isEditing)) lineCount++;

        int height = lineCount * 11 + 2;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int x;
        int y;

        if (overrideX >= 0 && overrideY >= 0) {
            x = overrideX;
            y = overrideY;
        } else {
            HudPosition pos = config.hudPosition != null ? config.hudPosition : HudPosition.TOP_LEFT;
            switch (pos) {
                case TOP_RIGHT:
                    x = screenWidth - width - 12;
                    y = 10;
                    break;
                case BOTTOM_LEFT:
                    x = 10;
                    y = screenHeight - height - 12;
                    break;
                case BOTTOM_RIGHT:
                    x = screenWidth - width - 12;
                    y = screenHeight - height - 12;
                    break;
                case CUSTOM:
                    x = Math.max(0, Math.min(screenWidth - width - 6, config.hudX));
                    y = Math.max(0, Math.min(screenHeight - height - 6, config.hudY));
                    break;
                case TOP_LEFT:
                default:
                    x = 10;
                    y = 10;
                    break;
            }
        }

        // Draw background box
        context.fill(x - 4, y - 4, x + width + 4, y + height - 1, isEditing ? 0xB0102030 : 0x80000000);

        if (isEditing) {
            // Draw cyan border when in edit/drag mode
            int boxX1 = x - 4;
            int boxY1 = y - 4;
            int boxX2 = x + width + 4;
            int boxY2 = y + height - 1;
            context.fill(boxX1, boxY1, boxX2, boxY1 + 1, COLOR_AQUA);
            context.fill(boxX1, boxY2 - 1, boxX2, boxY2, COLOR_AQUA);
            context.fill(boxX1, boxY1, boxX1 + 1, boxY2, COLOR_AQUA);
            context.fill(boxX2 - 1, boxY1, boxX2, boxY2, COLOR_AQUA);
        }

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
        if (assistText != null && (config.enabled || isEditing)) {
            context.drawTextWithShadow(textRenderer, Text.literal(assistText), x, curY, COLOR_GRAY);
        }

        return new int[]{x, y, width + 8, height + 3};
    }
}
