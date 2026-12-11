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
            U = CosmeticCategory.AURAS, E = CosmeticCategory.EMOTES, K = CosmeticCategory.CAPES,
            O = CosmeticCategory.OUTFITS, S = CosmeticCategory.SPELLS;
        CosmeticRarity C = CosmeticRarity.COMMON, R = CosmeticRarity.RARE,
            P = CosmeticRarity.EPIC, L = CosmeticRarity.LEGENDARY;

        // ===== ALAS 3D =====
        reg("wings_heart", "Heart Wings", "Alas de mariposa azul y morado", W, P, 0, "wings/heart_wings");
        reg("wings_moth", "Moth Wings", "Alas de polilla con ojos", W, C, 150, "wings/moth_wings");
        reg("wings_warden", "Warden Wings", "Alas oscuras con brillo sculk", W, P, 500, "wings/warden_wings");
        reg("wings_dragon", "Dragon Wings", "Alas de dragón rojo fuego", W, L, 800, "wings/dragon_wings");
        reg("wings_angel", "Angel Wings", "Alas blancas de plumas", W, R, 300, "wings/angel_wings");
        reg("wings_fairy", "Fairy Wings", "Alas rosas de hada", W, R, 250, "wings/fairy_wings");
        reg("wings_void", "Void Wings", "Alas cósmicas del End", W, L, 900, "wings/void_wings");
        reg("wings_bone", "Bone Dragon", "Alas de huesos con membrana rasgada, calavera y brasas", W, L, 1200, "wings/bone_wings");
        reg("wings_cyber", "Cyber Wings", "Alas mecánicas con cuchillas de neón y anillos holográficos", W, L, 1200, "wings/cyber_wings");
        reg("wings_steam", "Steampunk Wings", "Engranajes que giran, plumas de latón, vapor y propulsores", W, L, 1200, "wings/steam_wings");
        reg("wings_crystal", "Crystal Wings", "Plumas de cristal brillante con destellos", W, P, 900, "wings/crystal_wings");
        reg("wings_phoenix", "Phoenix Wings", "Plumas de fuego que brillan", W, L, 1100, "wings/phoenix_wings");
        reg("wings_mecha_angel", "Mecha Angel", "Alas mecánicas blancas y doradas", W, P, 1000, "wings/mecha_angel_wings");

        // ===== CAPAS 3D =====
        reg("cape_royal", "Royal Cape", "Capa real con cuello de piel y emblema dorado", K, P, 0, "icons/cape_royal");
        reg("cape_void", "Void Cape", "Capa del vacío con estrellas que parpadean", K, L, 800, "icons/cape_void");
        reg("cape_fire", "Inferno Cape", "Capa en llamas con fuego animado", K, L, 800, "icons/cape_fire");
        reg("cape_frost", "Frost Cape", "Capa helada con carámbanos brillantes", K, P, 600, "icons/cape_frost");
        reg("cape_emerald", "Emerald Cape", "Runas verdes que fluyen por la tela", K, R, 400, "icons/cape_emerald");
        reg("cape_shadow", "Shadow Cape", "Capa rasgada que suelta humo morado", K, P, 600, "icons/cape_shadow");
        reg("cape_galaxy", "Galaxy Cape", "Colores arcoíris que cambian", K, L, 900, "icons/cape_galaxy");

        // ===== ROPA 3D =====
        reg("outfit_knight", "Knight Armor", "Armadura de caballero con gema que brilla", O, P, 0, "icons/outfit_knight");
        reg("outfit_cyber", "Cyber Suit", "Traje con líneas de neón y visor", O, L, 1000, "icons/outfit_cyber");
        reg("outfit_steam", "Steampunk Outfit", "Chaleco, engranaje que gira y gafas", O, P, 700, "icons/outfit_steam");
        reg("outfit_bone", "Bone Armor", "Costillas con llama de alma morada", O, L, 900, "icons/outfit_bone");
        reg("outfit_wizard", "Wizard Robe", "Túnica con runas doradas en órbita", O, P, 700, "icons/outfit_wizard");
        reg("outfit_ninja", "Ninja Gi", "Gi, katana a la espalda y cinta que ondea", O, R, 500, "icons/outfit_ninja");
        reg("outfit_frost", "Frost Armor", "Armadura de hielo con cristales", O, L, 900, "icons/outfit_frost");
        reg("outfit_inferno", "Inferno Armor", "Obsidiana con grietas de lava y llamas", O, L, 1000, "icons/outfit_inferno");

        // ===== HECHIZOS 3D =====
        reg("spell_fire", "Fireball", "Bolas de fuego en las manos", S, R, 0, "icons/spell_fire");
        reg("spell_lightning", "Lightning", "Rayos en las manos y anillo eléctrico", S, L, 900, "icons/spell_lightning");
        reg("spell_ice", "Ice Shards", "Fragmentos de hielo en órbita", S, P, 600, "icons/spell_ice");
        reg("spell_book", "Grimoire", "Grimorio flotante que pasa páginas", S, P, 700, "icons/spell_book");
        reg("spell_swords", "Arcane Swords", "Cinco espadas espectrales a tu espalda", S, L, 1000, "icons/spell_swords");
        reg("spell_portal", "Void Portal", "Portal del vacío girando detrás de ti", S, L, 1000, "icons/spell_portal");
        reg("spell_leaves", "Nature Vortex", "Hojas en espiral y flores a tus pies", S, R, 400, "icons/spell_leaves");
        reg("spell_shadow", "Shadow Tentacles", "Tentáculos de sombra animados", S, L, 1100, "icons/spell_shadow");

        // ===== ACCESORIOS =====
        reg("acc_cat_headset", "Cat Headset", "Auriculares con orejas de gato", A, C, 0, "icons/cat_headset");
        reg("acc_crown", "Royal Crown", "Corona dorada con gemas", A, P, 500, "icons/crown");
        reg("acc_top_hat", "Top Hat", "Sombrero de copa elegante", A, R, 250, "icons/top_hat");
        reg("acc_demon_horns", "Demon Horns", "Cuernos de demonio", A, R, 300, "icons/demon_horns");
        reg("acc_fox_ears", "Fox Ears", "Orejas de zorro", A, C, 150, "icons/fox_ears");
        reg("acc_wizard_hat", "Wizard Hat", "Gorro de mago con estrellas", A, P, 400, "icons/wizard_hat");
        reg("acc_flame_crown", "Flame Crown", "Corona de obsidiana con llamas", A, L, 800, "icons/acc_flame_crown");
        reg("acc_cyber_visor", "Cyber Visor", "Visor de neón con escáner", A, P, 500, "icons/acc_cyber_visor");
        reg("acc_steam_goggles", "Steam Goggles", "Gafas de latón con lentes ámbar", A, R, 350, "icons/acc_steam_goggles");
        reg("acc_skull_mask", "Skull Mask", "Máscara de calavera con ojos rojos", A, P, 450, "icons/acc_skull_mask");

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
