package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;

import static com.joad.client.render.Models.*;

/** Capas v2.3: normales, divinas y exclusivas de la Caja Joad (todo con cubos 3D). */
public final class NewCapes {
    private NewCapes() {}

    private static int rainbow(float t, float off, float s) { return hsv(t * 0.008F + off, s, 1.0F); }

    /** {exterior, interior, borde} o null si no es una capa de este archivo. */
    public static int[] palette(String id) {
        return switch (id) {
            case "cape_creeper" -> new int[]{0xFF3FA83A, 0xFF1E5A1C, 0xFF7AE070};
            case "cape_community" -> new int[]{0xFF3A2A7A, 0xFF1A1440, 0xFFFFD34D};
            case "cape_lava" -> new int[]{0xFF2A1410, 0xFF140A08, 0xFFFF6A10};
            case "cape_toxic" -> new int[]{0xFF1E2A14, 0xFF0E1408, 0xFF9AFF2A};
            case "cape_amethyst" -> new int[]{0xFF5A2A8A, 0xFF2E1448, 0xFFD49CFF};
            case "cape_ender" -> new int[]{0xFF101A1A, 0xFF060C0C, 0xFF3ACCA0};
            case "cape_soul" -> new int[]{0xFF2A2018, 0xFF14100A, 0xFF5AE6FF};
            case "cape_diamond" -> new int[]{0xFF2ACCD8, 0xFF146A72, 0xFFE0FFFF};
            case "cape_crimson_king" -> new int[]{0xFF7A0A14, 0xFF3A040A, 0xFFFFC832};
            case "cape_netherite" -> new int[]{0xFF2E2A2E, 0xFF161416, 0xFFE0A420};
            case "cape_solar_divine" -> new int[]{0xFFFFB020, 0xFFFFE8A0, 0xFFFFFFFF};
            case "cape_angel_divine" -> new int[]{0xFFFFFFFF, 0xFFE8F0FF, 0xFFFFE07A};
            case "cape_prism_divine" -> new int[]{0xFFF4F4FF, 0xFFDCDCF0, 0xFFFFFFFF};
            case "cape_cosmos_divine" -> new int[]{0xFF0C0820, 0xFF060410, 0xFFFFFFFF};
            case "cape_phoenix_divine" -> new int[]{0xFFC8300A, 0xFF5A1404, 0xFFFFE45C};
            case "cape_joad_king" -> new int[]{0xFFE8B020, 0xFF7A1020, 0xFFFFF6C0};
            case "cape_coin_rain" -> new int[]{0xFF1A2A4A, 0xFF0C1424, 0xFFFFD34D};
            case "cape_black_hole" -> new int[]{0xFF050508, 0xFF020204, 0xFFFF8A2A};
            case "cape_diamond_emperor" -> new int[]{0xFF14D8E8, 0xFFFFFFFF, 0xFFFFFFFF};
            case "cape_infinity" -> new int[]{0xFF141414, 0xFF0A0A0A, 0xFFFFFFFF};
            default -> V24Models.capePalette(id);
        };
    }

    public static void collar(String id, PoseStack m, VertexConsumer vc, int l) {
        switch (id) {
            case "cape_crimson_king", "cape_joad_king" -> {
                bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFFF4F0E6, l);
                for (int k = -2; k <= 2; k++) bx(m, vc, k * 2.0F - 0.3F, 0.0F, 1.0F, k * 2.0F + 0.3F, 0.6F, 1.4F, 0xFF141414, l);
            }
            case "cape_angel_divine", "cape_solar_divine", "cape_diamond_emperor" -> bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFFFFE07A, l);
            case "cape_netherite" -> bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFF3A363A, l);
            default -> V24Models.capeCollar(id, m, vc, l);
        }
    }

    /** Moneda ● del mod: disco dorado con borde. */
    private static void coin(PoseStack m, VertexConsumer vc, float x, float y, float z, float r, float alpha, int l) {
        bx(m, vc, x - r, y - r * 0.6F, z, x + r, y + r * 0.6F, z + 0.08F, a(0xFFD34D, alpha), l);
        bx(m, vc, x - r * 0.6F, y - r, z, x + r * 0.6F, y + r, z + 0.08F, a(0xFFD34D, alpha), l);
        bx(m, vc, x - r * 0.45F, y - r * 0.45F, z + 0.08F, x + r * 0.45F, y + r * 0.45F, z + 0.14F, a(0xFFF6B4, alpha), l);
    }

    private static void edges(PoseStack m, VertexConsumer vc, float rh, int col, int l) {
        bx(m, vc, -5.45F, 0, -0.1F, -4.65F, rh, 0.86F, col, l);
        bx(m, vc, 4.65F, 0, -0.1F, 5.45F, rh, 0.86F, col, l);
    }

    public static void glow(String id, PoseStack m, VertexConsumer vc, int l, float t, int i, int rows, float rh, boolean last, int trim) {
        float z0 = 0.72F, z1 = 0.8F;
        switch (id) {
            case "cape_community" -> {
                // corona de píxeles dorada de Joad que late, y estrellitas que suben
                int g = a(lerpRgb(0xE0A420, 0xFFF0A0, pulse(t, 0.12F, 0)), 1.0F);
                if (i == 1) { bx(m, vc, -3.0F, 0.6F, z0, -2.0F, 2.0F, z1, g, l); bx(m, vc, -0.5F, 0.0F, z0, 0.5F, 2.0F, z1, g, l); bx(m, vc, 2.0F, 0.6F, z0, 3.0F, 2.0F, z1, g, l); }
                if (i == 2) { bx(m, vc, -3.0F, 0.0F, z0, 3.0F, 1.6F, z1, g, l); bx(m, vc, -0.4F, 0.4F, z1, 0.4F, 1.2F, z1 + 0.03F, a(0xFF3A6A, 1.0F), l); }
                if (i >= 1 && i <= 2) bx(m, vc, -5, 0, z1, 5, rh, z1 + 0.02F, a(0xFFFFFF, 0.10F * pulse(t, 0.4F, i)), l);
                for (int k = 0; k < 2; k++) {
                    float u = frac(t * 0.015F + k * 0.5F + i * 0.21F);
                    float x = ((i * 37 + k * 61) % 9) - 4.0F;
                    if (i >= 3) bx(m, vc, x - 0.2F, u * rh, z0, x + 0.2F, u * rh + 0.4F, z1, a(0xFFE07A, 1 - u), l);
                }
            }
            case "cape_creeper" -> {
                int g = a(0x0A1A0A, 0.95F);
                if (i == 1) { bx(m, vc, -3.0F, 0.2F, z0, -1.0F, 2.0F, z1, g, l); bx(m, vc, 1.0F, 0.2F, z0, 3.0F, 2.0F, z1, g, l); }
                if (i == 2) bx(m, vc, -1.0F, 0.0F, z0, 1.0F, 2.0F, z1, g, l);
                if (i == 3) { bx(m, vc, -2.0F, 0.0F, z0, 2.0F, 1.4F, z1, g, l); }
                if (i == 4) { bx(m, vc, -2.0F, 0.0F, z0, -1.0F, 1.0F, z1, g, l); bx(m, vc, 1.0F, 0.0F, z0, 2.0F, 1.0F, z1, g, l); }
                if (i >= 1 && i <= 4) bx(m, vc, -5, 0, z1, 5, rh, z1 + 0.02F, a(0xFFFFFF, 0.12F * pulse(t, 0.5F, 0)), l);
            }
            case "cape_lava" -> {
                for (int k = 0; k < 3; k++) {
                    float x = ((i * 29 + k * 53) % 9) - 4.0F;
                    int col = lerpRgb(0xFF3A0A, 0xFFD040, pulse(t, 0.15F, i * 0.7F + k));
                    bx(m, vc, x - 0.25F, 0, z0, x + 0.25F, rh, z1, a(col, 0.9F), l);
                    bx(m, vc, x - 0.25F, 0.8F, z0, x + 1.2F, 1.2F, z1, a(col, 0.8F), l);
                }
                if (last) for (int k = 0; k < 4; k++) {
                    float u = frac(t * 0.02F + k * 0.25F);
                    bx(m, vc, -3.5F + k * 2.3F - 0.3F, rh + u * 3, 0.3F, -3.5F + k * 2.3F + 0.3F, rh + u * 3 + 0.6F, 0.6F, a(0xFF8A10, 1 - u), l);
                }
            }
            case "cape_toxic" -> {
                for (int k = 0; k < 2; k++) {
                    float u = frac(t * 0.02F + k * 0.5F + i * 0.13F);
                    float x = ((i * 37 + k * 23) % 9) - 4.0F;
                    float s = 0.25F + 0.3F * u;
                    bx(m, vc, x - s, rh * (1 - u) - s, z0, x + s, rh * (1 - u) + s, z1 + 0.1F, a(0x9AFF2A, 0.9F * (1 - u * 0.5F)), l);
                }
                edges(m, vc, rh, a(0x9AFF2A, 0.25F + 0.4F * pulse(t, 0.3F, i)), l);
            }
            case "cape_amethyst" -> {
                for (int k = 0; k < 3; k++) {
                    float x = -3.5F + k * 3.5F + (i % 2) * 1.2F;
                    if (x > 4.4F) continue;
                    float h = 0.6F + 0.8F * ((i * 7 + k * 3) % 4) / 3.0F;
                    int col = a(lerpRgb(0xB25CFF, 0xFFD4FF, pulse(t, 0.2F, i + k * 2)), 0.85F);
                    bx(m, vc, x - 0.35F, rh - h * 1.6F, z0, x + 0.35F, rh, z1 + h * 0.5F, col, l);
                }
            }
            case "cape_ender" -> {
                if (i == 3) for (int sd = -1; sd <= 1; sd += 2) {
                    bx(m, vc, sd * 2.2F - 0.9F, 0.4F, z0, sd * 2.2F + 0.9F, 1.4F, z1, a(0xCC00FA, 0.9F), l);
                    bx(m, vc, sd * 2.2F - 0.3F, 0.6F, z1, sd * 2.2F + 0.3F, 1.2F, z1 + 0.06F, a(0x3ACCA0, 1.0F), l);
                }
                float x = Mth.sin(t * 0.05F + i * 1.7F) * 4.0F;
                bx(m, vc, x - 0.2F, 0.8F, z1, x + 0.2F, 1.2F, z1 + 0.05F, a(0xE070FF, pulse(t, 0.3F, i)), l);
            }
            case "cape_soul" -> {
                float f = i / (float) (rows - 1);
                bx(m, vc, -5, 0, z0, 5, rh, z1, a(0x5AE6FF, f * f * 0.45F * (0.6F + 0.4F * pulse(t, 0.3F, i))), l);
                if (last) for (int k = 0; k < 5; k++) {
                    float h = 1.2F + 1.4F * Mth.abs(Mth.sin(t * 0.18F + k * 1.3F));
                    float x = -4.0F + k * 2.0F;
                    bx(m, vc, x - 0.5F, rh, 0.2F, x + 0.5F, rh + h, 0.6F, a(0x5AE6FF, 0.75F), l);
                    bx(m, vc, x - 0.25F, rh, 0.25F, x + 0.25F, rh + h * 0.6F, 0.55F, a(0xE0FFFF, 0.9F), l);
                }
            }
            case "cape_diamond" -> {
                for (int k = 0; k < 3; k++) {
                    float x = -3.3F + k * 3.3F + (i % 2 == 0 ? 0 : 1.65F);
                    if (x > 4.4F) continue;
                    bx(m, vc, x - 0.5F, 0.5F, z0, x + 0.5F, 1.5F, z1, a(0xE0FFFF, 0.5F), l);
                    bx(m, vc, x - 0.9F, 0.9F, z0, x + 0.9F, 1.1F, z1, a(0xE0FFFF, 0.5F), l);
                }
                float s = 0.1F + 0.25F * Math.max(0, Mth.sin(t * 0.3F + i * 2.3F));
                float x = ((i * 47) % 9) - 4.0F;
                bx(m, vc, x - s * 3, 1 - s * 0.4F, z1, x + s * 3, 1 + s * 0.4F, z1 + 0.05F, a(0xFFFFFF, 0.95F), l);
                bx(m, vc, x - s * 0.4F, 1 - s * 3, z1, x + s * 0.4F, 1 + s * 3, z1 + 0.05F, a(0xFFFFFF, 0.95F), l);
            }
            case "cape_crimson_king" -> {
                if (i == 1) {
                    int g = a(0xFFC832, 0.8F + 0.2F * pulse(t, 0.15F, 0));
                    bx(m, vc, -2.4F, 0.2F, z0, 2.4F, 1.0F, z1, g, l);
                    for (int k = -2; k <= 2; k += 2) bx(m, vc, k * 1.1F - 0.4F, 1.0F, z0, k * 1.1F + 0.4F, 2.0F, z1, g, l);
                }
                if (last) for (int k = 0; k < 5; k++) {
                    float u = frac(t * 0.015F + k * 0.2F);
                    float x = -4 + k * 2.0F + Mth.sin(t * 0.06F + k) * 0.8F;
                    bx(m, vc, x - 0.2F, rh + u * 8, 0.8F + u * 2, x + 0.2F, rh + u * 8 + 0.4F, 1.2F + u * 2, a(0xFF2A3A, 1 - u), l);
                }
                edges(m, vc, rh, a(0xFFC832, 0.45F), l);
            }
            case "cape_netherite" -> {
                if (i % 2 == 0) bx(m, vc, -5, rh - 0.25F, z0, 5, rh, z1, a(0xE0A420, 0.3F + 0.4F * pulse(t, 0.2F, i)), l);
                edges(m, vc, rh, a(0xE0A420, 0.5F), l);
            }
            case "cape_solar_divine" -> {
                if (i >= 1 && i <= 3) {
                    float cy = (2 - i) * rh + 1.0F;
                    int sun = a(lerpRgb(0xFFF6C0, 0xFFFFFF, pulse(t, 0.2F, 0)), 0.95F);
                    float r = 1.6F;
                    if (Math.abs(cy) < r + 0.5F) bx(m, vc, -r, Math.max(0, cy - r), z1, r, Math.min(rh, cy + r), z1 + 0.08F, sun, l);
                    for (int k = 0; k < 8; k++) {
                        float ang = t * 0.03F + k * Mth.PI / 4;
                        float rx = Mth.cos(ang) * 3.2F, ry = cy + Mth.sin(ang) * 3.2F;
                        if (ry > 0.2F && ry < rh - 0.2F) bx(m, vc, rx - 0.3F, ry - 0.3F, z0, rx + 0.3F, ry + 0.3F, z1 + 0.05F, a(rainbow(t, k * 0.04F + 0.1F, 0.6F), 0.9F), l);
                    }
                }
                bx(m, vc, -5, 0, z0, 5, rh, z1, a(0xFFE07A, 0.25F * pulse(t, 0.1F, i * 0.5F)), l);
                edges(m, vc, rh, a(0xFFFFFF, 0.6F), l);
            }
            case "cape_angel_divine" -> {
                for (int k = 0; k < 4; k++) {
                    float x = -3.75F + k * 2.5F;
                    bx(m, vc, x - 1.0F, 0.2F, z0, x + 1.0F, rh - 0.1F, z1, a(rainbow(t, k * 0.1F + i * 0.05F, 0.25F), 0.35F), l);
                    bx(m, vc, x - 0.15F, 0.2F, z1, x + 0.15F, rh - 0.1F, z1 + 0.04F, a(0xFFE07A, 0.7F), l);
                }
                if (i == 0) for (int k = 0; k < 10; k++) {
                    float ang = t * 0.04F + k * Mth.PI / 5;
                    bx(m, vc, Mth.cos(ang) * 3 - 0.25F, -4.0F + Mth.sin(ang) * 0.6F, 2.5F, Mth.cos(ang) * 3 + 0.25F, -3.6F + Mth.sin(ang) * 0.6F, 2.9F, a(0xFFE07A, 0.9F), l);
                }
                edges(m, vc, rh, a(rainbow(t, i * 0.1F, 0.4F), 0.7F), l);
            }
            case "cape_prism_divine" -> {
                for (int k = 0; k < 6; k++) {
                    float x = -5 + k * (10 / 6.0F);
                    int col = hsv(k / 6.0F + i * 0.04F + t * 0.006F, 0.8F, 1.0F);
                    bx(m, vc, x, 0, z0, x + 10 / 6.0F, rh, z1, a(col, 0.75F), l);
                }
                float u = frac(t * 0.012F) * rows;
                if ((int) u == i) bx(m, vc, -5, 0, z1, 5, rh, z1 + 0.05F, a(0xFFFFFF, 0.6F), l);
            }
            case "cape_cosmos_divine" -> {
                for (int k = 0; k < 3; k++) {
                    float x = -3.5F + k * 3.5F + Mth.sin(t * 0.03F + i + k) * 0.8F;
                    bx(m, vc, x - 1.6F, 0, z0, x + 1.6F, rh, z1, a(rainbow(t, k * 0.2F + i * 0.05F + 0.6F, 0.7F), 0.3F), l);
                }
                for (int k = 0; k < 3; k++) {
                    float x = ((i * 41 + k * 17) % 9) - 4.0F, y = 0.3F + ((i * 13 + k * 7) % 4) * 0.45F;
                    float s = 0.08F + 0.16F * pulse(t, 0.3F, i * 2.1F + k);
                    bx(m, vc, x - s, y - s, z1, x + s, y + s, z1 + 0.05F, a(0xFFFFFF, 0.95F), l);
                }
                if (i == 4) for (int k = 0; k < 12; k++) {
                    float ang = t * 0.05F + k * Mth.PI / 6;
                    bx(m, vc, Mth.cos(ang) * 2.4F - 0.15F, 1 + Mth.sin(ang) * 0.7F - 0.15F, z1, Mth.cos(ang) * 2.4F + 0.15F, 1 + Mth.sin(ang) * 0.7F + 0.15F, z1 + 0.06F, a(rainbow(t, k * 0.08F, 0.5F), 0.9F), l);
                }
                edges(m, vc, rh, a(rainbow(t, i * 0.08F, 0.5F), 0.6F), l);
            }
            case "cape_phoenix_divine" -> {
                for (int k = 0; k < 5; k++) {
                    float x = -4 + k * 2.0F;
                    float h = rh * (0.5F + 0.5F * Mth.abs(Mth.sin(t * 0.15F + k * 1.7F + i)));
                    bx(m, vc, x - 0.8F, rh - h, z0, x + 0.8F, rh, z1, a(rainbow(t, 0.02F * k + i * 0.02F, 0.75F), 0.55F), l);
                }
                if (last) for (int k = 0; k < 6; k++) {
                    float u = frac(t * 0.02F + k / 6.0F);
                    float x = -4.5F + k * 1.8F;
                    bx(m, vc, x - 0.3F, rh + u * 6, 0.4F + u * 2, x + 0.3F, rh + u * 6 + 0.7F, 0.8F + u * 2, a(rainbow(t, k * 0.1F, 0.6F), 1 - u), l);
                }
                edges(m, vc, rh, a(0xFFE45C, 0.6F), l);
            }
            case "cape_joad_king" -> {
                if (i == 2) coin(m, vc, 0, 1.0F, z1, 2.2F, 0.95F, l);
                if (i == 1 || i == 3) bx(m, vc, -1.0F, i == 1 ? 1.6F : 0.0F, z1, 1.0F, i == 1 ? 2.0F : 0.4F, z1 + 0.08F, a(0xFFD34D, 0.9F), l);
                bx(m, vc, -5, 0, z0, 5, rh, z1, a(0xFFF6C0, 0.2F * pulse(t, 0.12F, i * 0.6F)), l);
                if (last) for (int k = 0; k < 5; k++) {
                    float u = frac(t * 0.015F + k * 0.2F);
                    coin(m, vc, -4 + k * 2.0F, rh + u * 7, 0.6F + u * 2, 0.45F, 1 - u, l);
                }
                edges(m, vc, rh, a(0xFFF6C0, 0.75F), l);
            }
            case "cape_coin_rain" -> {
                for (int k = 0; k < 3; k++) {
                    float u = frac(t * 0.02F + k * 0.33F + i * 0.17F);
                    float x = ((i * 31 + k * 19) % 9) - 4.0F;
                    coin(m, vc, x, u * rh, z1, 0.45F, 0.9F, l);
                }
                edges(m, vc, rh, a(0xFFD34D, 0.4F + 0.4F * pulse(t, 0.3F, i)), l);
            }
            case "cape_black_hole" -> {
                if (i >= 2 && i <= 4) {
                    float cy = (3 - i) * rh + 1.0F;
                    for (int k = 0; k < 16; k++) {
                        float ang = t * 0.08F + k * Mth.PI / 8;
                        float rx = Mth.cos(ang) * 3.6F, ry = cy + Mth.sin(ang) * 1.6F;
                        if (ry > 0 && ry < rh) bx(m, vc, rx - 0.3F, ry - 0.2F, z1, rx + 0.3F, ry + 0.2F, z1 + 0.06F, a(lerpRgb(0xFF8A2A, 0xFFF0A0, k / 16.0F), 0.9F), l);
                    }
                    if (Math.abs(cy) < 2.0F) bx(m, vc, -1.4F, Math.max(0, cy - 1.4F), z1 + 0.06F, 1.4F, Math.min(rh, cy + 1.4F), z1 + 0.1F, a(0x000000, 1.0F), l);
                }
                float x = Mth.sin(t * 0.04F + i * 1.3F) * 4.2F;
                bx(m, vc, x - 0.1F, 0.9F, z1, x + 0.1F, 1.1F, z1 + 0.05F, a(0xFFFFFF, 0.8F), l);
                edges(m, vc, rh, a(0xFF8A2A, 0.35F + 0.3F * pulse(t, 0.2F, i)), l);
            }
            case "cape_diamond_emperor" -> {
                for (int k = 0; k < 3; k++) {
                    float x = -3.3F + k * 3.3F + (i % 2 == 0 ? 0 : 1.65F);
                    if (x > 4.4F) continue;
                    int col = rainbow(t, k * 0.15F + i * 0.05F, 0.35F);
                    bx(m, vc, x - 0.6F, 0.4F, z0, x + 0.6F, 1.6F, z1 + 0.15F, a(col, 0.8F), l);
                    bx(m, vc, x - 1.0F, 0.85F, z0, x + 1.0F, 1.15F, z1 + 0.1F, a(col, 0.8F), l);
                }
                if (i == 0) for (int k = -2; k <= 2; k++) bx(m, vc, k * 1.6F - 0.35F, -4.6F, 1.6F, k * 1.6F + 0.35F, -3.4F - Math.abs(k) * 0.2F, 2.1F, a(0xE0FFFF, 0.95F), l);
                edges(m, vc, rh, a(rainbow(t, i * 0.1F, 0.3F), 0.8F), l);
            }
            case "cape_infinity" -> {
                for (int k = 0; k < 10; k++) {
                    float x = -5 + k;
                    bx(m, vc, x, 0, z0, x + 1, rh, z1, a(hsv(k * 0.1F - i * 0.06F + t * 0.01F, 0.9F, 1.0F), 0.55F + 0.3F * pulse(t, 0.2F, k + i)), l);
                }
                if (i == 3) for (int k = 0; k < 20; k++) {
                    float s = k / 20.0F * Mth.TWO_PI + t * 0.05F;
                    float rx = 3.2F * Mth.sin(s), ry = 1.0F + 0.9F * Mth.sin(s) * Mth.cos(s) * 2;
                    bx(m, vc, rx - 0.2F, ry - 0.2F, z1, rx + 0.2F, ry + 0.2F, z1 + 0.08F, a(0xFFFFFF, 0.95F), l);
                }
                edges(m, vc, rh, a(0xFFFFFF, 0.7F), l);
            }
            default -> V24Models.capeGlow(id, m, vc, l, t, i, rows, rh, last, trim);
        }
    }
}
