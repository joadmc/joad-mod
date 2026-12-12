package com.joad.client.cosmetics;

import net.minecraft.client.resources.language.I18n;

/** Traduce con el idioma del juego; si falta la clave (o no hay juego, p. ej. en tests) usa el texto original. */
public final class Tr {
    private Tr() {}

    public static String of(String key, String fallback) {
        try {
            if (I18n.exists(key)) return I18n.get(key);
        } catch (Throwable ignored) {
        }
        return fallback;
    }
}
