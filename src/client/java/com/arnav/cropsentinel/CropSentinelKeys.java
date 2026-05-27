package com.arnav.cropsentinel;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public final class CropSentinelKeys {
    private static final KeyBinding.Category CATEGORY =
            new KeyBinding.Category(Identifier.of("cropsentinel", "general"));

    public static KeyBinding toggle;
    public static KeyBinding openSettings;

    private CropSentinelKeys() {}

    public static void register() {
        toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "cropsentinel.key.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                CATEGORY
        ));
        openSettings = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "cropsentinel.key.open_settings",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                CATEGORY
        ));
    }
}
