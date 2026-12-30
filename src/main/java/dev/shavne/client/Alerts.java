package dev.shavne.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.HashSet;
import java.util.Set;

public final class Alerts {
    public enum Type {
        FULL("Inventario lleno"), ARMOR_LOST("Armadura rota o quitada"), DROP("Objeto dropeado"),
        EFFECT_END("Efecto terminado"), ARMOR_LOW("Armadura casi rota"), HAND_LOW("Objeto en mano casi roto");
        public final String label;
        Type(String label) { this.label = label; }
    }
    public static final String[] SOUND_NAMES = {"XP", "Nivel", "Click", "Campanilla", "Campana", "Cofre",
            "Encantamiento", "Yunque", "Amatista", "Pling"};
    private static final String[] SOUND_IDS = {"entity.experience_orb.pickup", "entity.player.levelup",
            "ui.button.click", "block.note_block.bell", "block.bell.use", "block.chest.open",
            "block.enchantment_table.use", "block.anvil.land", "block.amethyst_block.chime", "block.note_block.pling"};
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static final long[] lastFired = new long[Type.values().length];
    private static final boolean[] hadArmor = new boolean[4], lowArmor = new boolean[4];
    private static final Set<RegistryEntry<StatusEffect>> effects = new HashSet<>();
    private static boolean wasFull, wasHandLow;
    private static Object lastPlayer;

    private static boolean low(ItemStack s) {
        return s.isDamageable() && s.getMaxDamage() - s.getDamage() <= s.getMaxDamage() * 0.1;
    }

    public static void playSound(int index) {
        if (!Config.data.sounds) return;
        SoundEvent sound = SoundEvent.of(Identifier.ofVanilla(SOUND_IDS[Math.floorMod(index, SOUND_IDS.length)]));
        MinecraftClient.getInstance().getSoundManager()
                .play(PositionedSoundInstance.master(sound, 1f, (float) Config.data.volume));
    }

    public static void fire(Type type) {
        Config.Alert a = Config.data.alert(type);
        long now = System.currentTimeMillis();
        if (!a.enabled || now - lastFired[type.ordinal()] < 1500) return;
        lastFired[type.ordinal()] = now;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.sendMessage(Text.literal("⚠ " + type.label), true);
        playSound(a.sound);
    }

    /** Solo avisa cuando el estado cambia, nunca en cada tick. */
    public static void tick(MinecraftClient mc) {
        var p = mc.player;
        if (p == null) { lastPlayer = null; return; }
        boolean fresh = p != lastPlayer; // nuevo mundo o reaparición: solo memorizar
        lastPlayer = p;

        boolean full = p.getInventory().getEmptySlot() == -1;
        if (!fresh && full && !wasFull) fire(Type.FULL);
        wasFull = full;

        for (int i = 0; i < 4; i++) {
            ItemStack s = p.getEquippedStack(ARMOR[i]);
            if (!fresh && hadArmor[i] && s.isEmpty()) fire(Type.ARMOR_LOST);
            if (!fresh && low(s) && !lowArmor[i]) fire(Type.ARMOR_LOW);
            hadArmor[i] = !s.isEmpty();
            lowArmor[i] = low(s);
        }

        boolean handLow = low(p.getMainHandStack());
        if (!fresh && handLow && !wasHandLow) fire(Type.HAND_LOW);
        wasHandLow = handLow;

        Set<RegistryEntry<StatusEffect>> now = new HashSet<>();
        p.getStatusEffects().forEach(e -> now.add(e.getEffectType()));
        if (!fresh && !now.containsAll(effects)) fire(Type.EFFECT_END);
        effects.clear();
        effects.addAll(now);
    }
}
