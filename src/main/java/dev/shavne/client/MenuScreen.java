package dev.shavne.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Text.literal("Vortex Client")); }

    private void button(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run()).dimensions(x, y, w, 20).build());
    }
    @Override protected void init() {
        int x = width / 2 - 154, y = 32;
        for (Alerts.Type t : Alerts.Type.values()) {
            Config.Alert a = Config.data.alert(t);
            button(t.label + ": " + (a.enabled ? "ON" : "OFF"), x, y, 180, () -> { a.enabled = !a.enabled; clearAndInit(); });
            button(Alerts.SOUND_NAMES[Math.floorMod(a.sound, 10)], x + 184, y, 90, () -> {
                a.sound = (a.sound + 1) % 10;
                Alerts.playSound(a.sound);
                clearAndInit();
            });
            button("▶", x + 278, y, 30, () -> Alerts.playSound(a.sound));
            y += 22;
        }
        button("Sonidos: " + (Config.data.sounds ? "ON" : "OFF"), x, y, 152, () -> {
            Config.data.sounds = !Config.data.sounds;
            clearAndInit();
        });
        addDrawableChild(new SliderWidget(x + 156, y, 152, 20, Text.empty(), Config.data.volume) {
            { updateMessage(); }
            @Override protected void updateMessage() { setMessage(Text.literal("Volumen: " + (int) (value * 100) + "%")); }
            @Override protected void applyValue() { Config.data.volume = value; }
        });
        button("Configurar módulos", x, y + 48, 308, () -> { Config.save(); client.setScreen(new ConfigScreen()); });
        button("Editar HUD", x, y + 26, 152, () -> { Config.save(); client.setScreen(new HudEditorScreen()); });
        button("Guardar y salir", x + 156, y + 26, 152, this::close);
    }
    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0x55FFFF);
    }
    @Override public void close() { Config.save(); super.close(); }
}
