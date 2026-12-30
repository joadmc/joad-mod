package com.joad.client.cloud;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Reglas de la sincronización sin nada de Minecraft (se prueban en src/test). */
public final class CloudLogic {
    private CloudLogic() {}

    /** Lo máximo que el mod pide ganar en un solo movimiento (el servidor vuelve a comprobarlo). */
    public static final int MAX_EARN_EVENT = 100_000;

    // ------------------------------------------------------------ movimientos (transacciones)
    private static JsonObject event(String type) {
        JsonObject e = new JsonObject();
        e.addProperty("id", UUID.randomUUID().toString()); // el servidor ignora un id repetido: reintentar no duplica
        e.addProperty("type", type);
        e.addProperty("at", System.currentTimeMillis());
        return e;
    }

    public static JsonObject earn(int amount, String reason) {
        JsonObject e = event("earn");
        e.addProperty("amount", Math.max(0, Math.min(amount, MAX_EARN_EVENT)));
        e.addProperty("reason", clip(reason, 60));
        return e;
    }

    public static JsonObject spend(int amount, String what) {
        JsonObject e = event("spend");
        e.addProperty("amount", Math.max(0, amount));
        e.addProperty("what", clip(what, 60));
        return e;
    }

    /** Compra de un cosmético: el servidor usa SU precio y no cobra si ya lo tienes. */
    public static JsonObject buy(String itemId, int price) {
        JsonObject e = event("buy");
        e.addProperty("item", itemId);
        e.addProperty("price", Math.max(0, price));
        return e;
    }

    public static JsonObject unlock(String itemId, String source) {
        JsonObject e = event("unlock");
        e.addProperty("item", itemId);
        e.addProperty("source", clip(source, 60));
        return e;
    }

    private static String clip(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) : s;
    }

    /** Monedas que cambian los movimientos que aún no subieron (para mostrar el saldo sin esperar). */
    public static long pendingCoinDelta(List<JsonObject> pending) {
        long d = 0;
        for (JsonObject e : pending) {
            String t = str(e, "type");
            if ("earn".equals(t)) d += num(e, "amount");
            else if ("spend".equals(t)) d -= num(e, "amount");
            else if ("buy".equals(t)) d -= num(e, "price");
        }
        return d;
    }

    /** Cosméticos conseguidos sin conexión que la nube aún no conoce. */
    public static Set<String> pendingItems(List<JsonObject> pending) {
        Set<String> out = new LinkedHashSet<>();
        for (JsonObject e : pending) {
            String t = str(e, "type");
            if (("buy".equals(t) || "unlock".equals(t)) && str(e, "item") != null) out.add(str(e, "item"));
        }
        return out;
    }

    /** Saldo a mostrar: el del servidor más lo que falta por subir, nunca negativo. */
    public static long displayCoins(long serverCoins, List<JsonObject> pending) {
        return Math.max(0, serverCoins + pendingCoinDelta(pending));
    }

    /** Misiones: de dos computadoras se queda el mayor progreso y el mayor número de veces completada. */
    public static <K> Map<K, Long> maxMerge(Map<K, Long> a, Map<K, Long> b) {
        Map<K, Long> out = new HashMap<>(a);
        for (Map.Entry<K, Long> e : b.entrySet()) out.merge(e.getKey(), e.getValue(), Math::max);
        return out;
    }

    /**
     * Una misión vista en dos sitios: gana la que se completó más veces; si empatan, el mayor progreso.
     * (Cobrar una misión pone el progreso a 0: con "máximo de cada cosa" se podría cobrar dos veces.)
     * Devuelve {completions, progress}.
     */
    public static long[] mergeMission(long localCompletions, long localProgress, long cloudCompletions, long cloudProgress) {
        if (cloudCompletions > localCompletions) return new long[]{cloudCompletions, cloudProgress};
        if (localCompletions > cloudCompletions) return new long[]{localCompletions, localProgress};
        return new long[]{localCompletions, Math.max(localProgress, cloudProgress)};
    }

    /** Quita de la cola los movimientos que el servidor ya procesó (aceptados o rechazados). */
    public static int removeAcked(List<JsonObject> pending, JsonArray results) {
        if (results == null) return 0;
        Set<String> done = new LinkedHashSet<>();
        for (JsonElement r : results) {
            if (r.isJsonObject() && str(r.getAsJsonObject(), "id") != null) done.add(str(r.getAsJsonObject(), "id"));
        }
        int before = pending.size();
        pending.removeIf(e -> done.contains(str(e, "id")));
        return before - pending.size();
    }

    /** "Windows 11 · Fabric" — lo ve el jugador en la web al confirmar y en "Mis dispositivos". */
    public static String deviceName(String os, String loader) {
        String o = os == null ? "" : os.trim();
        if (o.isEmpty()) o = "PC";
        if (System.getProperty("java.vendor", "").toLowerCase(java.util.Locale.ROOT).contains("android")) o = "Android";
        String n = o + (loader == null || loader.isEmpty() ? "" : " · " + loader);
        return n.length() > 40 ? n.substring(0, 40) : n;
    }

    /** Backoff de reintentos: 5 s, 15 s, 1 min, 5 min (máximo). */
    public static long retryDelayMs(int failures) {
        if (failures <= 0) return 0;
        long[] steps = {5_000, 15_000, 60_000, 300_000};
        return steps[Math.min(failures - 1, steps.length - 1)];
    }

    public static String uuidNoDashes(UUID u) { return u.toString().replace("-", ""); }

    static String str(JsonObject o, String k) {
        return o != null && o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : null;
    }

    static long num(JsonObject o, String k) {
        try { return o != null && o.has(k) ? o.get(k).getAsLong() : 0; } catch (Exception e) { return 0; }
    }
}
