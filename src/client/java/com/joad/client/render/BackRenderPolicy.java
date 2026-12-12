package com.joad.client.render;
/** Exclusive ownership of cape and glider back surfaces. */
public final class BackRenderPolicy {
    private BackRenderPolicy() {}
    public static boolean replaceVanillaCape(boolean managed, boolean cape) { return managed && cape; }
    public static boolean replaceVanillaWings(boolean managed, boolean cape, boolean glider) { return managed && cape && glider; }
    public static boolean drawCosmeticWings(boolean cape, boolean glider) { return !glider; }
    /** Profundidad (px) de la raíz de las alas: detrás de la armadura y por fuera de la capa, sin atravesarlas. */
    public static float wingDepth(boolean cape, boolean chestArmor) {
        if (cape) return 5.4F;
        return chestArmor ? 3.1F : 2.4F;
    }
    public static float capeAngle(float move) { return 6 + Math.max(0, Math.min(1, move)) * 40; }
}
