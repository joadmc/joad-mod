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
    /** v3.6: cosméticos favoritos (salen primero en el guardarropa). */
    private final Set<String> favorites = new LinkedHashSet<>();
    /** v3.6: conjuntos favoritos (salen primero y se cambian con /joad outfit siguiente). */
    private final Set<String> favoriteOutfits = new LinkedHashSet<>();
    /** v3.6: variante de color elegida por cosmético (0 = original). */
    private final Map<String, Integer> variants = new HashMap<>();
    /** v3.6: la armadura de verdad tapa los cosméticos de esa ranura. */
    private boolean armorHidesCosmetics = true;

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

    /** Conjuntos guardados, primero los favoritos. */
    public List<String> getOutfitNames() {
        List<String> out = new ArrayList<>();
        for (String n : outfits.keySet()) if (favoriteOutfits.contains(n)) out.add(n);
        for (String n : outfits.keySet()) if (!favoriteOutfits.contains(n)) out.add(n);
        return out;
    }

    public boolean isFavoriteOutfit(String name) { return favoriteOutfits.contains(outfitKey(name)); }

    public void toggleFavoriteOutfit(String name) {
        String k = outfitKey(name);
        if (!outfits.containsKey(k)) return;
        if (!favoriteOutfits.remove(k)) favoriteOutfits.add(k);
        save();
    }

    /** Nombre del conjunto que coincide con lo que llevas puesto, o null. */
    public String currentOutfit() {
        for (Map.Entry<String, Map<String, String>> o : outfits.entrySet()) {
            boolean same = true;
            for (CosmeticCategory c : CosmeticCategory.values()) {
                if (!c.isEquippable()) continue;
                if (!Objects.equals(o.getValue().get(c.name()), equipped.get(c))) { same = false; break; }
            }
            if (same) return o.getKey();
        }
        return null;
    }

    /** Pone el siguiente conjunto (favoritos si hay, si no todos). Devuelve su nombre o null si no hay conjuntos. */
    public String nextOutfit() {
        List<String> pool = new ArrayList<>();
        for (String n : getOutfitNames()) if (favoriteOutfits.contains(n)) pool.add(n);
        if (pool.isEmpty()) pool.addAll(outfits.keySet());
        if (pool.isEmpty()) return null;
        int i = pool.indexOf(currentOutfit());
        String next = pool.get((i + 1) % pool.size());
        applyOutfit(next);
        return next;
    }

    /** Nombre libre para un conjunto nuevo: "conjunto 1", "conjunto 2"... */
    public String freeOutfitName() {
        for (int i = 1; ; i++) if (!outfits.containsKey("conjunto" + i)) return "conjunto" + i;
    }

    // ---------------------------------------------------------------- favoritos y variantes
    public boolean isFavorite(String id) { return id != null && favorites.contains(id); }

    public void toggleFavorite(String id) {
        if (id == null) return;
        if (!favorites.remove(id)) favorites.add(id);
        save();
    }

    public int getVariant(String id) { return id == null ? 0 : variants.getOrDefault(id, 0); }

    public void setVariant(String id, int v) {
        if (id == null) return;
        if (v <= 0) variants.remove(id); else variants.put(id, v);
        save();
    }

    public boolean isArmorHidesCosmetics() { return armorHidesCosmetics; }

    public void toggleArmorHidesCosmetics() {
        armorHidesCosmetics = !armorHidesCosmetics;
        save();
    }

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
        favoriteOutfits.remove(outfitKey(name));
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

    public void unlock(String id) { unlock(id, "other"); }

    /** source: de dónde salió ("buy", "crate", "mission:&lt;id&gt;", "code"...), para la nube. */
    public void unlock(String id, String source) {
        if (com.joad.client.economy.ServerWallet.isActive()) return; // en servidores solo desbloquea el servidor
        if (id != null && !id.isEmpty()) {
            boolean isNew = unlockedIds.add(id);
            save();
            if (isNew) com.joad.client.cloud.CloudSync.unlock(id, source);
        }
    }

    // ------------------------------------------------------------ nube (v3.8.0)
    public JsonArray exportCloudOwned() {
        JsonArray a = new JsonArray();
        for (String id : unlockedIds) a.add(id);
        return a;
    }

    /** Perfil que se sincroniza: equipado, conjuntos, favoritos y variantes de color. */
    public JsonObject exportCloudProfile() {
        JsonObject p = new JsonObject();
        JsonObject eq = new JsonObject();
        for (Map.Entry<CosmeticCategory, String> e : equipped.entrySet()) eq.addProperty(e.getKey().name(), e.getValue());
        p.add("equipped", eq);
        JsonObject outs = new JsonObject();
        for (Map.Entry<String, Map<String, String>> o : outfits.entrySet()) {
            JsonObject set = new JsonObject();
            for (Map.Entry<String, String> e : o.getValue().entrySet()) set.addProperty(e.getKey(), e.getValue());
            outs.add(o.getKey(), set);
        }
        p.add("outfits", outs);
        JsonArray fav = new JsonArray();
        for (String f : favorites) fav.add(f);
        p.add("favorites", fav);
        JsonArray favOut = new JsonArray();
        for (String f : favoriteOutfits) favOut.add(f);
        p.add("favoriteOutfits", favOut);
        JsonObject vars = new JsonObject();
        for (Map.Entry<String, Integer> e : variants.entrySet()) vars.addProperty(e.getKey(), e.getValue());
        p.add("variants", vars);
        return p;
    }

    /** Pone lo que dice la nube. profile == null deja el perfil local como está. */
    public void applyCloud(java.util.Collection<String> owned, long cloudCoins, JsonObject profile) {
        unlockedIds.clear();
        unlockedIds.addAll(owned);
        coins = Math.max(0, cloudCoins);
        if (profile != null) {
            try {
                if (profile.has("equipped") && profile.get("equipped").isJsonObject()) {
                    equipped.clear();
                    JsonObject eq = profile.getAsJsonObject("equipped");
                    for (CosmeticCategory cat : CosmeticCategory.values()) {
                        if (!eq.has(cat.name())) continue;
                        String v = eq.get(cat.name()).getAsString();
                        CosmeticItem it = CosmeticsRegistry.getItem(v);
                        if (it != null && it.getCategory() == cat && isUnlocked(v)) equipped.put(cat, v);
                    }
                }
                if (profile.has("outfits") && profile.get("outfits").isJsonObject()) {
                    outfits.clear();
                    for (Map.Entry<String, JsonElement> o : profile.getAsJsonObject("outfits").entrySet()) {
                        if (!o.getValue().isJsonObject() || outfits.size() >= MAX_OUTFITS) continue;
                        Map<String, String> set = new LinkedHashMap<>();
                        for (Map.Entry<String, JsonElement> e : o.getValue().getAsJsonObject().entrySet()) set.put(e.getKey(), e.getValue().getAsString());
                        outfits.put(outfitKey(o.getKey()), set);
                    }
                }
                if (profile.has("favorites") && profile.get("favorites").isJsonArray()) {
                    favorites.clear();
                    for (JsonElement el : profile.getAsJsonArray("favorites")) favorites.add(el.getAsString());
                }
                if (profile.has("favoriteOutfits") && profile.get("favoriteOutfits").isJsonArray()) {
                    favoriteOutfits.clear();
                    for (JsonElement el : profile.getAsJsonArray("favoriteOutfits")) {
                        String k = outfitKey(el.getAsString());
                        if (outfits.containsKey(k)) favoriteOutfits.add(k);
                    }
                }
                if (profile.has("variants") && profile.get("variants").isJsonObject()) {
                    variants.clear();
                    for (Map.Entry<String, JsonElement> e : profile.getAsJsonObject("variants").entrySet()) {
                        int v = e.getValue().getAsInt();
                        if (v > 0) variants.put(e.getKey(), v);
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("Perfil de la nube con un formato raro; se ignoró una parte", e);
            }
            equipListener.run();
        }
        save();
    }

    public String getEquipped(CosmeticCategory category) {
        return equipped.getOrDefault(category, "none");
    }

    /** Último objeto que se quitó por ocupar la misma ranura (para avisar en el menú), o null. */
    private String lastClash;

    /** Devuelve (y borra) el objeto que se quitó en el último setEquipped por chocar de ranura. */
    public String takeLastClash() { String c = lastClash; lastClash = null; return c; }

    public void setEquipped(CosmeticCategory category, String id) {
        if (id == null || id.isEmpty() || "none".equalsIgnoreCase(id)) {
            equipped.remove(category);
        } else {
            equipped.put(category, id);
            // v3.6: dos cosas en la misma ranura (p. ej. sombrero y casco en la cabeza) no se llevan juntas
            CosmeticCategory other = com.joad.client.render.SlotRules.clashOf(category);
            if (other != null && equipped.remove(other) != null) lastClash = other.getDisplayName();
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

        try (java.io.Reader reader = SafeFiles.reader(file)) {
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
            if (json.has("favorites") && json.get("favorites").isJsonArray()) {
                for (JsonElement el : json.getAsJsonArray("favorites")) favorites.add(el.getAsString());
            }
            if (json.has("favoriteOutfits") && json.get("favoriteOutfits").isJsonArray()) {
                for (JsonElement el : json.getAsJsonArray("favoriteOutfits")) {
                    String k = outfitKey(el.getAsString());
                    if (outfits.containsKey(k)) favoriteOutfits.add(k);
                }
            }
            if (json.has("variants") && json.get("variants").isJsonObject()) {
                for (Map.Entry<String, JsonElement> e : json.getAsJsonObject("variants").entrySet()) {
                    int v = e.getValue().getAsInt();
                    if (v > 0) variants.put(e.getKey(), v);
                }
            }
            if (json.has("armorHidesCosmetics")) {
                this.armorHidesCosmetics = json.get("armorHidesCosmetics").getAsBoolean();
            }
            if (json.has("cratesOpened")) {
                this.cratesOpened = json.get("cratesOpened").getAsInt();
            }
            if (json.has("unlocked") && json.get("unlocked").isJsonArray()) {
                JsonArray arr = json.getAsJsonArray("unlocked");
                for (JsonElement el : arr) {
                    if (el.isJsonPrimitive()) unlockedIds.add(el.getAsString());
                }
            }
            if (json.has("grants") && json.get("grants").isJsonArray()) {
                for (JsonElement el : json.getAsJsonArray("grants")) if (el.isJsonPrimitive()) grants.add(el.getAsString());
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
            LOGGER.error("Error al cargar joad_cosmetics.json (se guardó una copia .roto)", e);
            SafeFiles.backupBroken(file);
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
            JsonArray favArr = new JsonArray();
            for (String f : favorites) favArr.add(f);
            json.add("favorites", favArr);
            JsonArray favOutArr = new JsonArray();
            for (String f : favoriteOutfits) favOutArr.add(f);
            json.add("favoriteOutfits", favOutArr);
            JsonObject varObj = new JsonObject();
            for (Map.Entry<String, Integer> e : variants.entrySet()) varObj.addProperty(e.getKey(), e.getValue());
            json.add("variants", varObj);
            json.addProperty("armorHidesCosmetics", armorHidesCosmetics);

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

            SafeFiles.write(file, GSON.toJson(json));
        } catch (Exception e) {
            LOGGER.error("Error al guardar joad_cosmetics.json", e);
        }
        com.joad.client.cloud.CloudSync.markProfileDirty();
    }
}
