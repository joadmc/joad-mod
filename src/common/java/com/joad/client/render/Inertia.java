package com.joad.client.render;

import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Inercia suave para capas y mascotas: recuerda cómo se movía cada jugador en los últimos fotogramas
 * para que lo que lleva colgado se retrase al girar y reaccione al caer o saltar, en vez de quedar rígido.
 * Solo usa datos del estado de render, así que funciona igual para el jugador local y los remotos.
 */
public final class Inertia {
    private Inertia() {}

    /** turnLag: grados que se retrasa al girar (+ izquierda). vy: velocidad vertical suavizada en bloques/s. */
    public static final class State {
        float lastBody;
        double lastY;
        long lastNs;
        public float turnLag;
        public float vy;
    }

    private static final Map<Integer, State> STATES = new HashMap<>();
    private static final State NONE = new State();
    private static long lastCleanup;

    /** Actualiza y devuelve la inercia de una entidad para este fotograma. */
    public static State update(int entityId, float bodyRot, double y) {
        long now = System.nanoTime();
        State s = STATES.get(entityId);
        if (s == null) {
            s = new State();
            s.lastBody = bodyRot;
            s.lastY = y;
            s.lastNs = now;
            STATES.put(entityId, s);
            cleanup(now);
            return s;
        }
        float dt = (now - s.lastNs) / 1.0E9F;
        if (dt < 0.002F) return s; // mismo fotograma (p. ej. dibujado dos veces)
        if (dt > 0.25F) { // estuvo fuera de vista: empezar de nuevo sin saltos
            s.lastBody = bodyRot; s.lastY = y; s.lastNs = now; s.turnLag = 0; s.vy = 0;
            return s;
        }
        float dBody = Mth.wrapDegrees(bodyRot - s.lastBody);
        if (Math.abs(dBody) > 60.0F || Math.abs(y - s.lastY) > 4.0) {
            // salto brusco (teletransporte, o el mismo jugador dibujado en la vista previa del menú): no es movimiento real
            s.lastBody = bodyRot; s.lastY = y; s.lastNs = now;
            return s;
        }
        float turnRate = dBody / dt;                                             // grados/s
        float vyNow = (float) ((y - s.lastY) / dt);                              // bloques/s
        float k = 1.0F - (float) Math.exp(-dt * 7.0F);                           // suavizado independiente de los FPS
        s.turnLag += (Mth.clamp(-turnRate * 0.06F, -28.0F, 28.0F) - s.turnLag) * k;
        s.vy += (Mth.clamp(vyNow, -30.0F, 30.0F) - s.vy) * k;
        s.lastBody = bodyRot;
        s.lastY = y;
        s.lastNs = now;
        cleanup(now);
        return s;
    }

    /** Estado neutro (sin inercia), p. ej. para la vista previa del menú. */
    public static State none() { return NONE; }

    private static void cleanup(long now) {
        if (now - lastCleanup < 5_000_000_000L) return;
        lastCleanup = now;
        for (Iterator<State> it = STATES.values().iterator(); it.hasNext(); ) {
            if (now - it.next().lastNs > 10_000_000_000L) it.remove();
        }
    }
}
