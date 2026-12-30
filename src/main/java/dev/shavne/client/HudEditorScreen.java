package dev.shavne.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Arrastrar: mover. Rueda: tamaño. Clic derecho: ON/OFF. Clic central: color. */
public class HudEditorScreen extends Screen {
    private HudElement dragging;
    private double dx, dy;
    public HudEditorScreen() { super(Text.literal("Editor de HUD")); }

    @Override protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Restaurar"), b -> Config.data.hud.clear())
                .dimensions(width / 2 - 104, height - 28, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Guardar y salir"), b -> close())
                .dimensions(width / 2 + 4, height - 28, 100, 20).build());
    }
    private HudElement at(double mx, double my) {
        for (HudElement e : HudElement.values()) {
            Config.Element c = Config.data.element(e);
            if (mx >= c.x && mx <= c.x + HudElement.WIDTH * c.scale && my >= c.y && my <= c.y + 16 * c.scale) return e;
        }
        return null;
    }
    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        HudElement e = at(mx, my);
        if (e == null) return false;
        Config.Element c = Config.data.element(e);
        if (button == 1) c.enabled = !c.enabled;
        else if (button == 2) c.color++;
        else { dragging = e; dx = mx - c.x; dy = my - c.y; }
        return true;
    }
    @Override public boolean mouseDragged(double mx, double my, int button, double ddx, double ddy) {
        if (dragging == null) return super.mouseDragged(mx, my, button, ddx, ddy);
        Config.Element c = Config.data.element(dragging);
        c.x = (int) Math.max(0, Math.min(width - 20, mx - dx));
        c.y = (int) Math.max(0, Math.min(height - 16, my - dy));
        return true;
    }
    @Override public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }
    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        HudElement e = at(mx, my);
        if (e == null) return false;
        Config.Element c = Config.data.element(e);
        c.scale = (float) Math.max(0.5, Math.min(3, c.scale + vertical * 0.1));
        return true;
    }
    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        for (HudElement e : HudElement.values()) e.render(ctx, true);
        ctx.drawCenteredTextWithShadow(textRenderer,
                "Arrastra: mover · Rueda: tamaño · Clic der.: ON/OFF · Clic central: color", width / 2, height - 42, 0xFFFFFF);
    }
    @Override public void close() { Config.save(); super.close(); }
    @Override public boolean shouldPause() { return false; }
}
