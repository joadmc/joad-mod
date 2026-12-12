package com.joad.client.cosmetics;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Path;
import java.util.*;

public class CosmeticsConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("joad-config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static CosmeticsConfig instance;

    private int coins = 1000; // Regalo gratis inicial
    private boolean infiniteCoins = false; // Modo Monedas Infinitas
    private long lastDailyRewardTimestamp = 0L;
    private boolean effectsEnabled = true; // Partículas y efectos en el mundo
    private int cratesOpened = 0;
    private final Set<String> unlockedIds = new HashSet<>();
    private final Map<CosmeticCategory, String> equipped = new EnumMap<>(CosmeticCategory.class);

    private static Runnable equipListener = () -> { };

    public static void setEquipListener(Runnable r) { equipListener = r == null ? () -> { } : r; }

    private CosmeticsConfig() {
        equipped.put(CosmeticCategory.WINGS, "wings_heart");
        equipped.put(CosmeticCategory.AURAS, "aura_halo");
    }

    public static CosmeticsConfig getInstance() {
        if (instance == null) {
            instance = new CosmeticsConfig();
            instance.load();
        }
        return instance;
    }

    public int getCoins() {
        if (infiniteCoins) {
            return 999999999;
        }
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = Math.max(0, coins);
        save();
    }

    public boolean isInfiniteCoins() {
        return infiniteCoins;
    }

    public void setInfiniteCoins(boolean infiniteCoins) {
        this.infiniteCoins = infiniteCoins;
        save();
    }

    public void toggleInfiniteCoins() {
        this.infiniteCoins = !this.infiniteCoins;
        if (this.infiniteCoins) {
            this.coins = Math.max(this.coins, 999999);
        }
        save();
    }

    public boolean isEffectsEnabled() { return effectsEnabled; }

    public void toggleEffects() {
        effectsEnabled = !effectsEnabled;
        save();
    }

    public int getCratesOpened() { return cratesOpened; }

    public void addCrateOpened() {
        cratesOpened++;
        save();
    }

    public boolean isOwnedForReal(String id) {
        CosmeticItem item = CosmeticsRegistry.getItem(id);
        if (item != null && item.isFree()) return true;
        return unlockedIds.contains(id);
    }

    public int getOwnedCount() {
        int n = 0;
        for (CosmeticItem it : CosmeticsRegistry.getAllItems()) if (isUnlocked(it.getId())) n++;
        return n;
    }

    public long getLastDailyRewardTimestamp() {
        return lastDailyRewardTimestamp;
    }

    public void setLastDailyRewardTimestamp(long timestamp) {
        this.lastDailyRewardTimestamp = timestamp;
    }

    public boolean isUnlocked(String id) {
        if (id == null || id.isEmpty() || "none".equalsIgnoreCase(id)) return true;
        if (infiniteCoins) return true; // Con monedas infinitas todo está desbloqueado
        CosmeticItem item = CosmeticsRegistry.getItem(id);
        if (item != null && item.isFree()) return true;
        return unlockedIds.contains(id);
    }

    public void unlock(String id) {
        if (id != null && !id.isEmpty()) {
            unlockedIds.add(id);
            save();
        }
    }

    public String getEquipped(CosmeticCategory category) {
        return equipped.getOrDefault(category, "none");
    }

    public void setEquipped(CosmeticCategory category, String id) {
        if (id == null || id.isEmpty() || "none".equalsIgnoreCase(id)) {
            equipped.remove(category);
        } else {
            equipped.put(category, id);
        }
        save();
        equipListener.run();
    }

    public boolean isEquipped(String id) {
        if (id == null || id.isEmpty()) return false;
        return equipped.containsValue(id);
    }

    public void unequip(CosmeticCategory category) {
        equipped.remove(category);
        save();
        equipListener.run();
    }

    public void unequipAll() {
        equipped.clear();
        save();
        equipListener.run();
    }

    private File getConfigFile() {
        try {
            Path configDir = FabricLoader.getInstance().getConfigDir();
            return configDir.resolve("joad_cosmetics.json").toFile();
        } catch (Throwable t) {
            return new File("config/joad_cosmetics.json");
        }
    }

    public void load() {
        File file = getConfigFile();
        if (!file.exists()) {
            save();
            return;
        }

        try (FileReader reader = new FileReader(file)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json.has("coins")) {
                this.coins = json.get("coins").getAsInt();
            }
            if (json.has("infiniteCoins")) {
                this.infiniteCoins = json.get("infiniteCoins").getAsBoolean();
            }
            if (json.has("effects")) {
                this.effectsEnabled = json.get("effects").getAsBoolean();
            }
            if (json.has("cratesOpened")) {
                this.cratesOpened = json.get("cratesOpened").getAsInt();
            }
            if (json.has("lastDailyReward")) {
                this.lastDailyRewardTimestamp = json.get("lastDailyReward").getAsLong();
            }
            if (json.has("unlocked") && json.get("unlocked").isJsonArray()) {
                JsonArray arr = json.getAsJsonArray("unlocked");
                for (JsonElement el : arr) {
                    unlockedIds.add(el.getAsString());
                }
            }
            if (json.has("equipped") && json.get("equipped").isJsonObject() && json.has("version") && json.get("version").getAsInt() >= 2) {
                JsonObject eq = json.getAsJsonObject("equipped");
                for (CosmeticCategory cat : CosmeticCategory.values()) {
                    if (eq.has(cat.name())) {
                        String v = eq.get(cat.name()).getAsString();
                        CosmeticItem it = CosmeticsRegistry.getItem(v);
                        // migración v2.0: un objeto que cambió de categoría (p. ej. sombreros) vuelve a su sitio
                        if (it != null) equipped.put(it.getCategory(), v); else equipped.remove(cat);
                    }
                }
            }
            LOGGER.info("Configuracion de cosmeticos Joad cargada. Modo Infinito: {}", infiniteCoins);
        } catch (Exception e) {
            LOGGER.error("Error al cargar joad_cosmetics.json", e);
        }
    }

    public void save() {
        File file = getConfigFile();
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            JsonObject json = new JsonObject();
            json.addProperty("version", 2);
            json.addProperty("coins", coins);
            json.addProperty("infiniteCoins", infiniteCoins);
            json.addProperty("lastDailyReward", lastDailyRewardTimestamp);
            json.addProperty("effects", effectsEnabled);
            json.addProperty("cratesOpened", cratesOpened);

            JsonArray unlockedArr = new JsonArray();
            for (String id : unlockedIds) {
                unlockedArr.add(id);
            }
            json.add("unlocked", unlockedArr);

            JsonObject eqObj = new JsonObject();
            for (Map.Entry<CosmeticCategory, String> entry : equipped.entrySet()) {
                eqObj.addProperty(entry.getKey().name(), entry.getValue());
            }
            json.add("equipped", eqObj);

            try (FileWriter writer = new FileWriter(file)) {
                GSON.toJson(json, writer);
            }
        } catch (Exception e) {
            LOGGER.error("Error al guardar joad_cosmetics.json", e);
        }
    }
}
