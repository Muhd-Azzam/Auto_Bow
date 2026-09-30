package com.azzam.autobow;

import com.azzam.autobow.config.AutoBowConfig;
import com.azzam.autobow.gui.AutoBowConfigScreen;
import com.azzam.autobow.gui.AutoBowHud;
import com.azzam.autobow.gui.AutoBowHudEditScreen;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutoBowMod implements ClientModInitializer {
    public static final String MOD_ID = "autobow";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding toggleKey;
    private static KeyBinding configKey;
    private static KeyBinding hudKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing AutoBow mod...");

        // Load configuration
        AutoBowConfig.getInstance();

        // Register Keybindings
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "keys"));

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autobow.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                category
        ));

        configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autobow.config",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                category
        ));

        hudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autobow.hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                category
        ));

        // Client Tick Event
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            AutoBowConfig config = AutoBowConfig.getInstance();

            // Check Toggle Key
            while (toggleKey.wasPressed()) {
                config.enabled = !config.enabled;
                config.save();
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("§6[AutoBow] §fAuto-Bow is now " + (config.enabled ? "§aENABLED" : "§cDISABLED")),
                            true
                    );
                }
            }

            // Check Config Key
            while (configKey.wasPressed()) {
                client.setScreen(new AutoBowConfigScreen(client.currentScreen));
            }

            // Check HUD Key
            while (hudKey.wasPressed()) {
                config.showHud = !config.showHud;
                config.save();
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("§6[AutoBow] §fHUD Overlay " + (config.showHud ? "§aSHOWN" : "§cHIDDEN")),
                            true
                    );
                }
            }

            // Run controller tick
            AutoBowController.onTick(client);
        });

        // HUD Render Event
        HudRenderCallback.EVENT.register((drawContext, renderTickCounter) -> {
            AutoBowHud.render(drawContext, net.minecraft.client.MinecraftClient.getInstance());
        });

        // Register client commands: /autobow
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("autobow")
                    .then(ClientCommandManager.literal("toggle").executes(context -> {
                        AutoBowConfig config = AutoBowConfig.getInstance();
                        config.enabled = !config.enabled;
                        config.save();
                        context.getSource().sendFeedback(Text.literal("§6[AutoBow] §fAuto-Bow is now " + (config.enabled ? "§aENABLED" : "§cDISABLED")));
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("hud").executes(context -> {
                        AutoBowConfig config = AutoBowConfig.getInstance();
                        config.showHud = !config.showHud;
                        config.save();
                        context.getSource().sendFeedback(Text.literal("§6[AutoBow] §fHUD Overlay is now " + (config.showHud ? "§aSHOWN" : "§cHIDDEN")));
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("move").executes(context -> {
                        net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();
                        client.send(() -> client.setScreen(new AutoBowHudEditScreen(client.currentScreen)));
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("config").executes(context -> {
                        net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();
                        client.send(() -> client.setScreen(new AutoBowConfigScreen(client.currentScreen)));
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("threshold")
                            .then(ClientCommandManager.argument("value", IntegerArgumentType.integer(1, 384))
                                    .executes(context -> {
                                        int val = IntegerArgumentType.getInteger(context, "value");
                                        AutoBowConfig config = AutoBowConfig.getInstance();
                                        config.durabilityThreshold = val;
                                        config.save();
                                        context.getSource().sendFeedback(Text.literal("§6[AutoBow] §fDurability protection threshold set to §e" + val));
                                        return 1;
                                    })
                            )
                    )
                    .then(ClientCommandManager.literal("range")
                            .then(ClientCommandManager.argument("blocks", IntegerArgumentType.integer(4, 64))
                                    .executes(context -> {
                                        int val = IntegerArgumentType.getInteger(context, "blocks");
                                        AutoBowConfig config = AutoBowConfig.getInstance();
                                        config.mobDetectionRange = val;
                                        config.save();
                                        context.getSource().sendFeedback(Text.literal("§6[AutoBow] §fMob detection range set to §e" + val + " blocks"));
                                        return 1;
                                    })
                            )
                    )
                    .then(ClientCommandManager.literal("trajectory").executes(context -> {
                        AutoBowConfig config = AutoBowConfig.getInstance();
                        config.compensateTrajectory = !config.compensateTrajectory;
                        config.save();
                        context.getSource().sendFeedback(Text.literal("§6[AutoBow] §fTrajectory Drop Assist is now " + (config.compensateTrajectory ? "§aENABLED" : "§cDISABLED")));
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("menus").executes(context -> {
                        AutoBowConfig config = AutoBowConfig.getInstance();
                        config.workInMenus = !config.workInMenus;
                        config.save();
                        context.getSource().sendFeedback(Text.literal("§6[AutoBow] §fFire in Menus is now " + (config.workInMenus ? "§aENABLED" : "§cDISABLED")));
                        return 1;
                    }))
                    .then(ClientCommandManager.literal("status").executes(context -> {
                        AutoBowConfig config = AutoBowConfig.getInstance();
                        context.getSource().sendFeedback(Text.literal("§6=== AutoBow Status ==="));
                        context.getSource().sendFeedback(Text.literal("Enabled: " + (config.enabled ? "§aYES" : "§cNO")));
                        context.getSource().sendFeedback(Text.literal("Durability Protection: §e" + config.durabilityThreshold + " min durability"));
                        context.getSource().sendFeedback(Text.literal("Auto-Switch Bow: " + (config.autoSwitchBow ? "§aYES" : "§cNO")));
                        context.getSource().sendFeedback(Text.literal("Switch Priority: §b" + (config.switchPreference != null ? config.switchPreference.getDisplayName() : "Any Bow")));
                        context.getSource().sendFeedback(Text.literal("Trajectory Assist: " + (config.compensateTrajectory ? "§aYES (Auto-Drop Comp)" : "§cNO")));
                        context.getSource().sendFeedback(Text.literal("Fire in Menus: " + (config.workInMenus ? "§aYES (Works in inventory/chests)" : "§cNO (Pauses)")));
                        context.getSource().sendFeedback(Text.literal("HUD Overlay: " + (config.showHud ? "§aSHOWN (" + config.hudPosition.getDisplayName() + ")" : "§cHIDDEN")));
                        context.getSource().sendFeedback(Text.literal("Charge Ticks: §e" + config.chargeTicks + " ticks"));
                        context.getSource().sendFeedback(Text.literal("Shot Delay: §e" + config.releaseDelayTicks + " ticks"));
                        context.getSource().sendFeedback(Text.literal("Targeting Mode: " + (config.onlyWhenTargetingMob ? "§bOnly On Mob" : "§bContinuous")));
                        context.getSource().sendFeedback(Text.literal("Mob Detection Range: §e" + config.mobDetectionRange + " blocks"));
                        return 1;
                    }))
            );
        });

        LOGGER.info("AutoBow initialized successfully!");
    }
}
