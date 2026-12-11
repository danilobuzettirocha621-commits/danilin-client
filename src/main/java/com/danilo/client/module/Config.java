package com.danilo.client.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("danilo-client.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Map<String, Double> map = GSON.fromJson(Files.readString(FILE), new TypeToken<Map<String, Double>>() {}.getType());
            if (map == null) return;
            for (Module m : Modules.ALL) {
                Double e = map.get(m.id + ".enabled");
                if (e != null) m.enabled = e > 0.5;
                for (Setting s : m.settings) {
                    Double v = map.get(m.id + "." + s.key);
                    if (v != null) s.set(v);
                }
            }
        } catch (Exception ex) {
            System.err.println("[DaniloClient] erro ao ler config: " + ex);
        }
    }

    public static void save() {
        try {
            Map<String, Double> map = new LinkedHashMap<>();
            for (Module m : Modules.ALL) {
                map.put(m.id + ".enabled", m.enabled ? 1.0 : 0.0);
                for (Setting s : m.settings) map.put(m.id + "." + s.key, s.value);
            }
            Files.writeString(FILE, GSON.toJson(map));
        } catch (Exception ex) {
            System.err.println("[DaniloClient] erro ao salvar config: " + ex);
        }
    }
}
