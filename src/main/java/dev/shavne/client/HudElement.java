package dev.shavne.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public enum HudElement {
    HELMET("Casco"), CHEST("Pechera"), LEGS("Pantalones"), BOOTS("Botas"), HAND("Mano"),
    OFFHAND("Segunda mano"), EFFECTS("Efectos"), FPS("FPS"), PING("Ping"), KEYS("Teclas"), CPS("CPS");

    public static final int[] COLORS = {0xFFFFFFFF, 0xFF55FFFF, 0xFFFF55FF, 0xFF55FF55, 0xFFFFAA00, 0xFFFF5555};
    public static final int WIDTH = 90;
    public final String label;
    HudElement(String label) { this.label = label; }

    private ItemStack stack(MinecraftClient mc) {
        EquipmentSlot slot = switch (this) {
            case HELMET -> EquipmentSlot.HEAD;
            case CHEST -> EquipmentSlot.CHEST;
            case LEGS -> EquipmentSlot.LEGS;
            case BOOTS -> EquipmentSlot.FEET;
            case HAND -> EquipmentSlot.MAINHAND;
            case OFFHAND -> EquipmentSlot.OFFHAND;
            default -> null;
        };
        return slot == null ? ItemStack.EMPTY : mc.player.getEquippedStack(slot);
    }

    private List<String> lines(MinecraftClient mc) {
        List<String> out = new ArrayList<>();
        switch (this) {
            case FPS -> out.add("FPS: " + mc.getCurrentFps());
            case PING -> {
                var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                out.add("Ping: " + (entry == null ? 0 : entry.getLatency()) + " ms");
            }
            case KEYS -> {
                var o = mc.options;
                String s = (o.forwardKey.isPressed() ? "[W] " : "W ") + (o.leftKey.isPressed() ? "[A] " : "A ")
                        + (o.backKey.isPressed() ? "[S] " : "S ") + (o.rightKey.isPressed() ? "[D]" : "D");
                out.add(s);
            }
            case CPS -> out.add("CPS: " + Clicks.cps());
            case EFFECTS -> mc.player.getStatusEffects().forEach(e -> {
                int sec = e.getDuration() / 20;
                out.add(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  "
                        + (e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60)));
            });
            default -> {
                ItemStack s = stack(mc);
                if (!s.isEmpty()) out.add(s.isDamageable()
                        ? (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage() : "x" + s.getCount());
            }
        }
        return out;
    }

    public void render(DrawContext ctx, boolean editing) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Config.Element c = Config.data.element(this);
        if (mc.player == null || (!c.enabled && !editing)) return;
        List<String> lines = lines(mc);
        if (lines.isEmpty() && editing) lines.add(label);
        if (lines.isEmpty()) return;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(c.x, c.y, 0);
        ctx.getMatrices().scale(c.scale, c.scale, 1);
        if (c.background || editing) ctx.fill(-2, -2, WIDTH, Math.max(16, lines.size() * 10) + 1, c.enabled ? 0x90101018 : 0x90601010);
        ItemStack icon = stack(mc);
        int left = 0;
        if (!icon.isEmpty()) { ctx.drawItem(icon, 0, 0); left = 20; }
        for (int i = 0; i < lines.size(); i++)
            ctx.drawTextWithShadow(mc.textRenderer, lines.get(i), left, 4 + i * 10,
                    COLORS[Math.floorMod(c.color, COLORS.length)]);
        ctx.getMatrices().pop();
    }
}
