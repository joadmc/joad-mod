package com.joad.client.crate;

import com.joad.client.cosmetics.CosmeticItem;
import com.joad.client.cosmetics.CosmeticRarity;
import com.joad.client.cosmetics.CosmeticsRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Tipos de caja con probabilidades por rareza (en %). Orden: Común, Raro, Épico, Legendario, Mítico, Divino. */
public enum CrateType {
    BASIC("Caja Básica", "Para empezar tu colección", 250, 0x8C8C8C, 0xC8C8C8, new int[]{60, 30, 9, 1, 0, 0}),
    EPIC("Caja Épica", "Mejores probabilidades", 750, 0x8A3CFF, 0xD49CFF, new int[]{0, 50, 37, 11, 2, 0}),
    LEGENDARY("Caja Legendaria", "Legendarios y míticos", 2000, 0xFF9A00, 0xFFE07A, new int[]{0, 0, 52, 38, 9, 1}),
    DIVINE("Caja Divina", "Solo objetos Divinos", 15000, 0x5AE6FF, 0xFFFFFF, new int[]{0, 0, 0, 0, 0, 100});

    private final String name;
    private final String subtitle;
    private final int price;
    private final int color;
    private final int accent;
    private final int[] weights;

    CrateType(String name, String subtitle, int price, int color, int accent, int[] weights) {
        this.name = name;
        this.subtitle = subtitle;
        this.price = price;
        this.color = color;
        this.accent = accent;
        this.weights = weights;
    }

    public String getName() { return com.joad.client.cosmetics.Tr.of("crate.joad." + name().toLowerCase(java.util.Locale.ROOT), name); }
    public String getSubtitle() { return com.joad.client.cosmetics.Tr.of("crate.joad." + name().toLowerCase(java.util.Locale.ROOT) + ".desc", subtitle); }
    public int getPrice() { return price; }
    public int getColor() { return color; }
    public int getAccent() { return accent; }
    public int getChance(CosmeticRarity r) { return weights[r.ordinal()]; }

    /** Objetos que pueden salir (todo menos los que ya son gratis). */
    public static List<CosmeticItem> pool(CosmeticRarity r) {
        List<CosmeticItem> list = new ArrayList<>();
        for (CosmeticItem it : CosmeticsRegistry.getAllItems()) {
            if (it.getRarity() == r && !it.isFree()) list.add(it);
        }
        return list;
    }

    public CosmeticRarity rollRarity(Random rnd) {
        int total = 0;
        for (int w : weights) total += w;
        int x = rnd.nextInt(Math.max(1, total));
        CosmeticRarity[] rs = CosmeticRarity.values();
        for (int i = 0; i < rs.length; i++) {
            x -= weights[i];
            if (x < 0) return rs[i];
        }
        return CosmeticRarity.COMMON;
    }

    /** La Caja Divina solo puede dar objetos Divinos (nunca baja de rareza). */
    public boolean isExclusive() { return this == DIVINE; }

    /** Premio real: en la Caja Divina prefiere Divinos que aún no tienes. */
    public CosmeticItem rollPrize(Random rnd, java.util.function.Predicate<String> owned) {
        if (isExclusive()) {
            List<CosmeticItem> all = pool(CosmeticRarity.DIVINE);
            List<CosmeticItem> fresh = new ArrayList<>();
            for (CosmeticItem it : all) if (!owned.test(it.getId())) fresh.add(it);
            List<CosmeticItem> from = fresh.isEmpty() ? all : fresh;
            if (!from.isEmpty()) return from.get(rnd.nextInt(from.size()));
        }
        return roll(rnd);
    }

    public CosmeticItem roll(Random rnd) {
        CosmeticRarity r = rollRarity(rnd);
        if (isExclusive()) {
            List<CosmeticItem> list = pool(CosmeticRarity.DIVINE);
            if (!list.isEmpty()) return list.get(rnd.nextInt(list.size()));
        }
        // si no hay objetos de esa rareza, baja una rareza
        for (int tier = r.ordinal(); tier >= 0; tier--) {
            List<CosmeticItem> list = pool(CosmeticRarity.values()[tier]);
            if (!list.isEmpty()) return list.get(rnd.nextInt(list.size()));
        }
        return CosmeticsRegistry.getAllItems().iterator().next();
    }
}
