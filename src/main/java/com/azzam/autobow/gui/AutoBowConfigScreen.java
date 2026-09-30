package com.azzam.autobow.gui;

import com.azzam.autobow.config.AutoBowConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import java.util.List;

public class AutoBowConfigScreen extends Screen {
    private final Screen parent;
    private final AutoBowConfig config;

    public AutoBowConfigScreen(Screen parent) {
        super(Text.literal("Auto-Bow Settings"));
        this.parent = parent;
        this.config = AutoBowConfig.getInstance();
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int buttonWidth = 150;
        int buttonHeight = 20;
        int leftCol = centerX - buttonWidth - 5;
        int rightCol = centerX + 5;
        int startY = 38;
        int rowGap = 24;

        // Row 1: Enable / Disable Toggle & Auto-Switch Bow
        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.enabled)
                        .build(leftCol, startY, buttonWidth, buttonHeight, Text.literal("Auto-Bow"),
                                (button, value) -> config.enabled = value)
        );

        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.autoSwitchBow)
                        .build(rightCol, startY, buttonWidth, buttonHeight, Text.literal("Auto-Switch Bow"),
                                (button, value) -> config.autoSwitchBow = value)
        );

        // Row 2: Durability Threshold & Targeting Mode
        List<Integer> thresholdValues = List.of(5, 10, 15, 20, 25, 50, 100);
        int currentThreshold = thresholdValues.contains(config.durabilityThreshold) ? config.durabilityThreshold : 10;
        this.addDrawableChild(
                CyclingButtonWidget.<Integer>builder(val -> Text.literal(val + " min dur"), currentThreshold)
                        .values(thresholdValues)
                        .build(leftCol, startY + rowGap, buttonWidth, buttonHeight, Text.literal("Bow Protection"),
                                (button, value) -> config.durabilityThreshold = value)
        );

        this.addDrawableChild(
                CyclingButtonWidget.<Boolean>builder(
                                val -> val ? Text.literal("Only On Mob") : Text.literal("Continuous"),
                                config.onlyWhenTargetingMob
                        )
                        .values(false, true)
                        .build(rightCol, startY + rowGap, buttonWidth, buttonHeight, Text.literal("Targeting"),
                                (button, value) -> config.onlyWhenTargetingMob = value)
        );

        // Row 3: Charge Ticks & Shot Cooldown Delay
        List<Integer> chargeValues = List.of(16, 18, 20, 22, 25);
        int currentCharge = chargeValues.contains(config.chargeTicks) ? config.chargeTicks : 20;
        this.addDrawableChild(
                CyclingButtonWidget.<Integer>builder(
                                val -> Text.literal(val + " ticks" + (val == 20 ? " (Full)" : "")),
                                currentCharge
                        )
                        .values(chargeValues)
                        .build(leftCol, startY + rowGap * 2, buttonWidth, buttonHeight, Text.literal("Charge Time"),
                                (button, value) -> config.chargeTicks = value)
        );

        List<Integer> delayValues = List.of(1, 2, 3, 4, 6, 10);
        int currentDelay = delayValues.contains(config.releaseDelayTicks) ? config.releaseDelayTicks : 3;
        this.addDrawableChild(
                CyclingButtonWidget.<Integer>builder(
                                val -> Text.literal(val + " ticks"),
                                currentDelay
                        )
                        .values(delayValues)
                        .build(rightCol, startY + rowGap * 2, buttonWidth, buttonHeight, Text.literal("Shot Delay"),
                                (button, value) -> config.releaseDelayTicks = value)
        );

        // Row 4: Sound Warning & HUD Display
        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.playSoundWarning)
                        .build(leftCol, startY + rowGap * 3, buttonWidth, buttonHeight, Text.literal("Warning Sound"),
                                (button, value) -> config.playSoundWarning = value)
        );

        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.showHud)
                        .build(rightCol, startY + rowGap * 3, buttonWidth, buttonHeight, Text.literal("HUD Overlay"),
                                (button, value) -> config.showHud = value)
        );

        // Row 5: Configure Keybinds Button
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Configure Key Binds..."), button -> {
                    config.save();
                    if (this.client != null) {
                        this.client.setScreen(new KeybindsScreen(this, this.client.options));
                    }
                }).dimensions(centerX - 100, startY + rowGap * 4 + 4, 200, 20).build()
        );

        // Done button at bottom
        this.addDrawableChild(
                ButtonWidget.builder(ScreenTexts.DONE, button -> {
                    config.save();
                    if (this.client != null) {
                        this.client.setScreen(this.parent);
                    }
                }).dimensions(centerX - 100, startY + rowGap * 5 + 10, 200, 20).build()
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // In 1.21+, super.render already renders the background blur/layer.
        // Calling renderBackground manually would cause "Can only blur once per frame".
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 16, 0xFFFFFF);

        // Explanatory hint at bottom
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§7Durability protection pauses Auto-Bow before your bow breaks."),
                this.width / 2,
                this.height - 24,
                0xAAAAAA
        );
    }

    @Override
    public void close() {
        config.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
