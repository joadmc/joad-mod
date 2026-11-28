package com.joad.client.cosmetics;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

import java.util.*;

public class CosmeticsRegistry {
    private static final Map<String, CosmeticItem> ITEMS_BY_ID = new LinkedHashMap<>();
    private static final Map<CosmeticCategory, List<CosmeticItem>> ITEMS_BY_CATEGORY = new EnumMap<>(CosmeticCategory.class);

    static {
        for (CosmeticCategory cat : CosmeticCategory.values()) {
            ITEMS_BY_CATEGORY.put(cat, new ArrayList<>());
        }

        // ================= WINGS (Alas 3D) =================
        register(new CosmeticItem("wings_angel", "Alas Celestiales 3D",
            "Alas sagradas de luz con suave aleteo procedural",
            CosmeticCategory.WINGS, CosmeticRarity.COMMON, 0, "🪽",
            ParticleTypes.END_ROD, ParticleTypes.END_ROD));

        register(new CosmeticItem("wings_demon", "Alas Infernales 3D",
            "Alas igneas de fuego y cenizas vivas del Nether",
            CosmeticCategory.WINGS, CosmeticRarity.RARE, 300, "🔥",
            ParticleTypes.FLAME, ParticleTypes.FLAME));

        register(new CosmeticItem("wings_void", "Alas del Vacio 3D",
            "Alas cosmicas imbuidas con la energia del End",
            CosmeticCategory.WINGS, CosmeticRarity.EPIC, 500, "🌌",
            ParticleTypes.PORTAL, ParticleTypes.PORTAL));

        register(new CosmeticItem("wings_fairy", "Alas de Hada 3D",
            "Alas relucientes con destellos de sakura y naturaleza",
            CosmeticCategory.WINGS, CosmeticRarity.RARE, 400, "🌸",
            ParticleTypes.CHERRY_LEAVES, ParticleTypes.HEART));

        register(new CosmeticItem("wings_cyber", "Alas Ciberneticas 3D",
            "Alas de plasma con chispas de alto voltaje y tecnologia",
            CosmeticCategory.WINGS, CosmeticRarity.LEGENDARY, 800, "⚡",
            ParticleTypes.ELECTRIC_SPARK, ParticleTypes.SOUL_FIRE_FLAME));

        // ================= ACCESSORIES (Ropa y Accesorios 3D) =================
        register(new CosmeticItem("headset_gamer", "Auriculares Gamer RGB",
            "Auriculares estereo 3D con luces dinamicas en las orejas",
            CosmeticCategory.ACCESSORIES, CosmeticRarity.COMMON, 0, "🎧",
            ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.FLAME));

        register(new CosmeticItem("royal_crown", "Corona Real Dorada",
            "Corona de oro flotante con gemas y destellos de totem",
            CosmeticCategory.ACCESSORIES, CosmeticRarity.EPIC, 500, "👑",
            ParticleTypes.TOTEM_OF_UNDYING, ParticleTypes.TOTEM_OF_UNDYING));

        register(new CosmeticItem("wizard_hat", "Sombrero Arcano",
            "Gorro de hechicero con runas y magia de bruja flotante",
            CosmeticCategory.ACCESSORIES, CosmeticRarity.RARE, 350, "🧙",
            ParticleTypes.WITCH, ParticleTypes.WITCH));

        register(new CosmeticItem("divine_halo", "Halo Angelical",
            "Aro de luz pura giratorio que levita sobre la cabeza",
            CosmeticCategory.ACCESSORIES, CosmeticRarity.LEGENDARY, 700, "😇",
            ParticleTypes.END_ROD, ParticleTypes.END_ROD));

        // ================= SPELLS (Hechizos Magicos 3D) =================
        register(new CosmeticItem("spell_elemental_orbs", "Orbes Elementales",
            "3 orbes magicos (Fuego, Hielo y Rayo) orbitando tu cuerpo",
            CosmeticCategory.SPELLS, CosmeticRarity.COMMON, 0, "🔮",
            ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME));

        register(new CosmeticItem("spell_arcane_circle", "Circulo Runico Arcano",
            "Circulo magico de invocacion giratorio bajo tus pies",
            CosmeticCategory.SPELLS, CosmeticRarity.EPIC, 400, "🌀",
            ParticleTypes.ENCHANT, ParticleTypes.ENCHANT));

        register(new CosmeticItem("spell_celestial_shield", "Escudo Celestial",
            "Barrera orbital sagrada con destellos protectores",
            CosmeticCategory.SPELLS, CosmeticRarity.EPIC, 600, "🛡️",
            ParticleTypes.TOTEM_OF_UNDYING, ParticleTypes.END_ROD));

        register(new CosmeticItem("spell_dragon_breath", "Aliento de Dragon",
            "Manto magico de esencia purpura ancestral de dragon",
            CosmeticCategory.SPELLS, CosmeticRarity.LEGENDARY, 850, "🐲",
            ParticleTypes.DRAGON_BREATH, ParticleTypes.DRAGON_BREATH));

        register(new CosmeticItem("spell_soul_vortex", "Vortice de Almas",
            "Torbellino espectral ascendente de fuego azul eterno",
            CosmeticCategory.SPELLS, CosmeticRarity.LEGENDARY, 1000, "👻",
            ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.SOUL_FIRE_FLAME));

        // ================= AURAS =================
        register(new CosmeticItem("aura_celestial", "Aura Celestial",
            "Doble helice giratoria de luz estelar",
            CosmeticCategory.AURAS, CosmeticRarity.COMMON, 0, "✨",
            ParticleTypes.END_ROD, ParticleTypes.END_ROD));

        register(new CosmeticItem("aura_flame", "Fuego Infernal",
            "Espiral ascendente de fuego vivo",
            CosmeticCategory.AURAS, CosmeticRarity.RARE, 250, "🔥",
            ParticleTypes.FLAME, ParticleTypes.FLAME));

        register(new CosmeticItem("aura_soul_flame", "Fuego de Almas",
            "Fuego espectral azul purificador",
            CosmeticCategory.AURAS, CosmeticRarity.RARE, 300, "❄️",
            ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.SOUL_FIRE_FLAME));

        register(new CosmeticItem("aura_portal", "Ender Mistico",
            "Particulas oscuras del vacio dimensional",
            CosmeticCategory.AURAS, CosmeticRarity.EPIC, 400, "🌌",
            ParticleTypes.PORTAL, ParticleTypes.PORTAL));

        register(new CosmeticItem("aura_heart", "Amor Radiante",
            "Corazones flotantes llenos de vitalidad",
            CosmeticCategory.AURAS, CosmeticRarity.COMMON, 200, "💖",
            ParticleTypes.HEART, ParticleTypes.HEART));

        register(new CosmeticItem("aura_spark", "Sobrecarga Electrica",
            "Chispas y descargas de estatica constante",
            CosmeticCategory.AURAS, CosmeticRarity.RARE, 350, "⚡",
            ParticleTypes.ELECTRIC_SPARK, ParticleTypes.ELECTRIC_SPARK));

        // ================= TRAILS =================
        register(new CosmeticItem("trail_stars", "Estela de Estrellas",
            "Rastro estelar en cada uno de tus pasos",
            CosmeticCategory.TRAILS, CosmeticRarity.COMMON, 0, "✨",
            ParticleTypes.END_ROD, ParticleTypes.END_ROD));

        register(new CosmeticItem("trail_flame", "Pisadas de Fuego",
            "Huellas incandescentes de fuego al caminar",
            CosmeticCategory.TRAILS, CosmeticRarity.COMMON, 200, "🔥",
            ParticleTypes.FLAME, ParticleTypes.FLAME));

        register(new CosmeticItem("trail_soul_flame", "Pisadas de Almas",
            "Rastro azul de fuego espectral en el suelo",
            CosmeticCategory.TRAILS, CosmeticRarity.RARE, 250, "❄️",
            ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.SOUL_FIRE_FLAME));

        register(new CosmeticItem("trail_sakura", "Petalos de Sakura",
            "Rastro primaveral de petalos de cerezo flotando",
            CosmeticCategory.TRAILS, CosmeticRarity.RARE, 300, "🌸",
            ParticleTypes.CHERRY_LEAVES, ParticleTypes.CHERRY_LEAVES));

        register(new CosmeticItem("trail_portal", "Rastro Dimensional",
            "Grietas del vacio y del portal a tus pies",
            CosmeticCategory.TRAILS, CosmeticRarity.EPIC, 400, "🌌",
            ParticleTypes.PORTAL, ParticleTypes.PORTAL));
    }

    private static void register(CosmeticItem item) {
        ITEMS_BY_ID.put(item.getId(), item);
        ITEMS_BY_CATEGORY.get(item.getCategory()).add(item);
    }

    public static CosmeticItem getItem(String id) {
        return ITEMS_BY_ID.get(id);
    }

    public static List<CosmeticItem> getCategoryItems(CosmeticCategory category) {
        return ITEMS_BY_CATEGORY.getOrDefault(category, Collections.emptyList());
    }

    public static Collection<CosmeticItem> getAllItems() {
        return ITEMS_BY_ID.values();
    }
}
