package com.joad.client.render;
/** Exclusive ownership of cape and glider back surfaces. */
public final class BackRenderPolicy {
    private BackRenderPolicy() {}
    public static boolean replaceVanillaCape(boolean managed, boolean cape) { return managed && cape; }
    public static boolean replaceVanillaWings(boolean managed, boolean cape, boolean glider) { return managed && cape && glider; }
    public static boolean drawCosmeticWings(boolean cape, boolean glider) { return !glider; }
    public static float capeAngle(float move) { return 6 + Math.max(0, Math.min(1, move)) * 40; }
}
