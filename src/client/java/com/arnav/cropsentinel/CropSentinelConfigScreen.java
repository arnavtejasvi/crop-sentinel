package com.arnav.cropsentinel;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public class CropSentinelConfigScreen extends Screen {
    private final Screen parent;
    private int radiusLabelY;
    private int reminderLabelY;

    public CropSentinelConfigScreen(Screen parent) {
        super(Text.literal("Crop Sentinel Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 32;
        int gap = 24;

        addToggle(cx, y, "Crop Sentinel Enabled", CropSentinelConfig.enabled,
                v -> CropSentinelConfig.enabled = v);
        y += gap;

        addToggle(cx, y, "Action Bar Notify", CropSentinelConfig.actionBarNotify,
                v -> CropSentinelConfig.actionBarNotify = v);
        y += gap;

        addToggle(cx, y, "Chat Notify", CropSentinelConfig.chatNotify,
                v -> CropSentinelConfig.chatNotify = v);
        y += gap;

        // Radius ±8 (8–64)
        radiusLabelY = y + 5;
        addPlusMinus(cx, y,
                () -> CropSentinelConfig.radius = Math.max(8, CropSentinelConfig.radius - 8),
                () -> CropSentinelConfig.radius = Math.min(64, CropSentinelConfig.radius + 8));
        y += gap;

        // Reminder interval ±15 seconds (0–300)
        reminderLabelY = y + 5;
        addPlusMinus(cx, y,
                () -> CropSentinelConfig.reminderIntervalSeconds = Math.max(0, CropSentinelConfig.reminderIntervalSeconds - 15),
                () -> CropSentinelConfig.reminderIntervalSeconds = Math.min(300, CropSentinelConfig.reminderIntervalSeconds + 15));
        y += gap;

        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, btn -> close())
                .position(cx - 100, this.height - 27).size(200, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        this.renderBackground(ctx, mouseX, mouseY, delta);
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 15, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Radius: " + CropSentinelConfig.radius + " blocks"),
                this.width / 2, radiusLabelY, 0xAAAAAA);
        String reminder = CropSentinelConfig.reminderIntervalSeconds == 0
                ? "Reminder: Off"
                : "Reminder: every " + CropSentinelConfig.reminderIntervalSeconds + "s";
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal(reminder), this.width / 2, reminderLabelY, 0xAAAAAA);
    }

    @Override
    public void close() {
        CropSentinelConfig.save();
        this.client.setScreen(parent);
    }

    private void addToggle(int cx, int y, String label, boolean initial, Consumer<Boolean> setter) {
        boolean[] state = {initial};
        this.addDrawableChild(ButtonWidget.builder(
                toggleText(label, state[0]),
                btn -> {
                    state[0] = !state[0];
                    setter.accept(state[0]);
                    btn.setMessage(toggleText(label, state[0]));
                }
        ).position(cx - 100, y).size(200, 20).build());
    }

    private void addPlusMinus(int cx, int y, Runnable onMinus, Runnable onPlus) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal("  -  "), btn -> onMinus.run())
                .position(cx - 100, y).size(40, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("  +  "), btn -> onPlus.run())
                .position(cx + 60, y).size(40, 20).build());
    }

    private static Text toggleText(String label, boolean on) {
        return Text.literal(label + ": " + (on ? "§aON" : "§cOFF"));
    }
}
