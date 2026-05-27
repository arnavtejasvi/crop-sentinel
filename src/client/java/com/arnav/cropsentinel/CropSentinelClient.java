package com.arnav.cropsentinel;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

@Environment(EnvType.CLIENT)
public class CropSentinelClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        CropSentinelConfig.load();
        CropSentinelKeys.register();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> CropScanner.reset());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> CropScanner.reset());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            CropScanner.tick(client);

            if (CropSentinelKeys.toggle != null && CropSentinelKeys.toggle.wasPressed()) {
                CropSentinelConfig.enabled = !CropSentinelConfig.enabled;
                CropSentinelConfig.save();
                if (client.inGameHud != null) {
                    client.inGameHud.getChatHud().addMessage(
                            net.minecraft.text.Text.literal("§a[Crop Sentinel] " +
                                    (CropSentinelConfig.enabled ? "§aEnabled" : "§cDisabled")));
                }
            }
            if (CropSentinelKeys.openSettings != null && CropSentinelKeys.openSettings.wasPressed()
                    && client.currentScreen == null) {
                client.setScreen(new CropSentinelConfigScreen(null));
            }
        });
    }
}
