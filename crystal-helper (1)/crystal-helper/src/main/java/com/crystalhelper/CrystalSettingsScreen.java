package com.crystalhelper;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class CrystalSettingsScreen extends Screen {
    private final Screen parent;

    public CrystalSettingsScreen(Screen parent) {
        super(Text.literal("Crystal Helper"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        CrystalConfig cfg = CrystalConfig.get();
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 40;

        addToggle(x, y, "Crystal HUD", () -> cfg.hud, v -> cfg.hud = v);
        addToggle(x, y + 24, "Clean explosions", () -> cfg.cleanExplosions, v -> cfg.cleanExplosions = v);
        addToggle(x, y + 48, "Hit feedback", () -> cfg.hitFeedback, v -> cfg.hitFeedback = v);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(x, y + 80, 200, 20)
                .build());
    }

    private void addToggle(int x, int y, String name, BooleanSupplier getter, Consumer<Boolean> setter) {
        addDrawableChild(ButtonWidget.builder(label(name, getter.getAsBoolean()), button -> {
                    boolean next = !getter.getAsBoolean();
                    setter.accept(next);
                    button.setMessage(label(name, next));
                    CrystalConfig.save();
                })
                .dimensions(x, y, 200, 20)
                .build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 70, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        CrystalConfig.save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }
}
