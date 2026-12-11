package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

/**
 * Modelos 3D procedurales (cubos reales con geometría, nunca partículas).
 * Cada modelo se dibuja en dos pasadas: sólida (glow=false) y brillante (glow=true).
 */
public final class Models {
    private Models() {}

    /** Estado de animación compartido. */
    public record Ctx(float t, float move, boolean air) {}

    @FunctionalInterface
    public interface Part {
        void draw(PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c);
    }

    // ================================================================ utilidades
    public static PoseStack local(PoseStack.Pose p) {
        PoseStack s = new PoseStack();
        s.last().pose().set(p.pose());
        s.last().normal().set(p.normal());
        return s;
    }

    static void bx(PoseStack m, VertexConsumer vc, float x1, float y1, float z1, float x2, float y2, float z2, int col, int l) {
        Geo.box(vc, m.last(), Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2),
            Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2), col, l);
    }

    /** Cubo centrado. */
    static void cube(PoseStack m, VertexConsumer vc, float x, float y, float z, float h, int col, int l) {
        bx(m, vc, x - h, y - h, z - h, x + h, y + h, z + h, col, l);
    }

    /** Hueso/barra entre dos puntos del plano z=0. */
    static void beam(PoseStack m, VertexConsumer vc, float x1, float y1, float x2, float y2, float w, int col, int l) {
        float dx = x2 - x1, dy = y2 - y1;
        float len = Mth.sqrt(dx * dx + dy * dy);
        m.pushPose();
        m.translate(x1, y1, 0.0F);
        m.mulPose(Axis.ZP.rotation((float) Math.atan2(dy, dx)));
        bx(m, vc, 0, -w, -w, len, w, w, col, l);
        m.popPose();
    }

    /** Barra entre dos puntos 3D. */
    static void beam3(PoseStack m, VertexConsumer vc, float ax, float ay, float az, float bx_, float by, float bz, float w, int col, int l) {
        float dx = bx_ - ax, dy = by - ay, dz = bz - az;
        float h = Mth.sqrt(dx * dx + dz * dz);
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4F) return;
        m.pushPose();
        m.translate(ax, ay, az);
        m.mulPose(Axis.YP.rotation((float) Math.atan2(-dz, dx)));
        m.mulPose(Axis.ZP.rotation((float) Math.atan2(dy, h)));
        bx(m, vc, 0, -w, -w, len, w, w, col, l);
        m.popPose();
    }

    /** Barra en un ángulo (grados, 0 = +x, positivo = hacia abajo). */
    static void ray(PoseStack m, VertexConsumer vc, float x, float y, float deg, float from, float to, float hw, float hz, int col, int l) {
        m.pushPose();
        m.translate(x, y, 0.0F);
        m.mulPose(Axis.ZP.rotationDegrees(deg));
        bx(m, vc, from, -hw, -hz, to, hw, hz, col, l);
        m.popPose();
    }

    static int a(int rgb, float alpha) {
        int al = (int) (Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F);
        return (al << 24) | (rgb & 0xFFFFFF);
    }

    static int lerpRgb(int c1, int c2, float f) {
        f = Mth.clamp(f, 0.0F, 1.0F);
        int r = (int) Mth.lerp(f, (c1 >> 16) & 255, (c2 >> 16) & 255);
        int g = (int) Mth.lerp(f, (c1 >> 8) & 255, (c2 >> 8) & 255);
        int b = (int) Mth.lerp(f, c1 & 255, c2 & 255);
        return (r << 16) | (g << 8) | b;
    }

    static int hsv(float h, float s, float v) {
        h = h - (float) Math.floor(h);
        int i = (int) (h * 6.0F);
        float f = h * 6.0F - i, p = v * (1 - s), q = v * (1 - f * s), tt = v * (1 - (1 - f) * s);
        float r, g, b;
        switch (i % 6) {
            case 0 -> { r = v; g = tt; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = tt; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = tt; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    static float frac(float v) { return v - (float) Math.floor(v); }

    static float pulse(float t, float speed, float off) { return 0.5F + 0.5F * Mth.sin(t * speed + off); }

    /** Pseudoaleatorio estable en [-1, 1]. */
    static float rnd(int n) {
        n = (n << 13) ^ n;
        return 1.0F - ((n * (n * n * 15731 + 789221) + 1376312589) & 0x7fffffff) / 1073741824.0F;
    }

    /** Engranaje en el plano XY. */
    static void gear(PoseStack m, VertexConsumer vc, float r, int teeth, float rotDeg, int col, int hub, int l) {
        m.pushPose();
        m.mulPose(Axis.ZP.rotationDegrees(rotDeg));
        float c = r * 0.72F;
        bx(m, vc, -c, -c, -0.45F, c, c, 0.45F, col, l);
        m.pushPose();
        m.mulPose(Axis.ZP.rotationDegrees(45.0F));
        bx(m, vc, -c, -c, -0.44F, c, c, 0.44F, col, l);
        m.popPose();
        for (int i = 0; i < teeth; i++) {
            m.pushPose();
            m.mulPose(Axis.ZP.rotationDegrees(i * 360.0F / teeth));
            bx(m, vc, c * 0.8F, -0.45F, -0.4F, r + 0.45F, 0.45F, 0.4F, col, l);
            m.popPose();
        }
        bx(m, vc, -0.55F, -0.55F, -0.65F, 0.55F, 0.55F, 0.65F, hub, l);
        m.popPose();
    }

    /** Anillo en el plano XZ. */
    static void ring(PoseStack m, VertexConsumer vc, float rIn, float rOut, int color, int l) {
        int seg = 40;
        PoseStack.Pose p = m.last();
        for (int k = 0; k < seg; k++) {
            float a0 = (float) (k * Math.PI * 2 / seg), a1 = (float) ((k + 1) * Math.PI * 2 / seg);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            Geo.v(vc, p, c0 * rIn, 0, s0 * rIn, 0, 0, color, l, 0, -1, 0);
            Geo.v(vc, p, c0 * rOut, 0, s0 * rOut, 0, 1, color, l, 0, -1, 0);
            Geo.v(vc, p, c1 * rOut, 0, s1 * rOut, 1, 1, color, l, 0, -1, 0);
            Geo.v(vc, p, c1 * rIn, 0, s1 * rIn, 1, 0, color, l, 0, -1, 0);
        }
    }

    /** Cristal octaédrico. */
    static void crystal(PoseStack m, VertexConsumer vc, float r, float h, int color, int l) {
        PoseStack.Pose p = m.last();
        float[][] eq = {{r, 0}, {0, r}, {-r, 0}, {0, -r}};
        for (int k = 0; k < 4; k++) {
            float[] q = eq[k], w = eq[(k + 1) % 4];
            for (int sgn = -1; sgn <= 1; sgn += 2) {
                float tipY = sgn * h;
                Geo.v(vc, p, q[0], 0, q[1], 0, 0, color, l, 0, sgn, 0);
                Geo.v(vc, p, w[0], 0, w[1], 1, 0, color, l, 0, sgn, 0);
                Geo.v(vc, p, 0, tipY, 0, 1, 1, color, l, 0, sgn, 0);
                Geo.v(vc, p, 0, tipY, 0, 0, 1, color, l, 0, sgn, 0);
            }
        }
    }

    static void tri(PoseStack m, VertexConsumer vc, float ax, float ay, float bx_, float by, float cx, float cy, float dx, float dy, int col, int l) {
        Geo.quad(vc, m.last(), ax, ay, 0, bx_, by, 0, cx, cy, 0, dx, dy, 0, 0, 0, 1, 1, col, l, 0, 0, 1);
    }

    // ===================================================================== ALAS
    public static boolean isProceduralWing(String id) {
        return switch (id) {
            case "wings_bone", "wings_cyber", "wings_steam", "wings_crystal", "wings_phoenix", "wings_mecha_angel" -> true;
            default -> false;
        };
    }

    /** Llamado con el origen en la espalda (pixeles, y hacia abajo, +z hacia atrás). */
    public static void wings(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        float speed = c.air() ? 0.5F : 0.11F + c.move() * 0.22F;
        float amp = c.air() ? 26.0F : 8.0F + c.move() * 12.0F;
        float open = c.air() ? 8.0F : 24.0F + c.move() * 10.0F;
        float angle = open + Mth.sin(t * speed) * amp;
        float fold = Mth.sin(t * speed + 0.6F) * (c.air() ? 6.0F : 3.0F);

        wingCenter(id, m, vc, glow, l, c);
        for (int side = -1; side <= 1; side += 2) {
            m.pushPose();
            m.translate(side * 1.4F, 0.0F, 0.6F);
            m.mulPose(Axis.YP.rotationDegrees(-side * angle));
            m.scale(side, 1.0F, 1.0F);
            m.mulPose(Axis.ZP.rotationDegrees(fold));
            switch (id) {
                case "wings_bone" -> boneWing(m, vc, glow, l, c);
                case "wings_cyber" -> cyberWing(m, vc, glow, l, c, 0x5CE8FF, 0xD46CFF);
                case "wings_mecha_angel" -> cyberWing(m, vc, glow, l, c, 0xFFF2B0, 0xFFFFFF);
                case "wings_steam" -> steamWing(m, vc, glow, l, c);
                case "wings_crystal" -> crystalWing(m, vc, glow, l, c, 0x6FF6FF, 0x5A6CFF, 0x9A5CFF, 0xFF2C2547);
                case "wings_phoenix" -> crystalWing(m, vc, glow, l, c, 0xFFE45C, 0xFF8A1E, 0xE8261E, 0xFF5A1A0A);
                default -> { }
            }
            m.popPose();
        }
    }

    private static void wingCenter(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "wings_bone" -> {
                int bone = 0xFFE9DEC4, dark = 0xFF141014;
                if (!glow) {
                    // calavera mirando hacia atrás
                    bx(m, vc, -2.2F, -2.0F, 0.2F, 2.2F, 1.8F, 3.6F, bone, l);
                    bx(m, vc, -1.6F, 1.8F, 0.6F, 1.6F, 2.8F, 3.2F, bone, l);
                    bx(m, vc, -1.7F, -0.9F, 3.6F, -0.4F, 0.4F, 3.7F, dark, l);
                    bx(m, vc, 0.4F, -0.9F, 3.6F, 1.7F, 0.4F, 3.7F, dark, l);
                    // costillas y columna
                    for (int k = 0; k < 3; k++) {
                        float y = 3.4F + k * 1.6F;
                        bx(m, vc, -3.4F, y, 0.1F, 3.4F, y + 0.7F, 1.0F, bone, l);
                    }
                    for (int k = 0; k < 5; k++) {
                        float y = 2.8F + k * 1.4F;
                        bx(m, vc, -0.6F, y, 0.2F, 0.6F, y + 1.0F, 1.4F, bone, l);
                    }
                    // cola de huesos que se balancea
                    m.pushPose();
                    m.translate(0.0F, 9.6F, 0.8F);
                    for (int k = 0; k < 7; k++) {
                        m.mulPose(Axis.XP.rotationDegrees(10.0F + Mth.sin(t * 0.12F + k * 0.7F) * 6.0F));
                        m.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.09F + k * 0.5F) * 5.0F));
                        float w = 0.7F - k * 0.06F;
                        bx(m, vc, -w, 0, -w, w, 1.9F, w, bone, l);
                        bx(m, vc, -w * 2.2F, 0.6F, -w * 0.6F, w * 2.2F, 1.0F, w * 0.6F, bone, l);
                        m.translate(0.0F, 2.0F, 0.0F);
                    }
                    bx(m, vc, -1.2F, 0, -0.3F, 1.2F, 1.2F, 0.3F, bone, l);
                    m.popPose();
                } else {
                    int eye = a(0xB04CFF, 0.6F + 0.4F * pulse(t, 0.2F, 0));
                    bx(m, vc, -1.6F, -0.8F, 3.72F, -0.5F, 0.3F, 3.8F, eye, l);
                    bx(m, vc, 0.5F, -0.8F, 3.72F, 1.6F, 0.3F, 3.8F, eye, l);
                }
            }
            case "wings_cyber", "wings_mecha_angel" -> {
                boolean angel = id.equals("wings_mecha_angel");
                if (!glow) {
                    bx(m, vc, -2.6F, -1.0F, 0.2F, 2.6F, 6.5F, 2.2F, angel ? 0xFFE8E8F0 : 0xFF2E3446, l);
                    bx(m, vc, -1.8F, -1.6F, 0.6F, 1.8F, -1.0F, 1.8F, angel ? 0xFFD4A63A : 0xFF4C566A, l);
                } else {
                    int core = angel ? 0xFFF2B0 : 0x5CE8FF;
                    bx(m, vc, -1.0F, 0.2F, 2.2F, 1.0F, 4.6F, 2.35F, a(core, 0.55F + 0.45F * pulse(t, 0.18F, 0)), l);
                    bx(m, vc, -2.3F, 5.4F, 2.2F, 2.3F, 5.8F, 2.32F, a(angel ? 0xFFFFFF : 0xD46CFF, 0.8F), l);
                }
            }
            case "wings_steam" -> {
                if (!glow) {
                    bx(m, vc, -3.0F, -1.0F, 0.2F, 3.0F, 7.0F, 2.6F, 0xFF8A4B2A, l);
                    bx(m, vc, -3.2F, -1.2F, 0.1F, 3.2F, -0.4F, 2.8F, 0xFFD9A437, l);
                    bx(m, vc, -3.2F, 6.4F, 0.1F, 3.2F, 7.2F, 2.8F, 0xFFD9A437, l);
                    for (int s = -1; s <= 1; s += 2) bx(m, vc, s * 2.0F - 0.6F, -4.0F, 1.0F, s * 2.0F + 0.6F, -1.0F, 2.2F, 0xFF6A6A72, l);
                    m.pushPose();
                    m.translate(0.0F, 3.0F, 2.9F);
                    gear(m, vc, 2.1F, 8, t * 4.0F, 0xFFD9A437, 0xFF5A3A1A, l);
                    m.popPose();
                } else {
                    for (int s = -1; s <= 1; s += 2) {
                        bx(m, vc, s * 2.0F - 0.5F, -4.3F, 1.1F, s * 2.0F + 0.5F, -4.0F, 2.1F, a(0xFF9A2E, 0.9F), l);
                        for (int k = 0; k < 3; k++) {
                            float u = frac(t * 0.03F + k / 3.0F + (s > 0 ? 0.15F : 0));
                            float sz = 0.4F + u * 1.4F;
                            cube(m, vc, s * 2.0F + Mth.sin(u * 5 + s) * 0.6F, -4.6F - u * 7.0F, 1.6F + u * 1.5F, sz, a(0xE6E6E6, 0.55F * (1 - u)), l);
                        }
                    }
                }
            }
            case "wings_crystal", "wings_phoenix" -> {
                boolean ph = id.equals("wings_phoenix");
                if (!glow) bx(m, vc, -1.6F, -0.6F, 0.2F, 1.6F, 3.4F, 1.4F, ph ? 0xFF5A1A0A : 0xFF2C2547, l);
                else {
                    m.pushPose();
                    m.translate(0.0F, 1.4F, 1.8F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                    crystal(m, vc, 1.0F, 1.8F, a(ph ? 0xFFB347 : 0x8FF6FF, 0.85F), l);
                    m.popPose();
                }
            }
            default -> { }
        }
    }

    private static void boneWing(PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        int bone = 0xFFE9DEC4, boneD = 0xFFBFAF8E, mem = 0xFF2A2132, claw = 0xFF3A3530;
        float j1x = 7, j1y = -6, j2x = 15, j2y = -9;
        float wig = Mth.sin(t * 0.1F) * 1.0F;
        float[][] tips = {{25, -6 + wig}, {25, 2 + wig}, {22, 10 + wig}, {15.5F, 15 + wig}};
        float bx0 = 2, by0 = 9;
        if (!glow) {
            beam(m, vc, 0, 0, j1x, j1y, 0.85F, bone, l);
            beam(m, vc, j1x, j1y, j2x, j2y, 0.75F, bone, l);
            cube(m, vc, j1x, j1y, 0, 1.25F, boneD, l);
            cube(m, vc, j2x, j2y, 0, 1.3F, boneD, l);
            beam(m, vc, j2x, j2y, j2x + 1.5F, j2y - 3.5F, 0.45F, claw, l);
            for (float[] tp : tips) {
                float mx = (j2x + tp[0]) / 2, my = (j2y + tp[1]) / 2;
                beam(m, vc, j2x, j2y, mx, my, 0.5F, bone, l);
                beam(m, vc, mx, my, tp[0], tp[1], 0.4F, bone, l);
                cube(m, vc, mx, my, 0, 0.75F, boneD, l);
                float dx = tp[0] - mx, dy = tp[1] - my, len = Mth.sqrt(dx * dx + dy * dy);
                beam(m, vc, tp[0], tp[1], tp[0] + dx / len * 1.6F, tp[1] + dy / len * 1.6F + 0.8F, 0.3F, claw, l);
            }
            // membrana rasgada
            for (int i = 0; i < tips.length; i++) {
                float[] p1 = tips[i];
                float[] p2 = i + 1 < tips.length ? tips[i + 1] : new float[]{bx0, by0};
                float tx = (p1[0] + p2[0]) / 2 * 0.72F + j2x * 0.28F;
                float ty = (p1[1] + p2[1]) / 2 * 0.72F + j2y * 0.28F;
                tri(m, vc, j2x, j2y, p1[0], p1[1], tx, ty, p2[0], p2[1], mem, l);
            }
            tri(m, vc, 0, 0, j1x, j1y, j2x, j2y, bx0, by0, mem, l);
        } else {
            int glowJ = a(0xA060FF, 0.25F + 0.25F * pulse(t, 0.2F, 0));
            cube(m, vc, j1x, j1y, 0, 1.7F, glowJ, l);
            cube(m, vc, j2x, j2y, 0, 1.8F, glowJ, l);
            for (int i = 0; i < 10; i++) {
                float u = frac(t * 0.02F + i * 0.137F);
                float x = 4 + i * 2.0F + Mth.sin(t * 0.05F + i) * 1.0F;
                float y = 12 - u * 26;
                cube(m, vc, x, y, Mth.sin(i * 1.7F) * 1.5F, 0.4F * (1 - u) + 0.05F,
                    a(lerpRgb(0xFFD25A, 0xFF4A10, u), 1 - u), l);
            }
        }
    }

    private static void cyberWing(PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c, int colA, int colB) {
        float t = c.t();
        float[] px = {0, 6, 14, 20}, py = {0, -7, -11, -12};
        boolean angel = colB == 0xFFFFFF;
        int metal = angel ? 0xFFE6E6EE : 0xFF3B4252, joint = angel ? 0xFFD4A63A : 0xFF4C566A;
        float[][] fans = {{-12, 3, 18, 33}, {38, 52, 66}, {78, 92, 106}};
        float[][] lens = {{15, 14, 13, 12}, {12, 11, 10}, {10, 9, 8}};
        int[] at = {3, 2, 1};
        if (!glow) {
            for (int i = 0; i < 3; i++) beam(m, vc, px[i], py[i], px[i + 1], py[i + 1], 0.9F, metal, l);
            for (int i = 1; i < 4; i++) cube(m, vc, px[i], py[i], 0, 1.3F, joint, l);
            for (int f = 0; f < 3; f++)
                for (int k = 0; k < fans[f].length; k++)
                    ray(m, vc, px[at[f]], py[at[f]], fans[f][k], 1.0F, lens[f][k] * 0.45F, 0.3F, 0.35F, metal, l);
        } else {
            m.pushPose();
            m.translate(0.0F, 0.0F, 0.75F);
            for (int i = 0; i < 3; i++) beam(m, vc, px[i], py[i], px[i + 1], py[i + 1], 0.3F, a(colA, 0.7F + 0.3F * pulse(t, 0.25F, i)), l);
            m.popPose();
            int n = 0;
            for (int f = 0; f < 3; f++) {
                for (int k = 0; k < fans[f].length; k++, n++) {
                    int col = (n % 2 == 0) ? colA : colB;
                    float al = 0.5F + 0.25F * pulse(t, 0.15F, n * 0.8F);
                    float len = lens[f][k];
                    ray(m, vc, px[at[f]], py[at[f]], fans[f][k], 1.2F, len, 1.15F, 0.18F, a(col, al), l);
                    ray(m, vc, px[at[f]], py[at[f]], fans[f][k], len - 2.2F, len + 0.6F, 0.6F, 0.22F, a(0xFFFFFF, al), l);
                }
            }
            for (int j = 1; j <= 2; j++) {
                m.pushPose();
                m.translate(px[j], py[j], 0.0F);
                m.mulPose(Axis.XP.rotationDegrees(90.0F));
                m.mulPose(Axis.YP.rotationDegrees(t * 4.0F * (j == 1 ? 1 : -1)));
                ring(m, vc, 1.9F, 2.3F, a(colB, 0.75F), l);
                m.popPose();
            }
            for (int i = 0; i < 8; i++) {
                float u = frac(t * 0.03F + i * 0.17F);
                cube(m, vc, 3 + i * 2.2F, 4 + u * 18, 0, 0.32F, a(i % 2 == 0 ? colA : colB, 1 - u), l);
            }
        }
    }

    private static void steamWing(PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        float[] px = {0, 6, 13, 19}, py = {0, -6, -9, -10};
        int copper = 0xFFB86B3C, iron = 0xFF5E5E66, gold = 0xFFE0A33A, goldD = 0xFF9C5A1E, brass = 0xFFD9A437;
        float[][] fans = {{-6, 8, 22, 36}, {44, 58, 72}, {84, 98}};
        float[][] lens = {{14, 13, 12, 11}, {11, 10, 9}, {9, 8}};
        int[] at = {3, 2, 1};
        if (!glow) {
            for (int i = 0; i < 3; i++) {
                beam(m, vc, px[i], py[i], px[i + 1], py[i + 1], 0.85F, copper, l);
                float mx = (px[i] + px[i + 1]) / 2, my = (py[i] + py[i + 1]) / 2;
                cube(m, vc, mx, my, 0, 1.0F, iron, l);
            }
            beam(m, vc, px[3], py[3], 25.5F, -13.5F, 0.55F, iron, l);
            for (int f = 0; f < 3; f++)
                for (int k = 0; k < fans[f].length; k++) {
                    float len = lens[f][k];
                    ray(m, vc, px[at[f]], py[at[f]], fans[f][k], 1.0F, len * 0.75F, 0.95F, 0.3F, gold, l);
                    ray(m, vc, px[at[f]], py[at[f]], fans[f][k], len * 0.75F, len, 0.8F, 0.3F, goldD, l);
                }
            for (int j = 1; j <= 3; j++) {
                m.pushPose();
                m.translate(px[j], py[j], 0.6F);
                gear(m, vc, j == 3 ? 1.6F : 2.2F, 8, t * (j % 2 == 0 ? -5.0F : 5.0F), brass, 0xFF5A3A1A, l);
                m.popPose();
            }
        } else {
            float fl = 2.5F + 1.5F * Mth.abs(Mth.sin(t * 0.7F)) + 0.6F * Mth.sin(t * 1.9F);
            float ang = (float) Math.toDegrees(Math.atan2(-3.5F, 6.5F));
            m.pushPose();
            m.translate(25.5F, -13.5F, 0.0F);
            m.mulPose(Axis.ZP.rotationDegrees(ang));
            bx(m, vc, 0, -0.55F, -0.55F, fl, 0.55F, 0.55F, a(0xFFF4A0, 0.95F), l);
            bx(m, vc, 0, -0.9F, -0.9F, fl * 1.5F, 0.9F, 0.9F, a(0xFF9A2E, 0.5F), l);
            bx(m, vc, fl * 0.8F, -0.5F, -0.5F, fl * 2.0F, 0.5F, 0.5F, a(0xFF5A1A, 0.35F), l);
            m.popPose();
            for (int k = 0; k < 3; k++) {
                float u = frac(t * 0.025F + k / 3.0F);
                cube(m, vc, 13 + u * 2, -10 - u * 8, 0, 0.5F + u * 1.4F, a(0xDDDDDD, 0.5F * (1 - u)), l);
            }
            for (int k = 0; k < 6; k++) {
                float u = frac(t * 0.05F + k * 0.21F);
                cube(m, vc, 22 + u * 8, -12 - u * 4 + Mth.sin(k * 2.3F) * 2, 0, 0.18F, a(0xFFD25A, 1 - u), l);
            }
        }
    }

    private static void crystalWing(PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c, int c1, int c2, int c3, int frame) {
        float t = c.t();
        float[] angs = {-42, -17, 8, 33};
        float[] lens = {22, 20, 17, 13};
        if (!glow) {
            for (int i = 0; i < 4; i++) {
                ray(m, vc, 0, 0, angs[i], 0, lens[i] + 0.6F, 0.55F, 0.55F, frame, l);
                m.pushPose();
                m.mulPose(Axis.ZP.rotationDegrees(angs[i]));
                bx(m, vc, 2, 4.3F, -0.35F, lens[i], 4.8F, 0.35F, frame, l);
                bx(m, vc, lens[i] - 0.5F, 0.4F, -0.35F, lens[i] + 0.6F, 4.8F, 0.35F, frame, l);
                m.popPose();
            }
        } else {
            for (int i = 0; i < 4; i++) {
                m.pushPose();
                m.mulPose(Axis.ZP.rotationDegrees(angs[i]));
                int seg = 4;
                float len = lens[i] - 2;
                for (int s = 0; s < seg; s++) {
                    float f = s / (float) (seg - 1);
                    int col = f < 0.5F ? lerpRgb(c1, c2, f * 2) : lerpRgb(c2, c3, (f - 0.5F) * 2);
                    float x0 = 2 + len * s / seg, x1 = 2 + len * (s + 1) / seg;
                    float al = 0.62F + 0.2F * pulse(t, 0.12F, i + s * 0.6F);
                    bx(m, vc, x0, 0.55F, -0.22F, x1, 4.3F, 0.22F, a(col, al), l);
                }
                // brillo que recorre la pluma
                float u = frac(t * 0.02F + i * 0.25F);
                float sx = 2 + u * (len - 1.5F);
                bx(m, vc, sx, 0.6F, -0.26F, sx + 1.5F, 4.2F, 0.26F, a(0xFFFFFF, 0.45F), l);
                m.popPose();
            }
            for (int i = 0; i < 10; i++) {
                float x = 4 + i * 2.0F;
                float y = -9 + ((i * 7) % 17) + Mth.sin(t * 0.1F + i) * 1.5F;
                float z = Mth.sin(t * 0.07F + i) * 2.0F;
                float s = 0.15F + 0.3F * Math.max(0.0F, Mth.sin(t * 0.2F + i * 1.3F));
                int sc = a(lerpRgb(0xFFFFFF, c1, 0.3F), 0.9F);
                bx(m, vc, x - s * 3, y - s * 0.4F, z - s * 0.4F, x + s * 3, y + s * 0.4F, z + s * 0.4F, sc, l);
                bx(m, vc, x - s * 0.4F, y - s * 3, z - s * 0.4F, x + s * 0.4F, y + s * 3, z + s * 0.4F, sc, l);
            }
        }
    }

    // ===================================================================== CAPAS
    public static void cape(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        int outer, inner, trim;
        switch (id) {
            case "cape_void" -> { outer = 0xFF1A0B2E; inner = 0xFF3A1460; trim = 0xFF8A3CFF; }
            case "cape_fire" -> { outer = 0xFF5A1206; inner = 0xFF2A0804; trim = 0xFFFF7A1A; }
            case "cape_frost" -> { outer = 0xFF2B6E9E; inner = 0xFFDDF6FF; trim = 0xFFF4FBFF; }
            case "cape_royal" -> { outer = 0xFFB3122B; inner = 0xFF6E0A1A; trim = 0xFFFFC832; }
            case "cape_emerald" -> { outer = 0xFF0F5E3A; inner = 0xFF083322; trim = 0xFF35FF9A; }
            case "cape_shadow" -> { outer = 0xFF141018; inner = 0xFF0A080C; trim = 0xFF5A2A7A; }
            case "cape_galaxy" -> { outer = 0xFF101028; inner = 0xFF080814; trim = 0xFFFFFFFF; }
            default -> { outer = 0xFF333333; inner = 0xFF222222; trim = 0xFF888888; }
        }
        int rows = 8;
        float rh = 2.0F;
        float base = 6.0F + c.move() * 40.0F + (c.air() ? 55.0F : 0.0F);
        m.pushPose();
        m.mulPose(Axis.XP.rotationDegrees(base * 0.45F));
        if (!glow && id.equals("cape_royal")) bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFFF4F0E6, l);
        if (!glow && id.equals("cape_frost")) bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFFFFFFFF, l);
        for (int i = 0; i < rows; i++) {
            float d = base * 0.55F / rows + Mth.sin(t * 0.12F + i * 0.7F) * (1.2F + c.move() * 3.5F);
            if (i > 0) m.mulPose(Axis.XP.rotationDegrees(d));
            boolean last = i == rows - 1;
            boolean tattered = id.equals("cape_shadow") && i >= rows - 2;
            if (!glow) {
                if (tattered) {
                    for (int k = 0; k < 5; k++) {
                        float x0 = -5 + k * 2, len = rh * (0.4F + 0.6F * ((k * 37 + i * 11) % 5) / 4.0F);
                        bx(m, vc, x0, 0, 0.25F, x0 + 2, len, 0.7F, outer, l);
                        bx(m, vc, x0, 0, 0, x0 + 2, len, 0.25F, inner, l);
                    }
                } else {
                    bx(m, vc, -5, 0, 0.25F, 5, rh, 0.7F, outer, l);
                    bx(m, vc, -5, 0, 0, 5, rh, 0.25F, inner, l);
                    bx(m, vc, -5.35F, 0, -0.05F, -4.75F, rh, 0.78F, trim, l);
                    bx(m, vc, 4.75F, 0, -0.05F, 5.35F, rh, 0.78F, trim, l);
                    if (last) bx(m, vc, -5.35F, rh - 0.6F, -0.05F, 5.35F, rh, 0.78F, trim, l);
                }
            } else {
                capeGlow(id, m, vc, l, t, i, rows, rh, last, trim);
            }
            m.translate(0.0F, rh, 0.0F);
        }
        m.popPose();
    }

    private static void capeGlow(String id, PoseStack m, VertexConsumer vc, int l, float t, int i, int rows, float rh, boolean last, int trim) {
        float z0 = 0.72F, z1 = 0.8F;
        switch (id) {
            case "cape_void" -> {
                for (int k = 0; k < 3; k++) {
                    float x = ((i * 37 + k * 53) % 9) - 4.0F;
                    float y = ((i * 13 + k * 29) % 4) * 0.45F + 0.2F;
                    float s = 0.18F + 0.22F * pulse(t, 0.15F, i * 2.1F + k * 1.3F);
                    bx(m, vc, x - s, y - s, z0, x + s, y + s, z1, a(k == 0 ? 0xFFFFFF : 0xC08CFF, 0.9F), l);
                }
                int g = a(0x8A3CFF, 0.35F + 0.35F * pulse(t, 0.1F, i * 0.5F));
                bx(m, vc, -5.45F, 0, -0.1F, -4.65F, rh, 0.85F, g, l);
                bx(m, vc, 4.65F, 0, -0.1F, 5.45F, rh, 0.85F, g, l);
            }
            case "cape_fire" -> {
                float f = i / (float) (rows - 1);
                bx(m, vc, -5, 0, z0, 5, rh, z1, a(lerpRgb(0xC02008, 0xFFB02A, f), 0.15F + f * 0.55F + 0.1F * Mth.sin(t * 0.4F + i)), l);
                if (last) {
                    for (int k = 0; k < 6; k++) {
                        float x = -4.4F + k * 1.75F;
                        float len = 1.5F + 2.2F * Mth.abs(Mth.sin(t * 0.3F + k * 1.9F));
                        bx(m, vc, x - 0.75F, rh, 0.1F, x + 0.75F, rh + len, 0.6F, a(0xFF7A1A, 0.75F), l);
                        bx(m, vc, x - 0.35F, rh, 0.2F, x + 0.35F, rh + len * 0.6F, 0.5F, a(0xFFF0A0, 0.95F), l);
                    }
                }
            }
            case "cape_frost" -> {
                if ((i % 2) == 1) {
                    float x = ((i * 29) % 7) - 3.0F;
                    float s = 0.25F + 0.2F * pulse(t, 0.18F, i);
                    bx(m, vc, x - s * 3, 0.8F, z0, x + s * 3, 1.2F, z1, a(0xBFF4FF, 0.9F), l);
                    bx(m, vc, x - 0.2F, 1 - s * 3, z0, x + 0.2F, 1 + s * 3, z1, a(0xBFF4FF, 0.9F), l);
                }
                if (last) {
                    for (int k = 0; k < 7; k++) {
                        float x = -4.5F + k * 1.5F;
                        float len = 1.2F + ((k * 5) % 3) * 0.9F;
                        bx(m, vc, x - 0.45F, rh, 0.15F, x + 0.45F, rh + len, 0.55F, a(0x9FEFFF, 0.7F + 0.2F * pulse(t, 0.2F, k)), l);
                    }
                }
            }
            case "cape_royal" -> {
                if (i == 2 || i == 3) {
                    int g = a(0xFFD54A, 0.7F + 0.3F * pulse(t, 0.12F, 0));
                    if (i == 2) {
                        bx(m, vc, -2.0F, 0.6F, z0, 2.0F, rh, z1, g, l);
                        for (int k = -1; k <= 1; k++) bx(m, vc, k * 1.6F - 0.4F, -0.4F, z0, k * 1.6F + 0.4F, 0.6F, z1, g, l);
                    } else bx(m, vc, -2.0F, 0, z0, 2.0F, 0.7F, z1, g, l);
                }
                float scan = frac(t * 0.012F) * rows;
                if ((int) scan == i) {
                    bx(m, vc, -5.45F, 0, -0.1F, -4.65F, rh, 0.86F, a(0xFFF4B0, 0.8F), l);
                    bx(m, vc, 4.65F, 0, -0.1F, 5.45F, rh, 0.86F, a(0xFFF4B0, 0.8F), l);
                }
            }
            case "cape_emerald" -> {
                float u = frac(t * 0.03F - i * 0.125F);
                float al = 0.3F + 0.7F * Math.max(0.0F, 1 - Math.abs(u - 0.5F) * 4);
                int g = a(0x35FF9A, al);
                bx(m, vc, -3.2F, 0.7F, z0, -1.8F, 1.3F, z1, g, l);
                bx(m, vc, -0.7F, 0.2F, z0, 0.7F, 1.8F, z1, g, l);
                bx(m, vc, 1.8F, 0.7F, z0, 3.2F, 1.3F, z1, g, l);
            }
            case "cape_shadow" -> {
                if (last) {
                    for (int k = 0; k < 5; k++) {
                        float u = frac(t * 0.02F + k * 0.23F);
                        cube(m, vc, -4 + k * 2, rh - u * 10, 1.5F + u * 3, 0.5F * (1 - u) + 0.1F, a(0x8A3CFF, 0.6F * (1 - u)), l);
                    }
                }
                bx(m, vc, -5.1F, 0, -0.1F, -4.8F, rh, 0.85F, a(0x8A3CFF, 0.5F), l);
                bx(m, vc, 4.8F, 0, -0.1F, 5.1F, rh, 0.85F, a(0x8A3CFF, 0.5F), l);
            }
            case "cape_galaxy" -> {
                bx(m, vc, -5, 0, z0, 5, rh, z1, a(hsv(t * 0.006F + i * 0.07F, 0.75F, 1.0F), 0.6F), l);
                float x = ((i * 41) % 9) - 4.0F;
                float s = 0.15F + 0.2F * pulse(t, 0.2F, i * 1.7F);
                bx(m, vc, x - s, 0.9F - s, z1, x + s, 0.9F + s, z1 + 0.06F, a(0xFFFFFF, 0.95F), l);
            }
            default -> { }
        }
    }

    // ================================================================== ROPA
    public enum Slot { HEAD, BODY, RARM, LARM, RLEG, LLEG }

    public static void outfit(String id, Slot slot, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        if (slot == Slot.LARM || slot == Slot.LLEG) m.scale(-1.0F, 1.0F, 1.0F);
        switch (slot) {
            case HEAD -> outfitHead(id, m, vc, glow, l, c);
            case BODY -> outfitBody(id, m, vc, glow, l, c);
            case RARM, LARM -> outfitArm(id, m, vc, glow, l, c);
            case RLEG, LLEG -> outfitLeg(id, m, vc, glow, l, c);
        }
    }

    /** Banda alrededor de la cabeza (sin tapar la cara). */
    static void headBand(PoseStack m, VertexConsumer vc, float y1, float y2, float inf, int col, int l) {
        float e = 4 + inf;
        bx(m, vc, -e, y1, -e, e, y2, -e + 0.3F, col, l);
        bx(m, vc, -e, y1, e - 0.3F, e, y2, e, col, l);
        bx(m, vc, -e, y1, -e, -e + 0.3F, y2, e, col, l);
        bx(m, vc, e - 0.3F, y1, -e, e, y2, e, col, l);
    }

    private static void outfitHead(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "outfit_cyber" -> cyberVisor(m, vc, glow, l, t);
            case "outfit_steam" -> steamGoggles(m, vc, glow, l, t);
            case "outfit_ninja" -> {
                if (!glow) {
                    bx(m, vc, -4.4F, -3.9F, -4.45F, 4.4F, 0.15F, 4.4F, 0xFF1A1A1E, l);
                    headBand(m, vc, -6.6F, -5.6F, 0.45F, 0xFFC4162A, l);
                    m.pushPose();
                    m.translate(0.0F, -6.1F, 4.5F);
                    for (int k = 0; k < 5; k++) {
                        m.mulPose(Axis.XP.rotationDegrees(-18.0F + Mth.sin(c.t() * 0.2F + k) * 10.0F - c.move() * 8.0F));
                        bx(m, vc, -0.9F + (k % 2) * 0.2F, -0.4F, 0, 0.9F, 0.4F, 1.8F, 0xFFC4162A, l);
                        m.translate(0.0F, 0.0F, 1.8F);
                    }
                    m.popPose();
                } else {
                    bx(m, vc, -2.6F, -4.9F, -4.5F, -1.2F, -4.4F, -4.46F, a(0xFF2A3A, 0.5F * pulse(t, 0.3F, 0)), l);
                    bx(m, vc, 1.2F, -4.9F, -4.5F, 2.6F, -4.4F, -4.46F, a(0xFF2A3A, 0.5F * pulse(t, 0.3F, 0)), l);
                }
            }
            default -> { }
        }
    }

    static void cyberVisor(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        if (!glow) {
            bx(m, vc, -4.5F, -5.4F, -4.55F, 4.5F, -3.0F, -4.2F, 0xFF101320, l);
            bx(m, vc, -4.55F, -5.4F, -4.55F, -4.2F, -3.0F, 1.0F, 0xFF101320, l);
            bx(m, vc, 4.2F, -5.4F, -4.55F, 4.55F, -3.0F, 1.0F, 0xFF101320, l);
            bx(m, vc, -4.7F, -4.8F, -1.0F, -4.4F, -3.6F, 0.8F, 0xFF4C566A, l);
            bx(m, vc, 4.4F, -4.8F, -1.0F, 4.7F, -3.6F, 0.8F, 0xFF4C566A, l);
        } else {
            bx(m, vc, -3.9F, -5.0F, -4.62F, 3.9F, -3.4F, -4.56F, a(0x5CE8FF, 0.55F + 0.3F * pulse(t, 0.15F, 0)), l);
            float sx = -3.9F + frac(t * 0.02F) * 6.6F;
            bx(m, vc, sx, -5.0F, -4.66F, sx + 1.2F, -3.4F, -4.6F, a(0xFFFFFF, 0.85F), l);
            bx(m, vc, -4.75F, -4.5F, -0.6F, -4.68F, -3.9F, 0.4F, a(0xD46CFF, 0.9F), l);
            bx(m, vc, 4.68F, -4.5F, -0.6F, 4.75F, -3.9F, 0.4F, a(0xD46CFF, 0.9F), l);
        }
    }

    static void steamGoggles(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        int brass = 0xFFD9A437, strap = 0xFF4A2A16;
        if (!glow) {
            headBand(m, vc, -6.2F, -5.0F, 0.35F, strap, l);
            for (int s = -1; s <= 1; s += 2) {
                float cx = s * 2.0F;
                bx(m, vc, cx - 1.6F, -6.9F, -4.95F, cx + 1.6F, -4.3F, -4.3F, brass, l);
                bx(m, vc, cx - 1.2F, -6.5F, -5.3F, cx + 1.2F, -4.7F, -4.9F, 0xFF8A5A22, l);
            }
            bx(m, vc, -0.5F, -5.9F, -4.8F, 0.5F, -5.3F, -4.4F, brass, l);
        } else {
            for (int s = -1; s <= 1; s += 2) {
                float cx = s * 2.0F;
                bx(m, vc, cx - 0.95F, -6.3F, -5.36F, cx + 0.95F, -4.9F, -5.3F, a(0xFFB347, 0.6F + 0.3F * pulse(t, 0.1F, s)), l);
            }
        }
    }

    private static void outfitBody(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "outfit_knight" -> {
                if (!glow) {
                    bx(m, vc, -4.55F, -0.3F, -2.55F, 4.55F, 8.2F, 2.55F, 0xFFB8C0CC, l);
                    bx(m, vc, -4.6F, 3.8F, -2.6F, 4.6F, 4.4F, 2.6F, 0xFF8A93A3, l);
                    bx(m, vc, -4.65F, 8.2F, -2.65F, 4.65F, 9.6F, 2.65F, 0xFF5A3A22, l);
                    bx(m, vc, -1.0F, 8.4F, -2.75F, 1.0F, 9.4F, -2.6F, 0xFFFFC832, l);
                    bx(m, vc, -2.0F, 9.6F, -2.65F, 2.0F, 12.3F, -2.5F, 0xFFB01E2A, l);
                    bx(m, vc, -2.0F, 9.6F, 2.5F, 2.0F, 12.3F, 2.65F, 0xFFB01E2A, l);
                } else {
                    bx(m, vc, -0.8F, 1.6F, -2.75F, 0.8F, 3.2F, -2.58F, a(0x4A9CFF, 0.6F + 0.4F * pulse(t, 0.12F, 0)), l);
                    bx(m, vc, -1.4F, 1.0F, -2.7F, 1.4F, 3.8F, -2.6F, a(0x4A9CFF, 0.2F * pulse(t, 0.12F, 0)), l);
                }
            }
            case "outfit_cyber" -> {
                if (!glow) {
                    bx(m, vc, -4.3F, -0.2F, -2.3F, 4.3F, 12.2F, 2.3F, 0xFF161A2E, l);
                    bx(m, vc, -3.2F, 0.8F, -2.5F, 3.2F, 6.2F, -2.3F, 0xFF22283F, l);
                    bx(m, vc, -3.2F, 0.8F, 2.3F, 3.2F, 8.0F, 2.5F, 0xFF22283F, l);
                } else {
                    int cy = a(0x5CE8FF, 0.6F + 0.4F * pulse(t, 0.2F, 0));
                    for (int s = -1; s <= 1; s += 2) {
                        bx(m, vc, s * 2.6F - 0.15F, 1, -2.56F, s * 2.6F + 0.15F, 11.5F, -2.5F, cy, l);
                        bx(m, vc, s * 2.0F - 0.15F, 1, 2.5F, s * 2.0F + 0.15F, 11.5F, 2.56F, cy, l);
                    }
                    bx(m, vc, -3.0F, 6.6F, -2.56F, 3.0F, 6.9F, -2.5F, cy, l);
                    float u = frac(t * 0.03F);
                    bx(m, vc, -2.75F, 1 + u * 10, -2.6F, -2.45F, 1.8F + u * 10, -2.52F, a(0xFFFFFF, 0.9F), l);
                    bx(m, vc, 2.45F, 1 + u * 10, -2.6F, 2.75F, 1.8F + u * 10, -2.52F, a(0xFFFFFF, 0.9F), l);
                    bx(m, vc, -1.0F, 2.2F, -2.6F, 1.0F, 4.2F, -2.5F, a(0xD46CFF, 0.6F + 0.4F * pulse(t, 0.25F, 1)), l);
                }
            }
            case "outfit_steam" -> {
                int leather = 0xFF6B3E22, shirt = 0xFFE8E0CC, gold = 0xFFD9A437;
                if (!glow) {
                    bx(m, vc, -4.25F, -0.2F, -2.25F, 4.25F, 12.1F, 2.25F, shirt, l);
                    bx(m, vc, -4.45F, -0.1F, -2.45F, -0.4F, 10.0F, -2.3F, leather, l);
                    bx(m, vc, 0.4F, -0.1F, -2.45F, 4.45F, 10.0F, -2.3F, leather, l);
                    bx(m, vc, -4.45F, -0.1F, 2.3F, 4.45F, 10.0F, 2.45F, leather, l);
                    bx(m, vc, -4.45F, -0.1F, -2.45F, -4.3F, 10.0F, 2.45F, leather, l);
                    bx(m, vc, 4.3F, -0.1F, -2.45F, 4.45F, 10.0F, 2.45F, leather, l);
                    for (int k = 0; k < 3; k++) bx(m, vc, 0.6F, 2 + k * 2.4F, -2.6F, 1.3F, 2.7F + k * 2.4F, -2.42F, gold, l);
                    bx(m, vc, -4.6F, 9.0F, -2.6F, 4.6F, 10.4F, 2.6F, 0xFF3A2414, l);
                    bx(m, vc, -0.9F, 9.1F, -2.75F, 0.9F, 10.3F, -2.58F, gold, l);
                    m.pushPose();
                    m.translate(-2.4F, 3.6F, -2.75F);
                    m.scale(0.6F, 0.6F, 0.6F);
                    gear(m, vc, 2.0F, 8, t * 5.0F, gold, 0xFF5A3A1A, l);
                    m.popPose();
                } else {
                    bx(m, vc, -3.4F, 6.2F, -2.62F, -2.2F, 7.4F, -2.5F, a(0xFF9A2E, 0.5F + 0.5F * pulse(t, 0.3F, 0)), l);
                }
            }
            case "outfit_bone" -> {
                int bone = 0xFFE9DEC4;
                if (!glow) {
                    bx(m, vc, -0.5F, 0.4F, -2.85F, 0.5F, 8.2F, -2.4F, bone, l);
                    for (int k = 0; k < 4; k++) {
                        float y = 1.2F + k * 1.7F;
                        bx(m, vc, -3.9F, y, -2.8F, -0.6F, y + 0.8F, -2.45F, bone, l);
                        bx(m, vc, 0.6F, y, -2.8F, 3.9F, y + 0.8F, -2.45F, bone, l);
                        bx(m, vc, -4.45F, y, -2.6F, -4.1F, y + 0.8F, 1.8F, bone, l);
                        bx(m, vc, 4.1F, y, -2.6F, 4.45F, y + 0.8F, 1.8F, bone, l);
                    }
                    for (float y = 0.0F; y < 11.5F; y += 1.5F) bx(m, vc, -0.65F, y, 2.3F, 0.65F, y + 1.1F, 2.85F, bone, l);
                    bx(m, vc, -3.2F, 9.6F, -2.6F, 3.2F, 11.0F, 2.6F, 0xFFD8CBAE, l);
                } else {
                    float f = 0.6F + 0.4F * Mth.sin(t * 0.5F) * Mth.sin(t * 0.23F);
                    cube(m, vc, 0.0F, 4.6F, -2.2F, 1.4F * f + 0.3F, a(0x8A3CFF, 0.5F), l);
                    cube(m, vc, 0.0F, 4.4F, -2.3F, 0.8F * f + 0.2F, a(0x5CE8FF, 0.8F), l);
                    float u = frac(t * 0.05F);
                    cube(m, vc, Mth.sin(t * 0.3F) * 0.6F, 3.8F - u * 3, -2.4F, 0.35F * (1 - u), a(0xB070FF, 1 - u), l);
                }
            }
            case "outfit_wizard" -> {
                int robe = 0xFF3B2470, dark = 0xFF2A1856, gold = 0xFFFFC832;
                if (!glow) {
                    bx(m, vc, -4.5F, -0.3F, -2.5F, 4.5F, 12.3F, 2.5F, robe, l);
                    bx(m, vc, -4.7F, -1.2F, -2.75F, 4.7F, 0.7F, 2.75F, dark, l);
                    bx(m, vc, -4.65F, 7.4F, -2.65F, 4.65F, 8.4F, 2.65F, gold, l);
                    bx(m, vc, -0.6F, 0.0F, -2.62F, 0.6F, 12.3F, -2.5F, gold, l);
                } else {
                    for (int k = 0; k < 6; k++) {
                        float ang = t * 0.05F + k * (float) (Math.PI / 3);
                        float x = Mth.cos(ang) * 7.0F, z = Mth.sin(ang) * 7.0F;
                        float y = 8.0F + Mth.sin(t * 0.1F + k) * 1.0F;
                        m.pushPose();
                        m.translate(x, y, z);
                        m.mulPose(Axis.YP.rotationDegrees(t * 6 + k * 40));
                        bx(m, vc, -0.6F, -0.6F, -0.12F, 0.6F, 0.6F, 0.12F, a(0xFFD54A, 0.9F), l);
                        bx(m, vc, -0.15F, -1.0F, -0.14F, 0.15F, 1.0F, 0.14F, a(0xFFF4B0, 0.9F), l);
                        m.popPose();
                    }
                    bx(m, vc, -0.65F, 0.0F, -2.66F, 0.65F, 12.3F, -2.6F, a(0xFFE070, 0.25F + 0.35F * pulse(t, 0.12F, 0)), l);
                }
            }
            case "outfit_ninja" -> {
                int gi = 0xFF1A1A1E, red = 0xFFC4162A;
                if (!glow) {
                    bx(m, vc, -4.35F, -0.2F, -2.35F, 4.35F, 12.2F, 2.35F, gi, l);
                    bx(m, vc, -3.0F, 0.0F, -2.5F, -1.6F, 6.0F, -2.35F, 0xFF33333A, l);
                    bx(m, vc, 1.6F, 0.0F, -2.5F, 3.0F, 6.0F, -2.35F, 0xFF33333A, l);
                    bx(m, vc, -4.55F, 7.0F, -2.55F, 4.55F, 8.6F, 2.55F, red, l);
                    m.pushPose();
                    m.translate(3.6F, 8.3F, -2.6F);
                    m.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.15F) * 6.0F + c.move() * 10.0F));
                    bx(m, vc, -0.4F, 0, -0.15F, 0.4F, 3.6F, 0.1F, red, l);
                    bx(m, vc, 0.5F, 0, -0.15F, 1.2F, 3.0F, 0.1F, red, l);
                    m.popPose();
                    m.pushPose();
                    m.translate(0.0F, 6.0F, 3.0F);
                    m.mulPose(Axis.ZP.rotationDegrees(38.0F));
                    bx(m, vc, -0.4F, -9.0F, -0.4F, 0.4F, -5.2F, 0.4F, 0xFF2A1A12, l);
                    for (int k = 0; k < 3; k++) bx(m, vc, -0.45F, -8.6F + k * 1.2F, -0.45F, 0.45F, -8.2F + k * 1.2F, 0.45F, red, l);
                    bx(m, vc, -1.1F, -5.2F, -0.6F, 1.1F, -4.7F, 0.6F, 0xFFD9A437, l);
                    bx(m, vc, -0.5F, -4.7F, -0.5F, 0.5F, 8.0F, 0.5F, 0xFF0E0E10, l);
                    m.popPose();
                } else {
                    m.pushPose();
                    m.translate(0.0F, 6.0F, 3.0F);
                    m.mulPose(Axis.ZP.rotationDegrees(38.0F));
                    float u = frac(t * 0.02F);
                    bx(m, vc, -0.55F, -4.6F, -0.15F, -0.48F, 7.9F, 0.15F, a(0xFF2A3A, 0.4F + 0.3F * pulse(t, 0.2F, 0)), l);
                    bx(m, vc, -0.6F, -4.6F + u * 12, -0.2F, -0.46F, -3.2F + u * 12, 0.2F, a(0xFFFFFF, 0.8F), l);
                    m.popPose();
                }
            }
            case "outfit_frost" -> {
                if (!glow) {
                    bx(m, vc, -4.55F, -0.3F, -2.55F, 4.55F, 8.4F, 2.55F, 0xFFBFE6F5, l);
                    bx(m, vc, -4.85F, -0.8F, -2.9F, 4.85F, 1.3F, 2.9F, 0xFFF4F8FF, l);
                    bx(m, vc, -4.6F, 8.4F, -2.6F, 4.6F, 9.4F, 2.6F, 0xFF7FB8D6, l);
                } else {
                    m.pushPose();
                    m.translate(0.0F, 4.0F, -2.8F);
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    crystal(m, vc, 1.2F, 0.6F, a(0x8FF6FF, 0.6F + 0.4F * pulse(t, 0.15F, 0)), l);
                    m.popPose();
                    for (int k = -1; k <= 1; k++) {
                        m.pushPose();
                        m.translate(k * 2.2F, 2.0F, 2.8F);
                        m.mulPose(Axis.XP.rotationDegrees(-35.0F));
                        m.mulPose(Axis.ZP.rotationDegrees(k * 18.0F));
                        m.translate(0.0F, -2.0F, 0.0F);
                        crystal(m, vc, 0.8F, 2.6F - Math.abs(k) * 0.6F, a(0x9FEFFF, 0.55F + 0.25F * pulse(t, 0.12F, k)), l);
                        m.popPose();
                    }
                }
            }
            case "outfit_inferno" -> {
                if (!glow) {
                    bx(m, vc, -4.55F, -0.3F, -2.55F, 4.55F, 9.2F, 2.55F, 0xFF1E1422, l);
                    bx(m, vc, -4.6F, 9.2F, -2.6F, 4.6F, 10.2F, 2.6F, 0xFF3A1A12, l);
                } else {
                    int lava = a(lerpRgb(0xFF3A0A, 0xFFB02A, pulse(t, 0.15F, 0)), 0.9F);
                    float[][] crack = {{-3, 1, -1.5F, 3}, {-1.5F, 3, -2.5F, 5.5F}, {-2.5F, 5.5F, -0.5F, 8}, {2.5F, 0.5F, 1, 3.5F}, {1, 3.5F, 2.8F, 6}, {2.8F, 6, 1.5F, 8.5F}};
                    for (float[] k : crack) {
                        m.pushPose();
                        m.translate(0.0F, 0.0F, -2.6F);
                        beam(m, vc, k[0], k[1], k[2], k[3], 0.18F, lava, l);
                        m.popPose();
                        m.pushPose();
                        m.translate(0.0F, 0.0F, 2.6F);
                        beam(m, vc, -k[0], k[1], -k[2], k[3], 0.18F, lava, l);
                        m.popPose();
                    }
                }
            }
            default -> { }
        }
    }

    private static void outfitArm(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "outfit_knight" -> {
                if (!glow) {
                    bx(m, vc, -3.9F, -2.8F, -2.8F, 1.6F, 1.0F, 2.8F, 0xFFC8D0DC, l);
                    bx(m, vc, -4.0F, -0.4F, -2.85F, 1.7F, 0.2F, 2.85F, 0xFF8A93A3, l);
                    bx(m, vc, -3.5F, 5.6F, -2.5F, 1.5F, 10.4F, 2.5F, 0xFF9AA3B2, l);
                } else {
                    bx(m, vc, -3.58F, 7.0F, -0.6F, -3.52F, 9.0F, 0.6F, a(0x4A9CFF, 0.5F + 0.5F * pulse(t, 0.12F, 0)), l);
                }
            }
            case "outfit_cyber" -> {
                if (!glow) bx(m, vc, -3.3F, -2.3F, -2.3F, 1.3F, 10.3F, 2.3F, 0xFF161A2E, l);
                else {
                    int cy = a(0x5CE8FF, 0.6F + 0.4F * pulse(t, 0.2F, 0));
                    bx(m, vc, -3.38F, -1.5F, -0.15F, -3.32F, 9.5F, 0.15F, cy, l);
                    bx(m, vc, -3.42F, 7.8F, -2.42F, 1.42F, 8.4F, 2.42F, cy, l);
                    bx(m, vc, -3.42F, 0.5F, -2.42F, 1.42F, 0.8F, 2.42F, a(0xD46CFF, 0.8F), l);
                }
            }
            case "outfit_steam" -> {
                if (!glow) {
                    bx(m, vc, -3.25F, -2.25F, -2.25F, 1.25F, 5.0F, 2.25F, 0xFFE8E0CC, l);
                    bx(m, vc, -3.4F, 5.0F, -2.4F, 1.4F, 9.0F, 2.4F, 0xFF6B3E22, l);
                    for (int k = 0; k < 2; k++) bx(m, vc, -3.5F, 5.8F + k * 2.2F, -0.5F, -3.38F, 6.4F + k * 2.2F, 0.5F, 0xFFD9A437, l);
                    bx(m, vc, -3.3F, 9.0F, -2.3F, 1.3F, 10.3F, 2.3F, 0xFF2A1A10, l);
                }
            }
            case "outfit_bone" -> {
                int bone = 0xFFE9DEC4;
                if (!glow) {
                    bx(m, vc, -4.0F, -3.0F, -2.2F, 1.0F, 0.5F, 2.2F, bone, l);
                    bx(m, vc, -4.06F, -2.2F, -1.6F, -3.98F, -1.0F, -0.4F, 0xFF141014, l);
                    bx(m, vc, -4.06F, -2.2F, 0.4F, -3.98F, -1.0F, 1.6F, 0xFF141014, l);
                    bx(m, vc, -3.7F, 5.0F, -1.9F, -3.2F, 10.0F, -1.0F, bone, l);
                    bx(m, vc, -3.7F, 5.0F, 1.0F, -3.2F, 10.0F, 1.9F, bone, l);
                    bx(m, vc, -3.5F, 6.0F, -2.5F, 1.5F, 6.7F, 2.5F, 0xFFD8CBAE, l);
                    bx(m, vc, -3.5F, 8.6F, -2.5F, 1.5F, 9.3F, 2.5F, 0xFFD8CBAE, l);
                } else {
                    int eye = a(0xB04CFF, 0.6F + 0.4F * pulse(t, 0.2F, 0));
                    bx(m, vc, -4.12F, -2.0F, -1.4F, -4.07F, -1.2F, -0.6F, eye, l);
                    bx(m, vc, -4.12F, -2.0F, 0.6F, -4.07F, -1.2F, 1.4F, eye, l);
                }
            }
            case "outfit_wizard" -> {
                if (!glow) {
                    bx(m, vc, -3.5F, -2.5F, -2.5F, 1.5F, 7.0F, 2.5F, 0xFF3B2470, l);
                    bx(m, vc, -4.0F, 7.0F, -3.0F, 2.0F, 9.6F, 3.0F, 0xFF2A1856, l);
                    bx(m, vc, -4.05F, 9.1F, -3.05F, 2.05F, 9.6F, 3.05F, 0xFFFFC832, l);
                } else {
                    bx(m, vc, -4.1F, 9.05F, -3.1F, 2.1F, 9.65F, 3.1F, a(0xFFE070, 0.3F + 0.4F * pulse(t, 0.12F, 0)), l);
                }
            }
            case "outfit_ninja" -> {
                if (!glow) {
                    bx(m, vc, -3.35F, -2.3F, -2.35F, 1.35F, 4.5F, 2.35F, 0xFF1A1A1E, l);
                    for (int k = 0; k < 5; k++) bx(m, vc, -3.3F, 5.0F + k * 1.1F, -2.3F, 1.3F, 5.7F + k * 1.1F, 2.3F, k % 2 == 0 ? 0xFF8A8A90 : 0xFF6E6E74, l);
                }
            }
            case "outfit_frost" -> {
                if (!glow) {
                    bx(m, vc, -3.9F, -2.8F, -2.8F, 1.6F, 0.8F, 2.8F, 0xFFBFE6F5, l);
                    bx(m, vc, -3.5F, 6.0F, -2.5F, 1.5F, 10.4F, 2.5F, 0xFF9FD3EA, l);
                } else {
                    for (int k = 0; k < 3; k++) {
                        m.pushPose();
                        m.translate(-2.6F + k * 1.4F, -2.8F, -1.0F + k * 1.0F);
                        m.mulPose(Axis.ZP.rotationDegrees(20.0F - k * 15.0F));
                        m.translate(0.0F, -1.6F, 0.0F);
                        crystal(m, vc, 0.55F, 1.8F - k * 0.3F, a(0x9FEFFF, 0.6F + 0.3F * pulse(t, 0.15F, k)), l);
                        m.popPose();
                    }
                }
            }
            case "outfit_inferno" -> {
                if (!glow) {
                    bx(m, vc, -3.9F, -2.8F, -2.8F, 1.6F, 1.0F, 2.8F, 0xFF2A1A2E, l);
                    bx(m, vc, -3.5F, 5.8F, -2.5F, 1.5F, 10.4F, 2.5F, 0xFF1E1422, l);
                } else {
                    for (int k = 0; k < 3; k++) {
                        float h = 1.0F + 1.6F * Mth.abs(Mth.sin(t * 0.35F + k * 2.1F));
                        float x = -3.0F + k * 1.6F;
                        bx(m, vc, x - 0.6F, -2.8F - h, -1.0F, x + 0.6F, -2.8F, 1.0F, a(0xFF7A1A, 0.7F), l);
                        bx(m, vc, x - 0.3F, -2.8F - h * 0.6F, -0.5F, x + 0.3F, -2.8F, 0.5F, a(0xFFF0A0, 0.95F), l);
                    }
                    bx(m, vc, -3.58F, 7.0F, -0.2F, -3.52F, 9.5F, 0.2F, a(lerpRgb(0xFF3A0A, 0xFFB02A, pulse(t, 0.15F, 0)), 0.9F), l);
                }
            }
            default -> { }
        }
    }

    private static void outfitLeg(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "outfit_knight" -> {
                if (!glow) {
                    bx(m, vc, -2.4F, 0.0F, -2.4F, 2.4F, 5.0F, 2.4F, 0xFF6A7080, l);
                    bx(m, vc, -2.55F, 5.0F, -2.55F, 2.55F, 12.3F, 2.55F, 0xFFB8C0CC, l);
                    bx(m, vc, -1.2F, 4.4F, -2.8F, 1.2F, 6.4F, -2.5F, 0xFF8A93A3, l);
                }
            }
            case "outfit_cyber" -> {
                if (!glow) bx(m, vc, -2.3F, -0.2F, -2.3F, 2.3F, 12.2F, 2.3F, 0xFF161A2E, l);
                else {
                    int cy = a(0x5CE8FF, 0.6F + 0.4F * pulse(t, 0.2F, 0.5F));
                    bx(m, vc, -0.15F, 0.5F, -2.38F, 0.15F, 11.5F, -2.32F, cy, l);
                    bx(m, vc, -2.42F, 5.6F, -2.42F, 2.42F, 6.1F, 2.42F, cy, l);
                }
            }
            case "outfit_steam" -> {
                if (!glow) {
                    bx(m, vc, -2.25F, -0.1F, -2.25F, 2.25F, 8.0F, 2.25F, 0xFF4A3A2E, l);
                    bx(m, vc, -2.45F, 8.0F, -2.6F, 2.45F, 12.3F, 2.45F, 0xFF3A2414, l);
                    bx(m, vc, -0.7F, 9.2F, -2.75F, 0.7F, 10.0F, -2.58F, 0xFFD9A437, l);
                }
            }
            case "outfit_bone" -> {
                if (!glow) {
                    bx(m, vc, -1.4F, 4.6F, -2.8F, 1.4F, 6.6F, -2.4F, 0xFFE9DEC4, l);
                    bx(m, vc, -0.4F, 6.6F, -2.6F, 0.4F, 11.6F, -2.35F, 0xFFE9DEC4, l);
                    bx(m, vc, -2.5F, 10.4F, -2.5F, 2.5F, 11.2F, 2.5F, 0xFFD8CBAE, l);
                }
            }
            case "outfit_wizard" -> {
                if (!glow) {
                    bx(m, vc, -2.6F, -0.2F, -2.6F, 2.6F, 12.0F, 2.6F, 0xFF3B2470, l);
                    bx(m, vc, -2.65F, 11.0F, -2.65F, 2.65F, 11.8F, 2.65F, 0xFFFFC832, l);
                }
            }
            case "outfit_ninja" -> {
                if (!glow) {
                    bx(m, vc, -2.35F, -0.2F, -2.35F, 2.35F, 7.0F, 2.35F, 0xFF1A1A1E, l);
                    for (int k = 0; k < 4; k++) bx(m, vc, -2.3F, 7.2F + k * 1.2F, -2.3F, 2.3F, 7.9F + k * 1.2F, 2.3F, k % 2 == 0 ? 0xFF8A8A90 : 0xFF6E6E74, l);
                }
            }
            case "outfit_frost" -> {
                if (!glow) bx(m, vc, -2.55F, 5.0F, -2.55F, 2.55F, 12.3F, 2.55F, 0xFFBFE6F5, l);
                else {
                    m.pushPose();
                    m.translate(0.0F, 5.4F, -2.8F);
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    crystal(m, vc, 0.8F, 0.5F, a(0x8FF6FF, 0.6F + 0.4F * pulse(t, 0.15F, 1)), l);
                    m.popPose();
                }
            }
            case "outfit_inferno" -> {
                if (!glow) bx(m, vc, -2.55F, 4.0F, -2.55F, 2.55F, 12.3F, 2.55F, 0xFF1E1422, l);
                else {
                    m.pushPose();
                    m.translate(0.0F, 0.0F, -2.6F);
                    int lava = a(lerpRgb(0xFF3A0A, 0xFFB02A, pulse(t, 0.15F, 1)), 0.9F);
                    beam(m, vc, -1.2F, 5, 0.6F, 7.5F, 0.18F, lava, l);
                    beam(m, vc, 0.6F, 7.5F, -0.6F, 10.5F, 0.18F, lava, l);
                    m.popPose();
                }
            }
            default -> { }
        }
    }

    // ============================================================== ACCESORIOS 3D
    public static boolean isProceduralAccessory(String id) {
        return switch (id) {
            case "acc_cyber_visor", "acc_steam_goggles", "acc_flame_crown", "acc_skull_mask" -> true;
            default -> false;
        };
    }

    public static void accessory(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "acc_cyber_visor" -> cyberVisor(m, vc, glow, l, t);
            case "acc_steam_goggles" -> steamGoggles(m, vc, glow, l, t);
            case "acc_flame_crown" -> {
                if (!glow) {
                    headBand(m, vc, -9.6F, -8.0F, 0.6F, 0xFF1E1422, l);
                    for (int k = -1; k <= 1; k++) bx(m, vc, k * 3.0F - 0.5F, -9.4F, -4.75F, k * 3.0F + 0.5F, -8.4F, -4.55F, 0xFFFF7A1A, l);
                } else {
                    for (int k = 0; k < 8; k++) {
                        float ang = k * (float) (Math.PI / 4);
                        float x = Mth.cos(ang) * 4.0F, z = Mth.sin(ang) * 4.0F;
                        float h = 1.5F + 2.0F * Mth.abs(Mth.sin(t * 0.3F + k * 1.3F));
                        bx(m, vc, x - 0.7F, -9.6F - h, z - 0.7F, x + 0.7F, -9.6F, z + 0.7F, a(0xFF6A1A, 0.75F), l);
                        bx(m, vc, x - 0.35F, -9.6F - h * 0.65F, z - 0.35F, x + 0.35F, -9.6F, z + 0.35F, a(0xFFF0A0, 0.95F), l);
                    }
                }
            }
            case "acc_skull_mask" -> {
                int bone = 0xFFE9DEC4, dark = 0xFF141014;
                if (!glow) {
                    bx(m, vc, -4.4F, -8.3F, -4.6F, 4.4F, -1.0F, -4.2F, bone, l);
                    bx(m, vc, -3.2F, -5.6F, -4.7F, -1.0F, -3.8F, -4.6F, dark, l);
                    bx(m, vc, 1.0F, -5.6F, -4.7F, 3.2F, -3.8F, -4.6F, dark, l);
                    bx(m, vc, -0.5F, -3.4F, -4.7F, 0.5F, -2.6F, -4.6F, dark, l);
                    for (int k = -3; k <= 3; k++) bx(m, vc, k * 0.9F - 0.3F, -1.8F, -4.7F, k * 0.9F + 0.3F, -1.0F, -4.6F, dark, l);
                    headBand(m, vc, -8.3F, -7.3F, 0.45F, bone, l);
                } else {
                    int eye = a(0xFF2A3A, 0.6F + 0.4F * pulse(t, 0.25F, 0));
                    bx(m, vc, -2.5F, -5.1F, -4.75F, -1.6F, -4.3F, -4.71F, eye, l);
                    bx(m, vc, 1.6F, -5.1F, -4.75F, 2.5F, -4.3F, -4.71F, eye, l);
                }
            }
            default -> { }
        }
    }

    // ================================================================== HECHIZOS
    /** Hechizos en las manos: dibujados en el espacio del brazo. side=-1 derecha, 1 izquierda. */
    public static void handSpell(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c, int side) {
        if (!glow) return;
        float t = c.t();
        m.translate(side * 1.0F, 12.0F, 0.0F);
        switch (id) {
            case "spell_fire" -> {
                float p = 0.85F + 0.15F * Mth.sin(t * 0.6F + side);
                m.pushPose();
                m.mulPose(Axis.YP.rotationDegrees(t * 7.0F));
                m.mulPose(Axis.XP.rotationDegrees(t * 5.0F));
                cube(m, vc, 0, 0, 0, 0.9F * p, a(0xFFF4A0, 0.95F), l);
                m.mulPose(Axis.ZP.rotationDegrees(45.0F));
                cube(m, vc, 0, 0, 0, 1.4F * p, a(0xFF9A2E, 0.6F), l);
                m.mulPose(Axis.XP.rotationDegrees(45.0F));
                cube(m, vc, 0, 0, 0, 2.0F * p, a(0xE8261E, 0.3F), l);
                m.popPose();
                for (int k = 0; k < 5; k++) {
                    float u = frac(t * 0.06F + k * 0.2F);
                    cube(m, vc, Mth.sin(k * 2.4F) * 1.0F, -1.0F - u * 4.5F, Mth.cos(k * 2.4F) * 1.0F, 0.6F * (1 - u) + 0.05F,
                        a(lerpRgb(0xFFE45C, 0xE8261E, u), 1 - u), l);
                }
            }
            case "spell_lightning" -> {
                int seed = (int) Math.floor(t / 2.0F) * 31 + (side > 0 ? 1000 : 0);
                cube(m, vc, 0, 0, 0, 0.7F + 0.2F * Mth.sin(t * 1.3F), a(0xCFE8FF, 0.9F), l);
                cube(m, vc, 0, 0, 0, 1.3F, a(0x4A8CFF, 0.3F), l);
                for (int b = 0; b < 3; b++) {
                    float x = 0, y = 0, z = 0;
                    for (int s = 0; s < 4; s++) {
                        int n = seed + b * 97 + s * 13;
                        float nx = x + rnd(n) * 1.8F, ny = y + rnd(n + 1) * 1.8F + 0.4F, nz = z + rnd(n + 2) * 1.8F;
                        beam3(m, vc, x, y, z, nx, ny, nz, 0.12F, a(0xFFFFFF, 0.95F), l);
                        beam3(m, vc, x, y, z, nx, ny, nz, 0.3F, a(0x4A8CFF, 0.45F), l);
                        x = nx; y = ny; z = nz;
                    }
                }
            }
            default -> { }
        }
    }

    public static boolean isHandSpell(String id) {
        return id.equals("spell_fire") || id.equals("spell_lightning");
    }

    /** Hechizos alrededor del jugador (origen = raíz del modelo, y=24 en los pies). */
    public static void spell(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "spell_lightning" -> {
                if (glow && Mth.sin(t * 0.9F) > -0.3F) {
                    m.pushPose();
                    m.translate(0.0F, 12.0F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 9.0F));
                    int seed = (int) Math.floor(t / 2.0F) * 17;
                    for (int k = 0; k < 12; k++) {
                        float a0 = k * (float) (Math.PI * 2 / 12), a1 = (k + 1) * (float) (Math.PI * 2 / 12);
                        float r = 11.0F;
                        beam3(m, vc, Mth.cos(a0) * r, rnd(seed + k) * 1.2F, Mth.sin(a0) * r,
                            Mth.cos(a1) * r, rnd(seed + k + 1) * 1.2F, Mth.sin(a1) * r, 0.14F, a(0xBFE0FF, 0.9F), l);
                    }
                    m.popPose();
                }
            }
            case "spell_ice" -> {
                for (int i = 0; i < 6; i++) {
                    m.pushPose();
                    m.mulPose(Axis.YP.rotationDegrees(t * 2.5F + i * 60.0F));
                    m.translate(11.0F, 7.0F + Mth.sin(t * 0.1F + i * 1.3F) * 2.0F, 0.0F);
                    m.mulPose(Axis.ZP.rotationDegrees(25.0F));
                    m.mulPose(Axis.YP.rotationDegrees(t * 5.0F));
                    if (glow) {
                        crystal(m, vc, 1.2F, 3.2F, a(0x8FF6FF, 0.6F), l);
                        crystal(m, vc, 0.5F, 2.0F, a(0xFFFFFF, 0.9F), l);
                    }
                    m.popPose();
                }
                if (glow) {
                    m.pushPose();
                    m.translate(0.0F, 23.8F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(-t * 1.5F));
                    ring(m, vc, 12.0F, 13.0F, a(0x8FF6FF, 0.5F + 0.3F * pulse(t, 0.1F, 0)), l);
                    m.popPose();
                }
            }
            case "spell_book" -> {
                m.pushPose();
                m.translate(-8.0F, 5.0F + Mth.sin(t * 0.08F) * 0.8F, -6.0F);
                m.mulPose(Axis.YP.rotationDegrees(25.0F + Mth.sin(t * 0.04F) * 8.0F));
                m.mulPose(Axis.XP.rotationDegrees(-35.0F));
                if (!glow) {
                    int cover = 0xFF5A2A6E, page = 0xFFF4ECD6;
                    bx(m, vc, -0.4F, -0.3F, -3.2F, 0.4F, 0.3F, 3.2F, 0xFF3A1A48, l);
                    for (int s = -1; s <= 1; s += 2) {
                        m.pushPose();
                        m.mulPose(Axis.ZP.rotationDegrees(s * 12.0F));
                        bx(m, vc, 0, -0.3F, -3.2F, s * 5.0F, 0.0F, 3.2F, cover, l);
                        bx(m, vc, 0, -0.9F, -2.9F, s * 4.6F, -0.3F, 2.9F, page, l);
                        m.popPose();
                    }
                    float fa = (t * 3.0F) % 180.0F;
                    m.pushPose();
                    m.mulPose(Axis.ZP.rotationDegrees(-12.0F - fa * (156.0F / 180.0F)));
                    bx(m, vc, 0, -1.0F, -2.8F, 4.4F, -0.9F, 2.8F, page, l);
                    m.popPose();
                    bx(m, vc, 1.8F, -0.35F, -1.0F, 2.8F, -0.25F, 1.0F, 0xFFD9A437, l);
                } else {
                    for (int k = 0; k < 6; k++) {
                        float u = frac(t * 0.03F + k / 6.0F);
                        cube(m, vc, Mth.sin(k * 2.1F) * 2.5F, -1.0F - u * 6.0F, Mth.cos(k * 2.1F) * 2.0F, 0.35F * (1 - u) + 0.08F, a(0xC08CFF, 1 - u), l);
                    }
                    m.pushPose();
                    m.translate(0.0F, -4.5F, 2.5F);
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                    ring(m, vc, 3.2F, 3.7F, a(0xB070FF, 0.8F), l);
                    ring(m, vc, 2.0F, 2.2F, a(0xFFD54A, 0.7F), l);
                    for (int k = 0; k < 6; k++) {
                        float ang = k * (float) (Math.PI / 3);
                        cube(m, vc, Mth.cos(ang) * 2.75F, 0, Mth.sin(ang) * 2.75F, 0.3F, a(0xFFF4B0, 0.9F), l);
                    }
                    m.popPose();
                }
                m.popPose();
            }
            case "spell_swords" -> {
                for (int i = 0; i < 5; i++) {
                    m.pushPose();
                    m.translate(0.0F, 4.0F + Mth.sin(t * 0.1F + i * 1.2F) * 0.8F, 6.5F);
                    m.mulPose(Axis.ZP.rotationDegrees(-60.0F + i * 30.0F + Mth.sin(t * 0.05F) * 5.0F));
                    m.translate(0.0F, -3.0F - Mth.abs(Mth.sin(t * 0.07F + i)) * 1.0F, 0.0F);
                    if (!glow) {
                        bx(m, vc, -0.35F, -2.0F, -0.35F, 0.35F, 1.2F, 0.35F, 0xFF2A1A12, l);
                        bx(m, vc, -1.6F, -2.5F, -0.45F, 1.6F, -1.9F, 0.45F, 0xFFD9A437, l);
                        cube(m, vc, 0, 1.5F, 0, 0.45F, 0xFFD9A437, l);
                    } else {
                        float al = 0.55F + 0.3F * pulse(t, 0.15F, i);
                        bx(m, vc, -0.75F, -12.0F, -0.2F, 0.75F, -2.5F, 0.2F, a(0x5CE8FF, al), l);
                        bx(m, vc, -0.4F, -13.2F, -0.2F, 0.4F, -12.0F, 0.2F, a(0x5CE8FF, al), l);
                        bx(m, vc, -0.15F, -12.6F, -0.24F, 0.15F, -2.6F, 0.24F, a(0xFFFFFF, 0.9F), l);
                    }
                    m.popPose();
                }
            }
            case "spell_portal" -> {
                m.pushPose();
                m.translate(0.0F, 6.0F, 10.0F);
                if (!glow) {
                    for (int k = 0; k < 10; k++) {
                        m.pushPose();
                        m.mulPose(Axis.ZP.rotationDegrees(k * 36.0F));
                        bx(m, vc, 7.6F, -1.6F, -0.7F, 9.2F, 1.6F, 0.7F, 0xFF1A0F24, l);
                        m.popPose();
                    }
                } else {
                    m.pushPose();
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                    ring(m, vc, 6.6F, 7.6F, a(0xB04CFF, 0.85F), l);
                    m.popPose();
                    for (int k = 0; k < 4; k++) {
                        m.pushPose();
                        m.mulPose(Axis.ZP.rotationDegrees(t * (2.0F + k) * (k % 2 == 0 ? 1 : -1) + k * 22.0F));
                        float s = 6.2F - k * 1.4F;
                        bx(m, vc, -s, -s, -0.1F + k * 0.05F, s, s, 0.0F + k * 0.05F, a(k % 2 == 0 ? 0x3A0A5E : 0xD04CFF, 0.35F), l);
                        m.popPose();
                    }
                    for (int k = 0; k < 6; k++) {
                        float ang = t * 0.08F + k * (float) (Math.PI / 3);
                        cube(m, vc, Mth.cos(ang) * 8.4F, Mth.sin(ang) * 8.4F, 0.9F, 0.45F, a(0xE0A0FF, 0.9F), l);
                    }
                }
                m.popPose();
            }
            case "spell_leaves" -> {
                for (int i = 0; i < 24; i++) {
                    float u = frac(t * 0.008F + i / 24.0F);
                    float ang = (float) Math.toRadians(i * 137.5F + t * 4.0F);
                    float r = 9.0F + Mth.sin(i) * 2.0F - u * 2.0F;
                    m.pushPose();
                    m.translate(Mth.cos(ang) * r, 24.0F - u * 32.0F, Mth.sin(ang) * r);
                    m.mulPose(Axis.YP.rotationDegrees(t * 6 + i * 30));
                    m.mulPose(Axis.XP.rotationDegrees(t * 4 + i * 50));
                    if (!glow) {
                        int col = (i % 3 == 0) ? 0xFF4CAF50 : (i % 3 == 1 ? 0xFF7BD148 : 0xFF2E8B3A);
                        bx(m, vc, -0.8F, -0.1F, -0.5F, 0.8F, 0.1F, 0.5F, col, l);
                    } else if (i % 4 == 0) {
                        cube(m, vc, 0, 0, 0, 0.3F, a(0xE8FF7A, 0.6F + 0.4F * pulse(t, 0.3F, i)), l);
                    }
                    m.popPose();
                }
                if (!glow) {
                    m.pushPose();
                    m.translate(0.0F, 23.9F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 0.8F));
                    int[] petals = {0xFFFF6FA8, 0xFFFFE45C, 0xFFB070FF, 0xFFFFFFFF};
                    for (int k = 0; k < 8; k++) {
                        float ang = k * (float) (Math.PI / 4);
                        float x = Mth.cos(ang) * 10.0F, z = Mth.sin(ang) * 10.0F;
                        bx(m, vc, x - 0.15F, -2.0F, z - 0.15F, x + 0.15F, 0.0F, z + 0.15F, 0xFF2E8B3A, l);
                        bx(m, vc, x - 0.7F, -2.6F, z - 0.7F, x + 0.7F, -2.0F, z + 0.7F, petals[k % 4], l);
                        bx(m, vc, x - 0.25F, -2.75F, z - 0.25F, x + 0.25F, -2.55F, z + 0.25F, 0xFFFFC832, l);
                    }
                    m.popPose();
                }
            }
            case "spell_shadow" -> {
                float[] yaw = {-60, -25, 25, 60};
                for (int i = 0; i < 4; i++) {
                    m.pushPose();
                    m.translate(i < 2 ? -1.5F : 1.5F, 4.0F, 2.6F);
                    m.mulPose(Axis.YP.rotationDegrees(yaw[i]));
                    m.mulPose(Axis.XP.rotationDegrees(-30.0F - (i % 2) * 15.0F));
                    for (int k = 0; k < 9; k++) {
                        float w = 1.0F - k * 0.08F;
                        m.mulPose(Axis.XP.rotationDegrees(Mth.sin(t * 0.12F + k * 0.6F + i) * 12.0F));
                        m.mulPose(Axis.YP.rotationDegrees(Mth.cos(t * 0.1F + k * 0.5F + i * 2) * 8.0F));
                        if (!glow) bx(m, vc, -w, -w, 0, w, w, 1.9F, 0xFF1A0F24, l);
                        else if (k >= 6) bx(m, vc, -w - 0.12F, -w - 0.12F, 0, w + 0.12F, w + 0.12F, 1.9F, a(0x8A3CFF, 0.25F + 0.3F * pulse(t, 0.2F, i + k)), l);
                        else if (k % 2 == 0) bx(m, vc, -0.3F, -w - 0.1F, 0.6F, 0.3F, -w, 1.2F, a(0xB04CFF, 0.8F), l);
                        m.translate(0.0F, 0.0F, 1.9F);
                    }
                    if (glow) cube(m, vc, 0, 0, 0, 0.5F, a(0xE0A0FF, 0.9F), l);
                    m.popPose();
                }
            }
            default -> { }
        }
    }
}
