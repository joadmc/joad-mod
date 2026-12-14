package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

import static com.joad.client.render.Models.*;

/**
 * Cosméticos v2.0: alas de plumas, de dragón y de mariposa, capas nuevas, sombreros,
 * accesorios, hechizos y auras (todo con cubos 3D, nunca partículas).
 */
public final class ExtraModels {
    private ExtraModels() {}

    private static int o(int rgb) { return 0xFF000000 | (rgb & 0xFFFFFF); }

    private static int rainbow(float t, float off, float s) { return hsv(t * 0.008F + off, s, 1.0F); }

    // ======================================================================= ALAS
    public static boolean isWing(String id) {
        if (V24Models.isWing(id) || V25Models.isWing(id)) return true;
        return switch (id) {
            case "wings_dragon_ender", "wings_dragon_frost", "wings_dragon_divine", "wings_bat",
                 "wings_raven", "wings_peacock", "wings_owl", "wings_seraph", "wings_archangel",
                 "wings_monarch", "wings_sakura", "wings_aurora", "wings_cosmic" -> true;
            default -> false;
        };
    }

    public static void wingCenter(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        if (V24Models.isWing(id)) { V24Models.wingCenter(id, m, vc, glow, l, c); return; }
        if (V25Models.isWing(id)) { V25Models.wingCenter(id, m, vc, glow, l, c); return; }
        float t = c.t();
        switch (id) {
            case "wings_dragon_ender", "wings_dragon_frost", "wings_dragon_divine", "wings_bat" -> {
                int sc = switch (id) {
                    case "wings_dragon_ender" -> 0x1A1420;
                    case "wings_dragon_frost" -> 0x7FC8EE;
                    case "wings_dragon_divine" -> 0xF2D27A;
                    default -> 0x3A2A24;
                };
                if (!glow) {
                    bx(m, vc, -1.8F, -1.0F, 0.2F, 1.8F, 5.0F, 1.6F, o(sc), l);
                    for (int k = 0; k < 4; k++) {
                        float y = -0.6F + k * 1.6F;
                        bx(m, vc, -0.5F, y, 1.6F, 0.5F, y + 0.9F, 2.4F, o(lerpRgb(sc, 0xFFFFFF, 0.35F)), l);
                    }
                } else if (!id.equals("wings_bat")) {
                    int g = id.equals("wings_dragon_divine") ? rainbow(t, 0, 0.5F) : id.equals("wings_dragon_frost") ? 0xBFF4FF : 0xD45CFF;
                    bx(m, vc, -0.8F, 0.0F, 1.62F, 0.8F, 4.0F, 1.75F, a(g, 0.5F + 0.4F * pulse(t, 0.2F, 0)), l);
                }
            }
            case "wings_seraph", "wings_archangel" -> {
                if (!glow) bx(m, vc, -1.6F, -0.6F, 0.2F, 1.6F, 3.4F, 1.4F, o(0xF4E6B0), l);
                else {
                    m.pushPose();
                    m.translate(0.0F, 1.4F, 1.9F);
                    m.mulPose(Axis.ZP.rotationDegrees(t * 2.0F));
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    ring(m, vc, 1.2F, 1.8F, a(0xFFF0A0, 0.9F), l);
                    m.popPose();
                }
            }
            case "wings_monarch", "wings_sakura", "wings_aurora", "wings_cosmic" -> {
                if (!glow) {
                    bx(m, vc, -0.7F, -1.6F, 0.2F, 0.7F, 6.0F, 1.4F, o(0x1A1418), l);
                    beam3(m, vc, -0.3F, -1.6F, 0.8F, -1.6F, -4.2F, 0.6F, 0.12F, o(0x1A1418), l);
                    beam3(m, vc, 0.3F, -1.6F, 0.8F, 1.6F, -4.2F, 0.6F, 0.12F, o(0x1A1418), l);
                } else {
                    int g = id.equals("wings_cosmic") ? rainbow(t, 0, 0.6F) : 0xFFF4C0;
                    cube(m, vc, -1.6F, -4.2F, 0.6F, 0.3F, a(g, 0.9F), l);
                    cube(m, vc, 1.6F, -4.2F, 0.6F, 0.3F, a(g, 0.9F), l);
                }
            }
            default -> { }
        }
    }

    /** Dibuja UNA ala (el llamador ya aplicó el espejo para la otra). */
    public static void wing(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        if (V24Models.isWing(id)) { V24Models.wing(id, m, vc, glow, l, c); return; }
        if (V25Models.isWing(id)) { V25Models.wing(id, m, vc, glow, l, c); return; }
        float t = c.t();
        switch (id) {
            case "wings_dragon_ender" -> dragonWing(m, vc, glow, l, c, 0x1E1626, 0x2A0F3A, 0x6A1E8A, 0xE05CFF, false);
            case "wings_dragon_frost" -> dragonWing(m, vc, glow, l, c, 0xDDF2FF, 0x3A8CC8, 0x9FE0FF, 0xBFF6FF, false);
            case "wings_dragon_divine" -> dragonWing(m, vc, glow, l, c, 0xFFE59A, 0xFFF6DC, 0xF2C04A, rainbow(t, 0, 0.55F), true);
            case "wings_bat" -> dragonWing(m, vc, glow, l, c, 0x4A3A30, 0x2A1E1A, 0x3E2C26, 0xFF3A3A, false);
            case "wings_raven" -> featherWing(m, vc, glow, l, c, 0x141420, 0x1E2440, 0x3A4C8A, 0x7A9CFF, false);
            case "wings_peacock" -> featherWing(m, vc, glow, l, c, 0x0E6A5A, 0x1AA8A0, 0x2E6ADC, 0xFFD84A, false);
            case "wings_owl" -> featherWing(m, vc, glow, l, c, 0x8A6440, 0xC8A272, 0xF0E0C0, 0, false);
            case "wings_seraph" -> {
                featherWing(m, vc, glow, l, c, 0xFFFFFF, 0xFFF4D8, 0xFFD86A, 0xFFF0A0, true);
                m.pushPose();
                m.translate(0.0F, -2.0F, -0.8F);
                m.mulPose(Axis.ZP.rotationDegrees(-32.0F));
                m.scale(0.72F, 0.72F, 0.72F);
                featherWing(m, vc, glow, l, c, 0xFFFFFF, 0xFFF0C8, 0xFFC840, 0xFFF0A0, true);
                m.popPose();
                m.pushPose();
                m.translate(0.0F, 4.0F, -0.4F);
                m.mulPose(Axis.ZP.rotationDegrees(38.0F));
                m.scale(0.55F, 0.55F, 0.55F);
                featherWing(m, vc, glow, l, c, 0xFFFFFF, 0xFFF0C8, 0xFFC840, 0xFFF0A0, true);
                m.popPose();
            }
            case "wings_archangel" -> {
                int g = rainbow(t, 0.1F, 0.45F);
                featherWing(m, vc, glow, l, c, 0xFFE07A, 0xFFF6DC, 0xFFFFFF, g, true);
                m.pushPose();
                m.translate(0.0F, -1.0F, -0.7F);
                m.mulPose(Axis.ZP.rotationDegrees(-22.0F));
                m.scale(0.8F, 0.8F, 0.8F);
                featherWing(m, vc, glow, l, c, 0xF2C04A, 0xFFE59A, 0xFFFFFF, g, true);
                m.popPose();
            }
            case "wings_monarch" -> butterflyWing(m, vc, glow, l, c, 0xFF8A1A, 0xFFB43A, 0x140C08, 0xFFFFFF, false);
            case "wings_sakura" -> butterflyWing(m, vc, glow, l, c, 0xFFB4D2, 0xFFE4EE, 0xD45A8A, 0xFFF0F6, false);
            case "wings_aurora" -> {
                int a1 = lerpRgb(0x2EFFA0, 0x7A4CFF, pulse(t, 0.04F, 0));
                int a2 = lerpRgb(0x5AE6FF, 0xFF5AC8, pulse(t, 0.05F, 1.5F));
                butterflyWing(m, vc, glow, l, c, a1, a2, 0x0A1430, 0xFFFFFF, true);
            }
            case "wings_cosmic" -> butterflyWing(m, vc, glow, l, c, rainbow(t, 0, 0.7F), rainbow(t, 0.4F, 0.6F), 0x0A0618, 0xFFFFFF, true);
            default -> { }
        }
    }

    // punto a lo largo del brazo del ala (f = 0 raíz, 1 punta)
    private static final float[] AX = {0, 6, 12, 16.5F}, AY = {0, -6.5F, -11, -13};

    private static float armX(float f) { return arm(AX, f); }
    private static float armY(float f) { return arm(AY, f); }

    private static float arm(float[] v, float f) {
        float s = Mth.clamp(f, 0.0F, 1.0F) * (v.length - 1);
        int i = Math.min(v.length - 2, (int) s);
        return Mth.lerp(s - i, v[i], v[i + 1]);
    }

    /** Alas de plumas en capas (primarias, secundarias y coberteras). */
    static void featherWing(PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c, int base, int mid, int tip, int glowRgb, boolean divine) {
        float t = c.t();
        int n = 13;
        if (!glow) {
            for (int i = 0; i < 3; i++) beam(m, vc, AX[i], AY[i], AX[i + 1], AY[i + 1], 0.85F, o(base), l);
            for (int i = 1; i < 4; i++) cube(m, vc, AX[i], AY[i], 0, 0.95F, o(lerpRgb(base, mid, 0.4F)), l);
            // primarias y secundarias
            for (int k = 0; k < n; k++) {
                float f = 1.0F - k / (float) (n - 1);          // 1 = punta
                float px = armX(0.05F + f * 0.95F), py = armY(0.05F + f * 0.95F);
                float len = Mth.lerp(f, 8.0F, 13.5F) + Mth.sin(t * 0.08F + k) * 0.25F;
                float deg = Mth.lerp(f, 95.0F, 58.0F);
                int c1 = lerpRgb(base, mid, 0.3F + 0.4F * (1 - f));
                ray(m, vc, px, py, deg, 0.0F, len * 0.68F, 0.85F, 0.26F, o(c1), l);
                ray(m, vc, px, py, deg, len * 0.68F, len, 0.75F, 0.24F, o(tip), l);
                ray(m, vc, px, py, deg, 0.5F, len * 0.95F, 0.12F, 0.3F, o(lerpRgb(c1, 0xFFFFFF, 0.25F)), l);
            }
            // coberteras (más cortas, delante)
            m.pushPose();
            m.translate(0.0F, 0.0F, -0.42F);
            for (int k = 0; k < 10; k++) {
                float f = 1.0F - k / 9.0F;
                float px = armX(0.02F + f * 0.9F), py = armY(0.02F + f * 0.9F);
                float deg = Mth.lerp(f, 100.0F, 64.0F);
                ray(m, vc, px, py, deg, 0.0F, Mth.lerp(f, 4.5F, 6.5F), 0.95F, 0.24F, o(lerpRgb(base, mid, 0.15F)), l);
            }
            m.popPose();
        } else if (glowRgb != 0) {
            for (int k = 0; k < n; k += divine ? 1 : 3) {
                float f = 1.0F - k / (float) (n - 1);
                float px = armX(0.05F + f * 0.95F), py = armY(0.05F + f * 0.95F);
                float len = Mth.lerp(f, 8.0F, 13.5F);
                float deg = Mth.lerp(f, 95.0F, 58.0F);
                float al = 0.35F + 0.4F * pulse(t, 0.12F, k * 0.7F);
                ray(m, vc, px, py, deg, len * 0.8F, len + 0.6F, 0.95F, 0.3F, a(glowRgb, al), l);
            }
            float u = frac(t * 0.015F);
            cube(m, vc, armX(u), armY(u), 0, 0.9F, a(0xFFFFFF, 0.6F), l);
            if (divine) {
                for (int i = 0; i < 10; i++) {
                    float x = 3 + i * 2.1F;
                    float y = -4 + ((i * 7) % 15) + Mth.sin(t * 0.1F + i) * 1.4F;
                    float s = 0.12F + 0.28F * Math.max(0.0F, Mth.sin(t * 0.2F + i * 1.3F));
                    int sc = a(lerpRgb(0xFFFFFF, glowRgb, 0.4F), 0.95F);
                    bx(m, vc, x - s * 3, y - s * 0.4F, -s * 0.4F, x + s * 3, y + s * 0.4F, s * 0.4F, sc, l);
                    bx(m, vc, x - s * 0.4F, y - s * 3, -s * 0.4F, x + s * 0.4F, y + s * 3, s * 0.4F, sc, l);
                }
            }
        }
    }

    /** Alas de dragón: dedos de hueso, membrana entera con escamas y garras. */
    static void dragonWing(PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c, int bone, int mem, int mem2, int glowRgb, boolean divine) {
        float t = c.t();
        float j1x = 7, j1y = -6.5F, j2x = 15, j2y = -10;
        float wig = Mth.sin(t * 0.1F) * 0.8F;
        float[][] tips = {{27, -5 + wig}, {26.5F, 3 + wig}, {23, 10.5F + wig}, {16.5F, 15.5F + wig}};
        float bx0 = 1.5F, by0 = 10.5F;
        if (!glow) {
            beam(m, vc, 0, 0, j1x, j1y, 1.0F, o(bone), l);
            beam(m, vc, j1x, j1y, j2x, j2y, 0.85F, o(bone), l);
            cube(m, vc, j1x, j1y, 0, 1.35F, o(lerpRgb(bone, 0x000000, 0.2F)), l);
            cube(m, vc, j2x, j2y, 0, 1.45F, o(lerpRgb(bone, 0x000000, 0.2F)), l);
            // pulgar con garra
            beam(m, vc, j2x, j2y, j2x + 1.2F, j2y - 3.0F, 0.5F, o(bone), l);
            beam(m, vc, j2x + 1.2F, j2y - 3.0F, j2x + 0.4F, j2y - 4.6F, 0.32F, o(0x1A1418), l);
            // púas a lo largo del brazo
            for (int k = 1; k < 5; k++) {
                float f = k / 5.0F;
                float x = Mth.lerp(f, 0, j2x), y = Mth.lerp(f, 0, j2y) - 1.0F;
                beam(m, vc, x, y, x - 0.6F, y - 1.6F, 0.3F, o(lerpRgb(bone, 0xFFFFFF, 0.3F)), l);
            }
            for (float[] tp : tips) {
                float mx = (j2x + tp[0]) / 2, my = (j2y + tp[1]) / 2;
                beam(m, vc, j2x, j2y, mx, my, 0.55F, o(bone), l);
                beam(m, vc, mx, my, tp[0], tp[1], 0.42F, o(bone), l);
                cube(m, vc, mx, my, 0, 0.7F, o(lerpRgb(bone, 0x000000, 0.25F)), l);
                float dx = tp[0] - mx, dy = tp[1] - my, len = Mth.sqrt(dx * dx + dy * dy);
                beam(m, vc, tp[0], tp[1], tp[0] + dx / len * 1.8F, tp[1] + dy / len * 1.8F + 0.6F, 0.3F, o(0x1A1418), l);
            }
            // membrana entera con bordes curvos (dos tonos)
            for (int i = 0; i < tips.length; i++) {
                float[] p1 = tips[i];
                float[] p2 = i + 1 < tips.length ? tips[i + 1] : new float[]{bx0, by0};
                float ex = (p1[0] + p2[0]) / 2 * 0.86F + j2x * 0.14F;
                float ey = (p1[1] + p2[1]) / 2 * 0.86F + j2y * 0.14F;
                int col = o(i % 2 == 0 ? mem : lerpRgb(mem, mem2, 0.45F));
                tri(m, vc, j2x, j2y, p1[0], p1[1], ex, ey, p2[0], p2[1], col, l);
                // escamas
                for (int k = 1; k <= 3; k++) {
                    float f = k / 4.0F;
                    float sx = Mth.lerp(f, j2x, (p1[0] + p2[0]) / 2), sy = Mth.lerp(f, j2y, (p1[1] + p2[1]) / 2);
                    bx(m, vc, sx - 0.5F, sy - 0.5F, -0.14F, sx + 0.5F, sy + 0.5F, 0.14F, o(mem2), l);
                }
            }
            tri(m, vc, 0, 0, j1x, j1y, j2x, j2y, bx0, by0, o(mem), l);
        } else {
            // venas que brillan y laten
            float beat = pulse(t, 0.15F, 0);
            for (int i = 0; i < tips.length; i++) {
                float[] tp = tips[i];
                float u = frac(t * 0.02F + i * 0.25F);
                float x = Mth.lerp(u, j2x, tp[0]), y = Mth.lerp(u, j2y, tp[1]);
                cube(m, vc, x, y, 0, 0.55F, a(glowRgb, 0.75F), l);
                beam(m, vc, j2x, j2y, tp[0], tp[1], 0.6F, a(glowRgb, 0.12F + 0.18F * beat), l);
            }
            cube(m, vc, j1x, j1y, 0, 1.8F, a(glowRgb, 0.2F + 0.2F * beat), l);
            cube(m, vc, j2x, j2y, 0, 1.9F, a(glowRgb, 0.2F + 0.2F * beat), l);
            if (divine) {
                for (int i = 0; i < 12; i++) {
                    float u = frac(t * 0.018F + i * 0.13F);
                    float x = 4 + i * 1.9F + Mth.sin(t * 0.05F + i) * 1.0F;
                    cube(m, vc, x, 12 - u * 28, Mth.sin(i * 1.7F) * 1.5F, 0.35F * (1 - u) + 0.05F, a(rainbow(t, i / 12.0F, 0.5F), 1 - u), l);
                }
            }
        }
    }

    /** Alas de mariposa hechas de vóxeles con degradado, borde y manchas. */
    static void butterflyWing(PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c, int c1, int c2, int edge, int spot, boolean magic) {
        float t = c.t();
        float s = 1.25F;
        if (!glow) {
            for (int gy = -12; gy <= 12; gy++) {
                for (int gx = 0; gx <= 16; gx++) {
                    float x = gx * s, y = gy * s;
                    float u1 = (x - 10.5F) / 10.5F, v1 = (y + 6.5F) / 8.5F;   // lóbulo superior
                    float u2 = (x - 7.5F) / 7.5F, v2 = (y - 7.0F) / 6.5F;     // lóbulo inferior
                    float d1 = u1 * u1 + v1 * v1, d2 = u2 * u2 + v2 * v2;
                    float d = Math.min(d1, d2);
                    if (d > 1.0F || x < 1.0F) continue;
                    int col;
                    if (d > 0.72F) col = edge;
                    else {
                        col = lerpRgb(c2, c1, Mth.sqrt(d) * 1.2F);
                        // venas
                        if ((gx + gy * 2) % 7 == 0 && d > 0.15F) col = lerpRgb(col, edge, 0.55F);
                    }
                    if (d > 0.72F && ((gx * 3 + gy) % 4 == 0)) col = spot;
                    bx(m, vc, x, y, -0.2F, x + s, y + s, 0.2F, o(col), l);
                }
            }
        } else {
            float al = 0.45F + 0.35F * pulse(t, 0.1F, 0);
            cube(m, vc, 13.0F, -7.0F, 0.0F, 1.1F, a(spot, al * (magic ? 1.0F : 0.6F)), l);
            cube(m, vc, 8.0F, 8.0F, 0.0F, 0.9F, a(spot, al * (magic ? 1.0F : 0.6F)), l);
            if (magic) {
                for (int i = 0; i < 12; i++) {
                    float u = frac(t * 0.02F + i * 0.17F);
                    float x = 2 + (i * 5 % 18) + Mth.sin(t * 0.06F + i) * 1.2F;
                    float y = 12 - u * 26;
                    cube(m, vc, x, y, Mth.sin(i * 2.1F) * 1.4F, 0.3F * (1 - u) + 0.06F, a(lerpRgb(c1, 0xFFFFFF, 0.5F), 1 - u), l);
                }
            }
        }
    }

    // ====================================================================== CAPAS
    /** {exterior, interior, borde} para las capas nuevas. */
    public static int[] capePalette(String id) {
        return switch (id) {
            case "cape_dragon" -> new int[]{0xFF8A1410, 0xFF3A0806, 0xFFFFB02A};
            case "cape_sakura" -> new int[]{0xFFFFB4D2, 0xFFFFE4EE, 0xFFD45A8A};
            case "cape_ocean" -> new int[]{0xFF14508A, 0xFF0A2A4A, 0xFF5AE6FF};
            case "cape_thunder" -> new int[]{0xFF1A1E36, 0xFF0C0E1A, 0xFFFFE45C};
            case "cape_vampire" -> new int[]{0xFF141014, 0xFF8A0A1A, 0xFFC81E32};
            case "cape_midnight" -> new int[]{0xFF141C3A, 0xFF0A0E20, 0xFFC8D4FF};
            case "cape_rainbow" -> new int[]{0xFFF4F4F4, 0xFFDDDDDD, 0xFFFFFFFF};
            case "cape_seraph" -> new int[]{0xFFFFFFFF, 0xFFFFF0C8, 0xFFFFC840};
            case "cape_dragon_divine" -> new int[]{0xFFF2C04A, 0xFFFFF6DC, 0xFFFFFFFF};
            case "cape_aurora_divine" -> new int[]{0xFF0A1430, 0xFF060A1A, 0xFFFFFFFF};
            default -> { int[] p = NewCapes.palette(id); yield p != null ? p : new int[]{0xFF333333, 0xFF222222, 0xFF888888}; }
        };
    }

    public static void capeCollar(String id, PoseStack m, VertexConsumer vc, int l) {
        switch (id) {
            case "cape_vampire" -> {
                bx(m, vc, -5.8F, -3.4F, -0.4F, -3.2F, 0.6F, 0.9F, 0xFF141014, l);
                bx(m, vc, 3.2F, -3.4F, -0.4F, 5.8F, 0.6F, 0.9F, 0xFF141014, l);
                bx(m, vc, -5.6F, -3.2F, -0.45F, -3.4F, 0.4F, -0.3F, 0xFF8A0A1A, l);
                bx(m, vc, 3.4F, -3.2F, -0.45F, 5.6F, 0.4F, -0.3F, 0xFF8A0A1A, l);
            }
            case "cape_seraph", "cape_dragon_divine" -> bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFFFFE07A, l);
            case "cape_dragon" -> {
                bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFF3A0806, l);
                for (int k = -2; k <= 2; k++) bx(m, vc, k * 2.2F - 0.4F, -2.2F, 0.2F, k * 2.2F + 0.4F, -0.9F, 0.9F, 0xFFE9DEC4, l);
            }
            default -> NewCapes.collar(id, m, vc, l);
        }
    }

    public static void capeGlow(String id, PoseStack m, VertexConsumer vc, int l, float t, int i, int rows, float rh, boolean last, int trim) {
        float z0 = 0.72F, z1 = 0.8F;
        switch (id) {
            case "cape_dragon", "cape_dragon_divine" -> {
                boolean dv = id.equals("cape_dragon_divine");
                for (int k = 0; k < 4; k++) {
                    float x = -3.75F + k * 2.5F + (i % 2 == 0 ? 0 : 1.25F);
                    if (x > 4.2F) continue;
                    int col = dv ? rainbow(t, i * 0.06F + k * 0.1F, 0.45F) : lerpRgb(0xFF3A0A, 0xFFB02A, pulse(t, 0.12F, i + k));
                    bx(m, vc, x - 0.9F, 0.3F, z0, x + 0.9F, rh - 0.2F, z1, a(col, 0.55F), l);
                }
                if (i == 3) {
                    int e = a(dv ? 0xFFFFFF : 0xFFE45C, 0.7F + 0.3F * pulse(t, 0.2F, 0));
                    bx(m, vc, -1.6F, 0.4F, z1, -0.6F, 1.2F, z1 + 0.08F, e, l);
                    bx(m, vc, 0.6F, 0.4F, z1, 1.6F, 1.2F, z1 + 0.08F, e, l);
                }
            }
            case "cape_sakura" -> {
                for (int k = 0; k < 2; k++) {
                    float x = ((i * 31 + k * 47) % 9) - 4.0F;
                    float s = 0.3F + 0.1F * pulse(t, 0.2F, i + k);
                    bx(m, vc, x - s, 0.6F - s, z0, x + s, 0.6F + s, z1, a(0xFFF0F6, 0.85F), l);
                }
                if (last) for (int k = 0; k < 4; k++) {
                    float u = frac(t * 0.012F + k * 0.25F);
                    float x = -4 + k * 2.6F + Mth.sin(t * 0.05F + k) * 1.5F;
                    bx(m, vc, x - 0.4F, rh + u * 9, 1.0F + u * 3, x + 0.4F, rh + u * 9 + 0.5F, 1.4F + u * 3, a(0xFF9AC8, 1 - u), l);
                }
            }
            case "cape_ocean" -> {
                float w = Mth.sin(t * 0.1F - i * 0.8F);
                bx(m, vc, -5, 0.8F + w * 0.4F, z0, 5, 1.2F + w * 0.4F, z1, a(0x8FF0FF, 0.55F), l);
                if (last) for (int k = 0; k < 6; k++) {
                    float x = -4.4F + k * 1.75F;
                    float h = 0.8F + 0.8F * Mth.abs(Mth.sin(t * 0.15F + k));
                    bx(m, vc, x - 0.7F, rh, 0.15F, x + 0.7F, rh + h, 0.6F, a(0xE0FFFF, 0.8F), l);
                }
            }
            case "cape_thunder" -> {
                int seed = (int) (t / 6.0F);
                float x = rnd(seed * 7 + i) * 3.5F, x2 = rnd(seed * 7 + i + 1) * 3.5F;
                beam(m, vc, x, 0, x2, rh, 0.22F, a(0xFFF6A0, 0.95F), l);
                beam(m, vc, x, 0, x2, rh, 0.6F, a(0x5A8CFF, 0.35F), l);
                bx(m, vc, -5.45F, 0, -0.1F, -4.65F, rh, 0.85F, a(0xFFE45C, 0.3F + 0.5F * pulse(t, 0.6F, i)), l);
                bx(m, vc, 4.65F, 0, -0.1F, 5.45F, rh, 0.85F, a(0xFFE45C, 0.3F + 0.5F * pulse(t, 0.6F, i)), l);
            }
            case "cape_vampire" -> {
                float f = i / (float) (rows - 1);
                bx(m, vc, -5, 0, z0, 5, rh, z1, a(0xC8001E, f * 0.35F * (0.6F + 0.4F * pulse(t, 0.25F, 0))), l);
                if (last) for (int k = 0; k < 4; k++) {
                    float u = frac(t * 0.03F + k * 0.25F);
                    bx(m, vc, -3.5F + k * 2.3F - 0.25F, rh + u * 4, 0.3F, -3.5F + k * 2.3F + 0.25F, rh + u * 4 + 0.7F, 0.6F, a(0xC8001E, 1 - u), l);
                }
            }
            case "cape_midnight" -> {
                if (i == 2) {
                    int mo = a(0xF4F0D8, 0.9F);
                    bx(m, vc, -1.4F, 0.0F, z0, 0.6F, 2.0F, z1, mo, l);
                    bx(m, vc, -0.2F, 0.2F, z1, 1.0F, 1.6F, z1 + 0.06F, a(0x141C3A, 1.0F), l);
                }
                float x = ((i * 43) % 9) - 4.0F;
                float s = 0.12F + 0.15F * pulse(t, 0.25F, i * 1.9F);
                bx(m, vc, x - s, 1.0F - s, z1, x + s, 1.0F + s, z1 + 0.05F, a(0xFFFFFF, 0.9F), l);
            }
            case "cape_rainbow" -> bx(m, vc, -5, 0, z0, 5, rh, z1, a(hsv(i / (float) rows + t * 0.004F, 0.75F, 1.0F), 0.8F), l);
            case "cape_seraph" -> {
                if (i == 1 || i == 2) {
                    int g = a(0xFFE07A, 0.65F + 0.35F * pulse(t, 0.1F, 0));
                    for (int sd = -1; sd <= 1; sd += 2) {
                        for (int k = 0; k < 4; k++) {
                            float x = sd * (0.8F + k * 0.9F);
                            float y0 = (i == 1 ? 0.6F : 0.0F) + k * 0.25F;
                            bx(m, vc, x - 0.35F, y0, z0, x + 0.35F, y0 + 1.2F - k * 0.15F, z1, g, l);
                        }
                    }
                }
                float u = frac(t * 0.01F) * rows;
                if ((int) u == i) bx(m, vc, -5, 0, z0, 5, rh, z1, a(0xFFF6C0, 0.35F), l);
                bx(m, vc, -5.45F, 0, -0.1F, -4.65F, rh, 0.86F, a(0xFFE07A, 0.5F), l);
                bx(m, vc, 4.65F, 0, -0.1F, 5.45F, rh, 0.86F, a(0xFFE07A, 0.5F), l);
            }
            case "cape_aurora_divine" -> {
                for (int k = 0; k < 5; k++) {
                    float x = -4 + k * 2.0F;
                    float w = Mth.sin(t * 0.07F + k * 1.1F + i * 0.5F);
                    int col = rainbow(t, k * 0.12F + i * 0.03F + 0.3F, 0.55F);
                    bx(m, vc, x - 1.0F + w * 0.4F, 0, z0, x + 1.0F + w * 0.4F, rh, z1, a(col, 0.35F + 0.25F * (i / (float) rows)), l);
                }
                float x = ((i * 41) % 9) - 4.0F;
                bx(m, vc, x - 0.2F, 0.8F, z1, x + 0.2F, 1.2F, z1 + 0.05F, a(0xFFFFFF, 0.95F), l);
                bx(m, vc, -5.45F, 0, -0.1F, -4.65F, rh, 0.86F, a(rainbow(t, i * 0.1F, 0.5F), 0.6F), l);
                bx(m, vc, 4.65F, 0, -0.1F, 5.45F, rh, 0.86F, a(rainbow(t, i * 0.1F + 0.5F, 0.5F), 0.6F), l);
            }
            default -> NewCapes.glow(id, m, vc, l, t, i, rows, rh, last, trim);
        }
    }

    // ====================================================== SOMBREROS Y ACCESORIOS
    public static boolean isHead(String id) {
        if (V24Models.isHead(id) || V25Models.isHead(id)) return true;
        return id.startsWith("hat_") || switch (id) {
            case "acc_mustache", "acc_cat_ears", "acc_heart_glasses", "acc_angel_wings_head",
                 "acc_divine_eye", "acc_divine_halo" -> true;
            default -> false;
        };
    }

    /** Origen en la cabeza: y = 0 cuello, y = -8 parte de arriba; -z = cara. */
    public static void head(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        if (V24Models.isHead(id)) { V24Models.head(id, m, vc, glow, l, c); return; }
        if (V25Models.isHead(id)) { V25Models.head(id, m, vc, glow, l, c); return; }
        float t = c.t();
        switch (id) {
            case "hat_dragon", "hat_divine_dragon" -> {
                boolean dv = id.equals("hat_divine_dragon");
                int sc = dv ? 0xF2C04A : 0x9A1A14, sd = dv ? 0xFFF6DC : 0x5A0E0A, hornC = dv ? 0xFFFFFF : 0xE9DEC4;
                if (!glow) {
                    headBand(m, vc, -9.4F, -6.8F, 0.6F, o(sc), l);
                    bx(m, vc, -4.6F, -9.4F, -4.6F, 4.6F, -8.6F, 4.6F, o(sc), l);
                    // hocico sobre la frente
                    bx(m, vc, -2.6F, -9.2F, -7.6F, 2.6F, -6.9F, -4.4F, o(sc), l);
                    bx(m, vc, -2.4F, -7.2F, -7.5F, 2.4F, -6.5F, -4.6F, o(sd), l);
                    bx(m, vc, -1.6F, -9.4F, -7.75F, -0.8F, -8.8F, -7.55F, o(0x1A0808), l);
                    bx(m, vc, 0.8F, -9.4F, -7.75F, 1.6F, -8.8F, -7.55F, o(0x1A0808), l);
                    for (int k = -2; k <= 2; k += 4) bx(m, vc, k * 0.9F - 0.25F, -6.6F, -7.4F, k * 0.9F + 0.25F, -5.9F, -7.0F, o(0xFFFFFF), l);
                    // cuernos curvos
                    for (int s = -1; s <= 1; s += 2) {
                        beam3(m, vc, s * 2.6F, -9.2F, 0.5F, s * 3.6F, -11.4F, 2.6F, 0.55F, o(hornC), l);
                        beam3(m, vc, s * 3.6F, -11.4F, 2.6F, s * 3.9F, -12.6F, 5.0F, 0.4F, o(hornC), l);
                        beam3(m, vc, s * 3.9F, -12.6F, 5.0F, s * 3.7F, -12.9F, 6.6F, 0.25F, o(0x2A2420), l);
                    }
                    // cresta
                    for (int k = 0; k < 5; k++) bx(m, vc, -0.35F, -10.6F + k * 0.15F, -3.0F + k * 1.6F, 0.35F, -9.4F, -2.0F + k * 1.6F, o(sd), l);
                } else {
                    int e = a(dv ? 0x8FF6FF : 0xFFD25A, 0.75F + 0.25F * pulse(t, 0.25F, 0));
                    bx(m, vc, -2.4F, -8.6F, -4.75F, -1.2F, -7.8F, -4.6F, e, l);
                    bx(m, vc, 1.2F, -8.6F, -4.75F, 2.4F, -7.8F, -4.6F, e, l);
                    float u = frac(t * 0.04F);
                    cube(m, vc, -1.2F, -9.6F - u * 3, -7.8F - u * 1.5F, 0.35F * (1 - u) + 0.05F, a(dv ? 0xFFFFFF : 0xB0B0B0, 0.6F * (1 - u)), l);
                    cube(m, vc, 1.2F, -9.6F - u * 3, -7.8F - u * 1.5F, 0.35F * (1 - u) + 0.05F, a(dv ? 0xFFFFFF : 0xB0B0B0, 0.6F * (1 - u)), l);
                    if (dv) {
                        m.pushPose();
                        m.translate(0.0F, -13.5F + Mth.sin(t * 0.1F) * 0.4F, 0.0F);
                        m.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
                        ring(m, vc, 3.4F, 4.2F, a(rainbow(t, 0, 0.45F), 0.85F), l);
                        m.popPose();
                    }
                }
            }
            case "hat_beanie" -> {
                if (glow) return;
                headBand(m, vc, -8.6F, -6.4F, 0.4F, o(0x2E6ADC), l);
                bx(m, vc, -4.4F, -9.6F, -4.4F, 4.4F, -8.4F, 4.4F, o(0x3A7AEE), l);
                bx(m, vc, -3.6F, -10.4F, -3.6F, 3.6F, -9.6F, 3.6F, o(0x3A7AEE), l);
                headBand(m, vc, -7.0F, -6.0F, 0.55F, o(0xF4F4F4), l);
                bx(m, vc, -1.2F, -12.4F, -1.2F, 1.2F, -10.4F, 1.2F, o(0xF4F4F4), l);
            }
            case "hat_cap" -> {
                if (glow) return;
                headBand(m, vc, -8.6F, -6.6F, 0.35F, o(0xD42A2A), l);
                bx(m, vc, -4.35F, -9.2F, -4.35F, 4.35F, -8.4F, 4.35F, o(0xD42A2A), l);
                bx(m, vc, -3.6F, -6.9F, 4.35F, 3.6F, -6.5F, 8.2F, o(0xB01E1E), l);   // visera hacia atrás
                bx(m, vc, -0.6F, -9.5F, -0.6F, 0.6F, -9.2F, 0.6F, o(0xFFFFFF), l);
                bx(m, vc, -1.4F, -8.4F, -4.5F, 1.4F, -7.0F, -4.36F, o(0xFFFFFF), l);
            }
            case "hat_fedora" -> {
                if (glow) return;
                bx(m, vc, -6.4F, -8.6F, -6.4F, 6.4F, -8.0F, 6.4F, o(0x3A3028), l);
                bx(m, vc, -4.2F, -12.0F, -4.2F, 4.2F, -8.6F, 4.2F, o(0x4A3E34), l);
                bx(m, vc, -1.0F, -12.2F, -3.0F, 1.0F, -11.6F, 3.0F, o(0x3A3028), l);
                headBand(m, vc, -9.6F, -8.6F, 0.25F, o(0x141010), l);
            }
            case "hat_sombrero" -> {
                if (glow) return;
                int st = 0xE8C878, sd = 0xC8A050;
                bx(m, vc, -11.0F, -8.6F, -11.0F, 11.0F, -8.0F, 11.0F, o(st), l);
                bx(m, vc, -11.4F, -9.0F, -11.4F, 11.4F, -8.6F, -10.8F, o(sd), l);
                bx(m, vc, -11.4F, -9.0F, 10.8F, 11.4F, -8.6F, 11.4F, o(sd), l);
                bx(m, vc, -11.4F, -9.0F, -11.4F, -10.8F, -8.6F, 11.4F, o(sd), l);
                bx(m, vc, 10.8F, -9.0F, -11.4F, 11.4F, -8.6F, 11.4F, o(sd), l);
                bx(m, vc, -4.2F, -12.6F, -4.2F, 4.2F, -8.6F, 4.2F, o(st), l);
                bx(m, vc, -3.0F, -14.0F, -3.0F, 3.0F, -12.6F, 3.0F, o(st), l);
                headBand(m, vc, -10.0F, -9.0F, 0.25F, o(0xD42A2A), l);
                headBand(m, vc, -11.0F, -10.0F, 0.25F, o(0x2EA84A), l);
            }
            case "hat_party" -> {
                if (glow) return;
                for (int k = 0; k < 6; k++) {
                    float w = 3.6F - k * 0.6F;
                    bx(m, vc, -w, -9.4F - k * 1.3F, -w, w, -8.1F - k * 1.3F, w, o(k % 2 == 0 ? 0xFF5AC8 : 0x5AE6FF), l);
                }
                cube(m, vc, 0, -17.0F, 0, 0.8F, o(0xFFE45C), l);
            }
            case "hat_jester" -> {
                if (!glow) {
                    headBand(m, vc, -8.8F, -6.8F, 0.4F, o(0x8A1EC8), l);
                    for (int s = -1; s <= 1; s += 2) {
                        int col = s < 0 ? 0x8A1EC8 : 0x2EA84A;
                        beam3(m, vc, s * 1.5F, -8.6F, 0, s * 5.5F, -12.0F, 0.5F, 0.9F, o(col), l);
                        beam3(m, vc, s * 5.5F, -12.0F, 0.5F, s * 7.5F, -9.5F, 1.0F, 0.6F, o(col), l);
                    }
                } else {
                    float sw = Mth.sin(t * 0.3F) * 0.3F;
                    cube(m, vc, -7.5F + sw, -9.0F, 1.0F, 0.7F, a(0xFFE45C, 0.95F), l);
                    cube(m, vc, 7.5F - sw, -9.0F, 1.0F, 0.7F, a(0xFFE45C, 0.95F), l);
                }
            }
            case "hat_kasa" -> {
                if (glow) return;
                for (int k = 0; k < 6; k++) {
                    float w = 8.5F - k * 1.4F;
                    bx(m, vc, -w, -8.8F - k * 0.75F, -w, w, -8.1F - k * 0.75F, w, o(k % 2 == 0 ? 0xD8B870 : 0xC09A50), l);
                }
                cube(m, vc, 0, -13.4F, 0, 0.6F, o(0x8A1A14), l);
            }
            case "hat_graduation" -> {
                if (!glow) {
                    headBand(m, vc, -9.0F, -7.0F, 0.3F, o(0x1A1A22), l);
                    bx(m, vc, -6.5F, -9.6F, -6.5F, 6.5F, -9.0F, 6.5F, o(0x1A1A22), l);
                    m.pushPose();
                    m.translate(0.0F, -9.7F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * 0.05F) * 15.0F));
                    bx(m, vc, -0.15F, -0.1F, -0.15F, 5.5F, 0.1F, 0.15F, o(0xFFC832), l);
                    bx(m, vc, 5.3F, 0.0F, -0.3F, 5.9F, 3.2F, 0.3F, o(0xFFC832), l);
                    m.popPose();
                }
            }
            case "hat_mushroom" -> {
                if (glow) return;
                bx(m, vc, -6.0F, -10.4F, -6.0F, 6.0F, -8.0F, 6.0F, o(0xD42A2A), l);
                bx(m, vc, -4.6F, -12.2F, -4.6F, 4.6F, -10.4F, 4.6F, o(0xD42A2A), l);
                bx(m, vc, -2.6F, -12.9F, -2.6F, 2.6F, -12.2F, 2.6F, o(0xD42A2A), l);
                float[][] sp = {{-3.5F, -12.25F, -1.5F}, {2.2F, -12.95F, 0.5F}, {1.5F, -12.25F, -3.2F}, {-1.0F, -12.95F, 1.4F}};
                for (float[] p : sp) bx(m, vc, p[0] - 0.8F, p[1] - 0.12F, p[2] - 0.8F, p[0] + 0.8F, p[1], p[2] + 0.8F, o(0xFFFFFF), l);
                for (int s = -1; s <= 1; s += 2) bx(m, vc, s * 6.0F - 0.1F, -10.0F, -2.0F, s * 6.05F + 0.1F, -8.8F, 2.0F, o(0xFFFFFF), l);
            }
            case "hat_frog" -> {
                if (glow) return;
                headBand(m, vc, -9.0F, -6.6F, 0.4F, o(0x4EB84A), l);
                bx(m, vc, -4.4F, -9.6F, -4.4F, 4.4F, -8.6F, 4.4F, o(0x4EB84A), l);
                for (int s = -1; s <= 1; s += 2) {
                    bx(m, vc, s * 2.6F - 1.4F, -11.6F, -4.0F, s * 2.6F + 1.4F, -9.6F, -1.6F, o(0x4EB84A), l);
                    bx(m, vc, s * 2.6F - 1.0F, -11.2F, -4.15F, s * 2.6F + 1.0F, -9.8F, -4.0F, o(0xFFFFFF), l);
                    bx(m, vc, s * 2.6F - 0.45F, -10.9F, -4.25F, s * 2.6F + 0.45F, -10.1F, -4.15F, o(0x101010), l);
                }
                bx(m, vc, -2.6F, -8.0F, -4.55F, 2.6F, -7.6F, -4.4F, o(0xD45A6A), l);
            }
            case "hat_propeller" -> {
                if (!glow) {
                    for (int k = 0; k < 4; k++) {
                        float x0 = -4.4F + k * 2.2F;
                        bx(m, vc, x0, -9.0F, -4.4F, x0 + 2.2F, -8.0F, 4.4F, o(new int[]{0xD42A2A, 0xFFE45C, 0x2E6ADC, 0x2EA84A}[k]), l);
                    }
                    bx(m, vc, -0.3F, -11.0F, -0.3F, 0.3F, -9.0F, 0.3F, o(0x888888), l);
                    m.pushPose();
                    m.translate(0.0F, -11.2F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 25.0F));
                    bx(m, vc, -4.0F, -0.15F, -0.6F, 4.0F, 0.15F, 0.6F, o(0xFF5A5A), l);
                    m.popPose();
                }
            }
            case "hat_halo_crown", "hat_divine_sun" -> {
                boolean sun = id.equals("hat_divine_sun");
                if (!glow) {
                    int g = 0xFFD84A, gd = 0xE0A020;
                    headBand(m, vc, -10.0F, -8.0F, 0.6F, o(g), l);
                    for (int k = -2; k <= 2; k++) {
                        float h = sun ? 3.0F - Math.abs(k) * 0.4F : 2.0F + (k == 0 ? 1.2F : 0);
                        bx(m, vc, k * 1.9F - 0.45F, -10.0F - h, -4.75F, k * 1.9F + 0.45F, -10.0F, -4.35F, o(gd), l);
                        bx(m, vc, k * 1.9F - 0.45F, -10.0F - h, 4.35F, k * 1.9F + 0.45F, -10.0F, 4.75F, o(gd), l);
                    }
                    bx(m, vc, -0.6F, -9.6F, -4.85F, 0.6F, -8.4F, -4.7F, o(0xFFFFFF), l);
                    if (!sun) for (int s = -1; s <= 1; s += 2) {
                        for (int k = 0; k < 3; k++) {
                            float x = s * (4.7F + k * 0.1F);
                            bx(m, vc, x - 0.15F, -10.5F + k * 0.6F, -1.0F + k * 1.0F, x + 0.15F, -8.6F + k * 0.3F, 1.2F + k * 1.6F, o(0xFFFFFF), l);
                        }
                    }
                } else {
                    m.pushPose();
                    m.translate(0.0F, sun ? -9.0F : -14.0F + Mth.sin(t * 0.1F) * 0.5F, sun ? 5.0F : 0.0F);
                    if (sun) {
                        m.mulPose(Axis.XP.rotationDegrees(90.0F));
                        m.mulPose(Axis.YP.rotationDegrees(t * 1.5F));
                        ring(m, vc, 0.0F, 3.2F, a(0xFFF6C0, 0.75F), l);
                        for (int k = 0; k < 12; k++) {
                            m.pushPose();
                            m.mulPose(Axis.YP.rotationDegrees(k * 30.0F));
                            float len = 6.0F + 2.0F * pulse(t, 0.2F, k);
                            bx(m, vc, 3.4F, -0.1F, -0.3F, len + (k % 2) * 2.0F, 0.1F, 0.3F, a(0xFFC840, 0.7F), l);
                            m.popPose();
                        }
                    } else {
                        m.mulPose(Axis.YP.rotationDegrees(t * 2.5F));
                        ring(m, vc, 3.6F, 4.6F, a(0xFFF0A0, 0.95F), l);
                        ring(m, vc, 4.6F, 5.6F, a(0xFFC840, 0.3F), l);
                    }
                    m.popPose();
                    int gem = a(rainbow(t, 0, 0.6F), 0.9F);
                    bx(m, vc, -0.5F, -9.5F, -4.9F, 0.5F, -8.5F, -4.82F, gem, l);
                }
            }
            case "acc_mustache" -> {
                if (glow) return;
                bx(m, vc, -2.8F, -2.6F, -4.5F, 2.8F, -1.9F, -4.2F, o(0x3A2414), l);
                for (int s = -1; s <= 1; s += 2) bx(m, vc, s * 2.8F - 0.6F, -2.3F, -4.5F, s * 3.6F, -1.5F, -4.2F, o(0x3A2414), l);
            }
            case "acc_cat_ears" -> {
                if (glow) return;
                for (int s = -1; s <= 1; s += 2) {
                    bx(m, vc, s * 3.0F - 1.4F, -9.6F, -0.6F, s * 3.0F + 1.4F, -8.0F, 0.6F, o(0x2A2A2E), l);
                    bx(m, vc, s * 3.0F - 0.9F, -10.8F, -0.6F, s * 3.0F + 0.9F, -9.6F, 0.6F, o(0x2A2A2E), l);
                    bx(m, vc, s * 3.0F - 0.6F, -10.0F, -0.72F, s * 3.0F + 0.6F, -8.4F, -0.6F, o(0xFF9AC8), l);
                }
            }
            case "acc_heart_glasses" -> {
                if (!glow) {
                    bx(m, vc, -4.5F, -5.2F, -4.6F, 4.5F, -4.8F, -4.4F, o(0x2A2A2E), l);
                } else for (int s = -1; s <= 1; s += 2) {
                    float cx = s * 2.1F;
                    int col = a(0xFF4A8A, 0.85F);
                    bx(m, vc, cx - 1.6F, -6.0F, -4.72F, cx - 0.1F, -4.6F, -4.62F, col, l);
                    bx(m, vc, cx + 0.1F, -6.0F, -4.72F, cx + 1.6F, -4.6F, -4.62F, col, l);
                    bx(m, vc, cx - 1.1F, -4.6F, -4.72F, cx + 1.1F, -3.8F, -4.62F, col, l);
                    bx(m, vc, cx - 0.4F, -3.8F, -4.72F, cx + 0.4F, -3.3F, -4.62F, col, l);
                }
            }
            case "acc_angel_wings_head", "acc_divine_halo" -> {
                boolean dv = id.equals("acc_divine_halo");
                float flap = Mth.sin(t * 0.25F) * 12.0F;
                if (!glow) for (int s = -1; s <= 1; s += 2) {
                    m.pushPose();
                    m.translate(s * 4.2F, -5.5F, 0.5F);
                    m.mulPose(Axis.YP.rotationDegrees(-s * (20.0F + flap)));
                    for (int k = 0; k < 4; k++) {
                        float x0 = s * 0.2F, x1 = s * (3.8F - k * 0.6F);
                        bx(m, vc, x0, -2.2F + k * 1.1F, -0.25F, x1, -1.2F + k * 1.1F, 0.25F, o(k == 0 && dv ? 0xFFE07A : 0xFFFFFF), l);
                    }
                    m.popPose();
                }
                else if (dv) {
                    m.pushPose();
                    m.translate(0.0F, -12.5F + Mth.sin(t * 0.1F) * 0.5F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                    ring(m, vc, 3.4F, 4.3F, a(rainbow(t, 0, 0.45F), 0.9F), l);
                    for (int k = 0; k < 6; k++) {
                        float ang = k * 1.047F;
                        cube(m, vc, Mth.cos(ang) * 3.85F, 0, Mth.sin(ang) * 3.85F, 0.35F, a(0xFFFFFF, 0.95F), l);
                    }
                    m.popPose();
                }
            }
            case "acc_divine_eye" -> {
                if (!glow) {
                    bx(m, vc, -1.4F, -7.6F, -4.55F, 1.4F, -5.8F, -4.3F, o(0xFFE07A), l);
                    headBand(m, vc, -7.9F, -7.4F, 0.3F, o(0xFFD84A), l);
                } else {
                    float bl = Mth.clamp(Mth.sin(t * 0.05F) * 6.0F, 0.0F, 1.0F);
                    bx(m, vc, -1.0F, -7.3F + bl * 0.6F, -4.62F, 1.0F, -6.1F - bl * 0.0F, -4.56F, a(0xFFFFFF, 0.95F), l);
                    bx(m, vc, -0.45F, -7.0F, -4.66F, 0.45F, -6.4F, -4.6F, a(rainbow(t, 0, 0.8F), 1.0F), l);
                    for (int k = 0; k < 8; k++) {
                        m.pushPose();
                        m.translate(0.0F, -6.7F, -4.7F);
                        m.mulPose(Axis.ZP.rotationDegrees(k * 45.0F + t * 1.5F));
                        bx(m, vc, 2.0F, -0.1F, -0.02F, 2.0F + 1.5F * pulse(t, 0.2F, k), 0.1F, 0.02F, a(0xFFE07A, 0.8F), l);
                        m.popPose();
                    }
                }
            }
            default -> { }
        }
    }

    // ================================================================== HECHIZOS
    public static boolean isHandSpell(String id) {
        return id.equals("spell_poison") || id.equals("spell_snow") || id.equals("spell_judgment") || V24Models.isHandSpell(id) || V25Models.isHandSpell(id);
    }

    public static void handSpell(String id, PoseStack m, VertexConsumer vc, int l, Ctx c, int side) {
        if (V24Models.isHandSpell(id)) { V24Models.handSpell(id, m, vc, l, c, side); return; }
        if (V25Models.isHandSpell(id)) { V25Models.handSpell(id, m, vc, l, c, side); return; }
        float t = c.t();
        switch (id) {
            case "spell_poison" -> {
                cube(m, vc, 0, 0, 0, 0.9F + 0.15F * Mth.sin(t * 0.4F + side), a(0xA8FF5A, 0.9F), l);
                cube(m, vc, 0, 0, 0, 1.6F, a(0x3A9A1E, 0.35F), l);
                for (int k = 0; k < 5; k++) {
                    float u = frac(t * 0.04F + k * 0.2F);
                    cube(m, vc, Mth.sin(k * 2.4F) * 1.2F, -u * 5.0F, Mth.cos(k * 2.4F) * 1.2F, 0.45F * (1 - u) + 0.1F, a(0x7AE84A, 0.8F * (1 - u)), l);
                }
            }
            case "spell_snow" -> {
                m.pushPose();
                m.mulPose(Axis.YP.rotationDegrees(t * 4.0F));
                for (int k = 0; k < 3; k++) {
                    m.mulPose(Axis.YP.rotationDegrees(60.0F));
                    bx(m, vc, -1.8F, -0.12F, -0.12F, 1.8F, 0.12F, 0.12F, a(0xFFFFFF, 0.95F), l);
                    bx(m, vc, -0.12F, -1.8F, -0.12F, 0.12F, 1.8F, 0.12F, a(0xDDF6FF, 0.9F), l);
                }
                m.popPose();
                cube(m, vc, 0, 0, 0, 1.3F, a(0x9FE0FF, 0.25F), l);
            }
            case "spell_judgment" -> {
                cube(m, vc, 0, 0, 0, 0.8F, a(0xFFFFFF, 0.95F), l);
                cube(m, vc, 0, 0, 0, 1.4F + 0.2F * Mth.sin(t * 0.5F), a(0xFFD84A, 0.45F), l);
                for (int k = 0; k < 4; k++) {
                    float ang = t * 0.12F * side + k * 1.571F;
                    cube(m, vc, Mth.cos(ang) * 2.4F, Mth.sin(t * 0.2F + k) * 0.5F, Mth.sin(ang) * 2.4F, 0.25F, a(rainbow(t, k * 0.25F, 0.5F), 0.95F), l);
                }
            }
            default -> { }
        }
    }

    /** Dragón serpiente que vuela en círculo (y=24 = pies). */
    static void serpentDragon(PoseStack m, VertexConsumer vc, boolean glow, int l, float t, float radius, float yc, float bob, float speed,
                              int scaleA, int scaleB, int belly, int horn, int eye, int glowRgb, float size) {
        int seg = 18;
        for (int s = 0; s < seg; s++) {
            float ph = t * speed - s * 0.22F;
            float x = Mth.cos(ph) * radius, z = Mth.sin(ph) * radius;
            float y = yc + Mth.sin(ph * 2.0F) * bob;
            float w = (s == 0 ? 1.6F : 1.3F * (1.0F - s / (float) seg * 0.7F)) * size;
            m.pushPose();
            m.translate(x, y, z);
            m.mulPose(Axis.YP.rotation(-ph));
            if (!glow) {
                bx(m, vc, -w, -w, -w, w, w, w, o(s % 2 == 0 ? scaleA : scaleB), l);
                bx(m, vc, -w * 0.8F, w - 0.2F, -w * 0.8F, w * 0.8F, w + 0.1F, w * 0.8F, o(belly), l);
                if (s % 3 == 1) bx(m, vc, -0.2F * size, -w - 0.9F * size, -0.5F * size, 0.2F * size, -w, 0.5F * size, o(horn), l);
                if (s == 0) {
                    bx(m, vc, -1.0F * size, -0.5F * size, 1.5F * size, 1.0F * size, 0.9F * size, 3.2F * size, o(scaleA), l);
                    beam3(m, vc, -0.8F * size, -1.4F * size, -0.4F * size, -1.6F * size, -3.4F * size, -1.8F * size, 0.22F * size, o(horn), l);
                    beam3(m, vc, 0.8F * size, -1.4F * size, -0.4F * size, 1.6F * size, -3.4F * size, -1.8F * size, 0.22F * size, o(horn), l);
                }
                if (s == 4 || s == 10) {
                    for (int sd = -1; sd <= 1; sd += 2) bx(m, vc, sd * w, -0.2F, -0.3F, sd * (w + 1.2F * size), 0.2F, 0.3F, o(horn), l);
                }
            } else {
                if (s == 0) {
                    cube(m, vc, -0.9F * size, -0.6F * size, 1.2F * size, 0.3F * size, a(eye, 1.0F), l);
                    cube(m, vc, 0.9F * size, -0.6F * size, 1.2F * size, 0.3F * size, a(eye, 1.0F), l);
                } else if (s % 2 == 0) {
                    cube(m, vc, 0, 0, 0, w + 0.25F, a(glowRgb, 0.14F), l);
                }
            }
            m.popPose();
        }
    }

    public static void spell(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        if (V24Models.isSpell(id)) { V24Models.spell(id, m, vc, glow, l, c); return; }
        if (V25Models.isSpell(id)) { V25Models.spell(id, m, vc, glow, l, c); return; }
        float t = c.t();
        switch (id) {
            case "spell_dragon_fire" -> {
                serpentDragon(m, vc, glow, l, t, 12.0F, 5.0F, 4.0F, 0.055F, 0xA81E14, 0xC8301E, 0xF0B060, 0x2A1A14, 0xFFE45C, 0xFF6A1A, 1.0F);
                if (glow) {
                    float ph = t * 0.055F;
                    m.pushPose();
                    m.translate(Mth.cos(ph) * 12.0F, 5.0F + Mth.sin(ph * 2.0F) * 4.0F, Mth.sin(ph) * 12.0F);
                    m.mulPose(Axis.YP.rotation(-ph));
                    for (int k = 0; k < 6; k++) {
                        float u = frac(t * 0.08F + k / 6.0F);
                        cube(m, vc, Mth.sin(k * 3.1F) * u * 1.2F, Mth.cos(k * 2.3F) * u, 3.2F + u * 6.0F, 0.4F + u * 0.9F, a(lerpRgb(0xFFF0A0, 0xE8261E, u), 0.9F * (1 - u)), l);
                    }
                    m.popPose();
                }
            }
            case "spell_dragon_divine" -> {
                serpentDragon(m, vc, glow, l, t, 13.0F, 4.0F, 5.0F, 0.045F, 0xF2C04A, 0xFFE59A, 0xFFFFFF, 0xFFFFFF, 0x8FF6FF, rainbow(t, 0, 0.5F), 1.15F);
                if (glow) for (int k = 0; k < 10; k++) {
                    float u = frac(t * 0.012F + k / 10.0F);
                    float ang = k * 0.63F + t * 0.02F;
                    cube(m, vc, Mth.cos(ang) * 14.0F, 24.0F - u * 34.0F, Mth.sin(ang) * 14.0F, 0.3F, a(rainbow(t, k / 10.0F, 0.5F), 1 - u), l);
                }
            }
            case "spell_poison" -> {
                if (!glow) return;
                for (int k = 0; k < 8; k++) {
                    float u = frac(t * 0.015F + k / 8.0F);
                    float ang = k * 0.785F + t * 0.01F;
                    float r = 6.0F + Mth.sin(k * 1.7F) * 2.0F;
                    cube(m, vc, Mth.cos(ang) * r, 23.5F - u * 10.0F, Mth.sin(ang) * r, 0.7F + u * 0.8F, a(0x7AE84A, 0.45F * (1 - u)), l);
                }
                m.pushPose();
                m.translate(0.0F, 23.8F, 0.0F);
                ring(m, vc, 4.0F, 9.0F, a(0x3A9A1E, 0.3F), l);
                m.popPose();
            }
            case "spell_snow" -> {
                if (!glow) return;
                for (int k = 0; k < 14; k++) {
                    float u = frac(t * 0.01F + k / 14.0F);
                    float ang = k * 2.4F + t * 0.03F;
                    float r = 5.0F + (k % 4) * 2.5F;
                    float s = 0.3F;
                    m.pushPose();
                    m.translate(Mth.cos(ang) * r, -12.0F + u * 36.0F, Mth.sin(ang) * r);
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F + k * 20.0F));
                    bx(m, vc, -s * 2.5F, -s * 0.3F, -s * 0.3F, s * 2.5F, s * 0.3F, s * 0.3F, a(0xFFFFFF, 0.95F), l);
                    bx(m, vc, -s * 0.3F, -s * 2.5F, -s * 0.3F, s * 0.3F, s * 2.5F, s * 0.3F, a(0xFFFFFF, 0.95F), l);
                    m.popPose();
                }
            }
            case "spell_rainbow" -> {
                if (!glow) return;
                m.pushPose();
                m.translate(0.0F, -2.0F, 4.0F);
                for (int b = 0; b < 6; b++) {
                    int col = hsv(b / 6.0F + t * 0.003F, 0.7F, 1.0F);
                    float r = 12.0F + b * 0.9F;
                    for (int k = 0; k < 16; k++) {
                        float a0 = (float) Math.PI * k / 16, a1 = (float) Math.PI * (k + 1) / 16;
                        beam(m, vc, Mth.cos(a0) * r, -Mth.sin(a0) * r + 6.0F, Mth.cos(a1) * r, -Mth.sin(a1) * r + 6.0F, 0.45F, a(col, 0.6F), l);
                    }
                }
                m.popPose();
                for (int s = -1; s <= 1; s += 2) {
                    m.pushPose();
                    m.translate(s * 14.0F, 10.0F + Mth.sin(t * 0.1F + s) * 0.5F, 4.0F);
                    for (int k = 0; k < 4; k++) cube(m, vc, (k - 1.5F) * 1.3F, (k % 2) * 0.5F, 0, 1.0F, a(0xFFFFFF, 0.75F), l);
                    m.popPose();
                }
            }
            case "spell_runes" -> {
                for (int k = 0; k < 6; k++) {
                    m.pushPose();
                    m.mulPose(Axis.YP.rotationDegrees(t * 1.8F + k * 60.0F));
                    m.translate(11.0F, 8.0F + Mth.sin(t * 0.08F + k) * 2.0F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(90.0F));
                    if (!glow) bx(m, vc, -1.6F, -2.2F, -0.3F, 1.6F, 2.2F, 0.3F, o(0x5A5A66), l);
                    else {
                        int g = a(0x5AE6FF, 0.6F + 0.4F * pulse(t, 0.2F, k));
                        bx(m, vc, -0.2F, -1.6F, -0.36F, 0.2F, 1.6F, -0.3F, g, l);
                        bx(m, vc, -1.0F, -0.2F - (k % 3) * 0.5F, -0.36F, 1.0F, 0.2F - (k % 3) * 0.5F, -0.3F, g, l);
                        bx(m, vc, -1.0F, 1.0F, -0.36F, (k % 2 == 0 ? 0.2F : 1.0F), 1.3F, -0.3F, g, l);
                    }
                    m.popPose();
                }
            }
            case "spell_judgment" -> {
                if (!glow) {
                    for (int k = 0; k < 8; k++) {
                        m.pushPose();
                        m.mulPose(Axis.YP.rotationDegrees(t * 1.2F + k * 45.0F));
                        m.translate(10.0F, -8.0F + Mth.sin(t * 0.1F + k * 0.8F) * 1.5F, 0.0F);
                        bx(m, vc, -0.3F, -1.0F, -0.6F, 0.3F, 7.0F, 0.6F, o(0xF4F4FF), l);
                        bx(m, vc, -0.5F, -1.6F, -1.8F, 0.5F, -1.0F, 1.8F, o(0xFFD84A), l);
                        bx(m, vc, -0.4F, -4.0F, -0.4F, 0.4F, -1.6F, 0.4F, o(0xFFC840), l);
                        m.popPose();
                    }
                } else {
                    for (int k = 0; k < 8; k++) {
                        m.pushPose();
                        m.mulPose(Axis.YP.rotationDegrees(t * 1.2F + k * 45.0F));
                        m.translate(10.0F, -8.0F + Mth.sin(t * 0.1F + k * 0.8F) * 1.5F, 0.0F);
                        bx(m, vc, -0.45F, -1.0F, -0.8F, 0.45F, 7.6F, 0.8F, a(0xFFF6C0, 0.3F + 0.2F * pulse(t, 0.2F, k)), l);
                        m.popPose();
                    }
                    m.pushPose();
                    m.translate(0.0F, -14.0F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
                    ring(m, vc, 4.0F, 5.0F, a(0xFFE07A, 0.9F), l);
                    m.popPose();
                    m.pushPose();
                    m.translate(0.0F, 23.8F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(-t * 1.0F));
                    ring(m, vc, 10.0F, 11.0F, a(0xFFD84A, 0.7F), l);
                    ring(m, vc, 6.0F, 6.6F, a(0xFFFFFF, 0.5F), l);
                    m.popPose();
                }
            }
            case "spell_supernova" -> {
                if (!glow) return;
                m.pushPose();
                m.translate(0.0F, -15.0F, 0.0F);
                float p = pulse(t, 0.12F, 0);
                m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                m.mulPose(Axis.XP.rotationDegrees(t * 2.0F));
                cube(m, vc, 0, 0, 0, 1.4F + p * 0.5F, a(0xFFFFFF, 1.0F), l);
                cube(m, vc, 0, 0, 0, 2.4F + p * 0.9F, a(0xFFE07A, 0.45F), l);
                cube(m, vc, 0, 0, 0, 3.6F + p * 1.4F, a(rainbow(t, 0, 0.6F), 0.2F), l);
                for (int k = 0; k < 10; k++) {
                    m.pushPose();
                    m.mulPose(Axis.YP.rotationDegrees(k * 36.0F));
                    m.mulPose(Axis.ZP.rotationDegrees(k * 53.0F));
                    float len = 4.0F + 4.0F * pulse(t, 0.25F, k);
                    bx(m, vc, 2.0F, -0.15F, -0.15F, 2.0F + len, 0.15F, 0.15F, a(rainbow(t, k / 10.0F, 0.5F), 0.85F), l);
                    m.popPose();
                }
                m.popPose();
                float u = frac(t * 0.02F);
                m.pushPose();
                m.translate(0.0F, -15.0F, 0.0F);
                ring(m, vc, 4.0F + u * 14.0F, 4.8F + u * 14.0F, a(0xFFFFFF, 0.7F * (1 - u)), l);
                m.popPose();
            }
            case "spell_bats" -> {
                for (int k = 0; k < 6; k++) {
                    float ph = t * 0.07F + k * 1.05F;
                    float r = 9.0F + Mth.sin(t * 0.05F + k) * 2.0F;
                    m.pushPose();
                    m.translate(Mth.cos(ph) * r, -2.0F + Mth.sin(ph * 2.0F + k) * 3.0F, Mth.sin(ph) * r);
                    m.mulPose(Axis.YP.rotation(-ph));
                    float flap = Mth.sin(t * 1.2F + k) * 30.0F;
                    if (!glow) {
                        bx(m, vc, -0.6F, -0.6F, -0.8F, 0.6F, 0.6F, 0.8F, o(0x2A1E24), l);
                        for (int s = -1; s <= 1; s += 2) {
                            m.pushPose();
                            m.mulPose(Axis.ZP.rotationDegrees(s * flap));
                            bx(m, vc, s * 0.6F, -0.1F, -0.6F, s * 2.6F, 0.1F, 0.6F, o(0x3A2A30), l);
                            m.popPose();
                        }
                    } else {
                        bx(m, vc, -0.45F, -0.4F, -0.85F, -0.15F, -0.15F, -0.8F, a(0xFF2A3A, 1.0F), l);
                        bx(m, vc, 0.15F, -0.4F, -0.85F, 0.45F, -0.15F, -0.8F, a(0xFF2A3A, 1.0F), l);
                    }
                    m.popPose();
                }
            }
            default -> { }
        }
    }

    // ====================================================================== AURAS
    public static boolean isAura(String id) {
        if (V24Models.isAura(id) || V25Models.isAura(id)) return true;
        return switch (id) {
            case "aura_dragon", "aura_sakura", "aura_bubbles", "aura_thunder", "aura_galaxy",
                 "aura_seraph", "aura_divine_sun", "aura_divine_dragon" -> true;
            default -> false;
        };
    }

    public static void aura(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        if (V24Models.isAura(id)) { V24Models.aura(id, m, vc, glow, l, c); return; }
        if (V25Models.isAura(id)) { V25Models.aura(id, m, vc, glow, l, c); return; }
        float t = c.t();
        switch (id) {
            case "aura_dragon" -> {
                serpentDragon(m, vc, glow, l, t, 9.0F, 8.0F, 8.0F, 0.06F, 0x5A1E8A, 0x7A2EAA, 0xD8B8FF, 0x1A1420, 0xFF5AFF, 0xC85AFF, 0.7F);
                m.pushPose();
                m.mulPose(Axis.YP.rotationDegrees(180.0F));
                serpentDragon(m, vc, glow, l, t + 40.0F, 9.0F, 8.0F, 8.0F, 0.06F, 0xA81E14, 0xC8301E, 0xF0B060, 0x2A1A14, 0xFFE45C, 0xFF6A1A, 0.7F);
                m.popPose();
            }
            case "aura_sakura" -> {
                if (!glow) return;
                for (int k = 0; k < 12; k++) {
                    float u = frac(t * 0.008F + k / 12.0F);
                    float ang = k * 0.52F + u * 6.0F;
                    float r = 8.0F + Mth.sin(k * 1.3F) * 3.0F;
                    m.pushPose();
                    m.translate(Mth.cos(ang) * r, -10.0F + u * 34.0F, Mth.sin(ang) * r);
                    m.mulPose(Axis.YP.rotationDegrees(t * 4.0F + k * 30.0F));
                    m.mulPose(Axis.XP.rotationDegrees(t * 3.0F + k * 17.0F));
                    bx(m, vc, -0.7F, -0.15F, -0.4F, 0.7F, 0.15F, 0.4F, a(k % 3 == 0 ? 0xFFFFFF : 0xFFA8CC, 0.9F), l);
                    m.popPose();
                }
            }
            case "aura_bubbles" -> {
                if (!glow) return;
                for (int k = 0; k < 10; k++) {
                    float u = frac(t * 0.01F + k / 10.0F);
                    float ang = k * 2.4F;
                    float r = 7.0F + (k % 3) * 3.0F;
                    float s = 0.6F + (k % 3) * 0.35F;
                    float x = Mth.cos(ang) * r + Mth.sin(t * 0.1F + k) * 0.8F, z = Mth.sin(ang) * r, y = 24.0F - u * 36.0F;
                    cube(m, vc, x, y, z, s, a(0x9FE0FF, 0.25F * (1 - u * 0.5F)), l);
                    cube(m, vc, x - s * 0.4F, y - s * 0.4F, z - s * 0.4F, s * 0.2F, a(0xFFFFFF, 0.9F * (1 - u)), l);
                }
            }
            case "aura_thunder" -> {
                if (!glow) return;
                int seed = (int) (t / 4.0F);
                for (int b = 0; b < 3; b++) {
                    float ang = rnd(seed * 13 + b) * 3.14F;
                    float x = Mth.cos(ang) * 11.0F, z = Mth.sin(ang) * 11.0F, y = -14.0F;
                    for (int s = 0; s < 6; s++) {
                        int n = seed * 31 + b * 97 + s * 13;
                        float nx = x + rnd(n) * 2.0F, ny = y + 6.4F, nz = z + rnd(n + 1) * 2.0F;
                        beam3(m, vc, x, y, z, nx, ny, nz, 0.15F, a(0xFFFFFF, 0.95F), l);
                        beam3(m, vc, x, y, z, nx, ny, nz, 0.45F, a(0x5A8CFF, 0.35F), l);
                        x = nx; y = ny; z = nz;
                    }
                }
                m.pushPose();
                m.translate(0.0F, 23.8F, 0.0F);
                ring(m, vc, 10.0F, 11.0F, a(0x8FB8FF, 0.4F + 0.4F * pulse(t, 0.7F, 0)), l);
                m.popPose();
            }
            case "aura_galaxy" -> {
                if (!glow) return;
                m.pushPose();
                m.translate(0.0F, 23.7F, 0.0F);
                m.mulPose(Axis.YP.rotationDegrees(t * 1.2F));
                for (int arm = 0; arm < 3; arm++) {
                    for (int k = 0; k < 14; k++) {
                        float f = k / 14.0F;
                        float ang = arm * 2.094F + f * 4.0F;
                        float r = 2.0F + f * 13.0F;
                        int col = lerpRgb(0xFFFFFF, hsv(0.7F + f * 0.25F + arm * 0.05F, 0.7F, 1.0F), f);
                        cube(m, vc, Mth.cos(ang) * r, 0, Mth.sin(ang) * r, 0.7F * (1 - f * 0.6F), a(col, 0.7F), l);
                    }
                }
                ring(m, vc, 0.0F, 2.5F, a(0xFFF6E0, 0.8F), l);
                m.popPose();
                for (int k = 0; k < 8; k++) {
                    float ang = k * 0.785F + t * 0.01F;
                    float s = 0.15F + 0.25F * pulse(t, 0.3F, k * 1.7F);
                    cube(m, vc, Mth.cos(ang) * 12.0F, -4.0F + (k * 5 % 20), Mth.sin(ang) * 12.0F, s, a(0xFFFFFF, 0.95F), l);
                }
            }
            case "aura_seraph" -> {
                if (!glow) {
                    for (int k = 0; k < 8; k++) {
                        m.pushPose();
                        m.mulPose(Axis.YP.rotationDegrees(t * 1.5F + k * 45.0F));
                        m.translate(13.0F, 4.0F + Mth.sin(t * 0.08F + k) * 3.0F, 0.0F);
                        m.mulPose(Axis.ZP.rotationDegrees(30.0F + Mth.sin(t * 0.1F + k) * 15.0F));
                        bx(m, vc, -0.5F, -3.0F, -0.15F, 0.5F, 3.0F, 0.15F, o(0xFFFFFF), l);
                        bx(m, vc, -0.1F, -3.4F, -0.2F, 0.1F, 3.4F, 0.2F, o(0xFFE07A), l);
                        m.popPose();
                    }
                } else {
                    m.pushPose();
                    m.translate(0.0F, -3.0F, 5.0F);
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    m.mulPose(Axis.YP.rotationDegrees(t * 1.0F));
                    ring(m, vc, 9.0F, 10.2F, a(0xFFE07A, 0.85F), l);
                    ring(m, vc, 10.2F, 12.0F, a(0xFFF6C0, 0.25F), l);
                    for (int k = 0; k < 12; k++) {
                        float ang = k * 0.5236F;
                        cube(m, vc, Mth.cos(ang) * 9.6F, 0, Mth.sin(ang) * 9.6F, 0.5F, a(0xFFFFFF, 0.95F), l);
                    }
                    m.popPose();
                    m.pushPose();
                    m.translate(0.0F, 23.8F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(-t * 1.5F));
                    ring(m, vc, 9.0F, 10.0F, a(0xFFFFFF, 0.55F), l);
                    m.popPose();
                }
            }
            case "aura_divine_sun" -> {
                if (!glow) return;
                m.pushPose();
                m.translate(0.0F, -6.0F, 6.0F);
                m.mulPose(Axis.XP.rotationDegrees(90.0F));
                m.mulPose(Axis.YP.rotationDegrees(t * 0.8F));
                ring(m, vc, 0.0F, 4.0F, a(0xFFF6C0, 0.6F), l);
                ring(m, vc, 4.0F, 5.0F, a(0xFFC840, 0.8F), l);
                for (int k = 0; k < 16; k++) {
                    m.pushPose();
                    m.mulPose(Axis.YP.rotationDegrees(k * 22.5F));
                    float len = (k % 2 == 0 ? 10.0F : 7.0F) + 2.0F * pulse(t, 0.15F, k);
                    bx(m, vc, 5.5F, -0.1F, -0.5F, 5.5F + len, 0.1F, 0.5F, a(rainbow(t, k / 16.0F, 0.35F), 0.65F), l);
                    m.popPose();
                }
                m.popPose();
            }
            case "aura_divine_dragon" -> {
                serpentDragon(m, vc, glow, l, t, 10.0F, 6.0F, 9.0F, 0.05F, 0xF2C04A, 0xFFE59A, 0xFFFFFF, 0xFFFFFF, 0x8FF6FF, rainbow(t, 0, 0.5F), 0.85F);
                if (glow) {
                    m.pushPose();
                    m.translate(0.0F, 23.8F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 1.5F));
                    ring(m, vc, 10.0F, 11.0F, a(rainbow(t, 0, 0.5F), 0.7F), l);
                    m.popPose();
                }
            }
            default -> { }
        }
    }
}
