package com.joad.client.render;

/** v3.6: variantes de color de los cosméticos, hechas cambiando el tono de cada vértice. */
public final class Variants {
    private Variants() {}

    /** Nombres para el menú (índice 0 = original). */
    public static final String[] NAMES = {"Original", "Rojo", "Azul", "Verde", "Morado", "Dorado", "Sombra"};
    private static final float[] HUES = {0F, 0.0F, 0.61F, 0.36F, 0.78F, 0.12F, 0F};

    public static int count() { return NAMES.length; }

    public static String name(int v) { int i = v >= 0 && v < NAMES.length ? v : 0; return com.joad.cosmetics.Tr.of("variant.joad." + i, NAMES[i]); }

    /** Color ARGB con la variante aplicada. */
    public static int apply(int argb, int v) {
        if (v <= 0 || v >= NAMES.length) return argb;
        int a = argb & 0xFF000000;
        float r = ((argb >> 16) & 255) / 255F, g = ((argb >> 8) & 255) / 255F, b = (argb & 255) / 255F;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        float val = max, sat = max <= 0 ? 0 : (max - min) / max;
        if (v == 6) { // Sombra: oscuro y casi sin color, con un toque morado
            int rgb = com.joad.cosmetics.CosmeticRarity.hsv(0.75F, Math.min(sat, 0.35F), val * 0.45F);
            return a | rgb;
        }
        float hue = HUES[v];
        if (sat < 0.15F) {
            // blancos y grises (o texturas con vértice blanco): se tiñen un poco hacia el color
            int target = com.joad.cosmetics.CosmeticRarity.hsv(hue, 0.75F, val);
            return a | com.joad.cosmetics.CosmeticRarity.lerp(argb & 0xFFFFFF, target, 0.45F);
        }
        return a | com.joad.cosmetics.CosmeticRarity.hsv(hue, sat, val);
    }
}
