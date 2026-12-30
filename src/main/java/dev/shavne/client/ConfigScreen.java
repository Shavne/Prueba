package dev.shavne.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {
    private static final String[] COLOR_NAMES = {"Blanco", "Cian", "Rosa", "Verde", "Naranja", "Rojo"};
    public ConfigScreen() { super(Text.literal("Módulos")); }

    private void button(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> { action.run(); })
                .dimensions(x, y, w, 20).build());
    }
    private void change(Runnable action) { action.run(); Config.save(); clearAndInit(); }

    @Override protected void init() {
        HudElement[] all = HudElement.values();
        int left = width / 2 - 200;
        for (int i = 0; i < all.length; i++) {
            Config.Element c = Config.data.element(all[i]);
            int x = left + (i % 2) * 204, y = 28 + (i / 2) * 22;
            button(all[i].label + (c.enabled ? " ✔" : " ✘"), x, y, 90, () -> change(() -> c.enabled = !c.enabled));
            button(COLOR_NAMES[Math.floorMod(c.color, 6)], x + 92, y, 48, () -> change(() -> c.color = (c.color + 1) % 6));
            button(c.background ? "▣" : "□", x + 142, y, 20, () -> change(() -> c.background = !c.background));
            button(Math.round(c.scale * 100) + "%", x + 164, y, 36,
                    () -> change(() -> c.scale = c.scale >= 2f ? 0.5f : c.scale + 0.25f));
        }
        int y = 28 + 6 * 22 + 6;
        button("Auto Sprint: " + (Config.data.autoSprint ? "ON" : "OFF"), left, y, 132,
                () -> change(() -> Config.data.autoSprint = !Config.data.autoSprint));
        button("Zoom (Z): " + (Config.data.zoom ? "ON" : "OFF"), left + 134, y, 132,
                () -> change(() -> Config.data.zoom = !Config.data.zoom));
        button("Aumento: x" + Config.data.zoomFactor, left + 268, y, 132,
                () -> change(() -> Config.data.zoomFactor = Config.data.zoomFactor >= 8 ? 2 : Config.data.zoomFactor + 1));
        button("Volver", width / 2 - 75, y + 26, 150, () -> client.setScreen(new MenuScreen()));
    }
    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0x55FFFF);
    }
}
