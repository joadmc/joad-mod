package com.joad.crate;

import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticRarity;
import com.joad.cosmetics.CosmeticsRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Tipos de caja con probabilidades por rareza (en %).
 * Orden: Común, Raro, Épico, Legendario, Mítico, Divino, Exclusivo.
 * Las cajas exclusivas tienen su propia lista de objetos que no salen en ninguna otra parte.
 */
public enum CrateType {
    BASIC("Caja Básica", "Para empezar tu colección", 250, 0x8C8C8C, 0xC8C8C8, new int[]{60, 30, 9, 1, 0, 0, 0}),
    EPIC("Caja Épica", "Mejores probabilidades", 750, 0x8A3CFF, 0xD49CFF, new int[]{0, 50, 37, 11, 2, 0, 0}),
    LEGENDARY("Caja Legendaria", "Legendarios y míticos", 2000, 0xFF9A00, 0xFFE07A, new int[]{0, 0, 52, 38, 9, 1, 0}),
    MYTHIC("Caja Mítica", "Míticos casi seguros", 6000, 0xD8203A, 0xFF8A6A, new int[]{0, 0, 0, 35, 58, 7, 0}),
    DIVINE("Caja Divina", "Solo objetos Divinos", 15000, 0x5AE6FF, 0xFFFFFF, new int[]{0, 0, 0, 0, 0, 100, 0}),
    STORM("Caja Tormenta", "Exclusivos de tormenta", 30000, 0x2A3A6A, 0xFFE04A, new int[]{0, 0, 0, 0, 0, 0, 100},
        "wings_thunder_god", "hat_storm_cloud", "aura_tempest", "pet_storm_spirit"),
    COSMOS("Caja Cosmos", "Exclusivos del espacio", 50000, 0x3A1E7A, 0xFF7AF0, new int[]{0, 0, 0, 0, 0, 0, 100},
        "wings_galaxy_rift", "acc_planet_orbit", "aura_supernova", "pet_mini_planet"),
    JOAD("Caja Joad", "Capas exclusivas de reyes y monedas", 100000, 0x8A5A0A, 0xFFD34D, new int[]{0, 0, 0, 0, 0, 0, 100},
        "cape_joad_king", "cape_coin_rain", "cape_black_hole", "cape_diamond_emperor", "cape_infinity"),
    ARCANE("Caja Arcana", "Exclusivos de magia arcana", 75000, 0x2A1458, 0xD49CFF, new int[]{0, 0, 0, 0, 0, 0, 100},
        "wings_arcane_king", "cape_arcane", "hat_arcane_crown", "spell_arcane_storm", "aura_arcane_rift", "pet_arcane_owl");

    private final String name;
    private final String subtitle;
    private final int price;
    private final int color;
    private final int accent;
    private final int[] weights;
    private final String[] exclusives;

    CrateType(String name, String subtitle, int price, int color, int accent, int[] weights, String... exclusives) {
        this.name = name;
        this.subtitle = subtitle;
        this.price = price;
        this.color = color;
        this.accent = accent;
        this.weights = weights;
        this.exclusives = exclusives;
    }

    public String getName() { return com.joad.cosmetics.Tr.of("crate.joad." + name().toLowerCase(java.util.Locale.ROOT), name); }
    public String getSubtitle() { return com.joad.cosmetics.Tr.of("crate.joad." + name().toLowerCase(java.util.Locale.ROOT) + ".desc", subtitle); }
    public int getPrice() { return price; }
    public int getColor() { return color; }
    public int getAccent() { return accent; }
    public int getChance(CosmeticRarity r) { return weights[r.ordinal()]; }

    /** Caja con lista propia de objetos exclusivos. */
    public boolean hasExclusives() { return exclusives.length > 0; }

    /** Objetos exclusivos de esta caja. */
    public List<CosmeticItem> exclusiveItems() {
        List<CosmeticItem> list = new ArrayList<>();
        for (String id : exclusives) {
            CosmeticItem it = CosmeticsRegistry.getItem(id);
            if (it != null) list.add(it);
        }
        return list;
    }

    /** Caja exclusiva donde sale este objeto, o null. */
    public static CrateType exclusiveCrateOf(String id) {
        for (CrateType t : values()) for (String e : t.exclusives) if (e.equals(id)) return t;
        return null;
    }

    /** Objetos que pueden salir de esa rareza en cajas normales (nunca gratis ni exclusivos). */
    public static List<CosmeticItem> pool(CosmeticRarity r) {
        List<CosmeticItem> list = new ArrayList<>();
        if (r.isExclusive()) return list;
        for (CosmeticItem it : CosmeticsRegistry.getAllItems()) {
            if (it.getRarity() == r && !it.isFree() && !CosmeticsRegistry.isCodeOnly(it.getId())) list.add(it);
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

    /** Caja que solo da objetos de un grupo fijo (Divina o exclusiva). */
    public boolean isExclusive() { return this == DIVINE || hasExclusives(); }

    private List<CosmeticItem> fixedPool() {
        return hasExclusives() ? exclusiveItems() : pool(CosmeticRarity.DIVINE);
    }

    /** Premio real: en las cajas de grupo fijo prefiere objetos que aún no tienes. */
    public CosmeticItem rollPrize(Random rnd, java.util.function.Predicate<String> owned) {
        if (isExclusive()) {
            List<CosmeticItem> all = fixedPool();
            List<CosmeticItem> fresh = new ArrayList<>();
            for (CosmeticItem it : all) if (!owned.test(it.getId())) fresh.add(it);
            List<CosmeticItem> from = fresh.isEmpty() ? all : fresh;
            if (!from.isEmpty()) return from.get(rnd.nextInt(from.size()));
        }
        return roll(rnd);
    }

    public CosmeticItem roll(Random rnd) {
        if (isExclusive()) {
            List<CosmeticItem> list = fixedPool();
            if (!list.isEmpty()) return list.get(rnd.nextInt(list.size()));
        }
        CosmeticRarity r = rollRarity(rnd);
        // si no hay objetos de esa rareza, baja una rareza
        for (int tier = r.ordinal(); tier >= 0; tier--) {
            List<CosmeticItem> list = pool(CosmeticRarity.values()[tier]);
            if (!list.isEmpty()) return list.get(rnd.nextInt(list.size()));
        }
        return CosmeticsRegistry.getAllItems().iterator().next();
    }
}
