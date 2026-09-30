package com.azzam.autobow;

import com.azzam.autobow.config.AutoBowConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

public class AutoBowController {
    private static int chargeTimer = 0;
    private static int cooldownTimer = 0;
    private static boolean isCharging = false;

    public static void onTick(MinecraftClient client) {
        AutoBowConfig config = AutoBowConfig.getInstance();

        // If mod is disabled, reset state and exit
        if (!config.enabled) {
            reset(client);
            return;
        }

        // Must be in a valid game session and alive
        if (client.player == null || client.world == null || client.interactionManager == null) {
            reset(client);
            return;
        }

        if (client.player.isDead()) {
            reset(client);
            return;
        }

        // If a GUI/screen is currently open (inventory, pause menu, chat, etc.), do not auto-shoot
        if (client.currentScreen != null) {
            reset(client);
            return;
        }

        // Determine which hand holds the bow
        Hand bowHand = null;
        ItemStack bowStack = null;
        if (client.player.getMainHandStack().isOf(Items.BOW)) {
            bowHand = Hand.MAIN_HAND;
            bowStack = client.player.getMainHandStack();
        } else if (client.player.getOffHandStack().isOf(Items.BOW)) {
            bowHand = Hand.OFF_HAND;
            bowStack = client.player.getOffHandStack();
        }

        // If not holding a bow, reset and wait
        if (bowHand == null || bowStack == null) {
            reset(client);
            return;
        }

        // Durability protection check
        if (bowStack.isDamageable()) {
            int remainingDurability = bowStack.getMaxDamage() - bowStack.getDamage();
            if (remainingDurability <= config.durabilityThreshold) {
                // Try switching to a spare bow if enabled
                boolean switched = false;
                if (config.autoSwitchBow) {
                    switched = trySwitchToSpareBow(client, config.durabilityThreshold);
                }

                if (!switched) {
                    // No healthy bow available: Disable Auto-Bow and alert the player
                    reset(client);
                    config.enabled = false;
                    config.save();

                    if (config.playSoundWarning) {
                        client.player.playSound(SoundEvents.ENTITY_ITEM_BREAK.value(), 1.0f, 1.0f);
                    }

                    client.player.sendMessage(
                            Text.literal("§c[AutoBow] Protection Triggered: Bow durability is low (" 
                                    + remainingDurability + " left)! Auto-Bow has been paused to prevent breakage."),
                            false
                    );
                    return;
                } else {
                    // Update reference after switch
                    if (client.player.getMainHandStack().isOf(Items.BOW)) {
                        bowStack = client.player.getMainHandStack();
                        bowHand = Hand.MAIN_HAND;
                    }
                }
            }
        }

        // Arrow check: Make sure player has ammo (unless creative mode)
        if (!client.player.getAbilities().creativeMode) {
            ItemStack projectile = client.player.getProjectileType(bowStack);
            if (projectile.isEmpty()) {
                reset(client);
                client.player.sendMessage(Text.literal("§e[AutoBow] Out of arrows!"), true);
                return;
            }
        }

        // Optional targeting check: Only shoot when crosshair is pointing at a living entity
        if (config.onlyWhenTargetingMob) {
            Entity target = client.targetedEntity;
            if (target == null || !(target instanceof LivingEntity living) || !living.isAlive()) {
                if (isCharging) {
                    reset(client);
                }
                return;
            }
        }

        // Cooldown between shots
        if (cooldownTimer > 0) {
            cooldownTimer--;
            return;
        }

        // Shooting cycle: Charge and Release
        if (!isCharging) {
            // Start pulling the bow
            client.interactionManager.interactItem(client.player, bowHand);
            client.options.useKey.setPressed(true);
            isCharging = true;
            chargeTimer = 0;
        } else {
            chargeTimer++;
            client.options.useKey.setPressed(true);

            int useTime = client.player.getItemUseTime();
            // Once target charge duration is reached (default: 20 ticks for full power)
            if (useTime >= config.chargeTicks || chargeTimer >= config.chargeTicks) {
                // Release arrow!
                client.interactionManager.stopUsingItem(client.player);
                client.options.useKey.setPressed(false);
                isCharging = false;
                chargeTimer = 0;
                cooldownTimer = Math.max(1, config.releaseDelayTicks);
            }
        }
    }

    private static boolean trySwitchToSpareBow(MinecraftClient client, int threshold) {
        if (client.player == null) return false;

        // 1. Check hotbar slots (0 to 8)
        for (int i = 0; i < 9; i++) {
            if (i == client.player.getInventory().getSelectedSlot()) continue;
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isOf(Items.BOW) && stack.isDamageable()) {
                int durability = stack.getMaxDamage() - stack.getDamage();
                if (durability > threshold) {
                    client.player.getInventory().setSelectedSlot(i);
                    client.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                    client.player.sendMessage(Text.literal("§a[AutoBow] Swapped to fresh bow in hotbar slot " + (i + 1) + " (" + durability + " durability)"), true);
                    return true;
                }
            }
        }

        // 2. Check main inventory slots (9 to 35) and swap into current hotbar slot
        int hotbarSlot = client.player.getInventory().getSelectedSlot();
        for (int i = 9; i < 36; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isOf(Items.BOW) && stack.isDamageable()) {
                int durability = stack.getMaxDamage() - stack.getDamage();
                if (durability > threshold) {
                    client.interactionManager.clickSlot(
                            client.player.playerScreenHandler.syncId,
                            i,
                            hotbarSlot,
                            SlotActionType.SWAP,
                            client.player
                    );
                    client.player.sendMessage(Text.literal("§a[AutoBow] Swapped fresh bow from inventory (" + durability + " durability)"), true);
                    return true;
                }
            }
        }

        return false;
    }

    public static void reset(MinecraftClient client) {
        if (isCharging) {
            if (client != null) {
                if (client.interactionManager != null && client.player != null) {
                    client.interactionManager.stopUsingItem(client.player);
                }
                if (client.options != null && client.options.useKey != null) {
                    client.options.useKey.setPressed(false);
                }
            }
            isCharging = false;
        }
        chargeTimer = 0;
        cooldownTimer = 0;
    }

    public static boolean isCharging() {
        return isCharging;
    }

    public static int getChargeTimer() {
        return chargeTimer;
    }
}
