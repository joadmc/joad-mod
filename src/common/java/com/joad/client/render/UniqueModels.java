package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

import static com.joad.client.render.Models.*;

/**
 * Cosméticos v2.2: alas, cabeza, auras y mascotas nuevas, incluidos los exclusivos de cajas y misiones.
 * Todo son cubos 3D animados (pasada sólida + pasada brillante), sin partículas.
 * Ejes en píxeles: y hacia abajo, -z hacia delante.
 */
public final class UniqueModels {
    private UniqueModels() {}

    private static int o(int rgb) { return 0xFF000000 | (rgb & 0xFFFFFF); }

    // ================================================================ registro
    public static boolean isWing(String id) {
        return switch (id) {
            case "wings_koi", "wings_clockwork", "wings_lotus", "wings_storm", "wings_solar",
                 "wings_thunder_god", "wings_galaxy_rift", "wings_champion" -> true;
            default -> false;
        };
    }

    public static boolean isHead(String id) {
        return switch (id) {
            case "acc_gyro_halo", "acc_crystal_horns", "hat_ufo", "hat_pumpkin", "acc_nebula_crown",
                 "hat_storm_cloud", "acc_planet_orbit", "acc_legend_crown" -> true;
            default -> false;
        };
    }

    public static boolean isAura(String id) {
        return switch (id) {
            case "aura_swords", "aura_data", "aura_flowers", "aura_void_rift", "aura_tempest", "aura_supernova" -> true;
            default -> false;
        };
    }

    public static boolean isPet(String id) {
        return switch (id) {
            case "pet_cube", "pet_eye", "pet_storm_spirit", "pet_mini_planet", "pet_trophy" -> true;
            default -> false;
        };
    }

    // ================================================================== ALAS
    /** Origen en la espalda del jugador (+z hacia atrás). */
    public static void wings(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        float flap = (c.air() ? 8.0F : 20.0F + c.move() * 8.0F) + Mth.sin(t * 0.09F) * 6.0F;
        for (int side = -1; side <= 1; side += 2) {
            m.pushPose();
            m.translate(side * 1.5F, 2.0F, 0.8F);
            m.mulPose(Axis.YP.rotationDegrees(-side * flap));
            m.scale(side, 1.0F, 1.0F);
            switch (id) {
                case "wings_koi" -> koi(m, vc, glow, l, t);
                case "wings_clockwork" -> clockwork(m, vc, glow, l, t);
                case "wings_lotus" -> lotus(m, vc, glow, l, t);
                case "wings_storm" -> storm(m, vc, glow, l, t, false);
                case "wings_solar" -> solar(m, vc, glow, l, t);
                case "wings_thunder_god" -> storm(m, vc, glow, l, t, true);
                case "wings_galaxy_rift" -> galaxy(m, vc, glow, l, t);
                case "wings_champion" -> champion(m, vc, glow, l, t);
                default -> {}
            }
            m.popPose();
        }
        // piezas centrales
        switch (id) {
            case "wings_solar" -> {
                m.pushPose();
                m.translate(0.0F, -2.0F, 2.2F);
                m.mulPose(Axis.ZP.rotationDegrees(t * 1.5F));
                if (glow) {
                    ring(m, vc, 4.5F, 6.0F, a(0xFFD24A, 0.55F + 0.3F * pulse(t, 0.15F, 0)), l);
                    for (int k = 0; k < 12; k++) ray(m, vc, 0, 0, k * 30.0F, 6.5F, 6.5F + 2.0F + 1.5F * pulse(t, 0.3F, k), 0.4F, 0.2F, a(0xFFF2A0, 0.85F), l);
                } else {
                    cube(m, vc, 0, 0, 0.2F, 2.6F, o(0xF2A81E), l);
                }
                m.popPose();
            }
            case "wings_galaxy_rift" -> {
                m.pushPose();
                m.translate(0.0F, 0.0F, 3.5F);
                m.mulPose(Axis.XP.rotationDegrees(70.0F));
                m.mulPose(Axis.ZP.rotationDegrees(t * 2.0F));
                if (glow) ring(m, vc, 7.0F, 8.0F, a(0xB48CFF, 0.55F), l);
                else cube(m, vc, 7.5F, 0, 0, 0.9F, o(0x6A4ADC), l);
                m.popPose();
            }
            case "wings_champion" -> {
                if (glow) {
                    m.pushPose();
                    m.translate(0.0F, -11.0F, 2.0F);
                    ring(m, vc, 3.5F, 4.2F, a(0xFFE27A, 0.6F + 0.3F * pulse(t, 0.12F, 0)), l);
                    m.popPose();
                }
            }
            default -> {}
        }
    }

    private static void koi(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        for (int k = 0; k < 6; k++) {
            float ang = -40.0F + k * 18.0F + Mth.sin(t * 0.12F + k * 0.6F) * 6.0F;
            m.pushPose();
            m.mulPose(Axis.ZP.rotationDegrees(ang));
            for (int s = 0; s < 7; s++) {
                float x = 1.0F + s * 2.2F, w = 1.6F - s * 0.12F;
                float wave = Mth.sin(t * 0.2F - s * 0.7F + k) * 0.6F;
                int col = (s + k) % 3 == 0 ? 0xF4F0EA : (s > 4 ? 0xD8301E : 0xF07A1E);
                if (!glow) bx(m, vc, x, -w + wave, -0.2F, x + 2.3F, w + wave, 0.2F, o(col), l);
                else if (s == 6) cube(m, vc, x + 2.0F, wave, 0, 0.5F, a(0xFFC08A, 0.6F), l);
            }
            m.popPose();
        }
    }

    private static void clockwork(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        int brass = o(0xC8963C), dark = o(0x5A3E1E);
        if (!glow) {
            beam(m, vc, 0, 0, 16, -8, 0.7F, dark, l);
            for (int k = 0; k < 6; k++) {
                float bx0 = 2.0F + k * 2.6F, by0 = -1.0F - k * 1.3F;
                float len = 10.0F - Math.abs(k - 2.5F) * 1.5F;
                m.pushPose();
                m.translate(bx0, by0, 0.3F);
                m.mulPose(Axis.ZP.rotationDegrees(70.0F + k * 4.0F + Mth.sin(t * 0.1F + k) * 3.0F));
                bx(m, vc, 0, -0.9F, -0.25F, len, 0.9F, 0.25F, k % 2 == 0 ? brass : o(0xE0B85A), l);
                m.popPose();
            }
        }
        m.pushPose();
        m.translate(9.0F, 2.0F, 0.8F);
        gear(m, vc, 4.0F, 10, t * 2.0F, glow ? a(0xFFD27A, 0.0F) : brass, glow ? a(0, 0) : dark, l);
        if (glow) {
            m.mulPose(Axis.ZP.rotationDegrees(t * 6.0F));
            ray(m, vc, 0, 0, 0, 0, 3.0F, 0.25F, 0.3F, a(0xFFE9A0, 0.9F), l);
        }
        m.popPose();
        m.pushPose();
        m.translate(14.5F, -5.0F, 0.6F);
        gear(m, vc, 2.6F, 8, -t * 3.0F, glow ? a(0, 0) : brass, glow ? a(0, 0) : dark, l);
        m.popPose();
    }

    private static void lotus(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        for (int layer = 0; layer < 3; layer++) {
            for (int k = 0; k < 5; k++) {
                float ang = -55.0F + k * 26.0F + layer * 8.0F;
                float len = 16.0F - layer * 3.5F;
                m.pushPose();
                m.translate(0, 0, layer * 0.5F);
                m.mulPose(Axis.ZP.rotationDegrees(ang + Mth.sin(t * 0.08F + k) * 3.0F));
                for (int s = 0; s < 6; s++) {
                    float f = s / 5.0F;
                    float w = Mth.sin(f * 3.1416F) * (2.4F - layer * 0.4F) + 0.3F;
                    float x = 1.0F + f * len;
                    int col = lerpRgb(0xFFF0F6, layer == 0 ? 0xF25A9A : 0xFF8CC0, f);
                    if (!glow) bx(m, vc, x, -w, -0.15F, x + len / 5.5F, w, 0.15F, o(col), l);
                }
                if (glow) cube(m, vc, len + 1.2F, 0, 0, 0.45F, a(0xFFD2EA, 0.5F + 0.4F * pulse(t, 0.2F, k + layer)), l);
                m.popPose();
            }
        }
    }

    private static void storm(PoseStack m, VertexConsumer vc, boolean glow, int l, float t, boolean god) {
        int cloud = god ? 0x3A4256 : 0x8C96AA, cloud2 = god ? 0x5A6480 : 0xC8D0DC;
        float scale = god ? 1.25F : 1.0F;
        m.pushPose();
        m.scale(scale, scale, scale);
        if (!glow) {
            if (god) {
                // armazón metálico con plumas de acero
                beam(m, vc, 0, 0, 18, -10, 0.8F, o(0xB8C2D2), l);
                for (int k = 0; k < 7; k++) {
                    m.pushPose();
                    m.translate(2.0F + k * 2.5F, -1.2F - k * 1.4F, 0.3F);
                    m.mulPose(Axis.ZP.rotationDegrees(75.0F + k * 3.0F));
                    bx(m, vc, 0, -0.8F, -0.25F, 13.0F - Math.abs(k - 3) * 1.8F, 0.8F, 0.25F, o(k % 2 == 0 ? 0x8A96AC : 0xC8D2E2), l);
                    m.popPose();
                }
            } else {
                for (int k = 0; k < 9; k++) {
                    float x = 3.0F + (k % 5) * 3.2F, y = -6.0F + (k / 5) * 6.0F + (k % 2) * 2.0F;
                    float r = 2.4F - (k % 3) * 0.4F + Mth.sin(t * 0.06F + k) * 0.2F;
                    cube(m, vc, x, y, 0, r, o(k % 2 == 0 ? cloud : cloud2), l);
                }
            }
        } else {
            // rayos en zigzag que cambian
            int seed = (int) (t / 5.0F);
            for (int b = 0; b < (god ? 3 : 2); b++) {
                float x = 4.0F + b * 5.0F, y = -6.0F;
                for (int s = 0; s < 5; s++) {
                    int n = seed * 37 + b * 11 + s * 7;
                    float nx = x + rnd(n) * 2.2F + 0.8F, ny = y + 3.4F;
                    beam(m, vc, x, y, nx, ny, 0.18F, a(0xFFFFFF, 0.95F), l);
                    beam(m, vc, x, y, nx, ny, 0.5F, a(god ? 0xFFE04A : 0x6AB4FF, 0.35F), l);
                    x = nx; y = ny;
                }
            }
            if (god) for (int k = 0; k < 4; k++)
                cube(m, vc, 4.0F + k * 4.0F, -3.0F - k * 2.0F, 0.4F, 0.6F, a(0xFFE04A, 0.5F + 0.4F * pulse(t, 0.4F, k)), l);
        }
        m.popPose();
    }

    private static void solar(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        for (int k = 0; k < 7; k++) {
            float ang = -60.0F + k * 18.0F;
            float len = 18.0F - Math.abs(k - 3) * 2.0F;
            m.pushPose();
            m.mulPose(Axis.ZP.rotationDegrees(ang + Mth.sin(t * 0.07F + k * 0.4F) * 2.0F));
            if (!glow) {
                bx(m, vc, 1.0F, -1.1F, -0.3F, len, 1.1F, 0.3F, o(k % 2 == 0 ? 0xF2B638 : 0xFFE08A), l);
                bx(m, vc, len - 2.0F, -1.4F, -0.4F, len + 1.0F, 1.4F, 0.4F, o(0xFFF6D8), l);
            } else {
                float p = pulse(t, 0.2F, k * 0.7F);
                bx(m, vc, 2.0F, -0.35F, -0.35F, len * (0.6F + 0.4F * p), 0.35F, 0.35F, a(0xFFF2B0, 0.85F), l);
                cube(m, vc, len + 2.0F, 0, 0, 0.6F, a(hsv(t * 0.01F + k * 0.1F, 0.35F, 1.0F), 0.8F), l);
            }
            m.popPose();
        }
    }

    private static void galaxy(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        float[][] pts = {{1, -1}, {16, -12}, {22, 2}, {12, 14}, {2, 6}};
        if (!glow) {
            for (int i = 0; i < pts.length; i++) {
                float[] p = pts[i], q = pts[(i + 1) % pts.length];
                beam(m, vc, p[0], p[1], q[0], q[1], 0.45F, o(0x1A1430), l);
            }
            for (int k = 0; k < 4; k++) cube(m, vc, 8.0F + k * 2.5F, -2.0F + (k % 2) * 3.0F, 0.0F, 1.6F - k * 0.2F, o(0x2A1E5A), l);
        } else {
            for (int i = 0; i < pts.length; i++) {
                float[] p = pts[i], q = pts[(i + 1) % pts.length];
                beam(m, vc, p[0], p[1], q[0], q[1], 0.7F, a(hsv(t * 0.008F + i * 0.15F, 0.6F, 1.0F), 0.45F), l);
            }
            // estrellas que parpadean dentro del marco
            for (int k = 0; k < 22; k++) {
                float u = 0.5F + 0.5F * rnd(k * 3), v = rnd(k * 3 + 1);
                float x = 3.0F + u * 16.0F, y = v * 9.0F + 1.5F;
                float tw = pulse(t, 0.15F + (k % 5) * 0.04F, k);
                cube(m, vc, x, y, 0.1F, 0.18F + 0.28F * tw, a(k % 4 == 0 ? 0xFFB4F0 : 0xFFFFFF, 0.4F + 0.6F * tw), l);
            }
            // nebulosa
            for (int k = 0; k < 4; k++) cube(m, vc, 8.0F + k * 2.5F, -2.0F + (k % 2) * 3.0F, 0.0F, 1.9F - k * 0.2F, a(k % 2 == 0 ? 0x8A4AFF : 0x4AB4FF, 0.25F), l);
        }
    }

    private static void champion(PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        // alas de laurel dorado
        for (int k = 0; k < 9; k++) {
            float f = k / 8.0F;
            float x = 1.5F + f * 15.0F, y = -2.0F - Mth.sin(f * 3.1416F) * 7.0F + f * 6.0F;
            for (int s = -1; s <= 1; s += 2) {
                m.pushPose();
                m.translate(x, y, 0.2F);
                m.mulPose(Axis.ZP.rotationDegrees(-30.0F + f * 80.0F + s * 35.0F + Mth.sin(t * 0.1F + k) * 4.0F));
                if (!glow) bx(m, vc, 0, -0.7F, -0.2F, 4.0F - f * 1.2F, 0.7F, 0.2F, o(s < 0 ? 0xE8B830 : 0xFFD860), l);
                m.popPose();
            }
            if (!glow) cube(m, vc, x, y, 0.2F, 0.5F, o(0xA87A14), l);
            else if (k % 2 == 0) cube(m, vc, x, y, 0.4F, 0.45F, a(0xFFF6C0, 0.5F + 0.4F * pulse(t, 0.25F, k)), l);
        }
    }

    // ================================================================ CABEZA
    /** Origen en el pivote de la cabeza (cuello). La cabeza va de y=-8 a y=0. */
    public static void head(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "acc_gyro_halo" -> {
                m.pushPose();
                m.translate(0.0F, -11.5F + Mth.sin(t * 0.1F) * 0.4F, 0.0F);
                int[] cols = {0x4AE0FF, 0xFF5AD2, 0xFFE04A};
                for (int k = 0; k < 3; k++) {
                    m.pushPose();
                    m.mulPose(Axis.YP.rotationDegrees(t * (2.0F + k)));
                    m.mulPose(Axis.XP.rotationDegrees(60.0F * k + t * (1.0F + k * 0.5F)));
                    if (glow) ring(m, vc, 2.6F + k * 0.6F, 3.1F + k * 0.6F, a(cols[k], 0.75F), l);
                    else cube(m, vc, 2.85F + k * 0.6F, 0, 0, 0.3F, o(0x2A2A3A), l);
                    m.popPose();
                }
                if (glow) cube(m, vc, 0, 0, 0, 0.7F, a(0xFFFFFF, 0.9F), l);
                m.popPose();
            }
            case "acc_crystal_horns" -> {
                for (int s = -1; s <= 1; s += 2) {
                    m.pushPose();
                    m.translate(s * 3.0F, -8.0F, -1.0F);
                    m.mulPose(Axis.ZP.rotationDegrees(s * 25.0F));
                    for (int k = 0; k < 5; k++) {
                        float w = 0.9F - k * 0.15F;
                        m.translate(0, -1.3F, 0);
                        m.mulPose(Axis.ZP.rotationDegrees(-s * 8.0F));
                        if (!glow) bx(m, vc, -w, -1.4F, -w, w, 0, w, o(lerpRgb(0x6A2AB4, 0xE0A8FF, k / 4.0F)), l);
                        else bx(m, vc, -w - 0.12F, -1.4F, -w - 0.12F, w + 0.12F, 0, w + 0.12F, a(0xC88CFF, 0.2F + 0.2F * pulse(t, 0.2F, k)), l);
                    }
                    m.popPose();
                }
            }
            case "hat_ufo" -> {
                m.pushPose();
                m.translate(0.0F, -12.0F + Mth.sin(t * 0.12F) * 0.8F, 0.0F);
                m.mulPose(Axis.YP.rotationDegrees(t * 4.0F));
                if (!glow) {
                    bx(m, vc, -5.0F, -0.6F, -5.0F, 5.0F, 0.6F, 5.0F, o(0x9AA4B4), l);
                    bx(m, vc, -6.0F, -0.3F, -2.0F, 6.0F, 0.3F, 2.0F, o(0x7A8496), l);
                    bx(m, vc, -2.0F, -0.3F, -6.0F, 2.0F, 0.3F, 6.0F, o(0x7A8496), l);
                    bx(m, vc, -2.5F, 0.6F, -2.5F, 2.5F, 1.2F, 2.5F, o(0x5A6474), l);
                } else {
                    bx(m, vc, -2.4F, -3.0F, -2.4F, 2.4F, -0.6F, 2.4F, a(0x7AF0C8, 0.45F), l);
                    cube(m, vc, 0, -2.0F, 0, 0.8F, a(0x4AFF8A, 0.9F), l);
                    for (int k = 0; k < 8; k++) {
                        float an = k * 0.785F;
                        int col = hsv(k / 8.0F + t * 0.02F, 0.7F, 1.0F);
                        cube(m, vc, Mth.cos(an) * 5.2F, 0, Mth.sin(an) * 5.2F, 0.45F, a(col, 0.4F + 0.6F * pulse(t, 0.5F, k)), l);
                    }
                    bx(m, vc, -1.6F, 1.2F, -1.6F, 1.6F, 3.5F, 1.6F, a(0x9AFFC8, 0.12F + 0.1F * pulse(t, 0.3F, 0)), l);
                }
                m.popPose();
            }
            case "hat_pumpkin" -> {
                if (!glow) {
                    bx(m, vc, -4.6F, -8.7F, -4.6F, 4.6F, 0.2F, 4.6F, o(0xE07A14), l);
                    for (int k = -1; k <= 1; k += 2) bx(m, vc, k * 2.3F - 0.4F, -8.75F, -4.7F, k * 2.3F + 0.4F, 0.25F, 4.7F, o(0xC4600C), l);
                    bx(m, vc, -0.6F, -10.3F, -0.6F, 0.6F, -8.7F, 0.6F, o(0x4A7A1E), l);
                    bx(m, vc, 0.4F, -10.0F, -0.5F, 2.2F, -9.4F, 0.5F, o(0x5A9A2A), l);
                } else {
                    int fire = a(0xFFC83A, 0.75F + 0.25F * pulse(t, 0.35F, 0));
                    bx(m, vc, -3.2F, -6.0F, -4.75F, -1.2F, -4.4F, -4.62F, fire, l);
                    bx(m, vc, 1.2F, -6.0F, -4.75F, 3.2F, -4.4F, -4.62F, fire, l);
                    bx(m, vc, -0.5F, -4.2F, -4.75F, 0.5F, -3.2F, -4.62F, fire, l);
                    bx(m, vc, -3.0F, -2.6F, -4.75F, 3.0F, -1.4F, -4.62F, fire, l);
                }
            }
            case "acc_nebula_crown" -> {
                m.pushPose();
                m.translate(0.0F, -9.0F, 0.0F);
                if (!glow) {
                    headBand(m, vc, -0.8F, 0.6F, 0.6F, o(0x1E1440), l);
                    for (int k = 0; k < 8; k++) {
                        float an = k * 0.785F;
                        float h = k % 2 == 0 ? 2.6F : 1.6F;
                        bx(m, vc, Mth.cos(an) * 4.4F - 0.4F, -0.8F - h, Mth.sin(an) * 4.4F - 0.4F,
                            Mth.cos(an) * 4.4F + 0.4F, -0.8F, Mth.sin(an) * 4.4F + 0.4F, o(0x3A2A7A), l);
                    }
                } else {
                    for (int k = 0; k < 8; k++) {
                        float an = k * 0.785F;
                        float h = k % 2 == 0 ? 2.6F : 1.6F;
                        cube(m, vc, Mth.cos(an) * 4.4F, -1.0F - h, Mth.sin(an) * 4.4F, 0.5F, a(hsv(t * 0.01F + k / 8.0F, 0.6F, 1.0F), 0.9F), l);
                    }
                    m.mulPose(Axis.YP.rotationDegrees(-t * 1.5F));
                    for (int k = 0; k < 10; k++) {
                        float an = k * 0.628F;
                        float y = -4.5F + Mth.sin(t * 0.1F + k) * 0.8F;
                        cube(m, vc, Mth.cos(an) * 6.5F, y, Mth.sin(an) * 6.5F, 0.3F, a(0xFFFFFF, 0.5F + 0.5F * pulse(t, 0.3F, k)), l);
                    }
                    ring(m, vc, 6.0F, 6.4F, a(0xB48CFF, 0.3F), l);
                }
                m.popPose();
            }
            case "hat_storm_cloud" -> {
                m.pushPose();
                m.translate(0.0F, -14.0F + Mth.sin(t * 0.08F) * 0.4F, 0.0F);
                if (!glow) {
                    float[][] puffs = {{0, 0, 0, 2.8F}, {-3, 0.6F, 0.5F, 2.2F}, {3, 0.5F, -0.5F, 2.3F}, {-1.2F, -1.6F, 1, 2.0F}, {1.5F, -1.2F, -1, 2.0F}, {0, 0.8F, 2.4F, 1.8F}, {0, 0.8F, -2.4F, 1.8F}};
                    for (float[] p : puffs) cube(m, vc, p[0], p[1], p[2], p[3], o(0x3E4658), l);
                } else {
                    // lluvia
                    for (int k = 0; k < 12; k++) {
                        float u = frac(t * 0.05F + rnd(k) * 0.5F + 0.5F);
                        float x = rnd(k * 7) * 3.5F, z = rnd(k * 7 + 3) * 3.5F;
                        bx(m, vc, x - 0.08F, 2.5F + u * 4.0F, z - 0.08F, x + 0.08F, 3.4F + u * 4.0F, z + 0.08F, a(0x8AC8FF, 0.7F * (1 - u)), l);
                    }
                    int seed = (int) (t / 7.0F);
                    if (rnd(seed) > 0.2F) {
                        float x = rnd(seed * 3) * 2.5F, y = 2.5F, z = rnd(seed * 5) * 2.5F;
                        for (int s = 0; s < 3; s++) {
                            float nx = x + rnd(seed + s * 13) * 1.5F, ny = y + 1.8F, nz = z + rnd(seed + s * 17) * 1.5F;
                            beam3(m, vc, x, y, z, nx, ny, nz, 0.12F, a(0xFFFFFF, 0.95F), l);
                            beam3(m, vc, x, y, z, nx, ny, nz, 0.35F, a(0xFFE04A, 0.35F), l);
                            x = nx; y = ny; z = nz;
                        }
                    }
                    cube(m, vc, 0, 0, 0, 3.0F, a(0x6A78A0, 0.12F + 0.15F * pulse(t, 0.9F, 0)), l);
                }
                m.popPose();
            }
            case "acc_planet_orbit" -> {
                m.pushPose();
                m.translate(0.0F, -5.0F, 0.0F);
                int[][] planets = {{0xE0703A, 0xF2A060}, {0x3A8AE0, 0x7ADC8A}, {0xD8C080, 0xF6E8B8}};
                for (int k = 0; k < 3; k++) {
                    float r = 7.0F + k * 2.0F, sp = 2.4F - k * 0.6F;
                    m.pushPose();
                    m.mulPose(Axis.XP.rotationDegrees(15.0F - k * 12.0F));
                    m.mulPose(Axis.YP.rotationDegrees(t * sp + k * 120.0F));
                    m.translate(r, 0, 0);
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                    float s = 1.0F + k * 0.25F;
                    if (!glow) {
                        cube(m, vc, 0, 0, 0, s, o(planets[k][0]), l);
                        bx(m, vc, -s - 0.05F, -s * 0.3F, -s - 0.05F, s + 0.05F, s * 0.2F, s + 0.05F, o(planets[k][1]), l);
                        if (k == 2) bx(m, vc, -s * 2.0F, -0.1F, -s * 2.0F, s * 2.0F, 0.1F, s * 2.0F, o(0xB89A5A), l);
                    } else {
                        cube(m, vc, 0, 0, 0, s + 0.3F, a(planets[k][1], 0.18F), l);
                    }
                    m.popPose();
                    if (glow) {
                        m.pushPose();
                        m.mulPose(Axis.XP.rotationDegrees(15.0F - k * 12.0F));
                        ring(m, vc, r - 0.08F, r + 0.08F, a(0xFFFFFF, 0.18F), l);
                        m.popPose();
                    }
                }
                m.popPose();
            }
            case "acc_legend_crown" -> {
                m.pushPose();
                m.translate(0.0F, -8.6F, 0.0F);
                if (!glow) {
                    headBand(m, vc, -0.4F, 0.8F, 0.55F, o(0xE8B020), l);
                    for (int k = 0; k < 12; k++) {
                        float an = k * 0.5236F;
                        float h = (k % 3 == 0) ? 3.4F : 2.0F;
                        float x = Mth.cos(an) * 4.5F, z = Mth.sin(an) * 4.5F;
                        bx(m, vc, x - 0.45F, -0.4F - h, z - 0.45F, x + 0.45F, -0.4F, z + 0.45F, o(k % 3 == 0 ? 0xFFD84A : 0xD89A18), l);
                    }
                } else {
                    for (int k = 0; k < 4; k++) {
                        float an = k * 1.5708F;
                        cube(m, vc, Mth.cos(an) * 4.5F, -4.3F, Mth.sin(an) * 4.5F, 0.55F, a(new int[]{0xFF3A5A, 0x3AFFB4, 0x5A8CFF, 0xFFE04A}[k], 0.9F), l);
                    }
                    m.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
                    for (int k = 0; k < 6; k++) {
                        float an = k * 1.047F;
                        cube(m, vc, Mth.cos(an) * 6.0F, -2.0F + Mth.sin(t * 0.15F + k) * 1.0F, Mth.sin(an) * 6.0F, 0.25F, a(0xFFF2B0, 0.85F), l);
                    }
                }
                m.popPose();
            }
            default -> {}
        }
    }

    // ================================================================= AURAS
    /** Origen en la raíz del jugador: y=0 cuello, y=24 pies. */
    public static void aura(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "aura_swords" -> {
                for (int k = 0; k < 6; k++) {
                    float an = t * 2.0F + k * 60.0F;
                    m.pushPose();
                    m.mulPose(Axis.YP.rotationDegrees(an));
                    m.translate(11.0F, 8.0F + Mth.sin(t * 0.1F + k) * 1.5F, 0.0F);
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    sword(m, vc, glow, l, t, k);
                    m.popPose();
                }
            }
            case "aura_data" -> {
                if (!glow) return;
                for (int k = 0; k < 26; k++) {
                    float u = frac(t * 0.012F + rnd(k) * 0.5F + 0.5F);
                    float an = k * 2.399F;
                    float r = 8.0F + (k % 4) * 2.0F;
                    float x = Mth.cos(an) * r, z = Mth.sin(an) * r, y = 24.0F - u * 34.0F;
                    float s = 0.35F + (k % 3) * 0.2F;
                    cube(m, vc, x, y, z, s, a(k % 5 == 0 ? 0xFFFFFF : 0x3AFF7A, 0.85F * (1 - u)), l);
                    cube(m, vc, x, y, z, s + 0.25F, a(0x3AFF7A, 0.15F * (1 - u)), l);
                }
                m.pushPose();
                m.translate(0.0F, 23.8F, 0.0F);
                ring(m, vc, 9.5F, 10.2F, a(0x3AFF7A, 0.35F + 0.25F * pulse(t, 0.2F, 0)), l);
                m.popPose();
            }
            case "aura_flowers" -> {
                for (int k = 0; k < 10; k++) {
                    float an = k * 0.6283F;
                    float grow = 1.1F + 0.5F * pulse(t, 0.05F, k);
                    float x = Mth.cos(an) * 10.0F, z = Mth.sin(an) * 10.0F;
                    m.pushPose();
                    m.translate(x, 24.0F, z);
                    m.scale(grow, grow, grow);
                    m.mulPose(Axis.YP.rotationDegrees(t * 1.0F + k * 36.0F));
                    int petal = new int[]{0xFF6A9A, 0xFFE04A, 0xB48CFF, 0xFFFFFF, 0x6AC8FF}[k % 5];
                    if (!glow) {
                        bx(m, vc, -0.2F, -3.0F, -0.2F, 0.2F, 0.0F, 0.2F, o(0x3AA03A), l);
                        bx(m, vc, -1.2F, -3.4F, -0.4F, 1.2F, -2.8F, 0.4F, o(petal), l);
                        bx(m, vc, -0.4F, -3.4F, -1.2F, 0.4F, -2.8F, 1.2F, o(petal), l);
                    } else {
                        cube(m, vc, 0, -3.3F, 0, 0.35F, a(0xFFF6A0, 0.95F), l);
                    }
                    m.popPose();
                }
            }
            case "aura_void_rift" -> {
                m.pushPose();
                m.translate(0.0F, 6.0F, 7.0F);
                float open = 0.8F + 0.2F * pulse(t, 0.1F, 0);
                for (int s = 0; s < 10; s++) {
                    float y = -12.0F + s * 2.6F;
                    float w = Mth.sin(s / 9.0F * 3.1416F) * 3.0F * open + 0.2F;
                    float off = Mth.sin(s * 1.7F) * 1.2F;
                    if (glow) {
                        bx(m, vc, off - w, y, -0.2F, off + w, y + 2.7F, 0.2F, a(0x8A2AFF, 0.6F), l);
                        bx(m, vc, off - w * 0.4F, y, -0.25F, off + w * 0.4F, y + 2.7F, 0.25F, a(0xFFB4FF, 0.9F), l);
                    } else {
                        bx(m, vc, off - w - 0.6F, y, -0.15F, off - w, y + 2.7F, 0.15F, o(0x120A1E), l);
                        bx(m, vc, off + w, y, -0.15F, off + w + 0.6F, y + 2.7F, 0.15F, o(0x120A1E), l);
                    }
                }
                for (int k = 0; k < 8; k++) {
                    float an = t * 0.03F + k * 0.785F;
                    float r = 6.0F + Mth.sin(t * 0.07F + k) * 1.5F;
                    m.pushPose();
                    m.translate(Mth.cos(an) * r, Mth.sin(an) * r * 1.4F, 0.5F);
                    m.mulPose(Axis.ZP.rotationDegrees(t * 3.0F + k * 40));
                    if (glow) cube(m, vc, 0, 0, 0, 0.55F, a(0xC86AFF, 0.35F), l);
                    else crystal(m, vc, 0.5F, 1.4F, o(0x2A1A4A), l);
                    m.popPose();
                }
                m.popPose();
            }
            case "aura_tempest" -> {
                for (int ring = 0; ring < 6; ring++) {
                    float y = 24.0F - ring * 5.0F;
                    float r = 6.0F + ring * 1.6F;
                    m.pushPose();
                    m.translate(0.0F, y, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * (6.0F - ring * 0.5F) + ring * 25.0F));
                    for (int k = 0; k < 10; k++) {
                        float an = k * 0.6283F;
                        if (k % 3 == 0) continue;
                        float x = Mth.cos(an) * r, z = Mth.sin(an) * r;
                        if (glow) cube(m, vc, x, 0, z, 0.35F, a(0xA8D8FF, 0.35F), l);
                        else bx(m, vc, x - 0.8F, -0.25F, z - 0.8F, x + 0.8F, 0.25F, z + 0.8F, o(ring % 2 == 0 ? 0x5A6A8A : 0x8A9AB8), l);
                    }
                    m.popPose();
                }
                if (glow) {
                    int seed = (int) (t / 6.0F);
                    for (int b = 0; b < 2; b++) {
                        float an = rnd(seed * 7 + b) * 3.14F;
                        float x = Mth.cos(an) * 12.0F, z = Mth.sin(an) * 12.0F, y = -10.0F;
                        for (int s = 0; s < 6; s++) {
                            int n = seed * 19 + b * 41 + s * 5;
                            float nx = x + rnd(n) * 2.0F, ny = y + 5.6F, nz = z + rnd(n + 1) * 2.0F;
                            beam3(m, vc, x, y, z, nx, ny, nz, 0.15F, a(0xFFFFFF, 0.95F), l);
                            beam3(m, vc, x, y, z, nx, ny, nz, 0.45F, a(0xFFE04A, 0.35F), l);
                            x = nx; y = ny; z = nz;
                        }
                    }
                }
            }
            case "aura_supernova" -> {
                if (glow) {
                    for (int k = 0; k < 3; k++) {
                        float u = frac(t * 0.012F + k / 3.0F);
                        m.pushPose();
                        m.translate(0.0F, 10.0F, 0.0F);
                        m.mulPose(Axis.XP.rotationDegrees(90.0F + k * 30.0F));
                        m.mulPose(Axis.YP.rotationDegrees(k * 60.0F));
                        float r = 3.0F + u * 16.0F;
                        ring(m, vc, r, r + 0.8F, a(hsv(0.08F + k * 0.12F, 0.7F, 1.0F), 0.6F * (1.0F - u)), l);
                        m.popPose();
                    }
                    for (int k = 0; k < 14; k++) {
                        float an = k * 0.4488F + t * 0.02F;
                        float r = 13.0F + Mth.sin(t * 0.1F + k) * 1.5F;
                        cube(m, vc, Mth.cos(an) * r, 10.0F + Mth.sin(an * 2.0F) * 6.0F, Mth.sin(an) * r, 0.3F, a(0xFFF2B0, 0.6F + 0.4F * pulse(t, 0.3F, k)), l);
                    }
                }
                m.pushPose();
                m.translate(0.0F, -15.0F, 0.0F);
                m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                m.mulPose(Axis.XP.rotationDegrees(t * 2.0F));
                if (glow) {
                    cube(m, vc, 0, 0, 0, 1.6F + 0.4F * pulse(t, 0.4F, 0), a(0xFFF6D0, 0.9F), l);
                    cube(m, vc, 0, 0, 0, 2.6F, a(0xFF8A3A, 0.25F), l);
                } else {
                    cube(m, vc, 0, 0, 0, 1.1F, o(0xFFB43A), l);
                }
                m.popPose();
            }
            default -> {}
        }
    }

    private static void sword(PoseStack m, VertexConsumer vc, boolean glow, int l, float t, int k) {
        int[] blades = {0x8AE0FF, 0xFF6A6A, 0xB48CFF, 0xFFE04A, 0x6AFF9A, 0xFFFFFF};
        if (!glow) {
            bx(m, vc, -0.3F, -2.0F, -0.3F, 0.3F, 1.0F, 0.3F, o(0x4A2E1A), l);
            bx(m, vc, -1.6F, -2.4F, -0.4F, 1.6F, -2.0F, 0.4F, o(0xC8A040), l);
            bx(m, vc, -0.55F, -10.0F, -0.15F, 0.55F, -2.4F, 0.15F, o(0xD8E0EA), l);
        } else {
            bx(m, vc, -0.75F, -10.4F, -0.25F, 0.75F, -2.4F, 0.25F, a(blades[k % blades.length], 0.35F + 0.25F * pulse(t, 0.3F, k)), l);
        }
    }

    // ============================================================== MASCOTAS
    /** Origen = centro de la mascota, cara hacia -z. */
    public static void pet(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "pet_cube" -> {
                m.pushPose();
                m.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * 0.05F) * 15.0F));
                if (!glow) {
                    bx(m, vc, -2.5F, -2.5F, -2.5F, 2.5F, 2.5F, 2.5F, o(0xB8BEC8), l);
                    for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2)
                        bx(m, vc, sx * 2.55F - 0.9F, sy * 2.55F - 0.9F, -2.6F, sx * 2.55F + 0.9F, sy * 2.55F + 0.9F, 2.6F, o(0x6A707A), l);
                } else {
                    int pink = a(0xFF6AC8, 0.8F + 0.2F * pulse(t, 0.2F, 0));
                    for (int f = 0; f < 4; f++) {
                        m.pushPose();
                        m.mulPose(Axis.YP.rotationDegrees(f * 90.0F));
                        bx(m, vc, -0.9F, -0.7F, -2.62F, -0.1F, 0.3F, -2.55F, pink, l);
                        bx(m, vc, 0.1F, -0.7F, -2.62F, 0.9F, 0.3F, -2.55F, pink, l);
                        bx(m, vc, -0.5F, 0.3F, -2.62F, 0.5F, 1.0F, -2.55F, pink, l);
                        m.popPose();
                    }
                }
                m.popPose();
            }
            case "pet_eye" -> {
                if (!glow) {
                    bx(m, vc, -2.0F, -2.0F, -2.0F, 2.0F, 2.0F, 2.0F, o(0x1E5A4A), l);
                    bx(m, vc, -1.6F, -1.6F, -2.1F, 1.6F, 1.6F, -2.0F, o(0x2E8A6A), l);
                    bx(m, vc, -0.5F, -1.2F, -2.2F, 0.5F, 1.2F, -2.1F, o(0x0A0A0A), l);
                } else {
                    m.pushPose();
                    m.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
                    for (int k = 0; k < 6; k++) {
                        float an = k * 1.047F;
                        cube(m, vc, Mth.cos(an) * 3.5F, Mth.sin(t * 0.1F + k) * 0.6F, Mth.sin(an) * 3.5F, 0.25F, a(0xC86AFF, 0.7F), l);
                    }
                    m.popPose();
                    cube(m, vc, 0, 0, 0, 2.3F, a(0x3AFFB4, 0.1F + 0.1F * pulse(t, 0.2F, 0)), l);
                }
            }
            case "pet_storm_spirit" -> {
                if (!glow) {
                    cube(m, vc, 0, 0, 0, 2.2F, o(0x4A546A), l);
                    cube(m, vc, -2.0F, 0.6F, 0.3F, 1.6F, o(0x5A6480), l);
                    cube(m, vc, 2.0F, 0.5F, -0.2F, 1.7F, o(0x5A6480), l);
                    cube(m, vc, 0.3F, -1.6F, 0.5F, 1.5F, o(0x6A7490), l);
                } else {
                    bx(m, vc, -1.2F, -0.6F, -2.3F, -0.4F, 0.3F, -2.2F, a(0xFFF06A, 0.95F), l);
                    bx(m, vc, 0.4F, -0.6F, -2.3F, 1.2F, 0.3F, -2.2F, a(0xFFF06A, 0.95F), l);
                    float y = 2.4F;
                    float x = 0.0F;
                    for (int s = 0; s < 3; s++) {
                        float nx = (s % 2 == 0 ? 0.8F : -0.6F), ny = y + 1.3F;
                        beam(m, vc, x, y, nx, ny, 0.2F, a(0xFFE04A, 0.6F + 0.4F * pulse(t, 0.8F, s)), l);
                        x = nx; y = ny;
                    }
                }
            }
            case "pet_mini_planet" -> {
                m.pushPose();
                m.mulPose(Axis.ZP.rotationDegrees(20.0F));
                m.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
                if (!glow) {
                    cube(m, vc, 0, 0, 0, 2.0F, o(0x3A7ADC), l);
                    bx(m, vc, -1.2F, -2.05F, -2.05F, 1.6F, -0.4F, 0.8F, o(0x4AB45A), l);
                    bx(m, vc, -2.05F, 0.3F, -1.0F, 0.2F, 1.8F, 2.05F, o(0x4AB45A), l);
                    bx(m, vc, -3.8F, -0.12F, -3.8F, 3.8F, 0.12F, 3.8F, o(0xC8A86A), l);
                } else {
                    cube(m, vc, 0, 0, 0, 2.4F, a(0x6AC8FF, 0.18F), l);
                }
                m.popPose();
                m.pushPose();
                m.mulPose(Axis.YP.rotationDegrees(-t * 4.0F));
                if (!glow) cube(m, vc, 5.0F, -0.5F, 0, 0.6F, o(0xC8C8D0), l);
                else cube(m, vc, 5.0F, -0.5F, 0, 0.8F, a(0xFFFFFF, 0.2F), l);
                m.popPose();
            }
            case "pet_trophy" -> {
                m.pushPose();
                m.mulPose(Axis.YP.rotationDegrees(t * 1.5F));
                if (!glow) {
                    int gold = o(0xF2C038), dk = o(0xB8861A);
                    bx(m, vc, -1.8F, 2.2F, -1.8F, 1.8F, 3.0F, 1.8F, o(0x3A2A1A), l);
                    bx(m, vc, -0.5F, 0.6F, -0.5F, 0.5F, 2.2F, 0.5F, dk, l);
                    bx(m, vc, -2.0F, -2.8F, -2.0F, 2.0F, 0.6F, 2.0F, gold, l);
                    bx(m, vc, -1.5F, -2.85F, -1.5F, 1.5F, -2.4F, 1.5F, dk, l);
                    for (int s = -1; s <= 1; s += 2) bx(m, vc, s * 2.0F, -2.0F, -0.3F, s * 3.0F, -0.4F, 0.3F, gold, l);
                } else {
                    cube(m, vc, 0, -3.6F, 0, 0.5F, a(0xFFFFFF, 0.9F), l);
                    for (int k = 0; k < 5; k++) {
                        float an = k * 1.2566F + t * 0.05F;
                        cube(m, vc, Mth.cos(an) * 3.6F, -1.0F + Mth.sin(t * 0.1F + k) * 1.2F, Mth.sin(an) * 3.6F, 0.25F, a(0xFFE27A, 0.9F), l);
                    }
                }
                m.popPose();
            }
            default -> {}
        }
    }
}
