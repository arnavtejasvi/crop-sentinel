package com.arnav.cropsentinel;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.HashSet;
import java.util.Set;

@Environment(EnvType.CLIENT)
public final class CropScanner {
    private static final Set<BlockPos> notified = new HashSet<>();
    private static int scanTick = 0;
    private static int reminderTick = 0;

    private CropScanner() {}

    public static void tick(MinecraftClient client) {
        if (!CropSentinelConfig.enabled || client.player == null || client.world == null) return;

        scanTick++;
        reminderTick++;

        if (scanTick < CropSentinelConfig.scanIntervalTicks) return;
        scanTick = 0;

        scan(client);
    }

    public static void reset() {
        notified.clear();
        scanTick = 0;
        reminderTick = 0;
    }

    private static void scan(MinecraftClient client) {
        ClientWorld world = client.world;
        BlockPos origin = client.player.getBlockPos();
        int r = CropSentinelConfig.radius;

        Set<BlockPos> currentlyGrown = new HashSet<>();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz > r * r) continue;
                for (int dy = -20; dy <= 20; dy++) {
                    BlockPos pos = new BlockPos(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (isFullyGrown(world.getBlockState(pos))) {
                        currentlyGrown.add(pos);
                    }
                }
            }
        }

        Set<BlockPos> newlyGrown = new HashSet<>(currentlyGrown);
        newlyGrown.removeAll(notified);

        notified.retainAll(currentlyGrown);
        notified.addAll(newlyGrown);

        if (!newlyGrown.isEmpty()) {
            notify(client, newlyGrown);
            reminderTick = 0;
        } else {
            int reminderTicks = CropSentinelConfig.reminderIntervalSeconds * 20;
            if (reminderTicks > 0 && reminderTick >= reminderTicks && !notified.isEmpty()) {
                reminderTick = 0;
                sendMessage(client, Text.literal("§a[Crop Sentinel] §f" + notified.size() + " crop(s) still ready nearby"));
            }
        }
    }

    private static void notify(MinecraftClient client, Set<BlockPos> newlyGrown) {
        if (newlyGrown.size() == 1) {
            BlockPos pos = newlyGrown.iterator().next();
            String name = cropName(client.world.getBlockState(pos).getBlock());
            sendMessage(client, Text.literal("§a[Crop Sentinel] §f" + name + " ready at §7(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")"));
        } else {
            sendMessage(client, Text.literal("§a[Crop Sentinel] §f" + newlyGrown.size() + " crops ready nearby"));
        }
    }

    private static void sendMessage(MinecraftClient client, Text text) {
        if (CropSentinelConfig.actionBarNotify && client.inGameHud != null) {
            client.inGameHud.setOverlayMessage(text, false);
        }
        if (CropSentinelConfig.chatNotify && client.inGameHud != null) {
            client.inGameHud.getChatHud().addMessage(text);
        }
    }

    private static boolean isFullyGrown(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof CropBlock crop) {
            return state.get(CropBlock.AGE) >= crop.getMaxAge();
        }
        if (block instanceof NetherWartBlock) {
            return state.get(NetherWartBlock.AGE) == 3;
        }
        if (block instanceof CocoaBlock) {
            return state.get(CocoaBlock.AGE) == 2;
        }
        if (block instanceof SweetBerryBushBlock) {
            return state.get(SweetBerryBushBlock.AGE) == 3;
        }
        return false;
    }

    private static String cropName(Block block) {
        String path = Registries.BLOCK.getId(block).getPath();
        return Character.toUpperCase(path.charAt(0)) + path.substring(1).replace('_', ' ');
    }
}
