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
}
