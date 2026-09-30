package com.azzam.autobow.gui;

import com.azzam.autobow.config.AutoBowConfig;
import com.azzam.autobow.config.HudPosition;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

public class AutoBowHudEditScreen extends Screen {
    private final Screen parent;
    private final AutoBowConfig config;

    private boolean isDragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;
    private int[] hudBounds = new int[]{10, 10, 120, 40};

    public AutoBowHudEditScreen(Screen parent) {
        super(Text.literal("Position HUD Overlay"));
        this.parent = parent;
        this.config = AutoBowConfig.getInstance();
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int btnW = 90;
        int btnH = 20;
        int btnY = this.height - 35;

        // Preset Corner Buttons
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Top-Left"), b -> {
                    config.hudPosition = HudPosition.TOP_LEFT;
                    config.save();
                }).dimensions(centerX - 200, btnY, btnW, btnH).build()
        );

        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Top-Right"), b -> {
                    config.hudPosition = HudPosition.TOP_RIGHT;
                    config.save();
                }).dimensions(centerX - 105, btnY, btnW, btnH).build()
        );

        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Bottom-Left"), b -> {
                    config.hudPosition = HudPosition.BOTTOM_LEFT;
                    config.save();
                }).dimensions(centerX - 10, btnY, btnW, btnH).build()
        );

        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Bottom-Right"), b -> {
                    config.hudPosition = HudPosition.BOTTOM_RIGHT;
                    config.save();
                }).dimensions(centerX + 85, btnY, btnW, btnH).build()
        );

        this.addDrawableChild(
                ButtonWidget.builder(ScreenTexts.DONE, b -> {
                    config.save();
                    if (this.client != null) {
                        this.client.setScreen(this.parent);
                    }
                }).dimensions(centerX + 180, btnY, 70, btnH).build()
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        // Center instructions
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§6§lDrag the HUD box anywhere, or click a corner preset below"),
                this.width / 2,
                40,
                0xFFFFFFFF
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§7Current Mode: §b" + (config.hudPosition != null ? config.hudPosition.getDisplayName() : "Custom")),
                this.width / 2,
                55,
                0xFFAAAAAA
        );

        if (this.client != null) {
            hudBounds = AutoBowHud.renderHudBox(context, this.client, config, -1, -1, true);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean bl) {
        double mouseX = click.x();
        double mouseY = click.y();

        int hudX = hudBounds[0] - 4;
        int hudY = hudBounds[1] - 4;
        int hudW = hudBounds[2] + 8;
        int hudH = hudBounds[3] + 8;

        if (click.button() == 0 && mouseX >= hudX && mouseX <= hudX + hudW && mouseY >= hudY && mouseY <= hudY + hudH) {
            this.isDragging = true;
            this.dragOffsetX = (int) mouseX - config.hudX;
            this.dragOffsetY = (int) mouseY - config.hudY;
            config.hudPosition = HudPosition.CUSTOM;
            return true;
        }

        return super.mouseClicked(click, bl);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0 && this.isDragging) {
            this.isDragging = false;
            config.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (this.isDragging) {
            config.hudPosition = HudPosition.CUSTOM;
            int newX = (int) click.x() - dragOffsetX;
            int newY = (int) click.y() - dragOffsetY;

            int maxX = Math.max(0, this.width - hudBounds[2]);
            int maxY = Math.max(0, this.height - hudBounds[3]);

            config.hudX = Math.max(0, Math.min(maxX, newX));
            config.hudY = Math.max(0, Math.min(maxY, newY));
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public void close() {
        config.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
