package com.joad.client.cosmetics;

import com.joad.cosmetics.CosmeticCategory;

import java.util.EnumMap;
import java.util.Map;

/**
 * "Probador": cosméticos que te estás probando en el guardarropa antes de comprarlos.
 * Solo los dibuja tu propio cliente (no se guardan, no se mandan al servidor ni a la nube)
 * y se quitan al cerrar el guardarropa.
 */
public final class TryOn {
    private static final Map<CosmeticCategory, String> TRYING = new EnumMap<>(CosmeticCategory.class);

    private TryOn() {}

    public static synchronized void set(CosmeticCategory c, String id) {
        if (c == null) return;
        if (id == null) TRYING.remove(c); else TRYING.put(c, id);
    }

    public static synchronized String get(CosmeticCategory c) { return TRYING.get(c); }

    public static synchronized boolean isTrying(String id) { return id != null && TRYING.containsValue(id); }

    public static synchronized boolean isEmpty() { return TRYING.isEmpty(); }

    public static synchronized void clear() { TRYING.clear(); }

    /** Lo que se dibuja en tu personaje: la prueba si hay una, si no lo que tienes equipado. */
    public static String look(CosmeticCategory c) {
        String t = get(c);
        return t != null ? t : CosmeticsConfig.getInstance().getEquipped(c);
    }
}
