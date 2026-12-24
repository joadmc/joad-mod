package com.joad.client.render;

import com.joad.cosmetics.CosmeticCategory;

/**
 * v3.6: reglas de ranuras. Qué cosméticos chocan entre sí, cuáles tapa la armadura de verdad
 * y qué capa de la skin se esconde debajo de un cosmético para que no asome.
 */
public final class SlotRules {
    private SlotRules() {}

    /** Ranuras del cuerpo que cubre la armadura de Minecraft. */
    public enum ArmorSlot { HEAD, CHEST, LEGS, FEET }

    /** Categoría que no se puede llevar junto con esta (misma parte del cuerpo), o null. */
    public static CosmeticCategory clashOf(CosmeticCategory c) {
        if (c == null) return null;
        return switch (c) {
            case HATS -> CosmeticCategory.HELMETS;
            case HELMETS -> CosmeticCategory.HATS;
            default -> null;
        };
    }

    /** Ranura de armadura que tapa a esta categoría, o null si la armadura no la tapa. */
    public static ArmorSlot coveredBy(CosmeticCategory c) {
        if (c == null) return null;
        return switch (c) {
            case HELMETS, HATS -> ArmorSlot.HEAD;
            case CHESTPLATES, ARM_ARMOR -> ArmorSlot.CHEST;
            case LEG_ARMOR -> ArmorSlot.LEGS;
            default -> null;
        };
    }

    /** ¿Se dibuja este cosmético con esa armadura puesta? (head/chest/legs/feet = hay armadura en esa ranura) */
    public static boolean visible(CosmeticCategory c, boolean enabled, boolean head, boolean chest, boolean legs, boolean feet) {
        if (!enabled) return true;
        ArmorSlot s = coveredBy(c);
        if (s == null) return true;
        return switch (s) {
            case HEAD -> !head;
            case CHEST -> !chest;
            case LEGS -> !legs && !feet;
            case FEET -> !feet;
        };
    }

    /** Capas de la skin a esconder: [sombrero, chaqueta, mangas, pantalón]. */
    public static boolean[] hiddenSkinLayers(boolean helmetOrHat, boolean chestplate, boolean arms, boolean legs) {
        return new boolean[]{helmetOrHat, chestplate, arms, legs};
    }
}
