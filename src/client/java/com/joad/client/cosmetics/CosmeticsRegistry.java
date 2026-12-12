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
            O = CosmeticCategory.OUTFITS, S = CosmeticCategory.SPELLS,
            H = CosmeticCategory.HELMETS, T = CosmeticCategory.CHESTPLATES, B = CosmeticCategory.ARM_ARMOR,
            G = CosmeticCategory.LEG_ARMOR, M = CosmeticCategory.PETS;
        CosmeticRarity C = CosmeticRarity.COMMON, R = CosmeticRarity.RARE,
            P = CosmeticRarity.EPIC, L = CosmeticRarity.LEGENDARY,
            Y = CosmeticRarity.MYTHIC, D = CosmeticRarity.DIVINE;

        // ===== ALAS 3D =====
        reg("wings_heart", "Heart Wings", "Alas de mariposa azul y morado", W, P, 0, "wings/heart_wings");
        reg("wings_moth", "Moth Wings", "Alas de polilla con ojos", W, C, 150, "wings/moth_wings");
        reg("wings_warden", "Warden Wings", "Alas oscuras con brillo sculk", W, R, 350, "wings/warden_wings");
        reg("wings_dragon", "Dragon Wings", "Alas de dragón rojo fuego", W, L, 1200, "wings/dragon_wings");
        reg("wings_angel", "Angel Wings", "Alas blancas de plumas", W, R, 350, "wings/angel_wings");
        reg("wings_fairy", "Fairy Wings", "Alas rosas de hada", W, C, 150, "wings/fairy_wings");
        reg("wings_void", "Void Wings", "Alas cósmicas del End", W, L, 1200, "wings/void_wings");
        reg("wings_bone", "Bone Dragon", "Alas de huesos con membrana rasgada, calavera y brasas", W, R, 350, "wings/bone_wings");
        reg("wings_cyber", "Cyber Wings", "Alas mecánicas con cuchillas de neón y anillos holográficos", W, P, 700, "wings/cyber_wings");
        reg("wings_steam", "Steampunk Wings", "Engranajes que giran, plumas de latón, vapor y propulsores", W, R, 350, "wings/steam_wings");
        reg("wings_crystal", "Crystal Wings", "Plumas de cristal brillante con destellos", W, P, 700, "wings/crystal_wings");
        reg("wings_phoenix", "Phoenix Wings", "Plumas de fuego que brillan", W, L, 1200, "wings/phoenix_wings");
        reg("wings_mecha_angel", "Mecha Angel", "Alas mecánicas blancas y doradas", W, P, 700, "wings/mecha_angel_wings");

        reg("wings_emerald", "Emerald Wings", "Plumas de esmeralda que brillan con luz verde", W, R, 350, "wings/emerald_wings");
        reg("wings_frost", "Frost Wings", "Plumas de hielo con escarcha y copos de nieve", W, P, 700, "wings/frost_wings");
        reg("wings_gold", "Golden Seraph", "Alas mecánicas de oro con cuchillas de luz", W, L, 1200, "wings/gold_wings");
        reg("wings_blood", "Blood Moon Wings", "Alas carmesí que laten y sueltan brasas rojas", W, Y, 3000, "wings/blood_wings");
        reg("wings_shadow", "Abyss Wings", "Plumas del abismo con humo morado y almas", W, Y, 3000, "wings/shadow_wings");
        reg("wings_neon", "Neon Overdrive", "Cuchillas de neón rosa y cian a toda potencia", W, P, 700, "wings/neon_wings");
        reg("wings_celestial", "Celestial Wings", "Alas arcoíris divinas con estrellas y destellos", W, D, 6000, "wings/celestial_wings");

        // ===== CAPAS 3D =====
        reg("cape_royal", "Royal Cape", "Capa real con cuello de piel y emblema dorado", K, P, 0, "icons/cape_royal");
        reg("cape_void", "Void Cape", "Capa del vacío con estrellas que parpadean", K, L, 1200, "icons/cape_void");
        reg("cape_fire", "Inferno Cape", "Capa en llamas con fuego animado", K, P, 700, "icons/cape_fire");
        reg("cape_frost", "Frost Cape", "Capa helada con carámbanos brillantes", K, R, 350, "icons/cape_frost");
        reg("cape_emerald", "Emerald Cape", "Runas verdes que fluyen por la tela", K, C, 150, "icons/cape_emerald");
        reg("cape_shadow", "Shadow Cape", "Capa rasgada que suelta humo morado", K, R, 350, "icons/cape_shadow");
        reg("cape_galaxy", "Galaxy Cape", "Colores arcoíris que cambian", K, P, 700, "icons/cape_galaxy");

        reg("cape_gold", "Golden Cape", "Tela dorada con bordes que brillan", K, P, 700, "icons/cape_gold");
        reg("cape_blood", "Blood Moon Cape", "Capa carmesí con brasas que suben", K, Y, 3000, "icons/cape_blood");
        reg("cape_celestial", "Celestial Cape", "Capa divina con colores arcoíris y estrellas", K, D, 6000, "icons/cape_celestial");

        // ===== ARMADURAS 3D POR PIEZAS + MASCOTAS =====
        reg("armor_dragon_head", "Dragon Helmet", "Casco · Escamas rojas, cuernos de hueso y llamas en la espalda", H, L, 1200, "icons/armor_dragon_head");
        reg("armor_dragon_chest", "Dragon Chestplate", "Torso · Escamas rojas, cuernos de hueso y llamas en la espalda", T, L, 1200, "icons/armor_dragon_chest");
        reg("armor_dragon_arm", "Dragon Arms", "Brazos · Escamas rojas, cuernos de hueso y llamas en la espalda", B, L, 1200, "icons/armor_dragon_arm");
        reg("armor_dragon_leg", "Dragon Legs", "Piernas · Escamas rojas, cuernos de hueso y llamas en la espalda", G, L, 1200, "icons/armor_dragon_leg");
        reg("armor_royal_head", "Royal Knight Helmet", "Casco · Acero, oro y gemas azules que laten", H, P, 0, "icons/armor_royal_head");
        reg("armor_royal_chest", "Royal Knight Chestplate", "Torso · Acero, oro y gemas azules que laten", T, P, 0, "icons/armor_royal_chest");
        reg("armor_royal_arm", "Royal Knight Arms", "Brazos · Acero, oro y gemas azules que laten", B, P, 0, "icons/armor_royal_arm");
        reg("armor_royal_leg", "Royal Knight Legs", "Piernas · Acero, oro y gemas azules que laten", G, P, 0, "icons/armor_royal_leg");
        reg("armor_void_head", "Void Walker Helmet", "Casco · Armadura del End con cristales flotantes", H, L, 1200, "icons/armor_void_head");
        reg("armor_void_chest", "Void Walker Chestplate", "Torso · Armadura del End con cristales flotantes", T, L, 1200, "icons/armor_void_chest");
        reg("armor_void_arm", "Void Walker Arms", "Brazos · Armadura del End con cristales flotantes", B, L, 1200, "icons/armor_void_arm");
        reg("armor_void_leg", "Void Walker Legs", "Piernas · Armadura del End con cristales flotantes", G, L, 1200, "icons/armor_void_leg");
        reg("armor_mecha_head", "Mecha Helmet", "Casco · Visor de neón y propulsores que se encienden", H, P, 700, "icons/armor_mecha_head");
        reg("armor_mecha_chest", "Mecha Chestplate", "Torso · Visor de neón y propulsores que se encienden", T, P, 700, "icons/armor_mecha_chest");
        reg("armor_mecha_arm", "Mecha Arms", "Brazos · Visor de neón y propulsores que se encienden", B, P, 700, "icons/armor_mecha_arm");
        reg("armor_mecha_leg", "Mecha Legs", "Piernas · Visor de neón y propulsores que se encienden", G, P, 700, "icons/armor_mecha_leg");
        reg("armor_samurai_head", "Samurai Helmet", "Casco · Kabuto con cresta dorada y placas lacadas", H, C, 150, "icons/armor_samurai_head");
        reg("armor_samurai_chest", "Samurai Chestplate", "Torso · Kabuto con cresta dorada y placas lacadas", T, C, 150, "icons/armor_samurai_chest");
        reg("armor_samurai_arm", "Samurai Arms", "Brazos · Kabuto con cresta dorada y placas lacadas", B, C, 150, "icons/armor_samurai_arm");
        reg("armor_samurai_leg", "Samurai Legs", "Piernas · Kabuto con cresta dorada y placas lacadas", G, C, 150, "icons/armor_samurai_leg");
        reg("armor_angel_head", "Angel Helmet", "Casco · Blanco y oro, alitas y halo flotante", H, P, 700, "icons/armor_angel_head");
        reg("armor_angel_chest", "Angel Chestplate", "Torso · Blanco y oro, alitas y halo flotante", T, P, 700, "icons/armor_angel_chest");
        reg("armor_angel_arm", "Angel Arms", "Brazos · Blanco y oro, alitas y halo flotante", B, P, 700, "icons/armor_angel_arm");
        reg("armor_angel_leg", "Angel Legs", "Piernas · Blanco y oro, alitas y halo flotante", G, P, 700, "icons/armor_angel_leg");
        reg("armor_frost_head", "Frost King Helmet", "Casco · Corona de hielo y cristales que brillan", H, R, 350, "icons/armor_frost_head");
        reg("armor_frost_chest", "Frost King Chestplate", "Torso · Corona de hielo y cristales que brillan", T, R, 350, "icons/armor_frost_chest");
        reg("armor_frost_arm", "Frost King Arms", "Brazos · Corona de hielo y cristales que brillan", B, R, 350, "icons/armor_frost_arm");
        reg("armor_frost_leg", "Frost King Legs", "Piernas · Corona de hielo y cristales que brillan", G, R, 350, "icons/armor_frost_leg");
        reg("armor_inferno_head", "Inferno Demon Helmet", "Casco · Obsidiana, cuernos y llamas vivas", H, Y, 3000, "icons/armor_inferno_head");
        reg("armor_inferno_chest", "Inferno Demon Chestplate", "Torso · Obsidiana, cuernos y llamas vivas", T, Y, 3000, "icons/armor_inferno_chest");
        reg("armor_inferno_arm", "Inferno Demon Arms", "Brazos · Obsidiana, cuernos y llamas vivas", B, Y, 3000, "icons/armor_inferno_arm");
        reg("armor_inferno_leg", "Inferno Demon Legs", "Piernas · Obsidiana, cuernos y llamas vivas", G, Y, 3000, "icons/armor_inferno_leg");
        reg("armor_druid_head", "Druid Helmet", "Casco · Madera, astas, hojas flotantes y runas verdes", H, R, 350, "icons/armor_druid_head");
        reg("armor_druid_chest", "Druid Chestplate", "Torso · Madera, astas, hojas flotantes y runas verdes", T, R, 350, "icons/armor_druid_chest");
        reg("armor_druid_arm", "Druid Arms", "Brazos · Madera, astas, hojas flotantes y runas verdes", B, R, 350, "icons/armor_druid_arm");
        reg("armor_druid_leg", "Druid Legs", "Piernas · Madera, astas, hojas flotantes y runas verdes", G, R, 350, "icons/armor_druid_leg");
        reg("armor_shadow_head", "Shadow Assassin Helmet", "Casco · Capucha, ojos morados y cuchillas de energía", H, R, 350, "icons/armor_shadow_head");
        reg("armor_shadow_chest", "Shadow Assassin Chestplate", "Torso · Capucha, ojos morados y cuchillas de energía", T, R, 350, "icons/armor_shadow_chest");
        reg("armor_shadow_arm", "Shadow Assassin Arms", "Brazos · Capucha, ojos morados y cuchillas de energía", B, R, 350, "icons/armor_shadow_arm");
        reg("armor_shadow_leg", "Shadow Assassin Legs", "Piernas · Capucha, ojos morados y cuchillas de energía", G, R, 350, "icons/armor_shadow_leg");
        reg("pet_dragon", "Mini Dragon", "Dragoncito rojo con ojos brillantes", M, L, 1200, "icons/pet_dragon");
        reg("pet_ghost", "Ghost", "Fantasma que brilla y parpadea", M, C, 150, "icons/pet_ghost");
        reg("pet_drone", "Robo Drone", "Dron con hélice que gira y propulsor", M, R, 350, "icons/pet_drone");
        reg("pet_slime", "Slime", "Slime gelatinoso que rebota", M, C, 0, "icons/pet_slime");
        reg("pet_fire", "Fire Spirit", "Espíritu de fuego con llamas vivas", M, P, 700, "icons/pet_fire");
        reg("pet_fairy", "Crystal Fairy", "Hada de cristal con alas que brillan", M, R, 350, "icons/pet_fairy");

        reg("outfit_tshirt", "T-Shirt", "Camiseta azul, pantalones y zapatillas en relieve", O, C, 150, "icons/outfit_tshirt");
        reg("outfit_hoodie", "Hoodie", "Sudadera con capucha, cordones y bolsillos en relieve", O, R, 350, "icons/outfit_hoodie");
        reg("outfit_puffer", "Puffer Jacket", "Chaqueta acolchada naranja con cremallera y costuras", O, P, 700, "icons/outfit_puffer");

        // ===== ROPA 3D =====
        reg("outfit_knight", "Knight Armor", "Armadura de caballero con gema que brilla", O, P, 0, "icons/outfit_knight");
        reg("outfit_cyber", "Cyber Suit", "Traje con líneas de neón y visor", O, L, 1200, "icons/outfit_cyber");
        reg("outfit_steam", "Steampunk Outfit", "Chaleco, engranaje que gira y gafas", O, R, 350, "icons/outfit_steam");
        reg("outfit_bone", "Bone Armor", "Costillas con llama de alma morada", O, R, 350, "icons/outfit_bone");
        reg("outfit_wizard", "Wizard Robe", "Túnica con runas doradas en órbita", O, P, 700, "icons/outfit_wizard");
        reg("outfit_ninja", "Ninja Gi", "Gi, katana a la espalda y cinta que ondea", O, C, 150, "icons/outfit_ninja");
        reg("outfit_frost", "Frost Armor", "Armadura de hielo con cristales", O, P, 700, "icons/outfit_frost");
        reg("outfit_inferno", "Inferno Armor", "Obsidiana con grietas de lava y llamas", O, P, 700, "icons/outfit_inferno");

        // ===== HECHIZOS 3D =====
        reg("spell_fire", "Fireball", "Bolas de fuego en las manos", S, R, 0, "icons/spell_fire");
        reg("spell_lightning", "Lightning", "Rayos en las manos y anillo eléctrico", S, L, 1200, "icons/spell_lightning");
        reg("spell_ice", "Ice Shards", "Fragmentos de hielo en órbita", S, P, 700, "icons/spell_ice");
        reg("spell_book", "Grimoire", "Grimorio flotante que pasa páginas", S, R, 350, "icons/spell_book");
        reg("spell_swords", "Arcane Swords", "Cinco espadas espectrales a tu espalda", S, R, 350, "icons/spell_swords");
        reg("spell_portal", "Void Portal", "Portal del vacío girando detrás de ti", S, L, 1200, "icons/spell_portal");
        reg("spell_leaves", "Nature Vortex", "Hojas en espiral y flores a tus pies", S, C, 150, "icons/spell_leaves");
        reg("spell_shadow", "Shadow Tentacles", "Tentáculos de sombra animados", S, L, 1200, "icons/spell_shadow");

        reg("spell_water", "Tidal Orb", "Esferas de agua en las manos y ola a tus pies", S, R, 350, "icons/spell_water");
        reg("spell_wind", "Tornado", "Un tornado de viento y hojas que te envuelve", S, R, 350, "icons/spell_wind");
        reg("spell_holy", "Holy Sigil", "Sello dorado en el suelo, pilares de luz y cruz", S, P, 700, "icons/spell_holy");
        reg("spell_crystal", "Crystal Lances", "Tres lanzas de cristal rosa flotando", S, P, 700, "icons/spell_crystal");
        reg("spell_star", "Starfall", "Lluvia de estrellas y constelación sobre ti", S, P, 700, "icons/spell_star");
        reg("spell_meteor", "Meteor Shower", "Meteoritos en llamas que caen e impactan", S, L, 1200, "icons/spell_meteor");
        reg("spell_chrono", "Chrono Clock", "Reloj gigante con engranajes a tu espalda", S, L, 1200, "icons/spell_chrono");
        reg("spell_blood", "Blood Magic", "Orbes carmesí que laten y círculo de sangre", S, Y, 3000, "icons/spell_blood");
        reg("spell_dragon", "Jade Dragon", "Un dragón de jade que vuela a tu alrededor", S, Y, 3000, "icons/spell_dragon");
        reg("spell_blackhole", "Black Hole", "Agujero negro con disco de luz sobre tu cabeza", S, D, 6000, "icons/spell_blackhole");

        // ===== ACCESORIOS =====
        reg("acc_cat_headset", "Cat Headset", "Auriculares con orejas de gato", A, C, 0, "icons/cat_headset");
        reg("acc_crown", "Royal Crown", "Corona dorada con gemas", A, P, 700, "icons/crown");
        reg("acc_top_hat", "Top Hat", "Sombrero de copa elegante", A, C, 150, "icons/top_hat");
        reg("acc_demon_horns", "Demon Horns", "Cuernos de demonio", A, R, 350, "icons/demon_horns");
        reg("acc_fox_ears", "Fox Ears", "Orejas de zorro", A, C, 150, "icons/fox_ears");
        reg("acc_wizard_hat", "Wizard Hat", "Gorro de mago con estrellas", A, R, 350, "icons/wizard_hat");
        reg("acc_flame_crown", "Flame Crown", "Corona de obsidiana con llamas", A, L, 1200, "icons/acc_flame_crown");
        reg("acc_cyber_visor", "Cyber Visor", "Visor de neón con escáner", A, P, 700, "icons/acc_cyber_visor");
        reg("acc_steam_goggles", "Steam Goggles", "Gafas de latón con lentes ámbar", A, R, 350, "icons/acc_steam_goggles");
        reg("acc_skull_mask", "Skull Mask", "Máscara de calavera con ojos rojos", A, R, 350, "icons/acc_skull_mask");

        reg("acc_bunny_ears", "Bunny Ears", "Orejas de conejo esponjosas", A, C, 150, "icons/acc_bunny_ears");
        reg("acc_santa_hat", "Santa Hat", "Gorro navideño con pompón", A, C, 150, "icons/acc_santa_hat");
        reg("acc_chef_hat", "Chef Hat", "Gorro de chef bien alto", A, C, 150, "icons/acc_chef_hat");
        reg("acc_ninja_band", "Ninja Headband", "Cinta ninja con colas que ondean", A, C, 150, "icons/acc_ninja_band");
        reg("acc_cool_shades", "Cool Shades", "Lentes de sol con reflejo brillante", A, C, 150, "icons/acc_cool_shades");
        reg("acc_pirate_hat", "Pirate Hat", "Tricornio pirata con calavera", A, R, 350, "icons/acc_pirate_hat");
        reg("acc_cowboy_hat", "Cowboy Hat", "Sombrero vaquero de cuero", A, C, 150, "icons/acc_cowboy_hat");
        reg("acc_monocle", "Gold Monocle", "Monóculo dorado elegante", A, C, 150, "icons/acc_monocle");
        reg("acc_viking_helmet", "Viking Helmet", "Casco vikingo con cuernos", A, R, 350, "icons/acc_viking_helmet");
        reg("acc_witch_hat", "Witch Hat", "Sombrero de bruja con hebilla mágica", A, P, 700, "icons/acc_witch_hat");
        reg("acc_crystal_tiara", "Crystal Tiara", "Tiara con cristales que brillan", A, R, 350, "icons/acc_crystal_tiara");
        reg("acc_oni_mask", "Oni Mask", "Máscara oni con ojos de fuego", A, L, 1200, "icons/acc_oni_mask");
        reg("acc_rgb_headphones", "RGB Headphones", "Auriculares gamer con luces arcoíris", A, P, 700, "icons/acc_rgb_headphones");
        reg("acc_dragon_horns", "Dragon Horns", "Cuernos de dragón con grietas de lava", A, Y, 3000, "icons/acc_dragon_horns");
        reg("acc_void_crown", "Void Crown", "Corona flotante del vacío con cristales en órbita", A, Y, 3000, "icons/acc_void_crown");
        reg("acc_celestial_crown", "Celestial Crown", "Corona divina con anillos de luz arcoíris", A, D, 6000, "icons/acc_celestial_crown");

        // ===== AURAS (modelos brillantes, sin partículas) =====
        reg("aura_halo", "Angel Halo", "Aro de luz sobre tu cabeza", U, C, 0, "icons/halo");
        reg("aura_aurora", "Aurora", "Cortina de aurora boreal a tu alrededor", U, L, 1200, "icons/aurora");
        reg("aura_rune_circle", "Rune Circle", "Círculo mágico giratorio a tus pies", U, R, 350, "icons/rune_circle");
        reg("aura_crystals", "Orbit Crystals", "Cristales que orbitan a tu alrededor", U, P, 700, "icons/crystals");
        reg("aura_stars", "Star Crown", "Estrellas girando sobre tu cabeza", U, C, 150, "icons/stars");
        reg("aura_hearts", "Love Orbit", "Corazones que te rodean", U, C, 150, "icons/hearts");
        reg("aura_rings", "Saturn Rings", "Anillos planetarios brillantes", U, P, 700, "icons/rings");

        reg("aura_frost", "Frost Storm", "Cristales de hielo girando a tu alrededor", U, L, 1200, "icons/aura_frost");
        reg("aura_inferno", "Inferno Ring", "Anillo de llamas vivas a tus pies", U, Y, 3000, "icons/aura_inferno");
        reg("aura_divine", "Divine Ascension", "Anillos arcoíris y cristales divinos en órbita", U, D, 6000, "icons/aura_divine");

        // ===== EMOTES =====
        reg("emote_wave", "Saludar", "Saluda con la mano", E, C, 0, "icons/emote_wave");
        reg("emote_clap", "Aplaudir", "Aplausos", E, C, 150, "icons/emote_clap");
        reg("emote_dance", "Bailar", "Baile animado", E, R, 350, "icons/emote_dance");
        reg("emote_floss", "Floss", "El clásico floss", E, P, 700, "icons/emote_floss");
        reg("emote_dab", "Dab", "Un dab épico", E, C, 150, "icons/emote_dab");
        reg("emote_tpose", "T-Pose", "Afirma tu dominio", E, C, 150, "icons/emote_tpose");
        reg("emote_facepalm", "Facepalm", "Mano en la cara", E, C, 150, "icons/emote_facepalm");
        reg("emote_zombie", "Zombie", "Camina como zombie", E, C, 150, "icons/emote_zombie");
        reg("emote_cheer", "Celebrar", "Brazos arriba de alegría", E, C, 150, "icons/emote_cheer");
        reg("emote_heart", "Corazón", "Haz un corazón con las manos", E, P, 700, "icons/emote_heart");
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
