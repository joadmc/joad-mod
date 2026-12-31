package com.joad.cosmetics;

import java.util.*;

public class CosmeticsRegistry {
    /** v3.6: cosméticos que solo se consiguen con un código de la comunidad (nunca salen en cajas ni se compran). */
    private static final java.util.Set<String> CODE_ONLY = java.util.Set.of("cape_community");

    /** Solo con código de la comunidad o como regalo de temporada (SeasonGift): nunca en cajas ni en la tienda. */
    public static boolean isCodeOnly(String id) { return id != null && (CODE_ONLY.contains(id) || SeasonGift.isGiftItem(id)); }

    private static final Map<String, CosmeticItem> ITEMS_BY_ID = new LinkedHashMap<>();
    private static final Map<CosmeticCategory, List<CosmeticItem>> ITEMS_BY_CATEGORY = new EnumMap<>(CosmeticCategory.class);

    static {
        for (CosmeticCategory cat : CosmeticCategory.values()) {
            ITEMS_BY_CATEGORY.put(cat, new ArrayList<>());
        }
        CosmeticCategory W = CosmeticCategory.WINGS, A = CosmeticCategory.ACCESSORIES,
            U = CosmeticCategory.AURAS, E = CosmeticCategory.EMOTES, K = CosmeticCategory.CAPES,
            Z = CosmeticCategory.HATS, S = CosmeticCategory.SPELLS,
            H = CosmeticCategory.HELMETS, T = CosmeticCategory.CHESTPLATES, B = CosmeticCategory.ARM_ARMOR,
            G = CosmeticCategory.LEG_ARMOR, M = CosmeticCategory.PETS;
        CosmeticRarity C = CosmeticRarity.COMMON, R = CosmeticRarity.RARE,
            P = CosmeticRarity.EPIC, L = CosmeticRarity.LEGENDARY,
            Y = CosmeticRarity.MYTHIC, D = CosmeticRarity.DIVINE;

        // ===== ALAS 3D =====
        reg("wings_heart", "Heart Wings", "Alas de mariposa azul y morado", W, P, 0, "icons/wings_heart");
        reg("wings_moth", "Moth Wings", "Alas de polilla con ojos", W, C, 150, "icons/wings_moth");
        reg("wings_warden", "Warden Wings", "Alas oscuras con brillo sculk", W, R, 350, "icons/wings_warden");
        reg("wings_dragon", "Dragon Wings", "Alas de dragón rojo fuego", W, L, 1200, "icons/wings_dragon");
        reg("wings_angel", "Angel Wings", "Alas blancas de plumas", W, R, 350, "icons/wings_angel");
        reg("wings_fairy", "Fairy Wings", "Alas rosas de hada", W, C, 150, "icons/wings_fairy");
        reg("wings_void", "Void Wings", "Alas cósmicas del End", W, L, 1200, "icons/wings_void");
        reg("wings_bone", "Bone Dragon", "Alas de huesos con membrana rasgada, calavera y brasas", W, R, 350, "icons/wings_bone");
        reg("wings_cyber", "Cyber Wings", "Alas mecánicas con cuchillas de neón y anillos holográficos", W, P, 700, "icons/wings_cyber");
        reg("wings_steam", "Steampunk Wings", "Engranajes que giran, plumas de latón, vapor y propulsores", W, R, 350, "icons/wings_steam");
        reg("wings_crystal", "Crystal Wings", "Plumas de cristal brillante con destellos", W, P, 700, "icons/wings_crystal");
        reg("wings_phoenix", "Phoenix Wings", "Plumas de fuego que brillan", W, L, 1200, "icons/wings_phoenix");
        reg("wings_mecha_angel", "Mecha Angel", "Alas mecánicas blancas y doradas", W, P, 700, "icons/wings_mecha_angel");

        reg("wings_emerald", "Emerald Wings", "Plumas de esmeralda que brillan con luz verde", W, R, 350, "icons/wings_emerald");
        reg("wings_frost", "Frost Wings", "Plumas de hielo con escarcha y copos de nieve", W, P, 700, "icons/wings_frost");
        reg("wings_gold", "Golden Seraph", "Alas mecánicas de oro con cuchillas de luz", W, L, 1200, "icons/wings_gold");
        reg("wings_blood", "Blood Moon Wings", "Alas carmesí que laten y sueltan brasas rojas", W, Y, 3000, "icons/wings_blood");
        reg("wings_shadow", "Abyss Wings", "Plumas del abismo con humo morado y almas", W, Y, 3000, "icons/wings_shadow");
        reg("wings_neon", "Neon Overdrive", "Cuchillas de neón rosa y cian a toda potencia", W, P, 700, "icons/wings_neon");
        reg("wings_celestial", "Celestial Wings", "Alas arcoíris divinas con estrellas y destellos", W, D, 6000, "wings/celestial_wings");

        reg("wings_dragon_ender", "Ender Dragon Wings", "Alas de dragón oscuras con venas moradas que brillan", W, L, 1200, "icons/wings_dragon_ender");
        reg("wings_dragon_frost", "Frost Dragon Wings", "Alas de dragón heladas con escamas azules", W, P, 700, "icons/wings_dragon_frost");
        reg("wings_bat", "Bat Wings", "Alas de murciélago de cuero con brillo rojo", W, R, 350, "icons/wings_bat");
        reg("wings_raven", "Raven Wings", "Plumas negras en capas con reflejo azul", W, R, 350, "icons/wings_raven");
        reg("wings_peacock", "Peacock Wings", "Plumas esmeralda y azules con puntas doradas", W, P, 700, "icons/wings_peacock");
        reg("wings_owl", "Owl Wings", "Alas de plumas marrones suaves", W, C, 150, "icons/wings_owl");
        reg("wings_monarch", "Monarch Wings", "Alas de mariposa naranja con borde negro", W, R, 350, "icons/wings_monarch");
        reg("wings_sakura", "Sakura Wings", "Alas de mariposa rosa flor de cerezo", W, P, 700, "icons/wings_sakura");
        reg("wings_aurora", "Aurora Wings", "Alas de mariposa que cambian como la aurora boreal", W, Y, 3000, "icons/wings_aurora");
        reg("wings_dragon_divine", "Divine Dragon Wings", "Alas de dragón doradas con venas arcoíris y polvo de estrellas", W, D, 6000, "icons/wings_dragon_divine");
        reg("wings_seraph", "Seraph Wings", "Seis alas blancas y doradas con aro de luz", W, D, 6000, "icons/wings_seraph");
        reg("wings_archangel", "Archangel Wings", "Alas doradas dobles que brillan con luz arcoíris", W, D, 6000, "icons/wings_archangel");
        reg("wings_cosmic", "Cosmic Wings", "Alas de mariposa arcoíris llenas de estrellas", W, D, 6000, "icons/wings_cosmic");
        reg("wings_abyss_sovereign", "Abyss Sovereign", "Marco de energía, halo que gira, runas en órbita y tentáculos", W, L, 5000, "icons/wings_abyss_sovereign");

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

        reg("cape_dragon", "Dragon Cape", "Capa de escamas rojas con brillo de fuego y ojos de dragón", K, L, 1200, "icons/cape_dragon");
        reg("cape_sakura", "Sakura Cape", "Capa rosa que suelta pétalos de cerezo", K, R, 350, "icons/cape_sakura");
        reg("cape_ocean", "Ocean Cape", "Capa azul profundo con olas y espuma que se mueven", K, P, 700, "icons/cape_ocean");
        reg("cape_thunder", "Thunder Cape", "Capa de tormenta con rayos que chisporrotean", K, P, 700, "icons/cape_thunder");
        reg("cape_vampire", "Vampire Cape", "Cuello alto, forro carmesí y gotas que brillan", K, L, 1200, "icons/cape_vampire");
        reg("cape_midnight", "Midnight Cape", "Capa de cielo nocturno con luna y estrellas", K, R, 350, "icons/cape_midnight");
        reg("cape_rainbow", "Rainbow Cape", "Franjas arcoíris brillantes", K, C, 150, "icons/cape_rainbow");
        reg("cape_seraph", "Seraph Cape", "Capa blanca y dorada con emblema de alas que brilla", K, D, 6000, "icons/cape_seraph");
        reg("cape_dragon_divine", "Divine Dragon Cape", "Escamas doradas que brillan en colores arcoíris", K, D, 6000, "icons/cape_dragon_divine");
        reg("cape_aurora_divine", "Divine Aurora Cape", "Una aurora viva tejida en la tela", K, D, 6000, "icons/cape_aurora_divine");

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
        reg("armor_sovereign_head", "Abyss Sovereign Helmet", "Casco · Cuernos de cristal, núcleo que late y líneas de energía turquesa", H, L, 2500, "icons/armor_sovereign_head");
        reg("armor_sovereign_chest", "Abyss Sovereign Chestplate", "Torso · Cuernos de cristal, núcleo que late y líneas de energía turquesa", T, L, 2500, "icons/armor_sovereign_chest");
        reg("armor_sovereign_arm", "Abyss Sovereign Arms", "Brazos · Cuernos de cristal, núcleo que late y líneas de energía turquesa", B, L, 2500, "icons/armor_sovereign_arm");
        reg("armor_sovereign_leg", "Abyss Sovereign Legs", "Piernas · Cuernos de cristal, núcleo que late y líneas de energía turquesa", G, L, 2500, "icons/armor_sovereign_leg");
        reg("pet_dragon", "Mini Dragon", "Dragoncito rojo con ojos brillantes", M, L, 1200, "icons/pet_dragon");
        reg("pet_ghost", "Ghost", "Fantasma que brilla y parpadea", M, C, 150, "icons/pet_ghost");
        reg("pet_drone", "Robo Drone", "Dron con hélice que gira y propulsor", M, R, 350, "icons/pet_drone");
        reg("pet_slime", "Slime", "Slime gelatinoso que rebota", M, C, 0, "icons/pet_slime");
        reg("pet_fire", "Fire Spirit", "Espíritu de fuego con llamas vivas", M, P, 700, "icons/pet_fire");
        reg("pet_fairy", "Crystal Fairy", "Hada de cristal con alas que brillan", M, R, 350, "icons/pet_fairy");


        reg("pet_ender_dragon", "Baby Ender Dragon", "Dragoncito negro con ojos morados", M, L, 1200, "icons/pet_ender_dragon");
        reg("pet_frost_dragon", "Baby Frost Dragon", "Dragoncito de hielo", M, P, 700, "icons/pet_frost_dragon");
        reg("pet_cat", "Kitty", "Gato naranja que mueve la cola", M, C, 150, "icons/pet_cat");
        reg("pet_bee", "Bee", "Abeja que zumba y aletea", M, C, 150, "icons/pet_bee");
        reg("pet_penguin", "Penguin", "Pingüino que se balancea", M, R, 350, "icons/pet_penguin");
        reg("pet_owl", "Owl", "Búho que parpadea y aletea", M, R, 350, "icons/pet_owl");
        reg("pet_bunny", "Bunny", "Conejito blanco que salta", M, C, 150, "icons/pet_bunny");
        reg("pet_axolotl", "Axolotl", "Ajolote rosa con branquias", M, R, 350, "icons/pet_axolotl");
        reg("pet_jellyfish", "Jellyfish", "Medusa brillante que flota", M, P, 700, "icons/pet_jellyfish");
        reg("pet_phoenix", "Phoenix", "Pájaro de fuego con cola en llamas", M, Y, 3000, "icons/pet_phoenix");
        reg("pet_divine_dragon", "Divine Baby Dragon", "Dragoncito dorado con halo arcoíris", M, D, 6000, "icons/pet_divine_dragon");
        reg("pet_seraph", "Seraph Orb", "Orbe de luz con seis alas y halo", M, D, 6000, "icons/pet_seraph");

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

        reg("spell_dragon_fire", "Fire Dragon", "Un dragón rojo vuela a tu alrededor escupiendo fuego", S, L, 1200, "icons/spell_dragon_fire");
        reg("spell_poison", "Toxic Cloud", "Orbes tóxicos en las manos y niebla verde", S, R, 350, "icons/spell_poison");
        reg("spell_snow", "Blizzard", "Copos en las manos y tormenta de nieve", S, R, 350, "icons/spell_snow");
        reg("spell_rainbow", "Rainbow Arc", "Un arcoíris sobre ti con nubes", S, P, 700, "icons/spell_rainbow");
        reg("spell_runes", "Rune Stones", "Piedras flotantes con runas que brillan", S, P, 700, "icons/spell_runes");
        reg("spell_bats", "Bat Swarm", "Murciélagos de ojos rojos volando a tu alrededor", S, R, 350, "icons/spell_bats");
        reg("spell_dragon_divine", "Divine Dragon", "Un dragón dorado con aura arcoíris te rodea", S, D, 6000, "icons/spell_dragon_divine");
        reg("spell_judgment", "Divine Judgment", "Espadas sagradas orbitan bajo un halo dorado", S, D, 6000, "icons/spell_judgment");
        reg("spell_supernova", "Supernova", "Una estrella que explota sobre tu cabeza", S, D, 6000, "icons/spell_supernova");

        // ===== ACCESORIOS =====
        reg("acc_cat_headset", "Cat Headset", "Auriculares con orejas de gato", A, C, 0, "icons/acc_cat_headset");
        reg("acc_crown", "Royal Crown", "Corona dorada con gemas", A, P, 700, "icons/acc_crown");
        reg("acc_top_hat", "Top Hat", "Sombrero de copa elegante", Z, C, 150, "icons/acc_top_hat");
        reg("acc_demon_horns", "Demon Horns", "Cuernos de demonio", A, R, 350, "icons/acc_demon_horns");
        reg("acc_fox_ears", "Fox Ears", "Orejas de zorro", A, C, 150, "icons/acc_fox_ears");
        reg("acc_wizard_hat", "Wizard Hat", "Gorro de mago con estrellas", Z, R, 350, "icons/acc_wizard_hat");
        reg("acc_flame_crown", "Flame Crown", "Corona de obsidiana con llamas", A, L, 1200, "icons/acc_flame_crown");
        reg("acc_cyber_visor", "Cyber Visor", "Visor de neón con escáner", A, P, 700, "icons/acc_cyber_visor");
        reg("acc_steam_goggles", "Steam Goggles", "Gafas de latón con lentes ámbar", A, R, 350, "icons/acc_steam_goggles");
        reg("acc_skull_mask", "Skull Mask", "Máscara de calavera con ojos rojos", A, R, 350, "icons/acc_skull_mask");

        reg("acc_bunny_ears", "Bunny Ears", "Orejas de conejo esponjosas", A, C, 150, "icons/acc_bunny_ears");
        reg("acc_santa_hat", "Santa Hat", "Gorro navideño con pompón", Z, C, 150, "icons/acc_santa_hat");
        reg("acc_chef_hat", "Chef Hat", "Gorro de chef bien alto", Z, C, 150, "icons/acc_chef_hat");
        reg("acc_ninja_band", "Ninja Headband", "Cinta ninja con colas que ondean", A, C, 150, "icons/acc_ninja_band");
        reg("acc_cool_shades", "Cool Shades", "Lentes de sol con reflejo brillante", A, C, 150, "icons/acc_cool_shades");
        reg("acc_pirate_hat", "Pirate Hat", "Tricornio pirata con calavera", Z, R, 350, "icons/acc_pirate_hat");
        reg("acc_cowboy_hat", "Cowboy Hat", "Sombrero vaquero de cuero", Z, C, 150, "icons/acc_cowboy_hat");
        reg("acc_monocle", "Gold Monocle", "Monóculo dorado elegante", A, C, 150, "icons/acc_monocle");
        reg("acc_viking_helmet", "Viking Helmet", "Casco vikingo con cuernos", Z, R, 350, "icons/acc_viking_helmet");
        reg("acc_witch_hat", "Witch Hat", "Sombrero de bruja con hebilla mágica", Z, P, 700, "icons/acc_witch_hat");
        reg("acc_crystal_tiara", "Crystal Tiara", "Tiara con cristales que brillan", A, R, 350, "icons/acc_crystal_tiara");
        reg("acc_oni_mask", "Oni Mask", "Máscara oni con ojos de fuego", A, L, 1200, "icons/acc_oni_mask");
        reg("acc_rgb_headphones", "RGB Headphones", "Auriculares gamer con luces arcoíris", A, P, 700, "icons/acc_rgb_headphones");
        reg("acc_dragon_horns", "Dragon Horns", "Cuernos de dragón con grietas de lava", A, Y, 3000, "icons/acc_dragon_horns");
        reg("acc_void_crown", "Void Crown", "Corona flotante del vacío con cristales en órbita", A, Y, 3000, "icons/acc_void_crown");
        reg("acc_celestial_crown", "Celestial Crown", "Corona divina con anillos de luz arcoíris", A, D, 6000, "icons/acc_celestial_crown");

        reg("acc_mustache", "Mustache", "Bigote elegante con puntas", A, C, 150, "icons/acc_mustache");
        reg("acc_cat_ears", "Cat Ears", "Orejas de gato negras", A, C, 150, "icons/acc_cat_ears");
        reg("acc_heart_glasses", "Heart Glasses", "Lentes rosas de corazón que brillan", A, R, 350, "icons/acc_heart_glasses");
        reg("acc_angel_wings_head", "Head Wings", "Alitas blancas que aletean en tu cabeza", A, P, 700, "icons/acc_angel_wings_head");
        reg("acc_divine_eye", "Divine Eye", "Tercer ojo con iris arcoíris y rayos dorados", A, D, 6000, "icons/acc_divine_eye");
        reg("acc_divine_halo", "Divine Halo", "Halo arcoíris con alitas en la cabeza", A, D, 6000, "icons/acc_divine_halo");

        // ===== SOMBREROS 3D =====
        reg("hat_dragon", "Dragon Hood", "Cabeza de dragón con cuernos curvos y humo en la nariz", Z, L, 1200, "icons/hat_dragon");
        reg("hat_beanie", "Beanie", "Gorro azul calentito con pompón", Z, C, 150, "icons/hat_beanie");
        reg("hat_cap", "Backwards Cap", "Gorra roja puesta hacia atrás", Z, C, 150, "icons/hat_cap");
        reg("hat_fedora", "Fedora", "Fedora marrón clásico", Z, R, 350, "icons/hat_fedora");
        reg("hat_sombrero", "Sombrero", "Sombrero de paja enorme con cintas de colores", Z, R, 350, "icons/hat_sombrero");
        reg("hat_party", "Party Hat", "Cono a rayas con pompón", Z, C, 150, "icons/hat_party");
        reg("hat_jester", "Jester Hat", "Gorro de bufón de dos colores con cascabeles que brillan", Z, P, 700, "icons/hat_jester");
        reg("hat_kasa", "Kasa", "Sombrero de paja samurái ancho", Z, R, 350, "icons/hat_kasa");
        reg("hat_graduation", "Graduation Cap", "Birrete cuadrado con borla que se mueve", Z, C, 150, "icons/hat_graduation");
        reg("hat_mushroom", "Mushroom Cap", "Champiñón rojo con puntos blancos", Z, R, 350, "icons/hat_mushroom");
        reg("hat_frog", "Frog Hat", "Gorro de rana con ojos grandes", Z, P, 700, "icons/hat_frog");
        reg("hat_propeller", "Propeller Hat", "Gorra de colores con hélice que gira", Z, P, 700, "icons/hat_propeller");
        reg("hat_halo_crown", "Angel Crown", "Corona dorada con alitas y halo flotante", Z, Y, 3000, "icons/hat_halo_crown");
        reg("hat_divine_dragon", "Divine Dragon Crown", "Cabeza de dragón dorada con halo arcoíris", Z, D, 6000, "icons/hat_divine_dragon");
        reg("hat_divine_sun", "Divine Sun Crown", "Corona dorada con un sol que gira detrás de tu cabeza", Z, D, 6000, "icons/hat_divine_sun");

        // ===== AURAS (modelos brillantes, sin partículas) =====
        reg("aura_halo", "Angel Halo", "Aro de luz sobre tu cabeza", U, C, 0, "icons/aura_halo");
        reg("aura_aurora", "Aurora", "Cortina de aurora boreal a tu alrededor", U, L, 1200, "icons/aura_aurora");
        reg("aura_rune_circle", "Rune Circle", "Círculo mágico giratorio a tus pies", U, R, 350, "icons/aura_rune_circle");
        reg("aura_crystals", "Orbit Crystals", "Cristales que orbitan a tu alrededor", U, P, 700, "icons/aura_crystals");
        reg("aura_stars", "Star Crown", "Estrellas girando sobre tu cabeza", U, C, 150, "icons/aura_stars");
        reg("aura_hearts", "Love Orbit", "Corazones que te rodean", U, C, 150, "icons/aura_hearts");
        reg("aura_rings", "Saturn Rings", "Anillos planetarios brillantes", U, P, 700, "icons/aura_rings");

        reg("aura_frost", "Frost Storm", "Cristales de hielo girando a tu alrededor", U, L, 1200, "icons/aura_frost");
        reg("aura_inferno", "Inferno Ring", "Anillo de llamas vivas a tus pies", U, Y, 3000, "icons/aura_inferno");
        reg("aura_divine", "Divine Ascension", "Anillos arcoíris y cristales divinos en órbita", U, D, 6000, "icons/aura_divine");

        reg("aura_dragon", "Twin Dragons", "Dos dragones en espiral a tu alrededor", U, L, 1200, "icons/aura_dragon");
        reg("aura_sakura", "Sakura Storm", "Pétalos de cerezo girando a tu alrededor", U, R, 350, "icons/aura_sakura");
        reg("aura_bubbles", "Bubbles", "Burbujas que suben", U, C, 150, "icons/aura_bubbles");
        reg("aura_thunder", "Thunder Storm", "Rayos que caen a tu alrededor", U, P, 700, "icons/aura_thunder");
        reg("aura_galaxy", "Galaxy", "Una galaxia girando bajo tus pies", U, L, 1200, "icons/aura_galaxy");
        reg("aura_seraph", "Seraph Aura", "Anillo de luz dorado y plumas flotantes", U, D, 6000, "icons/aura_seraph");
        reg("aura_divine_sun", "Divine Sun", "Un sol arcoíris gigante detrás de ti", U, D, 6000, "icons/aura_divine_sun");
        reg("aura_divine_dragon", "Divine Dragon Aura", "Un dragón dorado gira en espiral a tu alrededor", U, D, 6000, "icons/aura_divine_dragon");

        // ===== v2.2: NUEVOS COSMÉTICOS =====
        reg("wings_koi", "Koi Fins", "Aletas de pez koi naranja y blanco que ondulan", W, R, 350, "icons/wings_koi");
        reg("wings_clockwork", "Clockwork Wings", "Plumas de latón y engranajes que giran", W, P, 700, "icons/wings_clockwork");
        reg("wings_lotus", "Lotus Wings", "Tres capas de pétalos de loto rosa", W, L, 1200, "icons/wings_lotus");
        reg("wings_storm", "Storm Wings", "Alas de nubes con rayos que saltan", W, Y, 3000, "icons/wings_storm");
        reg("wings_solar", "Solar Flare Wings", "Placas doradas que brillan y un sol que gira a tu espalda", W, D, 6000, "icons/wings_solar");
        reg("wings_royal_eclipse", "Royal Eclipse Wings", "Hueso de oro con gemas y tres capas de plumas moradas con puntas rosas que brillan", W, D, 6000, "icons/wings_royal_eclipse");
        // ===== v3.7: hechos en Blender / cubo por cubo =====
        reg("wings_glacier_aurora", "Glacier Aurora Wings", "Hueso de hielo con esquirlas y plumas azules con puntas de cristal y borde de aurora", W, D, 6000, "icons/wings_glacier_aurora");
        reg("cape_starforge", "Starforge Cape", "Tela de hierro con una constelación de fuego, borde de oro y una estrella forjada que gira", K, D, 6000, "icons/cape_starforge");
        reg("hat_frost_crown", "Frost Crown", "Corona de hielo con picos de cristal y un copo de nieve que flota", Z, D, 6000, "icons/hat_frost_crown");
        reg("aura_starfall_ring", "Starfall Ring", "Un anillo de estrellas que gira a tu alrededor mientras caen estrellas fugaces", U, D, 6000, "icons/aura_starfall_ring");
        reg("spell_meteor_rain", "Meteor Rain", "Meteoritos de fuego caen sobre ti dejando una estela", S, D, 6000, "icons/spell_meteor_rain");
        reg("pet_ember_fox", "Ember Fox", "Un zorrito naranja con la cola en llamas que te sigue", M, D, 6000, "icons/pet_ember_fox");
        reg("pet_jade_dragon", "Jade Dragon", "Un mini dragón verde jade con alas que aletean y perla brillante", M, D, 6000, "icons/pet_jade_dragon");
        reg("armor_glacier_knight_head", "Glacier Knight Helmet", "Casco de escamas de hielo con picos de cristal", H, D, 6000, "icons/armor_glacier_knight_head");
        reg("armor_glacier_knight_chest", "Glacier Knight Chestplate", "Pechera de escamas de hielo con una runa que brilla", T, D, 6000, "icons/armor_glacier_knight_chest");
        reg("armor_glacier_knight_arm", "Glacier Knight Pauldrons", "Hombreras de hielo con cristales y guanteletes", B, D, 6000, "icons/armor_glacier_knight_arm");
        reg("armor_glacier_knight_leg", "Glacier Knight Greaves", "Grebas y botas de escamas de hielo con gemas", G, D, 6000, "icons/armor_glacier_knight_leg");
        // regalo de Año Nuevo (SeasonGift): gratis del 24 dic 2026 al 15 ene 2027, nunca en cajas ni en la tienda
        reg("hat_newyear_santa", "New Year Santa Hat", "Gorro rojo de Navidad con piel blanca, rayas de oro y cascabel", Z, D, 6000, "icons/hat_newyear_santa");
        reg("cape_newyear_snow", "New Year Snow Cape", "Capa de noche con copos de nieve, fuegos artificiales y 2027 en oro", K, D, 6000, "icons/cape_newyear_snow");
        reg("aura_newyear_fireworks", "New Year Fireworks", "Fuegos artificiales que explotan sobre tu cabeza y chispas a tu alrededor", U, D, 6000, "icons/aura_newyear_fireworks");
        reg("acc_gyro_halo", "Gyro Halo", "Tres anillos de luz que giran como un giroscopio", A, P, 700, "icons/acc_gyro_halo");
        reg("acc_crystal_horns", "Crystal Horns", "Cuernos de cristal morado que brillan", A, R, 350, "icons/acc_crystal_horns");
        reg("acc_nebula_crown", "Nebula Crown", "Corona de gemas arcoíris con estrellas en órbita", A, D, 6000, "icons/acc_nebula_crown");
        reg("hat_ufo", "Mini UFO", "Un ovni que gira sobre tu cabeza con luces y rayo", Z, L, 1200, "icons/hat_ufo");
        reg("hat_pumpkin", "Pumpkin Head", "Calabaza con cara de fuego", Z, C, 150, "icons/hat_pumpkin");
        reg("aura_swords", "Sword Orbit", "Seis espadas que giran a tu alrededor", U, L, 1200, "icons/aura_swords");
        reg("aura_data", "Data Stream", "Cubos digitales verdes que suben", U, P, 700, "icons/aura_data");
        reg("aura_flowers", "Flower Ring", "Un anillo de flores que crecen a tus pies", U, C, 150, "icons/aura_flowers");
        reg("aura_void_rift", "Void Rift", "Una grieta del vacío se abre a tu espalda", U, Y, 3000, "icons/aura_void_rift");
        reg("pet_cube", "Companion Cube", "Cubo de compañía con corazones rosas", M, R, 350, "icons/pet_cube");
        reg("pet_eye", "Ender Eye", "Ojo de ender flotante con runas en órbita", M, P, 700, "icons/pet_eye");

        // ===== EXCLUSIVOS: Caja Tormenta =====
        reg("wings_thunder_god", "Thunder God Wings", "Alas de acero gigantes con rayos dorados", W, CosmeticRarity.UNIQUE, 8000, "icons/wings_thunder_god");
        reg("hat_storm_cloud", "Storm Cloud", "Tu propia nube con lluvia y rayos", Z, CosmeticRarity.UNIQUE, 8000, "icons/hat_storm_cloud");
        reg("aura_tempest", "Tempest", "Un tornado de nubes con rayos a tu alrededor", U, CosmeticRarity.UNIQUE, 8000, "icons/aura_tempest");
        reg("pet_storm_spirit", "Storm Spirit", "Un espíritu de nube con ojos de rayo", M, CosmeticRarity.UNIQUE, 8000, "icons/pet_storm_spirit");
        // ===== EXCLUSIVOS: Caja Cosmos =====
        reg("wings_galaxy_rift", "Galaxy Rift Wings", "Marcos arcoíris llenos de estrellas y un anillo planetario", W, CosmeticRarity.UNIQUE, 8000, "icons/wings_galaxy_rift");
        reg("acc_planet_orbit", "Planet Orbit", "Tres planetas giran alrededor de tu cabeza", A, CosmeticRarity.UNIQUE, 8000, "icons/acc_planet_orbit");
        reg("aura_supernova", "Supernova", "Una estrella que explota en ondas de luz", U, CosmeticRarity.UNIQUE, 8000, "icons/aura_supernova");
        reg("pet_mini_planet", "Mini Planet", "Un planetita con anillo y luna", M, CosmeticRarity.UNIQUE, 8000, "icons/pet_mini_planet");
        // ===== EXCLUSIVOS: Misiones Míticas =====
        reg("acc_legend_crown", "Legend Crown", "Corona de oro con gemas · misión: derrota 10,000 monstruos", A, CosmeticRarity.UNIQUE, 8000, "icons/acc_legend_crown");
        reg("wings_champion", "Champion Wings", "Alas de laurel dorado · misión: vuela 250,000 bloques", W, CosmeticRarity.UNIQUE, 8000, "icons/wings_champion");
        reg("pet_trophy", "Golden Trophy", "Un trofeo de oro que te sigue · misión: mina 500 diamantes", M, CosmeticRarity.UNIQUE, 8000, "icons/pet_trophy");

        // ===== EXCLUSIVO v3.6: código de la comunidad (Discord) =====
        reg("cape_community", "Community Cape", "Capa morada con la corona de Joad · código de la comunidad", K, CosmeticRarity.MYTHIC, 8000, "icons/cape_community");

        // ===== CAPAS v2.3 =====
        reg("cape_creeper", "Creeper Cape", "Capa verde con la cara de un creeper", K, C, 150, "icons/cape_creeper");
        reg("cape_lava", "Lava Cape", "Grietas de lava que brillan y brasas que gotean", K, R, 350, "icons/cape_lava");
        reg("cape_toxic", "Toxic Cape", "Burbujas verdes tóxicas que suben", K, R, 350, "icons/cape_toxic");
        reg("cape_amethyst", "Amethyst Cape", "Cristales morados que crecen de la tela", K, P, 700, "icons/cape_amethyst");
        reg("cape_ender", "Ender Cape", "Ojos de Ender que miran desde la oscuridad", K, P, 700, "icons/cape_ender");
        reg("cape_soul", "Soul Fire Cape", "Llamas azules de almas en el borde", K, L, 1200, "icons/cape_soul");
        reg("cape_diamond", "Diamond Cape", "Patrón de diamantes con destellos", K, L, 1200, "icons/cape_diamond");
        reg("cape_crimson_king", "Crimson King Cape", "Emblema de corona dorada y brasas rojas", K, Y, 3000, "icons/cape_crimson_king");
        reg("cape_netherite", "Netherite Cape", "Netherite oscura con líneas de oro que laten", K, Y, 3000, "icons/cape_netherite");
        reg("cape_solar_divine", "Divine Solar Cape", "Un sol vivo con rayos arcoíris", K, D, 6000, "icons/cape_solar_divine");
        reg("cape_angel_divine", "Divine Angel Cape", "Plumas blancas, halo dorado y bordes arcoíris", K, D, 6000, "icons/cape_angel_divine");
        reg("cape_prism_divine", "Divine Prism Cape", "Franjas de prisma que pasan por todos los colores", K, D, 6000, "icons/cape_prism_divine");
        reg("cape_cosmos_divine", "Divine Cosmos Cape", "Nebulosas, estrellas y un anillo galáctico arcoíris", K, D, 6000, "icons/cape_cosmos_divine");
        reg("cape_phoenix_divine", "Divine Phoenix Cape", "Llamas arcoíris que suben sin parar", K, D, 6000, "icons/cape_phoenix_divine");
        reg("cape_joad_king", "Joad King Cape", "Capa real dorada con el emblema ● de la moneda y monedas que caen", K, CosmeticRarity.UNIQUE, 8000, "icons/cape_joad_king");
        reg("cape_coin_rain", "Coin Rain Cape", "Una lluvia de monedas ● doradas", K, CosmeticRarity.UNIQUE, 8000, "icons/cape_coin_rain");
        reg("cape_black_hole", "Black Hole Cape", "Un agujero negro con un anillo de fuego que gira", K, CosmeticRarity.UNIQUE, 8000, "icons/cape_black_hole");
        reg("cape_diamond_emperor", "Diamond Emperor Cape", "Diamantes arcoíris y una corona de diamante", K, CosmeticRarity.UNIQUE, 8000, "icons/cape_diamond_emperor");
        reg("cape_infinity", "Infinity Cape", "Arcoíris sin fin y un símbolo de infinito brillante", K, CosmeticRarity.UNIQUE, 8000, "icons/cape_infinity");

        // ===== v2.4: NUEVOS COSMÉTICOS EN TODOS LOS MÓDULOS =====
        reg("wings_swan", "Swan Wings", "Plumas blancas con puntas plateadas", W, C, 150, "icons/wings_swan");
        reg("wings_hawk", "Hawk Wings", "Plumas marrones y doradas de halcón", W, R, 350, "icons/wings_hawk");
        reg("wings_ice_butterfly", "Ice Butterfly", "Alas de mariposa congeladas con destellos", W, R, 350, "icons/wings_ice_butterfly");
        reg("wings_toxic_dragon", "Toxic Dragon Wings", "Alas de dragón verdes que brillan con veneno", W, P, 700, "icons/wings_toxic_dragon");
        reg("wings_ember_butterfly", "Ember Butterfly", "Alas de mariposa hechas de brasas vivas", W, P, 700, "icons/wings_ember_butterfly");
        reg("wings_lava_dragon", "Lava Dragon Wings", "Alas de dragón con grietas de lava que brillan", W, L, 1200, "icons/wings_lava_dragon");
        reg("wings_coin", "Coin Wings", "Plumas doradas con monedas ● que giran", W, Y, 3000, "icons/wings_coin");
        reg("wings_holy_light", "Holy Light Wings", "Cuatro alas blancas que brillan con luz arcoíris", W, D, 6000, "icons/wings_holy_light");
        reg("wings_void_dragon_divine", "Divine Void Dragon Wings", "Alas de dragón oscuras con venas arcoíris", W, D, 6000, "icons/wings_void_dragon_divine");
        reg("wings_arcane_king", "Arcane King Wings", "Plumas moradas con runas que giran", W, CosmeticRarity.UNIQUE, 8000, "icons/wings_arcane_king");
        reg("cape_jungle", "Jungle Cape", "Capa de hojas con lianas colgando", K, C, 150, "icons/cape_jungle");
        reg("cape_pirate", "Pirate Cape", "Capa negra con calavera y huesos", K, R, 350, "icons/cape_pirate");
        reg("cape_sunset", "Sunset Cape", "Atardecer naranja a morado con un sol que brilla", K, R, 350, "icons/cape_sunset");
        reg("cape_ice_king", "Ice King Cape", "Copos de nieve, carámbanos y cuello de hielo", K, P, 700, "icons/cape_ice_king");
        reg("cape_storm_god", "Storm God Cape", "Rayos que cruzan la tela sin parar", K, L, 1200, "icons/cape_storm_god");
        reg("cape_emerald_king", "Emerald King Cape", "Corona dorada y esmeraldas que brillan", K, Y, 3000, "icons/cape_emerald_king");
        reg("cape_starlight_divine", "Divine Starlight Cape", "Estrellas arcoíris que parpadean y bordes que brillan", K, D, 6000, "icons/cape_starlight_divine");
        reg("cape_rainbow_dragon_divine", "Divine Rainbow Dragon Cape", "Escamas de dragón arcoíris con ojos que brillan", K, D, 6000, "icons/cape_rainbow_dragon_divine");
        reg("cape_arcane", "Arcane Cape", "Una runa que gira y chispas mágicas que suben", K, CosmeticRarity.UNIQUE, 8000, "icons/cape_arcane");
        reg("hat_bear", "Bear Hat", "Gorro de oso marrón con orejitas", Z, C, 150, "icons/hat_bear");
        reg("hat_arcane_wizard", "Arcane Wizard Hat", "Sombrero morado alto con estrellas en órbita", Z, P, 700, "icons/hat_arcane_wizard");
        reg("hat_coin_crown", "Coin Crown", "Corona de oro con monedas ● girando alrededor", Z, L, 1200, "icons/hat_coin_crown");
        reg("hat_dragon_skull", "Dragon Skull", "Calavera de dragón con cuernos y ojos que brillan", Z, Y, 3000, "icons/hat_dragon_skull");
        reg("hat_divine_star", "Divine Star Crown", "Una estrella arcoíris que gira sobre tu cabeza", Z, D, 6000, "icons/hat_divine_star");
        reg("hat_arcane_crown", "Arcane Crown", "Corona de cristal con círculo de runas y orbe mágico", Z, CosmeticRarity.UNIQUE, 8000, "icons/hat_arcane_crown");
        reg("acc_flower_crown", "Flower Crown", "Un anillo de flores de colores", A, C, 150, "icons/acc_flower_crown");
        reg("acc_dragon_eyes", "Dragon Eyes", "Ojos de dragón de fuego que brillan", A, R, 350, "icons/acc_dragon_eyes");
        reg("acc_fire_halo", "Fire Halo", "Un halo de llamas que bailan", A, P, 700, "icons/acc_fire_halo");
        reg("acc_divine_feathers", "Divine Feathers", "Alitas de plumas en la cabeza con una gema arcoíris", A, D, 6000, "icons/acc_divine_feathers");
        reg("spell_heal", "Healing Light", "Cruces verdes suben desde un círculo sanador", S, C, 150, "icons/spell_heal");
        reg("spell_soul_fire", "Soul Fire", "Llamas azules de almas en las manos y a tus pies", S, R, 350, "icons/spell_soul_fire");
        reg("spell_sand", "Sandstorm", "Una tormenta de arena que gira", S, R, 350, "icons/spell_sand");
        reg("spell_vines", "Thorn Vines", "Lianas que crecen a tu alrededor y florecen", S, R, 350, "icons/spell_vines");
        reg("spell_ender", "Ender Magic", "Orbes de Ender en las manos y ojos de Ender en órbita", S, P, 700, "icons/spell_ender");
        reg("spell_lava", "Lava Fists", "Lava en las manos y un anillo de fuego", S, P, 700, "icons/spell_lava");
        reg("spell_coin_storm", "Coin Storm", "Monedas ● que vuelan a tu alrededor", S, L, 1200, "icons/spell_coin_storm");
        reg("spell_dragon_ice", "Ice Dragon", "Un dragón de hielo vuela a tu alrededor", S, L, 1200, "icons/spell_dragon_ice");
        reg("spell_galaxy_divine", "Divine Galaxy Orbit", "Planetas giran a tu alrededor dentro de un anillo arcoíris", S, D, 6000, "icons/spell_galaxy_divine");
        reg("spell_angel_divine", "Divine Angel Feathers", "Plumas arcoíris suben bajo un halo dorado", S, D, 6000, "icons/spell_angel_divine");
        reg("spell_arcane_storm", "Arcane Storm", "Círculos de runas a tus pies y runas que vuelan", S, CosmeticRarity.UNIQUE, 8000, "icons/spell_arcane_storm");
        reg("aura_fireflies", "Fireflies", "Luciérnagas brillantes flotan a tu alrededor", U, C, 150, "icons/aura_fireflies");
        reg("aura_snow", "Snowfall", "Nieve suave cae a tu alrededor", U, R, 350, "icons/aura_snow");
        reg("aura_toxic", "Toxic Fog", "Niebla verde tóxica que burbujea", U, R, 350, "icons/aura_toxic");
        reg("aura_soul", "Soul Flames", "Un anillo de llamas azules de almas", U, P, 700, "icons/aura_soul");
        reg("aura_coins", "Coin Fountain", "Monedas ● suben desde un anillo dorado", U, L, 1200, "icons/aura_coins");
        reg("aura_rainbow_divine", "Divine Rainbow", "Anillos arcoíris y cristales en órbita", U, D, 6000, "icons/aura_rainbow_divine");
        reg("aura_cosmic_divine", "Divine Cosmos", "Una galaxia en espiral bajo tus pies con estrellas", U, D, 6000, "icons/aura_cosmic_divine");
        reg("aura_arcane_rift", "Arcane Rift", "Una grieta mágica se abre detrás de ti", U, CosmeticRarity.UNIQUE, 8000, "icons/aura_arcane_rift");
        reg("pet_fox", "Fox", "Zorro naranja con cola esponjosa", M, C, 150, "icons/pet_fox");
        reg("pet_coin", "Coin Buddy", "Una moneda ● sonriente que gira", M, R, 350, "icons/pet_coin");
        reg("pet_gold_slime", "Golden Slime", "Un slime de oro brillante que rebota", M, P, 700, "icons/pet_gold_slime");
        reg("pet_lava_dragon", "Baby Lava Dragon", "Dragoncito con ojos de lava", M, L, 1200, "icons/pet_lava_dragon");
        reg("pet_angel_divine", "Divine Angel Spirit", "Angelito con alas y halo arcoíris", M, D, 6000, "icons/pet_angel_divine");
        reg("pet_arcane_owl", "Arcane Owl", "Búho morado con una runa flotante", M, CosmeticRarity.UNIQUE, 8000, "icons/pet_arcane_owl");
        reg("armor_coin_head", "Coin King Helmet", "Casco · Armadura de oro con monedas ● que brillan", H, Y, 3000, "icons/armor_coin_head");
        reg("armor_coin_chest", "Coin King Chestplate", "Torso · Armadura de oro con monedas ● que brillan", T, Y, 3000, "icons/armor_coin_chest");
        reg("armor_coin_arm", "Coin King Arms", "Brazos · Armadura de oro con monedas ● que brillan", B, Y, 3000, "icons/armor_coin_arm");
        reg("armor_coin_leg", "Coin King Legs", "Piernas · Armadura de oro con monedas ● que brillan", G, Y, 3000, "icons/armor_coin_leg");
        reg("armor_arcane_head", "Arcane Mage Helmet", "Casco · Ropas moradas, runas que brillan y halo flotante", H, L, 2500, "icons/armor_arcane_head");
        reg("armor_arcane_chest", "Arcane Mage Chestplate", "Torso · Ropas moradas, runas que brillan y halo flotante", T, L, 2500, "icons/armor_arcane_chest");
        reg("armor_arcane_arm", "Arcane Mage Arms", "Brazos · Ropas moradas, runas que brillan y halo flotante", B, L, 2500, "icons/armor_arcane_arm");
        reg("armor_arcane_leg", "Arcane Mage Legs", "Piernas · Ropas moradas, runas que brillan y halo flotante", G, L, 2500, "icons/armor_arcane_leg");
        reg("emote_spin", "Spin", "Gira con los brazos abiertos", E, C, 150, "icons/emote_spin");
        reg("emote_jump", "Jump for Joy", "Salta de felicidad", E, C, 150, "icons/emote_jump");
        reg("emote_coin_flip", "Coin Flip", "Lanza una moneda ● y atrápala", E, R, 350, "icons/emote_coin_flip");
        reg("emote_meditate", "Meditate", "Flota y medita en paz", E, P, 700, "icons/emote_meditate");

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
        reg("emote_dragon_roar", "Dragon Roar", "Ruge como un dragón", E, P, 700, "icons/emote_dragon_roar");
        reg("emote_flap", "Flap", "Aletea como si fueran alas", E, R, 350, "icons/emote_flap");
        reg("emote_bow", "Bow", "Una reverencia educada", E, C, 150, "icons/emote_bow");
        reg("emote_salute", "Salute", "Saludo militar", E, C, 150, "icons/emote_salute");
        reg("emote_shrug", "Shrug", "¿Quién sabe?", E, C, 150, "icons/emote_shrug");
        reg("emote_ascend", "Divine Ascension", "Flota hacia arriba con los brazos abiertos", E, D, 6000, "icons/emote_ascend");
        // ===== v2.5: 20 NUEVOS EN CADA MÓDULO =====
        reg("wings_snow_owl", "Alas de Búho Nival", "Plumas blancas con motas grises", W, C, 150, "icons/wings_snow_owl");
        reg("wings_parrot", "Alas de Loro", "Plumas rojas, azules y amarillas", W, C, 150, "icons/wings_parrot");
        reg("wings_dragonfly", "Alas de Libélula", "Alas transparentes que brillan al sol", W, C, 150, "icons/wings_dragonfly");
        reg("wings_leaf", "Alas de Hojas", "Alas hechas de hojas verdes", W, C, 150, "icons/wings_leaf");
        reg("wings_flamingo", "Alas de Flamenco", "Plumas rosas con puntas negras", W, R, 350, "icons/wings_flamingo");
        reg("wings_wyvern", "Alas de Wyvern", "Alas de dragón verde bosque", W, R, 350, "icons/wings_wyvern");
        reg("wings_moon_moth", "Polilla Lunar", "Alas verde menta con lunas", W, R, 350, "icons/wings_moon_moth");
        reg("wings_sapphire", "Alas de Zafiro", "Plumas azules con cristales", W, R, 350, "icons/wings_sapphire");
        reg("wings_magma", "Alas de Magma", "Alas de roca con lava que sube", W, P, 700, "icons/wings_magma");
        reg("wings_thunderbird", "Alas de Pájaro Trueno", "Plumas que sueltan chispas eléctricas", W, P, 700, "icons/wings_thunderbird");
        reg("wings_amethyst", "Alas de Amatista", "Plumas moradas con cristales de amatista", W, P, 700, "icons/wings_amethyst");
        reg("wings_soul_dragon", "Alas de Dragón de Almas", "Alas de dragón con fuego azul", W, P, 700, "icons/wings_soul_dragon");
        reg("wings_sculk", "Alas de Sculk", "Alas oscuras con pulsos sculk", W, L, 1200, "icons/wings_sculk");
        reg("wings_golden_eagle", "Águila Dorada", "Plumas de oro con monedas ●", W, L, 1200, "icons/wings_golden_eagle");
        reg("wings_cherry_fairy", "Hada del Cerezo", "Alas rosas de hada con pétalos", W, L, 1200, "icons/wings_cherry_fairy");
        reg("wings_inferno_demon", "Alas de Demonio Infernal", "Alas negras con fuego del Nether", W, Y, 3000, "icons/wings_inferno_demon");
        reg("wings_glacier", "Alas de Glaciar", "Alas de hielo con cristales flotantes", W, Y, 3000, "icons/wings_glacier");
        reg("wings_nebula", "Alas de Nebulosa", "Alas de mariposa del espacio", W, Y, 3000, "icons/wings_nebula");
        reg("wings_rainbow_seraph", "Serafín Arcoíris", "Cuatro alas con runas arcoíris", W, D, 6000, "icons/wings_rainbow_seraph");
        reg("wings_dragon_emperor", "Alas del Dragón Emperador", "Alas de dragón dorado con monedas ●", W, D, 6000, "icons/wings_dragon_emperor");
        reg("cape_deep_sea", "Capa del Mar Profundo", "Olas azules que brillan", K, C, 150, "icons/cape_deep_sea");
        reg("cape_autumn", "Capa de Otoño", "Rayas naranjas y marrones", K, C, 150, "icons/cape_autumn");
        reg("cape_creeper_green", "Capa Escamas Verdes", "Escamas verdes con brillo", K, C, 150, "icons/cape_creeper_green");
        reg("cape_candy", "Capa de Caramelo", "Rayas rosas y blancas", K, C, 150, "icons/cape_candy");
        reg("cape_knight", "Capa de Caballero", "Escudo plateado sobre azul", K, R, 350, "icons/cape_knight");
        reg("cape_vampire_lord", "Capa del Señor Vampiro", "Negro con gotas rojas", K, R, 350, "icons/cape_vampire_lord");
        reg("cape_galaxy_swirl", "Capa Remolino Galáctico", "Estrellas sobre morado", K, R, 350, "icons/cape_galaxy_swirl");
        reg("cape_lime_neon", "Capa Neón Lima", "Bordes de neón que laten", K, R, 350, "icons/cape_lime_neon");
        reg("cape_phoenix_flame", "Capa de Llama Fénix", "Fuego que sube desde abajo", K, P, 700, "icons/cape_phoenix_flame");
        reg("cape_blizzard", "Capa de Ventisca", "Copos de nieve que giran", K, P, 700, "icons/cape_blizzard");
        reg("cape_thunder_lord", "Capa del Señor del Trueno", "Rayos amarillos que cruzan la tela", K, P, 700, "icons/cape_thunder_lord");
        reg("cape_toxic_waste", "Capa Tóxica Radiactiva", "Gotas verdes que caen", K, P, 700, "icons/cape_toxic_waste");
        reg("cape_soul_lantern", "Capa del Farol de Almas", "Runa azul de almas que gira", K, L, 1200, "icons/cape_soul_lantern");
        reg("cape_coin_baron", "Capa del Barón Moneda", "Monedas ● que giran en la tela", K, L, 1200, "icons/cape_coin_baron");
        reg("cape_enderman", "Capa de Enderman", "Ojos morados y partículas del End", K, L, 1200, "icons/cape_enderman");
        reg("cape_dragon_ember", "Capa de Brasas de Dragón", "Escamas rojas con llamas vivas", K, Y, 3000, "icons/cape_dragon_ember");
        reg("cape_aurora_borealis", "Capa Aurora Boreal", "Verde y morado que cambian", K, Y, 3000, "icons/cape_aurora_borealis");
        reg("cape_obsidian_king", "Capa del Rey Obsidiana", "Obsidiana con runa morada", K, Y, 3000, "icons/cape_obsidian_king");
        reg("cape_celestial_dragon_divine", "Capa de Dragón Celestial Divino", "Escamas blancas con brillo arcoíris", K, D, 6000, "icons/cape_celestial_dragon_divine");
        reg("cape_eternal_light_divine", "Capa de Luz Eterna Divina", "Bordes arcoíris y estrellas", K, D, 6000, "icons/cape_eternal_light_divine");
        reg("hat_viking", "Casco Vikingo", "Casco con cuernos blancos", Z, C, 150, "icons/hat_viking");
        reg("hat_winter_beanie", "Gorro de Invierno", "Gorro rojo con pompón", Z, C, 150, "icons/hat_winter_beanie");
        reg("hat_baseball", "Gorra", "Gorra azul con visera", Z, C, 150, "icons/hat_baseball");
        reg("hat_chef", "Gorro de Chef", "Gorro blanco alto", Z, C, 150, "icons/hat_chef");
        reg("hat_cowboy", "Sombrero Vaquero", "Sombrero de cuero marrón", Z, R, 350, "icons/hat_cowboy");
        reg("hat_pirate", "Sombrero Pirata", "Sombrero negro con calavera", Z, R, 350, "icons/hat_pirate");
        reg("hat_big_frog", "Gorro de Rana Gigante", "Rana verde con ojos saltones", Z, R, 350, "icons/hat_big_frog");
        reg("hat_party_star", "Gorro de Fiesta Estelar", "Cono de colores con estrellas", Z, R, 350, "icons/hat_party_star");
        reg("hat_witch_moon", "Sombrero de Bruja Lunar", "Sombrero morado con luna", Z, P, 700, "icons/hat_witch_moon");
        reg("hat_samurai_kabuto", "Kabuto Samurái", "Casco rojo con cuernos dorados", Z, P, 700, "icons/hat_samurai_kabuto");
        reg("hat_red_mushroom", "Champiñón Rojo", "Champiñón rojo con puntos", Z, P, 700, "icons/hat_red_mushroom");
        reg("hat_ice_crown", "Corona de Hielo", "Picos de hielo que brillan", Z, P, 700, "icons/hat_ice_crown");
        reg("hat_fire_crown", "Corona de Fuego", "Corona con llamas encima", Z, L, 1200, "icons/hat_fire_crown");
        reg("hat_astronaut", "Casco de Astronauta", "Visor que brilla", Z, L, 1200, "icons/hat_astronaut");
        reg("hat_nightmare_raider", "Casco del Asaltante de Pesadilla", "Cabeza de bestia oscura con ojos rojos", Z, L, 1200, "icons/hat_nightmare_raider");
        reg("hat_dragon_hood", "Capucha de Dragón", "Capucha verde con cuernos de dragón", Z, L, 1200, "icons/hat_dragon_hood");
        reg("hat_emperor_crown", "Corona del Emperador", "Corona de oro con gemas que giran", Z, Y, 3000, "icons/hat_emperor_crown");
        reg("hat_void_wizard", "Sombrero del Mago del Vacío", "Sombrero negro con estrellas moradas", Z, Y, 3000, "icons/hat_void_wizard");
        reg("hat_thunder_helm", "Yelmo del Trueno", "Yelmo con alas y chispas", Z, Y, 3000, "icons/hat_thunder_helm");
        reg("hat_divine_halo_crown", "Corona de Halo Divino", "Corona blanca con halo arcoíris", Z, D, 6000, "icons/hat_divine_halo_crown");
        reg("hat_cosmic_top_hat", "Chistera Cósmica", "Chistera con estrellas arcoíris", Z, D, 6000, "icons/hat_cosmic_top_hat");
        reg("acc_sunglasses", "Lentes de Sol", "Lentes negros con estilo", A, C, 150, "icons/acc_sunglasses");
        reg("acc_black_cat_ears", "Orejas de Gato Negro", "Orejas negras de gato", A, C, 150, "icons/acc_black_cat_ears");
        reg("acc_snow_bunny_ears", "Orejas de Conejo Nevado", "Orejas blancas largas", A, C, 150, "icons/acc_snow_bunny_ears");
        reg("acc_flower_band", "Diadema de Flores", "Flores de colores", A, C, 150, "icons/acc_flower_band");
        reg("acc_headphones", "Audífonos", "Audífonos rojos con notas", A, R, 350, "icons/acc_headphones");
        reg("acc_nerd_glasses", "Lentes de Nerd", "Lentes grandes de marco grueso", A, R, 350, "icons/acc_nerd_glasses");
        reg("acc_ninja_mask", "Máscara Ninja", "Pañuelo negro sobre la cara", A, R, 350, "icons/acc_ninja_mask");
        reg("acc_halo_gold", "Halo Dorado", "Aro dorado que flota", A, R, 350, "icons/acc_halo_gold");
        reg("acc_devil_horns", "Cuernos de Diablo", "Cuernos rojos que brillan", A, P, 700, "icons/acc_devil_horns");
        reg("acc_scanner_visor", "Visor Escáner", "Visor de neón que escanea", A, P, 700, "icons/acc_scanner_visor");
        reg("acc_fox_mask", "Máscara de Zorro", "Máscara blanca de zorro", A, P, 700, "icons/acc_fox_mask");
        reg("acc_orbit_gems", "Gemas en Órbita", "Gemas que giran sobre tu cabeza", A, P, 700, "icons/acc_orbit_gems");
        reg("acc_antlers", "Cuernos de Ciervo", "Cuernos de ciervo con luces", A, L, 1200, "icons/acc_antlers");
        reg("acc_dragon_mask", "Máscara de Dragón", "Máscara de escamas con ojos de fuego", A, L, 1200, "icons/acc_dragon_mask");
        reg("acc_soul_halo", "Halo de Almas", "Halo azul con llamas de almas", A, L, 1200, "icons/acc_soul_halo");
        reg("acc_coin_orbit", "Órbita de Monedas", "Monedas ● girando sobre tu cabeza", A, Y, 3000, "icons/acc_coin_orbit");
        reg("acc_demon_crown", "Corona de Demonio", "Cuernos negros con fuego morado", A, Y, 3000, "icons/acc_demon_crown");
        reg("acc_storm_headset", "Audífonos de Tormenta", "Audífonos con rayos", A, Y, 3000, "icons/acc_storm_headset");
        reg("acc_seraph_halo", "Halo de Serafín", "Tres halos arcoíris que giran", A, D, 6000, "icons/acc_seraph_halo");
        reg("acc_galaxy_orbit", "Órbita Galáctica", "Planetas arcoíris en órbita", A, D, 6000, "icons/acc_galaxy_orbit");
        reg("spell_bubbles", "Burbujas", "Burbujas que suben en espiral", S, C, 150, "icons/spell_bubbles");
        reg("spell_leaf_spiral", "Espiral de Hojas", "Hojas verdes que giran", S, C, 150, "icons/spell_leaf_spiral");
        reg("spell_sparkle", "Destellos", "Destellos que te rodean", S, C, 150, "icons/spell_sparkle");
        reg("spell_hearts", "Lluvia de Corazones", "Corazones rosas que suben", S, C, 150, "icons/spell_hearts");
        reg("spell_fire_ring", "Anillo de Fuego", "Llamas en círculo a tus pies", S, R, 350, "icons/spell_fire_ring");
        reg("spell_frost_orb", "Orbe de Escarcha", "Orbes de hielo en tus manos", S, R, 350, "icons/spell_frost_orb");
        reg("spell_music", "Notas Musicales", "Notas de colores en órbita", S, R, 350, "icons/spell_music");
        reg("spell_poison_cloud", "Nube Venenosa", "Burbujas verdes tóxicas", S, R, 350, "icons/spell_poison_cloud");
        reg("spell_crystal_orbit", "Órbita de Cristales", "Cristales que giran a tu alrededor", S, P, 700, "icons/spell_crystal_orbit");
        reg("spell_wind_helix", "Hélice de Viento", "Doble hélice de viento", S, P, 700, "icons/spell_wind_helix");
        reg("spell_rune_circle", "Círculo de Runas", "Runa dorada que gira sobre ti", S, P, 700, "icons/spell_rune_circle");
        reg("spell_shadow_hands", "Manos Sombrías", "Sombra morada en tus manos", S, P, 700, "icons/spell_shadow_hands");
        reg("spell_sword_orbit", "Espadas en Órbita", "Espadas de luz que giran", S, L, 1200, "icons/spell_sword_orbit");
        reg("spell_thunder_strike", "Golpe de Trueno", "Rayos que caen del cielo", S, L, 1200, "icons/spell_thunder_strike");
        reg("spell_dragon_blaze", "Dragón Llameante", "Un dragón de fuego vuela a tu alrededor", S, L, 1200, "icons/spell_dragon_blaze");
        reg("spell_soul_helix", "Hélice de Almas", "Almas azules en doble hélice", S, Y, 3000, "icons/spell_soul_helix");
        reg("spell_void_orbit", "Órbita del Vacío", "Cristales negros con energía morada", S, Y, 3000, "icons/spell_void_orbit");
        reg("spell_coin_rain", "Lluvia de Oro", "Rayos de oro y monedas ●", S, Y, 3000, "icons/spell_coin_rain");
        reg("spell_rainbow_dragon_divine", "Dragón Arcoíris Divino", "Un dragón arcoíris te rodea", S, D, 6000, "icons/spell_rainbow_dragon_divine");
        reg("spell_star_storm_divine", "Tormenta Estelar Divina", "Runas y estrellas arcoíris", S, D, 6000, "icons/spell_star_storm_divine");
        reg("aura_sea_bubbles", "Burbujas Marinas", "Burbujas que suben del suelo", U, C, 150, "icons/aura_sea_bubbles");
        reg("aura_petals", "Lluvia de Pétalos", "Pétalos rosas que caen", U, C, 150, "icons/aura_petals");
        reg("aura_leaves", "Hojas que Caen", "Hojas de otoño cayendo", U, C, 150, "icons/aura_leaves");
        reg("aura_glow_bugs", "Bichitos de Luz", "Luces verdes que vuelan", U, C, 150, "icons/aura_glow_bugs");
        reg("aura_flame_pillars", "Pilares de Fuego", "Columnas de fuego a tu alrededor", U, R, 350, "icons/aura_flame_pillars");
        reg("aura_frost_ring", "Anillo de Escarcha", "Ondas de hielo en tus pies", U, R, 350, "icons/aura_frost_ring");
        reg("aura_music", "Aura Musical", "Notas de colores flotando", U, R, 350, "icons/aura_music");
        reg("aura_rain_cloud", "Nube de Lluvia", "Una nube que llueve sobre ti", U, R, 350, "icons/aura_rain_cloud");
        reg("aura_crystal_ring", "Anillo de Cristales", "Cristales que giran a tu alrededor", U, P, 700, "icons/aura_crystal_ring");
        reg("aura_helix", "Hélice de Luz", "Dos espirales de luz", U, P, 700, "icons/aura_helix");
        reg("aura_toxic_ring", "Onda Tóxica", "Ondas verdes radiactivas", U, P, 700, "icons/aura_toxic_ring");
        reg("aura_angel_halo", "Halo de Ángel", "Halo dorado con plumas", U, P, 700, "icons/aura_angel_halo");
        reg("aura_soul_pillars", "Pilares de Almas", "Columnas de fuego azul", U, L, 1200, "icons/aura_soul_pillars");
        reg("aura_ender_ring", "Anillo del End", "Anillo morado inclinado que gira", U, L, 1200, "icons/aura_ender_ring");
        reg("aura_dragon_ring", "Anillo de Dragón", "Anillo de fuego de dragón", U, L, 1200, "icons/aura_dragon_ring");
        reg("aura_storm_ring", "Anillo de Tormenta", "Ondas eléctricas que estallan", U, Y, 3000, "icons/aura_storm_ring");
        reg("aura_gold_helix", "Hélice de Oro", "Espirales de oro con monedas ●", U, Y, 3000, "icons/aura_gold_helix");
        reg("aura_void_crystals", "Cristales del Vacío", "Cristales oscuros con brillo morado", U, Y, 3000, "icons/aura_void_crystals");
        reg("aura_heaven_light_divine", "Luz del Cielo Divina", "Halo arcoíris con rayos de luz", U, D, 6000, "icons/aura_heaven_light_divine");
        reg("aura_rainbow_helix_divine", "Hélice Arcoíris Divina", "Espirales arcoíris que suben", U, D, 6000, "icons/aura_rainbow_helix_divine");
        reg("pet_green_slime", "Slime Verde", "Slime verde que rebota", M, C, 150, "icons/pet_green_slime");
        reg("pet_hop_bunny", "Conejito Saltarín", "Conejito blanco saltarín", M, C, 150, "icons/pet_hop_bunny");
        reg("pet_chick", "Pollito", "Pollito amarillo", M, C, 150, "icons/pet_chick");
        reg("pet_orange_kitten", "Gatito Naranja", "Gatito naranja", M, C, 150, "icons/pet_orange_kitten");
        reg("pet_pink_jelly", "Medusa Rosa", "Medusa rosa que brilla", M, R, 350, "icons/pet_pink_jelly");
        reg("pet_wolf", "Lobito", "Lobito gris", M, R, 350, "icons/pet_wolf");
        reg("pet_baby_penguin", "Pingüino Bebé", "Pingüino que aletea", M, R, 350, "icons/pet_baby_penguin");
        reg("pet_blue_ghost", "Fantasmita Azul", "Fantasma azul que flota", M, R, 350, "icons/pet_blue_ghost");
        reg("pet_robot", "Robotito", "Robot con hélice", M, P, 700, "icons/pet_robot");
        reg("pet_wisp", "Fuego Fatuo", "Espíritu de luz con anillo", M, P, 700, "icons/pet_wisp");
        reg("pet_amethyst", "Cristal Amatista", "Cristal morado que gira", M, P, 700, "icons/pet_amethyst");
        reg("pet_ice_dragon", "Dragoncito de Hielo", "Dragoncito azul helado", M, P, 700, "icons/pet_ice_dragon");
        reg("pet_phoenix_chick", "Fénix Bebé", "Pajarito de fuego", M, L, 1200, "icons/pet_phoenix_chick");
        reg("pet_lava_slime", "Slime de Magma", "Cubo de magma que brilla", M, L, 1200, "icons/pet_lava_slime");
        reg("pet_shadow_cat", "Gato Sombra", "Gato negro con ojos morados", M, L, 1200, "icons/pet_shadow_cat");
        reg("pet_gold_dragon", "Dragoncito de Oro", "Dragoncito dorado con monedas", M, Y, 3000, "icons/pet_gold_dragon");
        reg("pet_void_jelly", "Medusa del Vacío", "Medusa oscura con estrellas", M, Y, 3000, "icons/pet_void_jelly");
        reg("pet_storm_wisp", "Espíritu Eléctrico", "Bola de energía con rayos", M, Y, 3000, "icons/pet_storm_wisp");
        reg("pet_rainbow_dragon_divine", "Dragoncito Arcoíris Divino", "Dragoncito blanco con alas arcoíris", M, D, 6000, "icons/pet_rainbow_dragon_divine");
        reg("pet_star_spirit_divine", "Espíritu Estelar Divino", "Estrella viva con anillos arcoíris", M, D, 6000, "icons/pet_star_spirit_divine");
        reg("armor_iron_guard_head", "Casco de Guardia de Hierro", "Casco de armadura de Guardia de Hierro", H, C, 150, "icons/armor_iron_guard_head");
        reg("armor_iron_guard_chest", "Pechera de Guardia de Hierro", "Pechera de armadura de Guardia de Hierro", T, C, 150, "icons/armor_iron_guard_chest");
        reg("armor_iron_guard_arm", "Hombreras de Guardia de Hierro", "Hombreras y guanteletes de Guardia de Hierro", B, C, 150, "icons/armor_iron_guard_arm");
        reg("armor_iron_guard_leg", "Grebas de Guardia de Hierro", "Grebas y botas de Guardia de Hierro", G, C, 150, "icons/armor_iron_guard_leg");
        reg("armor_leather_ranger_head", "Casco de Explorador de Cuero", "Casco de armadura de Explorador de Cuero", H, C, 150, "icons/armor_leather_ranger_head");
        reg("armor_leather_ranger_chest", "Pechera de Explorador de Cuero", "Pechera de armadura de Explorador de Cuero", T, C, 150, "icons/armor_leather_ranger_chest");
        reg("armor_leather_ranger_arm", "Hombreras de Explorador de Cuero", "Hombreras y guanteletes de Explorador de Cuero", B, C, 150, "icons/armor_leather_ranger_arm");
        reg("armor_leather_ranger_leg", "Grebas de Explorador de Cuero", "Grebas y botas de Explorador de Cuero", G, C, 150, "icons/armor_leather_ranger_leg");
        reg("armor_copper_head", "Casco de Cobre", "Casco de armadura de Cobre", H, C, 150, "icons/armor_copper_head");
        reg("armor_copper_chest", "Pechera de Cobre", "Pechera de armadura de Cobre", T, C, 150, "icons/armor_copper_chest");
        reg("armor_copper_arm", "Hombreras de Cobre", "Hombreras y guanteletes de Cobre", B, C, 150, "icons/armor_copper_arm");
        reg("armor_copper_leg", "Grebas de Cobre", "Grebas y botas de Cobre", G, C, 150, "icons/armor_copper_leg");
        reg("armor_bamboo_head", "Casco de Bambú", "Casco de armadura de Bambú", H, C, 150, "icons/armor_bamboo_head");
        reg("armor_bamboo_chest", "Pechera de Bambú", "Pechera de armadura de Bambú", T, C, 150, "icons/armor_bamboo_chest");
        reg("armor_bamboo_arm", "Hombreras de Bambú", "Hombreras y guanteletes de Bambú", B, C, 150, "icons/armor_bamboo_arm");
        reg("armor_bamboo_leg", "Grebas de Bambú", "Grebas y botas de Bambú", G, C, 150, "icons/armor_bamboo_leg");
        reg("armor_ocean_knight_head", "Casco de Caballero del Océano", "Casco de armadura de Caballero del Océano", H, R, 350, "icons/armor_ocean_knight_head");
        reg("armor_ocean_knight_chest", "Pechera de Caballero del Océano", "Pechera de armadura de Caballero del Océano", T, R, 350, "icons/armor_ocean_knight_chest");
        reg("armor_ocean_knight_arm", "Hombreras de Caballero del Océano", "Hombreras y guanteletes de Caballero del Océano", B, R, 350, "icons/armor_ocean_knight_arm");
        reg("armor_ocean_knight_leg", "Grebas de Caballero del Océano", "Grebas y botas de Caballero del Océano", G, R, 350, "icons/armor_ocean_knight_leg");
        reg("armor_rose_knight_head", "Casco de Caballero de la Rosa", "Casco de armadura de Caballero de la Rosa", H, R, 350, "icons/armor_rose_knight_head");
        reg("armor_rose_knight_chest", "Pechera de Caballero de la Rosa", "Pechera de armadura de Caballero de la Rosa", T, R, 350, "icons/armor_rose_knight_chest");
        reg("armor_rose_knight_arm", "Hombreras de Caballero de la Rosa", "Hombreras y guanteletes de Caballero de la Rosa", B, R, 350, "icons/armor_rose_knight_arm");
        reg("armor_rose_knight_leg", "Grebas de Caballero de la Rosa", "Grebas y botas de Caballero de la Rosa", G, R, 350, "icons/armor_rose_knight_leg");
        reg("armor_emerald_head", "Casco de Esmeralda", "Casco de armadura de Esmeralda", H, R, 350, "icons/armor_emerald_head");
        reg("armor_emerald_chest", "Pechera de Esmeralda", "Pechera de armadura de Esmeralda", T, R, 350, "icons/armor_emerald_chest");
        reg("armor_emerald_arm", "Hombreras de Esmeralda", "Hombreras y guanteletes de Esmeralda", B, R, 350, "icons/armor_emerald_arm");
        reg("armor_emerald_leg", "Grebas de Esmeralda", "Grebas y botas de Esmeralda", G, R, 350, "icons/armor_emerald_leg");
        reg("armor_amethyst_head", "Casco de Amatista", "Casco de armadura de Amatista", H, R, 350, "icons/armor_amethyst_head");
        reg("armor_amethyst_chest", "Pechera de Amatista", "Pechera de armadura de Amatista", T, R, 350, "icons/armor_amethyst_chest");
        reg("armor_amethyst_arm", "Hombreras de Amatista", "Hombreras y guanteletes de Amatista", B, R, 350, "icons/armor_amethyst_arm");
        reg("armor_amethyst_leg", "Grebas de Amatista", "Grebas y botas de Amatista", G, R, 350, "icons/armor_amethyst_leg");
        reg("armor_magma_head", "Casco de Magma", "Casco de armadura de Magma", H, P, 700, "icons/armor_magma_head");
        reg("armor_magma_chest", "Pechera de Magma", "Pechera de armadura de Magma", T, P, 700, "icons/armor_magma_chest");
        reg("armor_magma_arm", "Hombreras de Magma", "Hombreras y guanteletes de Magma", B, P, 700, "icons/armor_magma_arm");
        reg("armor_magma_leg", "Grebas de Magma", "Grebas y botas de Magma", G, P, 700, "icons/armor_magma_leg");
        reg("armor_sculk_head", "Casco de Sculk", "Casco de armadura de Sculk", H, P, 700, "icons/armor_sculk_head");
        reg("armor_sculk_chest", "Pechera de Sculk", "Pechera de armadura de Sculk", T, P, 700, "icons/armor_sculk_chest");
        reg("armor_sculk_arm", "Hombreras de Sculk", "Hombreras y guanteletes de Sculk", B, P, 700, "icons/armor_sculk_arm");
        reg("armor_sculk_leg", "Grebas de Sculk", "Grebas y botas de Sculk", G, P, 700, "icons/armor_sculk_leg");
        reg("armor_cyber_neon_head", "Casco de Neón Cyber", "Casco de armadura de Neón Cyber", H, P, 700, "icons/armor_cyber_neon_head");
        reg("armor_cyber_neon_chest", "Pechera de Neón Cyber", "Pechera de armadura de Neón Cyber", T, P, 700, "icons/armor_cyber_neon_chest");
        reg("armor_cyber_neon_arm", "Hombreras de Neón Cyber", "Hombreras y guanteletes de Neón Cyber", B, P, 700, "icons/armor_cyber_neon_arm");
        reg("armor_cyber_neon_leg", "Grebas de Neón Cyber", "Grebas y botas de Neón Cyber", G, P, 700, "icons/armor_cyber_neon_leg");
        reg("armor_ninja_head", "Casco de Ninja", "Casco de armadura de Ninja", H, P, 700, "icons/armor_ninja_head");
        reg("armor_ninja_chest", "Pechera de Ninja", "Pechera de armadura de Ninja", T, P, 700, "icons/armor_ninja_chest");
        reg("armor_ninja_arm", "Hombreras de Ninja", "Hombreras y guanteletes de Ninja", B, P, 700, "icons/armor_ninja_arm");
        reg("armor_ninja_leg", "Grebas de Ninja", "Grebas y botas de Ninja", G, P, 700, "icons/armor_ninja_leg");
        reg("armor_blood_moon_head", "Casco de Luna de Sangre", "Casco de armadura de Luna de Sangre", H, L, 1200, "icons/armor_blood_moon_head");
        reg("armor_blood_moon_chest", "Pechera de Luna de Sangre", "Pechera de armadura de Luna de Sangre", T, L, 1200, "icons/armor_blood_moon_chest");
        reg("armor_blood_moon_arm", "Hombreras de Luna de Sangre", "Hombreras y guanteletes de Luna de Sangre", B, L, 1200, "icons/armor_blood_moon_arm");
        reg("armor_blood_moon_leg", "Grebas de Luna de Sangre", "Grebas y botas de Luna de Sangre", G, L, 1200, "icons/armor_blood_moon_leg");
        reg("armor_thunder_head", "Casco de Trueno", "Casco de armadura de Trueno", H, L, 1200, "icons/armor_thunder_head");
        reg("armor_thunder_chest", "Pechera de Trueno", "Pechera de armadura de Trueno", T, L, 1200, "icons/armor_thunder_chest");
        reg("armor_thunder_arm", "Hombreras de Trueno", "Hombreras y guanteletes de Trueno", B, L, 1200, "icons/armor_thunder_arm");
        reg("armor_thunder_leg", "Grebas de Trueno", "Grebas y botas de Trueno", G, L, 1200, "icons/armor_thunder_leg");
        reg("armor_netherite_lord_head", "Casco de Señor de Netherite", "Casco de armadura de Señor de Netherite", H, L, 1200, "icons/armor_netherite_lord_head");
        reg("armor_netherite_lord_chest", "Pechera de Señor de Netherite", "Pechera de armadura de Señor de Netherite", T, L, 1200, "icons/armor_netherite_lord_chest");
        reg("armor_netherite_lord_arm", "Hombreras de Señor de Netherite", "Hombreras y guanteletes de Señor de Netherite", B, L, 1200, "icons/armor_netherite_lord_arm");
        reg("armor_netherite_lord_leg", "Grebas de Señor de Netherite", "Grebas y botas de Señor de Netherite", G, L, 1200, "icons/armor_netherite_lord_leg");
        reg("armor_ice_dragon_head", "Casco de Dragón de Hielo", "Casco de armadura de Dragón de Hielo", H, Y, 3000, "icons/armor_ice_dragon_head");
        reg("armor_ice_dragon_chest", "Pechera de Dragón de Hielo", "Pechera de armadura de Dragón de Hielo", T, Y, 3000, "icons/armor_ice_dragon_chest");
        reg("armor_ice_dragon_arm", "Hombreras de Dragón de Hielo", "Hombreras y guanteletes de Dragón de Hielo", B, Y, 3000, "icons/armor_ice_dragon_arm");
        reg("armor_ice_dragon_leg", "Grebas de Dragón de Hielo", "Grebas y botas de Dragón de Hielo", G, Y, 3000, "icons/armor_ice_dragon_leg");
        reg("armor_soul_reaper_head", "Casco de Segador de Almas", "Casco de armadura de Segador de Almas", H, Y, 3000, "icons/armor_soul_reaper_head");
        reg("armor_soul_reaper_chest", "Pechera de Segador de Almas", "Pechera de armadura de Segador de Almas", T, Y, 3000, "icons/armor_soul_reaper_chest");
        reg("armor_soul_reaper_arm", "Hombreras de Segador de Almas", "Hombreras y guanteletes de Segador de Almas", B, Y, 3000, "icons/armor_soul_reaper_arm");
        reg("armor_soul_reaper_leg", "Grebas de Segador de Almas", "Grebas y botas de Segador de Almas", G, Y, 3000, "icons/armor_soul_reaper_leg");
        reg("armor_golden_pharaoh_head", "Casco de Faraón Dorado", "Casco de armadura de Faraón Dorado", H, Y, 3000, "icons/armor_golden_pharaoh_head");
        reg("armor_golden_pharaoh_chest", "Pechera de Faraón Dorado", "Pechera de armadura de Faraón Dorado", T, Y, 3000, "icons/armor_golden_pharaoh_chest");
        reg("armor_golden_pharaoh_arm", "Hombreras de Faraón Dorado", "Hombreras y guanteletes de Faraón Dorado", B, Y, 3000, "icons/armor_golden_pharaoh_arm");
        reg("armor_golden_pharaoh_leg", "Grebas de Faraón Dorado", "Grebas y botas de Faraón Dorado", G, Y, 3000, "icons/armor_golden_pharaoh_leg");
        reg("armor_celestial_divine_head", "Casco de Celestial Divina", "Casco de armadura de Celestial Divina", H, D, 6000, "icons/armor_celestial_divine_head");
        reg("armor_celestial_divine_chest", "Pechera de Celestial Divina", "Pechera de armadura de Celestial Divina", T, D, 6000, "icons/armor_celestial_divine_chest");
        reg("armor_celestial_divine_arm", "Hombreras de Celestial Divina", "Hombreras y guanteletes de Celestial Divina", B, D, 6000, "icons/armor_celestial_divine_arm");
        reg("armor_celestial_divine_leg", "Grebas de Celestial Divina", "Grebas y botas de Celestial Divina", G, D, 6000, "icons/armor_celestial_divine_leg");
        reg("armor_dragon_god_divine_head", "Casco de Dios Dragón Divino", "Casco de armadura de Dios Dragón Divino", H, D, 6000, "icons/armor_dragon_god_divine_head");
        reg("armor_dragon_god_divine_chest", "Pechera de Dios Dragón Divino", "Pechera de armadura de Dios Dragón Divino", T, D, 6000, "icons/armor_dragon_god_divine_chest");
        reg("armor_dragon_god_divine_arm", "Hombreras de Dios Dragón Divino", "Hombreras y guanteletes de Dios Dragón Divino", B, D, 6000, "icons/armor_dragon_god_divine_arm");
        reg("armor_dragon_god_divine_leg", "Grebas de Dios Dragón Divino", "Grebas y botas de Dios Dragón Divino", G, D, 6000, "icons/armor_dragon_god_divine_leg");
        reg("emote_backflip", "Mortal Atrás", "Da una voltereta hacia atrás", E, C, 150, "icons/emote_backflip");
        reg("emote_robot", "Robot", "Baila como un robot", E, C, 150, "icons/emote_robot");
        reg("emote_sit", "Sentarse", "Siéntate a descansar", E, C, 150, "icons/emote_sit");
        reg("emote_point", "Señalar", "Señala hacia adelante", E, C, 150, "icons/emote_point");
        reg("emote_think", "Pensar", "Mano en la barbilla, pensando", E, C, 150, "icons/emote_think");
        reg("emote_cry", "Llorar", "Llora con las manos en la cara", E, C, 150, "icons/emote_cry");
        reg("emote_laugh", "Reír", "Ríete a carcajadas", E, C, 150, "icons/emote_laugh");
        reg("emote_sleep", "Dormir", "Cabecea del sueño", E, R, 350, "icons/emote_sleep");
        reg("emote_push_ups", "Lagartijas", "Haz ejercicio", E, R, 350, "icons/emote_push_ups");
        reg("emote_karate", "Karate", "Golpes de karate", E, R, 350, "icons/emote_karate");
        reg("emote_guitar", "Guitarra", "Toca una guitarra invisible", E, R, 350, "icons/emote_guitar");
        reg("emote_hula", "Hula", "Mueve la cadera como hula", E, R, 350, "icons/emote_hula");
        reg("emote_swim", "Nadar", "Nada en el aire", E, P, 700, "icons/emote_swim");
        reg("emote_boxing", "Boxeo", "Golpes de boxeador", E, P, 700, "icons/emote_boxing");
        reg("emote_drum", "Tambores", "Toca tambores invisibles", E, P, 700, "icons/emote_drum");
        reg("emote_victory", "Victoria", "Puño arriba de campeón", E, P, 700, "icons/emote_victory");
        reg("emote_helicopter", "Helicóptero", "Gira los brazos como hélice", E, L, 1200, "icons/emote_helicopter");
        reg("emote_worm", "Gusano", "Ondula como gusano", E, L, 1200, "icons/emote_worm");
        reg("emote_dragon_fly", "Vuelo de Dragón", "Aletea y flota como un dragón", E, Y, 3000, "icons/emote_dragon_fly");
        reg("emote_divine_spin", "Giro Divino", "Gira y flota en el aire", E, D, 6000, "icons/emote_divine_spin");
        // ===== COLECCIÓN FÉNIX DIVINO =====
        reg("hat_phoenix_crown_divine", "Corona del Fénix Divino", "Corona dorada con llamas vivas y una cabeza de fénix", Z, D, 6000, "icons/hat_phoenix_crown_divine");
        reg("acc_phoenix_plume_divine", "Penacho de Fénix Divino", "Plumas de fuego y oro con brasas que suben", A, D, 6000, "icons/acc_phoenix_plume_divine");
        reg("pet_phoenix_divine", "Fénix Bebé Divino", "Un fénix de fuego con cola de plumas arcoíris", M, D, 6000, "icons/pet_phoenix_divine");
        reg("aura_phoenix_divine", "Aura del Fénix Divino", "Un círculo de llamas y un fénix que vuela a tu alrededor", U, D, 6000, "icons/aura_phoenix_divine");
        reg("spell_phoenix_rebirth_divine", "Renacer del Fénix", "Un sol con alas de fuego sobre tu cabeza que suelta brasas", S, D, 6000, "icons/spell_phoenix_rebirth_divine");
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
