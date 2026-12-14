package com.joad.client.render;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Punto único que decide qué modelo 3D dibuja cada cosmético.
 * Antes cada parte del render preguntaba a todas las clases de modelos (UniqueModels, ExtraModels, V24/V25...)
 * en cada fotograma; ahora se decide una vez por id y se recuerda. El orden de prioridad es el mismo de antes.
 */
public final class CosmeticModels {
    private CosmeticModels() {}

    /** Modelo de espalda: pieza a dibujar, desplazamiento vertical y escala. */
    public record Back(Models.Part part, float y, float scale) {}

    /** Accesorios antiguos que se dibujan con cubos fijos dentro de JoadCosmeticsLayer. */
    static final Set<String> LEGACY_HEAD = Set.of("acc_cat_headset", "acc_crown", "acc_top_hat", "acc_demon_horns", "acc_fox_ears", "acc_wizard_hat");
    /** Auras antiguas con texturas propias dentro de JoadCosmeticsLayer. */
    static final Set<String> LEGACY_AURA = Set.of("aura_halo", "aura_aurora", "aura_rune_circle", "aura_crystals", "aura_stars", "aura_hearts", "aura_rings", "aura_frost", "aura_inferno", "aura_divine");

    private static final Map<String, Optional<Models.Part>> PETS = new ConcurrentHashMap<>();
    private static final Map<String, Optional<Models.Part>> HEADS = new ConcurrentHashMap<>();
    private static final Map<String, Optional<Models.Part>> AURAS = new ConcurrentHashMap<>();
    private static final Map<String, Optional<Back>> WINGS = new ConcurrentHashMap<>();

    public static Models.Part pet(String id) {
        return PETS.computeIfAbsent(id, k -> {
            if (UniqueModels.isPet(k)) return Optional.of((m, vc, glow, l, x) -> UniqueModels.pet(k, m, vc, glow, l, x));
            ArmorData.E[] es = ArmorData.get(k);
            if (es != null) return Optional.of((m, vc, glow, l, x) -> ArmorData.draw(es, m, vc, glow, l, x.t()));
            if (ExtraPets.has(k)) return Optional.of((m, vc, glow, l, x) -> ExtraPets.draw(k, m, vc, glow, l, x));
            return Optional.empty();
        }).orElse(null);
    }

    /** Sombreros y accesorios 3D; null si es un accesorio antiguo o no tiene modelo. */
    public static Models.Part head(String id) {
        return HEADS.computeIfAbsent(id, k -> {
            if (UniqueModels.isHead(k)) return Optional.of((m, vc, glow, l, x) -> UniqueModels.head(k, m, vc, glow, l, x));
            if (Models.isProceduralAccessory(k)) return Optional.of((m, vc, glow, l, x) -> Models.accessory(k, m, vc, glow, l, x));
            return Optional.empty();
        }).orElse(null);
    }

    /** Auras 3D; null si es un aura antigua con textura. */
    public static Models.Part aura(String id) {
        return AURAS.computeIfAbsent(id, k -> {
            if (UniqueModels.isAura(k)) return Optional.of((m, vc, glow, l, x) -> UniqueModels.aura(k, m, vc, glow, l, x));
            if (ExtraModels.isAura(k)) return Optional.of((m, vc, glow, l, x) -> ExtraModels.aura(k, m, vc, glow, l, x));
            return Optional.empty();
        }).orElse(null);
    }

    /** Alas 3D; null si son alas de textura plana. */
    public static Back wings(String id) {
        return WINGS.computeIfAbsent(id, k -> {
            if (UniqueModels.isWing(k)) return Optional.of(new Back((m, vc, glow, l, x) -> UniqueModels.wings(k, m, vc, glow, l, x), 0.0F, 1.0F));
            if (SovereignSet.BACK_ID.equals(k)) return Optional.of(new Back(SovereignSet::back, 0.0F, 0.72F));
            if (Models.isProceduralWing(k)) return Optional.of(new Back((m, vc, glow, l, x) -> Models.wings(k, m, vc, glow, l, x), 3.0F, 1.0F));
            return Optional.empty();
        }).orElse(null);
    }

    public static boolean isLegacyHead(String id) { return LEGACY_HEAD.contains(id); }
    /** Sombreros de Blockbench con textura propia (TexturedHats). */
    public static boolean isTexturedHead(String id) { return TexturedHats.has(id); }

    public static boolean isLegacyAura(String id) { return LEGACY_AURA.contains(id); }
}
