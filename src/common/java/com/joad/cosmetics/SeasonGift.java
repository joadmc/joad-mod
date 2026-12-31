package com.joad.cosmetics;

import java.time.LocalDate;
import java.util.List;

/**
 * v3.7: regalo de temporada. Entre el 24 de diciembre de 2026 y el 15 de enero de 2027 (fecha del equipo de
 * cada uno) todos reciben gratis el set de Navidad y Año Nuevo, una sola vez: la clave {@link #KEY} queda
 * guardada en la partida (o en el servidor) y no se vuelve a entregar. Si la versión llega tarde, se reclama
 * igual al entrar mientras dure la fecha. Estos objetos nunca se compran ni salen en cajas.
 */
public final class SeasonGift {
    private SeasonGift() {}

    public static final String KEY = "season_newyear_2027";
    public static final LocalDate FROM = LocalDate.of(2026, 12, 24), TO = LocalDate.of(2027, 1, 15);
    /** Lo que trae el regalo. */
    public static final List<String> ITEMS = List.of("hat_newyear_santa", "cape_newyear_snow", "aura_newyear_fireworks");

    public static boolean active(LocalDate today) {
        return today != null && !today.isBefore(FROM) && !today.isAfter(TO);
    }

    public static boolean active() { return active(LocalDate.now()); }

    public static boolean isGiftItem(String id) { return id != null && ITEMS.contains(id); }
}
