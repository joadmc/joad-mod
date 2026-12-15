package com.joad.client.fx;

import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticRarity;
import com.joad.cosmetics.CosmeticsRegistry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleTypes;

/**
 * Firma de partículas propia de cada Divino y Exclusivo: qué suelta en reposo, qué deja al planear (plumas,
 * brasas, polvo de estrellas…), qué chispas salen al correr y qué estalla al saltar o al equiparlo.
 * Solo usa partículas vanilla sin parámetros, que existen igual en Minecraft 1.21 a 1.21.11.
 */
public final class DivineFx {
    private DivineFx() {}

    /** idle: ambiente · glide: estela al planear · run: chispas al correr · burst: salto/equipar. */
    public record Sig(SimpleParticleType idle, SimpleParticleType glide, SimpleParticleType run, SimpleParticleType burst) {}

    private static final Sig PHOENIX = new Sig(ParticleTypes.SMALL_FLAME, ParticleTypes.FLAME, ParticleTypes.LAVA, ParticleTypes.FLAME);
    private static final Sig ANGEL = new Sig(ParticleTypes.END_ROD, ParticleTypes.WHITE_ASH, ParticleTypes.WAX_ON, ParticleTypes.END_ROD);
    private static final Sig DRAGON = new Sig(ParticleTypes.SMALL_FLAME, ParticleTypes.FLAME, ParticleTypes.CRIT, ParticleTypes.FLAME);
    private static final Sig VOID = new Sig(ParticleTypes.REVERSE_PORTAL, ParticleTypes.PORTAL, ParticleTypes.REVERSE_PORTAL, ParticleTypes.PORTAL);
    private static final Sig ARCANE = new Sig(ParticleTypes.ENCHANT, ParticleTypes.WITCH, ParticleTypes.WITCH, ParticleTypes.ENCHANT);
    private static final Sig STORM = new Sig(ParticleTypes.ELECTRIC_SPARK, ParticleTypes.CLOUD, ParticleTypes.ELECTRIC_SPARK, ParticleTypes.ELECTRIC_SPARK);
    private static final Sig COSMOS = new Sig(ParticleTypes.END_ROD, ParticleTypes.FIREWORK, ParticleTypes.FIREWORK, ParticleTypes.END_ROD);
    private static final Sig SUN = new Sig(ParticleTypes.WAX_ON, ParticleTypes.FLAME, ParticleTypes.WAX_ON, ParticleTypes.FLAME);
    private static final Sig GOLD = new Sig(ParticleTypes.WAX_ON, ParticleTypes.WAX_ON, ParticleTypes.SCRAPE, ParticleTypes.WAX_ON);
    private static final Sig RAINBOW = new Sig(ParticleTypes.GLOW, ParticleTypes.TOTEM_OF_UNDYING, ParticleTypes.GLOW, ParticleTypes.TOTEM_OF_UNDYING);

    /** True para Divinos y Exclusivos. */
    public static boolean has(String id) {
        CosmeticItem it = CosmeticsRegistry.getItem(id);
        return it != null && (it.getRarity() == CosmeticRarity.DIVINE || it.getRarity() == CosmeticRarity.UNIQUE);
    }

    /** Firma por el tema del nombre; null si no es Divino ni Exclusivo. */
    public static Sig of(String id) {
        if (!has(id)) return null;
        String s = id.toLowerCase(java.util.Locale.ROOT);
        if (s.contains("phoenix")) return PHOENIX;
        if (s.contains("void") || s.contains("black_hole") || s.contains("blackhole")) return VOID;
        if (s.contains("arcane")) return ARCANE;
        if (s.contains("storm") || s.contains("thunder") || s.contains("tempest")) return STORM;
        if (s.contains("seraph") || s.contains("angel") || s.contains("holy") || s.contains("heaven") || s.contains("feather")
            || s.contains("halo") || s.contains("archangel") || s.contains("judgment") || s.contains("eternal_light")) return ANGEL;
        if (s.contains("galaxy") || s.contains("cosmic") || s.contains("cosmos") || s.contains("nebula") || s.contains("star")
            || s.contains("planet") || s.contains("supernova") || s.contains("infinity")) return COSMOS;
        if (s.contains("solar") || s.contains("sun")) return SUN;
        if (s.contains("dragon")) return DRAGON;
        if (s.contains("coin") || s.contains("joad_king") || s.contains("legend") || s.contains("champion") || s.contains("trophy")
            || s.contains("diamond") || s.contains("emperor")) return GOLD;
        return RAINBOW;
    }

    public static ParticleOptions idle(String id) {
        Sig g = of(id);
        return g == null ? null : g.idle();
    }
}
