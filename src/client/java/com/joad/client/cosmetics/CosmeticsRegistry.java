package com.joad.client.cosmetics;

import java.util.*;

public class CosmeticsRegistry {
    private static final Map<String, CosmeticItem> ITEMS_BY_ID = new LinkedHashMap<>();
    private static final Map<CosmeticCategory, List<CosmeticItem>> ITEMS_BY_CATEGORY = new EnumMap<>(CosmeticCategory.class);

    static {
        for (CosmeticCategory cat : CosmeticCategory.values()) {
            ITEMS_BY_CATEGORY.put(cat, new ArrayList<>());
        }
        CosmeticCategory W = CosmeticCategory.WINGS, A = CosmeticCategory.ACCESSORIES,
            U = CosmeticCategory.AURAS, E = CosmeticCategory.EMOTES;
        CosmeticRarity C = CosmeticRarity.COMMON, R = CosmeticRarity.RARE,
            P = CosmeticRarity.EPIC, L = CosmeticRarity.LEGENDARY;

        // ===== ALAS (pixel art 3D) =====
        reg("wings_heart", "Heart Wings", "Alas de mariposa azul y morado", W, P, 0, "wings/heart_wings");
        reg("wings_moth", "Moth Wings", "Alas de polilla con ojos", W, C, 150, "wings/moth_wings");
        reg("wings_warden", "Warden Wings", "Alas oscuras con brillo sculk", W, P, 500, "wings/warden_wings");
        reg("wings_dragon", "Dragon Wings", "Alas de dragón rojo fuego", W, L, 800, "wings/dragon_wings");
        reg("wings_angel", "Angel Wings", "Alas blancas de plumas", W, R, 300, "wings/angel_wings");
        reg("wings_fairy", "Fairy Wings", "Alas rosas de hada", W, R, 250, "wings/fairy_wings");
        reg("wings_void", "Void Wings", "Alas cósmicas del End", W, L, 900, "wings/void_wings");

        // ===== ACCESORIOS =====
        reg("acc_cat_headset", "Cat Headset", "Auriculares con orejas de gato", A, C, 0, "icons/cat_headset");
        reg("acc_crown", "Royal Crown", "Corona dorada con gemas", A, P, 500, "icons/crown");
        reg("acc_top_hat", "Top Hat", "Sombrero de copa elegante", A, R, 250, "icons/top_hat");
        reg("acc_demon_horns", "Demon Horns", "Cuernos de demonio", A, R, 300, "icons/demon_horns");
        reg("acc_fox_ears", "Fox Ears", "Orejas de zorro", A, C, 150, "icons/fox_ears");
        reg("acc_wizard_hat", "Wizard Hat", "Gorro de mago con estrellas", A, P, 400, "icons/wizard_hat");

        // ===== AURAS (modelos brillantes, sin partículas) =====
        reg("aura_halo", "Angel Halo", "Aro de luz sobre tu cabeza", U, C, 0, "icons/halo");
        reg("aura_aurora", "Aurora", "Cortina de aurora boreal a tu alrededor", U, L, 900, "icons/aurora");
        reg("aura_rune_circle", "Rune Circle", "Círculo mágico giratorio a tus pies", U, P, 500, "icons/rune_circle");
        reg("aura_crystals", "Orbit Crystals", "Cristales que orbitan a tu alrededor", U, P, 450, "icons/crystals");
        reg("aura_stars", "Star Crown", "Estrellas girando sobre tu cabeza", U, R, 300, "icons/stars");
        reg("aura_hearts", "Love Orbit", "Corazones que te rodean", U, R, 250, "icons/hearts");
        reg("aura_rings", "Saturn Rings", "Anillos planetarios brillantes", U, L, 800, "icons/rings");

        // ===== EMOTES =====
        reg("emote_wave", "Saludar", "Saluda con la mano", E, C, 0, "icons/emote_wave");
        reg("emote_clap", "Aplaudir", "Aplausos", E, C, 100, "icons/emote_clap");
        reg("emote_dance", "Bailar", "Baile animado", E, R, 250, "icons/emote_dance");
        reg("emote_floss", "Floss", "El clásico floss", E, P, 400, "icons/emote_floss");
        reg("emote_dab", "Dab", "Un dab épico", E, R, 200, "icons/emote_dab");
        reg("emote_tpose", "T-Pose", "Afirma tu dominio", E, C, 100, "icons/emote_tpose");
        reg("emote_facepalm", "Facepalm", "Mano en la cara", E, C, 150, "icons/emote_facepalm");
        reg("emote_zombie", "Zombie", "Camina como zombie", E, R, 200, "icons/emote_zombie");
        reg("emote_cheer", "Celebrar", "Brazos arriba de alegría", E, R, 200, "icons/emote_cheer");
        reg("emote_heart", "Corazón", "Haz un corazón con las manos", E, P, 350, "icons/emote_heart");
    }

    private static void reg(String id, String name, String desc, CosmeticCategory cat, CosmeticRarity rarity, int price, String icon) {
        CosmeticItem item = new CosmeticItem(id, name, desc, cat, rarity, price, icon);
        ITEMS_BY_ID.put(id, item);
        ITEMS_BY_CATEGORY.get(cat).add(item);
    }

    public static CosmeticItem getItem(String id) { return id == null ? null : ITEMS_BY_ID.get(id); }

    public static List<CosmeticItem> getCategoryItems(CosmeticCategory category) {
        return ITEMS_BY_CATEGORY.getOrDefault(category, Collections.emptyList());
    }

    public static Collection<CosmeticItem> getAllItems() { return ITEMS_BY_ID.values(); }
}
