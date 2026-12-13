package com.anticheatdetector.config;

import com.google.gson.*;
import java.io.*;

/** Carrega/salva JSON. Cada alteração cria um novo objeto, seguro para a thread de análise. */
public final class ConfigManager {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final File file;
    private volatile Config config = new Config().sanitize();

    public ConfigManager(File file) {
        this.file = file;
        load();
    }

    public Config get() { return config; }

    public void load() {
        if (!file.exists()) {
            save();
            return;
        }
        try {
            Reader in = new InputStreamReader(new FileInputStream(file), "UTF-8");
            try {
                Config c = gson.fromJson(in, Config.class);
                if (c != null) config = c.sanitize();
            } finally {
                in.close();
            }
        } catch (Exception e) {
            System.err.println("[AntiCheatDetector] configuração inválida, usando a anterior: " + e);
            file.renameTo(new File(file.getPath() + ".invalid"));
        }
    }

    public void save() {
        try {
            Writer out = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
            try {
                gson.toJson(config, out);
            } finally {
                out.close();
            }
        } catch (IOException e) {
            System.err.println("[AntiCheatDetector] falha ao salvar: " + e);
        }
    }

    /** Ex.: set("hud.scale", "1.5"). @throws IllegalArgumentException chave ou valor inválido */
    public void set(String path, String value) {
        JsonObject root = gson.toJsonTree(config).getAsJsonObject();
        JsonObject node = root;
        String[] keys = path.split("\\.");
        for (int i = 0; i < keys.length - 1; i++) {
            JsonElement next = node.get(keys[i]);
            if (next == null || !next.isJsonObject()) throw new IllegalArgumentException("seção inexistente: " + keys[i]);
            node = next.getAsJsonObject();
        }
        String key = keys[keys.length - 1];
        if (!node.has(key)) throw new IllegalArgumentException("opção inexistente: " + path);
        node.add(key, new JsonParser().parse(value));
        config = gson.fromJson(root, Config.class).sanitize();
        save();
    }
}
