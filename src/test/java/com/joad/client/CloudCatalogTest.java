package com.joad.client;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.joad.client.economy.CommunityCodes;
import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticRarity;
import com.joad.cosmetics.CosmeticsRegistry;
import com.joad.crate.CrateType;
import com.joad.economy.Missions;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * El servidor de la nube (repo joadmc/joad-cloud) cobra con SUS precios, no con los que manda el mod.
 * Para eso usa cloud/catalog.json, que sale de este mismo código. Si cambias un precio, una caja o una
 * misión, esta prueba falla: corre las pruebas con JOAD_WRITE_CATALOG=1 y copia el archivo a joad-cloud.
 */
class CloudCatalogTest {
    static final Path FILE = Path.of("cloud/catalog.json");

    static String build() {
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        JsonObject items = new JsonObject();
        Map<String, CosmeticItem> sorted = new TreeMap<>();
        for (CosmeticItem it : CosmeticsRegistry.getAllItems()) sorted.put(it.getId(), it);
        for (CosmeticItem it : sorted.values()) {
            JsonObject o = new JsonObject();
            o.addProperty("price", it.getCoinPrice());
            o.addProperty("rarity", it.getRarity().name());
            o.addProperty("refund", it.getRarity().getDuplicateRefund());
            boolean buyable = !it.isFree() && !it.isCrateOnly() && CrateType.exclusiveCrateOf(it.getId()) == null
                && Missions.missionFor(it.getId()) == null && !CosmeticsRegistry.isCodeOnly(it.getId());
            o.addProperty("buyable", buyable);
            o.addProperty("free", it.isFree());
            items.add(it.getId(), o);
        }
        root.add("items", items);
        JsonObject crates = new JsonObject();
        for (CrateType t : CrateType.values()) {
            JsonObject o = new JsonObject();
            o.addProperty("price", t.getPrice());
            JsonArray pool = new JsonArray();
            Map<String, Boolean> ids = new TreeMap<>();
            if (t.isExclusive()) {
                if (t.hasExclusives()) for (CosmeticItem it : t.exclusiveItems()) ids.put(it.getId(), true);
                else for (CosmeticItem it : CrateType.pool(CosmeticRarity.DIVINE)) ids.put(it.getId(), true);
            } else {
                for (CosmeticRarity r : CosmeticRarity.values())
                    if (t.getChance(r) > 0) for (CosmeticItem it : CrateType.pool(r)) ids.put(it.getId(), true);
            }
            for (String id : ids.keySet()) pool.add(id);
            o.add("pool", pool);
            crates.add(t.name(), o);
        }
        root.add("crates", crates);
        JsonObject missions = new JsonObject();
        for (Missions.Mission m : Missions.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("reward", m.reward());
            o.addProperty("goal", m.goal());
            if (m.itemId() != null) o.addProperty("item", m.itemId());
            missions.add(m.id(), o);
        }
        root.add("missions", missions);
        JsonObject codes = new JsonObject();
        for (Map.Entry<String, String> e : new TreeMap<>(CommunityCodes.hashes()).entrySet()) codes.addProperty(e.getKey(), e.getValue());
        root.add("codes", codes);
        return new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(root) + "\n";
    }

    @Test void cloudCatalogMatchesTheMod() throws Exception {
        String now = build();
        if ("1".equals(System.getenv("JOAD_WRITE_CATALOG"))) {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, now, StandardCharsets.UTF_8);
        }
        assertEquals(now, Files.readString(FILE, StandardCharsets.UTF_8),
            "cloud/catalog.json no coincide con el mod: corre las pruebas con JOAD_WRITE_CATALOG=1 y súbelo también a joadmc/joad-cloud");
    }
}
