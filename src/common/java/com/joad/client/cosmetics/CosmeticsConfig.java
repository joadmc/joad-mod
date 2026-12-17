package com.joad.client.cosmetics;

import com.joad.cosmetics.CosmeticCategory;
import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticsRegistry;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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

    private long coins = 1000; // Regalo gratis inicial
    private boolean effectsEnabled = true; // Partículas y efectos en el mundo
    private int cratesOpened = 0;
    private boolean showOthers = true; // Ver los cosméticos de los demás jugadores
    private int othersDistance = 64; // Bloques; 0 = sin límite
    /** Conjuntos guardados: nombre -> (categoría -> id). */
    private final Map<String, Map<String, String>> outfits = new LinkedHashMap<>();
    public static final int MAX_OUTFITS = 10;
    private final Set<String> unlockedIds = new HashSet<>();
    /** Regalos de una sola vez que ya se entregaron (p. ej. "joad_pro_10m"). */
    private final Set<String> grants = new HashSet<>();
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

    public long getCoins() {
        return coins;
    }

    public void setCoins(long coins) {
        this.coins = Math.max(0, coins);
        save();
    }

    public boolean isEffectsEnabled() { return effectsEnabled; }

    public void toggleEffects() {
        effectsEnabled = !effectsEnabled;
        save();
    }

    public boolean isShowOthers() { return showOthers; }

    public void toggleShowOthers() {
        showOthers = !showOthers;
        save();
    }

    /** Distancia máxima (en bloques) a la que se dibujan los cosméticos de otros; 0 = sin límite. */
    public int getOthersDistance() { return othersDistance; }

    public List<String> getOutfitNames() { return new ArrayList<>(outfits.keySet()); }

    private static String outfitKey(String name) { return name == null ? "" : name.trim().toLowerCase(Locale.ROOT); }

    /** Guarda lo que llevas puesto como conjunto. Devuelve false si ya hay demasiados conjuntos. */
    public boolean saveOutfit(String name) {
        String key = outfitKey(name);
        if (key.isEmpty()) return false;
        if (!outfits.containsKey(key) && outfits.size() >= MAX_OUTFITS) return false;
        Map<String, String> set = new LinkedHashMap<>();
        for (Map.Entry<CosmeticCategory, String> e : equipped.entrySet()) {
            if (e.getKey().isEquippable()) set.put(e.getKey().name(), e.getValue());
        }
        outfits.put(key, set);
        save();
        return true;
    }

    /** Se pone un conjunto guardado. Devuelve cuántos objetos se saltaron por no tenerlos, o -1 si no existe. */
    public int applyOutfit(String name) {
        Map<String, String> set = outfits.get(outfitKey(name));
        if (set == null) return -1;
        int skipped = 0;
        for (CosmeticCategory c : CosmeticCategory.values()) {
            if (!c.isEquippable()) continue;
            String id = set.get(c.name());
            CosmeticItem it = id == null ? null : CosmeticsRegistry.getItem(id);
            if (it == null) { equipped.remove(c); continue; }
            if (!isUnlocked(id)) { skipped++; continue; }
            equipped.put(it.getCategory(), id);
        }
        save();
        equipListener.run();
        return skipped;
    }

    public boolean deleteOutfit(String name) {
        if (outfits.remove(outfitKey(name)) == null) return false;
        save();
        return true;
    }

    /** Marca un regalo como entregado. Devuelve false si ya se había entregado antes. */
    public boolean claimGrant(String id) {
        if (!grants.add(id)) return false;
        save();
        return true;
    }

    public int getCratesOpened() { return cratesOpened; }

    public void addCrateOpened() {
        cratesOpened++;
        save();
    }

    public boolean isOwnedForReal(String id) {
        if (com.joad.client.economy.ServerWallet.isActive()) return com.joad.client.economy.ServerWallet.owns(id);
        CosmeticItem item = CosmeticsRegistry.getItem(id);
        if (item != null && item.isFree()) return true;
        return unlockedIds.contains(id);
    }

    public int getOwnedCount() {
        int n = 0;
        for (CosmeticItem it : CosmeticsRegistry.getAllItems()) if (isUnlocked(it.getId())) n++;
        return n;
    }

    public boolean isUnlocked(String id) {
        if (id == null || id.isEmpty() || "none".equalsIgnoreCase(id)) return true;
        if (com.joad.client.economy.ServerWallet.isActive()) return com.joad.client.economy.ServerWallet.owns(id);
        CosmeticItem item = CosmeticsRegistry.getItem(id);
        if (item != null && item.isFree()) return true;
        return unlockedIds.contains(id);
    }

    public void unlock(String id) {
        if (com.joad.client.economy.ServerWallet.isActive()) return; // en servidores solo desbloquea el servidor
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
            Path configDir = com.joad.Platform.get().configDir();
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
                // v2.2: sin monedas infinitas y sin límite de saldo
                this.coins = Math.max(0, json.get("coins").getAsLong());
            }
            if (json.has("effects")) {
                this.effectsEnabled = json.get("effects").getAsBoolean();
            }
            if (json.has("showOthers")) {
                this.showOthers = json.get("showOthers").getAsBoolean();
            }
            if (json.has("othersDistance")) {
                this.othersDistance = Math.max(0, json.get("othersDistance").getAsInt());
            }
            if (json.has("outfits") && json.get("outfits").isJsonObject()) {
                for (Map.Entry<String, JsonElement> o : json.getAsJsonObject("outfits").entrySet()) {
                    if (!o.getValue().isJsonObject() || outfits.size() >= MAX_OUTFITS) continue;
                    Map<String, String> set = new LinkedHashMap<>();
                    for (Map.Entry<String, JsonElement> e : o.getValue().getAsJsonObject().entrySet()) set.put(e.getKey(), e.getValue().getAsString());
                    outfits.put(outfitKey(o.getKey()), set);
                }
            }
            if (json.has("cratesOpened")) {
                this.cratesOpened = json.get("cratesOpened").getAsInt();
            }
            if (json.has("unlocked") && json.get("unlocked").isJsonArray()) {
                JsonArray arr = json.getAsJsonArray("unlocked");
                for (JsonElement el : arr) {
                    unlockedIds.add(el.getAsString());
                }
            }
            if (json.has("grants") && json.get("grants").isJsonArray()) {
                for (JsonElement el : json.getAsJsonArray("grants")) grants.add(el.getAsString());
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
            LOGGER.info("Configuracion de cosmeticos Joad cargada. Monedas: {}", coins);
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
            json.addProperty("effects", effectsEnabled);
            json.addProperty("cratesOpened", cratesOpened);
            json.addProperty("showOthers", showOthers);
            json.addProperty("othersDistance", othersDistance);
            JsonObject outfitsObj = new JsonObject();
            for (Map.Entry<String, Map<String, String>> o : outfits.entrySet()) {
                JsonObject set = new JsonObject();
                for (Map.Entry<String, String> e : o.getValue().entrySet()) set.addProperty(e.getKey(), e.getValue());
                outfitsObj.add(o.getKey(), set);
            }
            json.add("outfits", outfitsObj);

            JsonArray unlockedArr = new JsonArray();
            for (String id : unlockedIds) {
                unlockedArr.add(id);
            }
            json.add("unlocked", unlockedArr);

            JsonArray grantsArr = new JsonArray();
            for (String g : grants) grantsArr.add(g);
            json.add("grants", grantsArr);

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
