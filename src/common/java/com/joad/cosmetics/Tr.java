package com.joad.cosmetics;

import java.util.function.Function;

/**
 * Traduce con el idioma del juego; si falta la clave (o no hay juego, p. ej. en el servidor o en tests) usa el texto original.
 * El cliente instala el traductor real con {@link #setLookup}; el servidor nunca necesita textos traducidos.
 */
public final class Tr {
    private Tr() {}

    private static volatile Function<String, String> lookup = k -> null;

    public static void setLookup(Function<String, String> f) {
        lookup = f == null ? k -> null : f;
    }

    public static String of(String key, String fallback) {
        try {
            String s = lookup.apply(key);
            if (s != null) return s;
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    /** Igual que {@link #of}, con huecos %s (o %1$s…) rellenados con args. */
    public static String f(String key, String fallback, Object... args) {
        String pat = of(key, fallback);
        try {
            return String.format(java.util.Locale.ROOT, pat, args);
        } catch (Throwable e) {
            try { return String.format(java.util.Locale.ROOT, fallback, args); } catch (Throwable e2) { return fallback; }
        }
    }

    /** Número con separador de miles (1,000). */
    public static String n(long v) { return String.format(java.util.Locale.ROOT, "%,d", v); }

    // ---- Mensajes del servidor: el servidor no tiene idioma, así que manda la clave y el cliente la traduce. ----
    public static final char MARK = '\u0001', SEP = '\u0002';

    /** Mensaje para mandar al cliente: color + marca + clave + args. Un arg "@item:id" o "@mission:id" se traduce en el cliente. */
    public static String wire(String color, String key, Object... args) {
        StringBuilder b = new StringBuilder(color).append(MARK).append(key);
        for (Object a : args) b.append(SEP).append(a);
        return b.toString();
    }

    /** Convierte un mensaje del servidor (con o sin clave) en texto del idioma del jugador. */
    public static String unwire(String msg, Function<String, String> argResolver) {
        int i = msg.indexOf(MARK);
        if (i < 0) return msg;
        String[] parts = msg.substring(i + 1).split(String.valueOf(SEP), -1);
        Object[] args = new Object[parts.length - 1];
        for (int k = 1; k < parts.length; k++) {
            String a = parts[k];
            String r = argResolver == null ? null : argResolver.apply(a);
            args[k - 1] = r != null ? r : a;
        }
        return msg.substring(0, i) + f(parts[0], parts[0], args);
    }
}
