package com.joad.client.render;

import java.util.HashMap;
import java.util.Map;

/**
 * Recuerda qué cosméticos lleva cada jugador y cuánto hace que los cambió, para la animación de "recién
 * equipado" (alas que se despliegan, capa que ondea, modelos que aparecen con un rebote).
 */
public final class EquipPulse {
    private EquipPulse() {}

    public static final float SECONDS = 1.5F;

    private static final class Slot { String look; long since; boolean seen; }
    private static final Map<String, Slot> SLOTS = new HashMap<>();

    /**
     * Devuelve 1 justo al cambiar el cosmético de esa ranura y baja a 0 en {@link #SECONDS}. La primera vez que se
     * ve a un jugador no anima (al entrar al mundo no queremos que todo rebote).
     */
    public static float get(int entityId, String slot, String look) {
        long now = System.nanoTime();
        String key = entityId + ":" + slot;
        Slot s = SLOTS.get(key);
        if (s == null) {
            if (SLOTS.size() > 2048) SLOTS.clear();
            s = new Slot(); s.look = look; s.since = 0; s.seen = true;
            SLOTS.put(key, s);
            return 0.0F;
        }
        if (look != null && !look.equals(s.look)) { s.look = look; s.since = now; }
        else if (look == null) s.look = null;
        if (s.since == 0) return 0.0F;
        float age = (now - s.since) / 1.0E9F;
        if (age >= SECONDS) { s.since = 0; return 0.0F; }
        return 1.0F - age / SECONDS;
    }

    /** Intensidad del salto (0..1) a partir de la velocidad vertical suavizada, en bloques/s. */
    public static float jump(float vy) {
        return Math.max(0.0F, Math.min(1.0F, Math.max(vy / 5.0F, -vy / 14.0F)));
    }
}
