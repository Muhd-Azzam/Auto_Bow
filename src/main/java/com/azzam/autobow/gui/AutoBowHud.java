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

        // Only show if HUD is enabled and either mod is ON or player is holding a bow
        boolean holdingBow = client.player.getMainHandStack().isOf(Items.BOW) || client.player.getOffHandStack().isOf(Items.BOW);
        if (!config.enabled && !holdingBow) {
            return;
        }

        TextRenderer textRenderer = client.textRenderer;
        int x = config.hudX;
        int y = config.hudY;

        String statusText = "AutoBow: " + (config.enabled ? "§a[ON]" : "§c[OFF]");
        String durabilityText = null;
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
            durabilityText = "Bow: " + curDur + "/" + maxDur + " (Min: " + config.durabilityThreshold + ")";
            if (curDur <= config.durabilityThreshold) {
                durColor = 0xFF5555; // Red
            } else if (curDur <= config.durabilityThreshold * 2) {
                durColor = 0xFFAA00; // Gold
            } else {
                durColor = 0x55FF55; // Green
            }
        }

        int width = textRenderer.getWidth(statusText);
        if (durabilityText != null) {
            width = Math.max(width, textRenderer.getWidth(durabilityText));
        }

        int height = (durabilityText != null) ? 22 : 12;

        // Background box
        context.fill(x - 3, y - 3, x + width + 3, y + height + 1, 0x80000000);

        // Status Line
        context.drawTextWithShadow(textRenderer, Text.literal(statusText), x, y, 0xFFFFFF);

        // Durability Line
        if (durabilityText != null) {
            context.drawTextWithShadow(textRenderer, Text.literal(durabilityText), x, y + 11, durColor);
        }
    }
}
