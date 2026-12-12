package com.joad.client.render;
/** Exclusive ownership of cape and glider back surfaces. */
public final class BackRenderPolicy {
    private BackRenderPolicy() {}
    public static boolean replaceVanillaCape(boolean local, boolean cape) { return local && cape; }
    public static boolean replaceVanillaWings(boolean local, boolean cape, boolean glider) { return local && cape && glider; }
    public static boolean drawCosmeticWings(boolean cape, boolean glider) { return !glider; }
    public static float capeAngle(float move) { return 6 + Math.max(0, Math.min(1, move)) * 40; }
}
