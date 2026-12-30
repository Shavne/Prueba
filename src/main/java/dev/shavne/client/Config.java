package dev.shavne.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Configuración guardada en config/vortexclient.json */
public class Config {
    public static class Element {
        public boolean enabled = true;
        public int x, y, color = 0;
        public float scale = 1f;
        public boolean background = true;
        public Element() {}
        Element(int x, int y) { this.x = x; this.y = y; }
    }
    public static class Alert { public boolean enabled = true; public int sound = 0; }

    public Map<String, Element> hud = new HashMap<>();
    public Map<String, Alert> alerts = new HashMap<>();
    public boolean sounds = true;
    public boolean autoSprint = false, zoom = true;
    public int zoomFactor = 4;
    public double volume = 0.8;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("vortexclient.json");
    public static Config data = new Config();

    public Element element(HudElement e) {
        return hud.computeIfAbsent(e.name(), k -> new Element(5, 5 + e.ordinal() * 18));
    }
    public Alert alert(Alerts.Type t) {
        return alerts.computeIfAbsent(t.name(), k -> { Alert a = new Alert(); a.sound = t.ordinal(); return a; });
    }
    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) data = c;
            }
        } catch (Exception e) { System.err.println("[Vortex] Config ilegible: " + e); }
    }
    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(data)); }
        catch (Exception e) { System.err.println("[Vortex] No se pudo guardar: " + e); }
    }
}
