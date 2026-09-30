package com.azzam.autobow.gui;

import com.azzam.autobow.config.AutoBowConfig;
import com.azzam.autobow.config.BowSwitchPreference;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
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
        int buttonWidth = 155;
        int buttonHeight = 20;
        int leftCol = centerX - buttonWidth - 5;
        int rightCol = centerX + 5;
        int startY = 32;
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

        // Row 2: Durability Threshold & Switch Preference (Mending / Infinity)
        List<Integer> thresholdValues = List.of(5, 10, 15, 20, 25, 50, 100);
        int currentThreshold = thresholdValues.contains(config.durabilityThreshold) ? config.durabilityThreshold : 10;
        this.addDrawableChild(
                CyclingButtonWidget.<Integer>builder(val -> Text.literal(val + " min dur"), currentThreshold)
                        .values(thresholdValues)
                        .build(leftCol, startY + rowGap, buttonWidth, buttonHeight, Text.literal("Bow Protection"),
                                (button, value) -> config.durabilityThreshold = value)
        );

        List<BowSwitchPreference> prefValues = List.of(BowSwitchPreference.values());
        BowSwitchPreference currentPref = config.switchPreference != null ? config.switchPreference : BowSwitchPreference.ANY;
        this.addDrawableChild(
                CyclingButtonWidget.<BowSwitchPreference>builder(val -> Text.literal(val.getDisplayName()), currentPref)
                        .values(prefValues)
                        .build(rightCol, startY + rowGap, buttonWidth, buttonHeight, Text.literal("Switch Priority"),
                                (button, value) -> config.switchPreference = value)
        );

        // Row 3: Targeting Mode & Mob Detection Range Slider
        this.addDrawableChild(
                CyclingButtonWidget.<Boolean>builder(
                                val -> val ? Text.literal("Only On Mob") : Text.literal("Continuous"),
                                config.onlyWhenTargetingMob
                        )
                        .values(false, true)
                        .build(leftCol, startY + rowGap * 2, buttonWidth, buttonHeight, Text.literal("Targeting"),
                                (button, value) -> config.onlyWhenTargetingMob = value)
        );

        this.addDrawableChild(
                new RangeSliderWidget(rightCol, startY + rowGap * 2, buttonWidth, buttonHeight, config)
        );

        // Row 4: Charge Ticks & Shot Cooldown Delay
        List<Integer> chargeValues = List.of(16, 18, 20, 22, 25);
        int currentCharge = chargeValues.contains(config.chargeTicks) ? config.chargeTicks : 20;
        this.addDrawableChild(
                CyclingButtonWidget.<Integer>builder(
                                val -> Text.literal(val + " ticks" + (val == 20 ? " (Full)" : "")),
                                currentCharge
                        )
                        .values(chargeValues)
                        .build(leftCol, startY + rowGap * 3, buttonWidth, buttonHeight, Text.literal("Charge Time"),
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
                        .build(rightCol, startY + rowGap * 3, buttonWidth, buttonHeight, Text.literal("Shot Delay"),
                                (button, value) -> config.releaseDelayTicks = value)
        );

        // Row 5: Sound Warning & HUD Display
        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.playSoundWarning)
                        .build(leftCol, startY + rowGap * 4, buttonWidth, buttonHeight, Text.literal("Warning Sound"),
                                (button, value) -> config.playSoundWarning = value)
        );

        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.showHud)
                        .build(rightCol, startY + rowGap * 4, buttonWidth, buttonHeight, Text.literal("HUD Overlay"),
                                (button, value) -> config.showHud = value)
        );

        // Row 6: Configure Key Binds Button
        this.addDrawableChild(
                ButtonWidget.builder(Text.literal("Configure Key Binds..."), button -> {
                    config.save();
                    if (this.client != null) {
                        this.client.setScreen(new KeybindsScreen(this, this.client.options));
                    }
                }).dimensions(centerX - 100, startY + rowGap * 5 + 4, 200, 20).build()
        );

        // Done button at bottom
        this.addDrawableChild(
                ButtonWidget.builder(ScreenTexts.DONE, button -> {
                    config.save();
                    if (this.client != null) {
                        this.client.setScreen(this.parent);
                    }
                }).dimensions(centerX - 100, startY + rowGap * 6 + 10, 200, 20).build()
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFFFFF);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§7Durability protection pauses Auto-Bow or switches before breaking."),
                this.width / 2,
                this.height - 20,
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

    private static class RangeSliderWidget extends SliderWidget {
        private final AutoBowConfig config;
        private static final int MIN = 4;
        private static final int MAX = 64;

        public RangeSliderWidget(int x, int y, int width, int height, AutoBowConfig config) {
            super(x, y, width, height, Text.empty(), clampProgress((config.mobDetectionRange - MIN) / (double) (MAX - MIN)));
            this.config = config;
            this.updateMessage();
        }

        private static double clampProgress(double val) {
            return Math.max(0.0, Math.min(1.0, val));
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Text.literal("Mob Range: " + config.mobDetectionRange + "m"));
        }

        @Override
        protected void applyValue() {
            config.mobDetectionRange = (int) Math.round(MIN + this.value * (MAX - MIN));
        }
    }
}
