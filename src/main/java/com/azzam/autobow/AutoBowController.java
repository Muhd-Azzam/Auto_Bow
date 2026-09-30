package com.azzam.autobow;

import com.azzam.autobow.config.AutoBowConfig;
import com.azzam.autobow.config.BowSwitchPreference;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class AutoBowController {
    private static int chargeTimer = 0;
    private static int cooldownTimer = 0;
    private static boolean isCharging = false;
    private static Entity lockedTarget = null;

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

        boolean hasInfinity = hasInfinity(bowStack);
        boolean hasMending = hasMending(bowStack);

        // Arrow check:
        if (!client.player.getAbilities().creativeMode) {
            int arrowCount = getArrowCount(client.player);
            if (hasInfinity) {
                // Infinity bow requires at least 1 regular arrow in inventory
                if (!hasRegularArrow(client.player)) {
                    stopForArrowIssue(client, config, "Infinity bow requires at least 1 regular arrow in inventory!");
                    return;
                }
            } else {
                // Non-Infinity (e.g. Mending or standard bow) consumes an arrow on every shot
                if (arrowCount <= 0) {
                    stopForArrowIssue(client, config, "Out of arrows for " + (hasMending ? "Mending" : "standard") + " bow!");
                    return;
                }
            }
        }

        // Durability protection check
        if (bowStack.isDamageable()) {
            int remainingDurability = bowStack.getMaxDamage() - bowStack.getDamage();
            if (remainingDurability <= config.durabilityThreshold) {
                // Try switching to a spare bow according to user preference
                boolean switched = false;
                if (config.autoSwitchBow) {
                    switched = trySwitchToSpareBow(client, config.durabilityThreshold, config.switchPreference);
                }

                if (!switched) {
                    // No valid healthy bow available: Disable Auto-Bow and alert the player
                    reset(client);
                    config.enabled = false;
                    config.save();

                    if (config.playSoundWarning) {
                        client.player.playSound(SoundEvents.ENTITY_ITEM_BREAK.value(), 1.0f, 1.0f);
                    }

                    client.player.sendMessage(
                            Text.literal("§c[AutoBow] Protection Triggered: Bow durability is low ("
                                    + remainingDurability + " left)! Auto-Bow stopped to protect your bow."),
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

        // Optional targeting check: Only shoot when crosshair detects a living entity within range
        if (config.onlyWhenTargetingMob) {
            boolean validTarget = false;

            // If we already locked onto a target during this draw, check if it's still alive & in range
            if (isCharging && lockedTarget != null && lockedTarget.isAlive() && !lockedTarget.isRemoved()) {
                double distSq = client.player.squaredDistanceTo(lockedTarget);
                if (distSq <= (double) (config.mobDetectionRange * config.mobDetectionRange)) {
                    validTarget = true;
                }
            }

            // Otherwise, check current crosshair/raycast
            if (!validTarget) {
                Entity currentTarget = getTargetEntity(client, config.mobDetectionRange);
                if (currentTarget != null) {
                    lockedTarget = currentTarget;
                    validTarget = true;
                }
            }

            if (!validTarget) {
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
            // Lock target if available
            lockedTarget = getTargetEntity(client, config.mobDetectionRange);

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
                // Trajectory drop compensation:
                if (config.compensateTrajectory) {
                    Vec3d targetPos = null;
                    if (lockedTarget != null && lockedTarget.isAlive()) {
                        targetPos = lockedTarget.getBoundingBox().getCenter();
                    } else {
                        targetPos = getTargetPosition(client, config.mobDetectionRange);
                    }

                    if (targetPos != null) {
                        double compPitch = calculateCompensatedPitch(client.player.getCameraPosVec(1.0f), targetPos);
                        float targetPitch = (float) compPitch;
                        float originalPitch = client.player.getPitch();

                        // 1. Send look packet to server with compensated pitch so arrow spawns at compensated angle
                        if (client.player.networkHandler != null) {
                            client.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                                    client.player.getYaw(),
                                    targetPitch,
                                    client.player.isOnGround(),
                                    false
                            ));
                        }

                        // 2. Set client pitch for the release call
                        client.player.setPitch(targetPitch);
                        client.interactionManager.stopUsingItem(client.player);

                        // 3. Immediately restore original player pitch so the screen does NOT jerk away from the mob!
                        client.player.setPitch(originalPitch);
                        if (client.player.networkHandler != null) {
                            client.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                                    client.player.getYaw(),
                                    originalPitch,
                                    client.player.isOnGround(),
                                    false
                            ));
                        }
                    } else {
                        client.interactionManager.stopUsingItem(client.player);
                    }
                } else {
                    // Direct release without compensation
                    client.interactionManager.stopUsingItem(client.player);
                }

                client.options.useKey.setPressed(false);
                isCharging = false;
                chargeTimer = 0;
                lockedTarget = null;
                cooldownTimer = Math.max(1, config.releaseDelayTicks);
            }
        }
    }

    public static Entity getTargetEntity(MinecraftClient client, double maxDistance) {
        if (client.player == null || client.world == null) return null;

        if (client.targetedEntity instanceof LivingEntity living && living.isAlive()) {
            return living;
        }

        Vec3d cameraPos = client.player.getCameraPosVec(1.0f);
        Vec3d lookVec = client.player.getRotationVec(1.0f);
        Vec3d endPos = cameraPos.add(lookVec.multiply(maxDistance));

        Box searchBox = client.player.getBoundingBox()
                .stretch(lookVec.multiply(maxDistance))
                .expand(1.0D);

        EntityHitResult hit = ProjectileUtil.raycast(
                client.player,
                cameraPos,
                endPos,
                searchBox,
                entity -> !entity.isSpectator() && entity.isAlive() && (entity instanceof LivingEntity),
                maxDistance * maxDistance
        );

        if (hit != null && hit.getEntity() instanceof LivingEntity living && living.isAlive()) {
            return living;
        }

        return null;
    }

    public static Vec3d getTargetPosition(MinecraftClient client, double maxDistance) {
        if (client.player == null || client.world == null) return null;

        Entity entity = getTargetEntity(client, maxDistance);
        if (entity instanceof LivingEntity living) {
            return living.getBoundingBox().getCenter();
        }

        HitResult blockHit = client.player.raycast(maxDistance, 1.0f, false);
        if (blockHit != null && blockHit.getType() == HitResult.Type.BLOCK) {
            return blockHit.getPos();
        }

        return null;
    }

    public static double calculateCompensatedPitch(Vec3d start, Vec3d target) {
        double dx = target.x - start.x;
        double dy = target.y - start.y;
        double dz = target.z - start.z;
        double distHoriz = Math.sqrt(dx * dx + dz * dz);

        if (distHoriz < 2.0) {
            return -Math.toDegrees(Math.atan2(dy, distHoriz));
        }

        // Direct pitch angle (straight line to target)
        double directPitch = -Math.toDegrees(Math.atan2(dy, distHoriz));

        // In Minecraft pitch: negative = UP, positive = DOWN
        double lowPitch = Math.max(-89.0, directPitch - 40.0);
        double highPitch = Math.min(89.0, directPitch);

        for (int iter = 0; iter < 15; iter++) {
            double midPitch = (lowPitch + highPitch) / 2.0;
            double error = simulateDropError(start, target, midPitch, dx, dz, distHoriz);
            if (error > 0) {
                highPitch = midPitch;
            } else {
                lowPitch = midPitch;
            }
        }

        return (lowPitch + highPitch) / 2.0;
    }

    private static double simulateDropError(Vec3d start, Vec3d target, double testPitch, double dx, double dz, double distHoriz) {
        double pitchRad = Math.toRadians(testPitch);
        double yawRad = Math.atan2(-dx, dz);
        double speed = 3.0; // Full bow charge speed in Minecraft

        double vx = -Math.sin(yawRad) * Math.cos(pitchRad) * speed;
        double vy = -Math.sin(pitchRad) * speed;
        double vz = Math.cos(yawRad) * Math.cos(pitchRad) * speed;

        double px = start.x;
        double py = start.y;
        double pz = start.z;

        double targetDistSq = distHoriz * distHoriz;

        for (int tick = 0; tick < 100; tick++) {
            double nextPx = px + vx;
            double nextPy = py + vy;
            double nextPz = pz + vz;

            double curDistSq = (nextPx - start.x) * (nextPx - start.x) + (nextPz - start.z) * (nextPz - start.z);
            if (curDistSq >= targetDistSq) {
                double prevDistSq = (px - start.x) * (px - start.x) + (pz - start.z) * (pz - start.z);
                double prevDist = Math.sqrt(prevDistSq);
                double nextDist = Math.sqrt(curDistSq);
                double t = (distHoriz - prevDist) / Math.max(0.0001, (nextDist - prevDist));
                double yAtTarget = py + t * (nextPy - py);

                return target.y - yAtTarget;
            }

            px = nextPx;
            py = nextPy;
            pz = nextPz;

            vx *= 0.99;
            vy = vy * 0.99 - 0.05;
            vz *= 0.99;
        }

        return target.y - py;
    }

    private static void stopForArrowIssue(MinecraftClient client, AutoBowConfig config, String message) {
        reset(client);
        config.enabled = false;
        config.save();
        if (config.playSoundWarning && client.player != null) {
            client.player.playSound(SoundEvents.ENTITY_ITEM_BREAK.value(), 1.0f, 1.0f);
        }
        if (client.player != null) {
            client.player.sendMessage(Text.literal("§c[AutoBow] " + message + " Auto-Bow stopped."), false);
        }
    }

    private static boolean trySwitchToSpareBow(MinecraftClient client, int threshold, BowSwitchPreference preference) {
        if (client.player == null) return false;

        int bestHotbarSlot = -1;
        int bestHotbarScore = -1;
        int bestHotbarDur = -1;

        int bestInvSlot = -1;
        int bestInvScore = -1;
        int bestInvDur = -1;

        // 1. Check hotbar slots (0 to 8)
        for (int i = 0; i < 9; i++) {
            if (i == client.player.getInventory().getSelectedSlot()) continue;
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isOf(Items.BOW) && stack.isDamageable()) {
                int durability = stack.getMaxDamage() - stack.getDamage();
                if (durability > threshold) {
                    int score = getCandidateScore(stack, preference);
                    if (score > bestHotbarScore) {
                        bestHotbarScore = score;
                        bestHotbarSlot = i;
                        bestHotbarDur = durability;
                    }
                }
            }
        }

        // 2. Check main inventory slots (9 to 35)
        for (int i = 9; i < 36; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isOf(Items.BOW) && stack.isDamageable()) {
                int durability = stack.getMaxDamage() - stack.getDamage();
                if (durability > threshold) {
                    int score = getCandidateScore(stack, preference);
                    if (score > bestInvScore) {
                        bestInvScore = score;
                        bestInvSlot = i;
                        bestInvDur = durability;
                    }
                }
            }
        }

        // Determine best destination: Hotbar preferred if score is equal or higher
        if (bestHotbarSlot != -1 && bestHotbarScore >= bestInvScore && bestHotbarScore > 0) {
            ItemStack chosen = client.player.getInventory().getStack(bestHotbarSlot);
            client.player.getInventory().setSelectedSlot(bestHotbarSlot);
            client.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(bestHotbarSlot));
            notifySwitch(client, chosen, bestHotbarDur, "hotbar slot " + (bestHotbarSlot + 1));
            return true;
        }

        if (bestInvSlot != -1 && bestInvScore > 0) {
            int hotbarSlot = client.player.getInventory().getSelectedSlot();
            ItemStack chosen = client.player.getInventory().getStack(bestInvSlot);
            client.interactionManager.clickSlot(
                    client.player.playerScreenHandler.syncId,
                    bestInvSlot,
                    hotbarSlot,
                    SlotActionType.SWAP,
                    client.player
            );
            notifySwitch(client, chosen, bestInvDur, "inventory");
            return true;
        }

        return false;
    }

    private static int getCandidateScore(ItemStack stack, BowSwitchPreference preference) {
        boolean mending = hasMending(stack);
        boolean infinity = hasInfinity(stack);

        switch (preference) {
            case ONLY_MENDING:
                return mending ? 10 : -1;
            case ONLY_INFINITY:
                return infinity ? 10 : -1;
            case PREFER_MENDING:
                return mending ? 10 : (infinity ? 3 : 2);
            case PREFER_INFINITY:
                return infinity ? 10 : (mending ? 3 : 2);
            case ANY:
            default:
                return 1;
        }
    }

    private static void notifySwitch(MinecraftClient client, ItemStack bow, int durability, String source) {
        if (client.player == null) return;
        String type = hasMending(bow) ? "Mending" : (hasInfinity(bow) ? "Infinity" : "Standard");
        client.player.sendMessage(
                Text.literal("§a[AutoBow] Swapped to " + type + " bow from " + source + " (" + durability + " durability)"),
                true
        );
    }

    public static boolean hasMending(ItemStack stack) {
        return hasEnchantment(stack, Enchantments.MENDING);
    }

    public static boolean hasInfinity(ItemStack stack) {
        return hasEnchantment(stack, Enchantments.INFINITY);
    }

    public static boolean hasEnchantment(ItemStack stack, RegistryKey<Enchantment> key) {
        ItemEnchantmentsComponent enchants = EnchantmentHelper.getEnchantments(stack);
        for (RegistryEntry<Enchantment> entry : enchants.getEnchantments()) {
            if (entry.matchesKey(key)) {
                return true;
            }
        }
        return false;
    }

    public static int getArrowCount(ClientPlayerEntity player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(Items.ARROW) || stack.isOf(Items.SPECTRAL_ARROW) || stack.isOf(Items.TIPPED_ARROW)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public static boolean hasRegularArrow(ClientPlayerEntity player) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(Items.ARROW)) {
                return true;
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
        lockedTarget = null;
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
