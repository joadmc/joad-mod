package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

import static com.joad.client.render.Models.*;

/**
 * Cosméticos v2.4: alas, capas, sombreros, accesorios, hechizos, auras y mascotas nuevas,
 * más los exclusivos de la Caja Arcana. Todo con cubos 3D animados.
 */
public final class V24Models {
    private V24Models() {}

    private static int o(int rgb) { return 0xFF000000 | (rgb & 0xFFFFFF); }

    private static int rainbow(float t, float off, float s) { return hsv(t * 0.008F + off, s, 1.0F); }

    /** Moneda ● del mod mirando hacia -z: disco dorado con centro claro. */
    static void coin(PoseStack m, VertexConsumer vc, float x, float y, float z, float r, float alpha, int l) {
        bx(m, vc, x - r, y - r * 0.6F, z - 0.12F, x + r, y + r * 0.6F, z + 0.12F, a(0xFFD34D, alpha), l);
        bx(m, vc, x - r * 0.6F, y - r, z - 0.12F, x + r * 0.6F, y + r, z + 0.12F, a(0xFFD34D, alpha), l);
        bx(m, vc, x - r * 0.42F, y - r * 0.42F, z - 0.2F, x + r * 0.42F, y + r * 0.42F, z + 0.2F, a(0xFFF6B4, alpha), l);
    }

    /** Moneda que gira sobre sí misma. */
    static void spinCoin(PoseStack m, VertexConsumer vc, float x, float y, float z, float r, float deg, float alpha, int l) {
        m.pushPose();
        m.translate(x, y, z);
        m.mulPose(Axis.YP.rotationDegrees(deg));
        coin(m, vc, 0, 0, 0, r, alpha, l);
        m.popPose();
    }

    /** Runa: cruz con marco que brilla. */
    static void rune(PoseStack m, VertexConsumer vc, float r, int col, int l) {
        bx(m, vc, -r, -0.12F, -r, r, 0.12F, -r + 0.25F, col, l);
        bx(m, vc, -r, -0.12F, r - 0.25F, r, 0.12F, r, col, l);
        bx(m, vc, -r, -0.12F, -r, -r + 0.25F, 0.12F, r, col, l);
        bx(m, vc, r - 0.25F, -0.12F, -r, r, 0.12F, r, col, l);
        bx(m, vc, -0.12F, -0.12F, -r * 0.7F, 0.12F, 0.12F, r * 0.7F, col, l);
        bx(m, vc, -r * 0.7F, -0.12F, -0.12F, r * 0.7F, 0.12F, 0.12F, col, l);
    }

    /** Pluma pequeña. */
    static void feather(PoseStack m, VertexConsumer vc, float len, int col, int l) {
        bx(m, vc, -0.08F, 0, -0.08F, 0.08F, len, 0.08F, col, l);
        bx(m, vc, -0.45F, len * 0.2F, -0.05F, 0.45F, len * 0.9F, 0.05F, col, l);
    }

    // ======================================================================= ALAS
    public static boolean isWing(String id) {
        return switch (id) {
            case "wings_swan", "wings_hawk", "wings_lava_dragon", "wings_toxic_dragon", "wings_ice_butterfly",
                 "wings_ember_butterfly", "wings_coin", "wings_holy_light", "wings_void_dragon_divine",
                 "wings_arcane_king" -> true;
            default -> false;
        };
    }

    public static void wingCenter(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "wings_lava_dragon", "wings_toxic_dragon", "wings_void_dragon_divine" -> {
                int sc = id.equals("wings_lava_dragon") ? 0x2A1410 : id.equals("wings_toxic_dragon") ? 0x1E3A14 : 0x1A1030;
                if (!glow) bx(m, vc, -1.8F, -1.0F, 0.2F, 1.8F, 5.0F, 1.6F, o(sc), l);
                else {
                    int g = id.equals("wings_lava_dragon") ? 0xFF7A1A : id.equals("wings_toxic_dragon") ? 0x9AFF2A : rainbow(t, 0, 0.6F);
                    bx(m, vc, -0.8F, 0.0F, 1.62F, 0.8F, 4.0F, 1.75F, a(g, 0.5F + 0.4F * pulse(t, 0.2F, 0)), l);
                }
            }
            case "wings_coin", "wings_holy_light", "wings_arcane_king" -> {
                if (!glow) bx(m, vc, -1.6F, -0.6F, 0.2F, 1.6F, 3.4F, 1.4F, o(id.equals("wings_arcane_king") ? 0x2A1458 : 0xF4E6B0), l);
                else if (id.equals("wings_coin")) spinCoin(m, vc, 0.0F, 1.4F, 1.9F, 1.3F, t * 6.0F, 1.0F, l);
                else {
                    m.pushPose();
                    m.translate(0.0F, 1.4F, 1.9F);
                    m.mulPose(Axis.ZP.rotationDegrees(t * 2.0F));
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    ring(m, vc, 1.2F, 1.8F, a(id.equals("wings_arcane_king") ? 0xB46CFF : rainbow(t, 0, 0.4F), 0.9F), l);
                    m.popPose();
                }
            }
            case "wings_ice_butterfly", "wings_ember_butterfly" -> {
                if (!glow) bx(m, vc, -0.7F, -1.6F, 0.2F, 0.7F, 6.0F, 1.4F, o(0x1A1418), l);
            }
            default -> { }
        }
    }

    public static void wing(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "wings_swan" -> ExtraModels.featherWing(m, vc, glow, l, c, 0xFFFFFF, 0xF4F4F8, 0xC8CCD8, 0xE8F4FF, false);
            case "wings_hawk" -> ExtraModels.featherWing(m, vc, glow, l, c, 0x6A4A2A, 0xA87A44, 0xF0C860, 0xFFD870, false);
            case "wings_lava_dragon" -> ExtraModels.dragonWing(m, vc, glow, l, c, 0x2A1E1A, 0x3A120A, lerpRgb(0x8A1E0A, 0xFF5A10, pulse(t, 0.1F, 0)), 0xFF8A1A, false);
            case "wings_toxic_dragon" -> ExtraModels.dragonWing(m, vc, glow, l, c, 0x2A3A1E, 0x1E4A14, 0x4A8A1E, 0xB4FF3A, false);
            case "wings_ice_butterfly" -> ExtraModels.butterflyWing(m, vc, glow, l, c, 0xA8EEFF, 0xEAFBFF, 0x2A6AA8, 0xFFFFFF, true);
            case "wings_ember_butterfly" -> ExtraModels.butterflyWing(m, vc, glow, l, c, lerpRgb(0xFF5A10, 0xFFB43A, pulse(t, 0.08F, 0)), 0xFFE07A, 0x2A0A04, 0xFFF0A0, true);
            case "wings_coin" -> {
                ExtraModels.featherWing(m, vc, glow, l, c, 0xE8B020, 0xFFD34D, 0xFFF6C0, 0xFFE070, false);
                if (glow) for (int k = 0; k < 5; k++) {
                    float x = 4.0F + k * 3.0F, y = -4.0F + (k % 2) * 4.0F + Mth.sin(t * 0.1F + k) * 0.6F;
                    spinCoin(m, vc, x, y, -1.2F, 0.9F, t * 5.0F + k * 40.0F, 0.95F, l);
                }
            }
            case "wings_holy_light" -> {
                int g = rainbow(t, 0.2F, 0.5F);
                ExtraModels.featherWing(m, vc, glow, l, c, 0xFFFFFF, 0xFFF6DC, 0xFFE07A, g, true);
                m.pushPose();
                m.translate(0.0F, -2.0F, -0.8F);
                m.mulPose(Axis.ZP.rotationDegrees(-28.0F));
                m.scale(0.75F, 0.75F, 0.75F);
                ExtraModels.featherWing(m, vc, glow, l, c, 0xFFFFFF, 0xFFFFFF, 0xFFF0A0, g, true);
                m.popPose();
            }
            case "wings_void_dragon_divine" -> ExtraModels.dragonWing(m, vc, glow, l, c, 0x0E0A1A, 0x1A0A3A, lerpRgb(0x3A1A8A, 0x8A3CFF, pulse(t, 0.06F, 0)), rainbow(t, 0, 0.55F), true);
            case "wings_arcane_king" -> {
                ExtraModels.featherWing(m, vc, glow, l, c, 0x2A1458, 0x5A2AA8, 0xB46CFF, 0xD49CFF, true);
                if (glow) for (int k = 0; k < 4; k++) {
                    m.pushPose();
                    m.translate(6.0F + k * 3.2F, -6.0F + k * 3.0F, -1.0F);
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F + k * 45.0F));
                    rune(m, vc, 1.1F, a(lerpRgb(0xB46CFF, 0x5AE6FF, pulse(t, 0.2F, k)), 0.95F), l);
                    m.popPose();
                }
            }
            default -> { }
        }
    }

    // ====================================================================== CAPAS
    public static int[] capePalette(String id) {
        return switch (id) {
            case "cape_jungle" -> new int[]{0xFF2E6A1E, 0xFF14380E, 0xFF8ACD3A};
            case "cape_pirate" -> new int[]{0xFF141418, 0xFF6A0A10, 0xFFE8D8A8};
            case "cape_sunset" -> new int[]{0xFFFF7A3A, 0xFF8A2A4A, 0xFFFFD06A};
            case "cape_ice_king" -> new int[]{0xFF6AC8F0, 0xFFE8F8FF, 0xFFFFFFFF};
            case "cape_storm_god" -> new int[]{0xFF2A3050, 0xFF14182A, 0xFF8FD4FF};
            case "cape_emerald_king" -> new int[]{0xFF0E7A44, 0xFF06381E, 0xFFFFD34D};
            case "cape_starlight_divine" -> new int[]{0xFF101438, 0xFF080A1C, 0xFFFFFFFF};
            case "cape_rainbow_dragon_divine" -> new int[]{0xFFF4F0FF, 0xFFDCD4F0, 0xFFFFFFFF};
            case "cape_arcane" -> new int[]{0xFF2A1458, 0xFF140A2C, 0xFFB46CFF};
            default -> V25Models.capePalette(id);
        };
    }

    public static void capeCollar(String id, PoseStack m, VertexConsumer vc, int l) {
        switch (id) {
            case "cape_ice_king" -> {
                bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFFFFFFFF, l);
                for (int k = -2; k <= 2; k++) bx(m, vc, k * 2.0F - 0.3F, -2.4F, 0.2F, k * 2.0F + 0.3F, -0.9F, 0.8F, 0xFFBFF4FF, l);
            }
            case "cape_emerald_king" -> bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFFFFD34D, l);
            case "cape_pirate" -> bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFF3A2A1A, l);
            case "cape_arcane" -> bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, 0xFF140A2C, l);
            default -> V25Models.capeCollar(id, m, vc, l);
        }
    }

    public static void capeGlow(String id, PoseStack m, VertexConsumer vc, int l, float t, int i, int rows, float rh, boolean last, int trim) {
        float z0 = 0.72F, z1 = 0.8F;
        switch (id) {
            case "cape_jungle" -> {
                for (int k = 0; k < 2; k++) {
                    float x = ((i * 31 + k * 47) % 9) - 4.0F;
                    bx(m, vc, x - 0.6F, 0.3F, z0, x + 0.6F, 1.5F, z1, a(lerpRgb(0x5AE64A, 0xC8FF6A, pulse(t, 0.2F, i + k)), 0.7F), l);
                }
                if (last) for (int k = 0; k < 4; k++) {
                    float sw = Mth.sin(t * 0.1F + k) * 0.4F;
                    bx(m, vc, -3.6F + k * 2.4F - 0.2F + sw, rh, 0.3F, -3.6F + k * 2.4F + 0.2F + sw, rh + 2.0F + k % 2, 0.6F, a(0x3AA82A, 0.9F), l);
                }
            }
            case "cape_pirate" -> {
                if (i == 2) {
                    bx(m, vc, -1.6F, 0.0F, z0, 1.6F, 2.0F, z1, a(0xF4F0E6, 0.95F), l);
                    bx(m, vc, -1.0F, 0.6F, z1, -0.3F, 1.2F, z1 + 0.05F, a(0x141418, 1.0F), l);
                    bx(m, vc, 0.3F, 0.6F, z1, 1.0F, 1.2F, z1 + 0.05F, a(0x141418, 1.0F), l);
                }
                if (i == 3) {
                    beam3(m, vc, -2.4F, 0.2F, z1, 2.4F, 1.8F, z1, 0.25F, a(0xF4F0E6, 0.9F), l);
                    beam3(m, vc, 2.4F, 0.2F, z1, -2.4F, 1.8F, z1, 0.25F, a(0xF4F0E6, 0.9F), l);
                }
            }
            case "cape_sunset" -> {
                float f = i / (float) (rows - 1);
                bx(m, vc, -5, 0, z0, 5, rh, z1, a(lerpRgb(0xFFD06A, 0x8A2A8A, f), 0.55F), l);
                if (i == 1) bx(m, vc, -2.0F, 0.0F, z1, 2.0F, rh, z1 + 0.05F, a(0xFFF0A0, 0.6F + 0.3F * pulse(t, 0.1F, 0)), l);
            }
            case "cape_ice_king" -> {
                for (int k = 0; k < 2; k++) {
                    float x = ((i * 23 + k * 41) % 9) - 4.0F;
                    m.pushPose();
                    m.translate(x, rh * 0.5F, z1);
                    m.mulPose(Axis.ZP.rotationDegrees(t * 2.0F + i * 30));
                    bx(m, vc, -0.8F, -0.1F, 0, 0.8F, 0.1F, 0.05F, a(0xFFFFFF, 0.9F), l);
                    bx(m, vc, -0.1F, -0.8F, 0, 0.1F, 0.8F, 0.05F, a(0xFFFFFF, 0.9F), l);
                    m.popPose();
                }
                if (last) for (int k = 0; k < 5; k++) {
                    float h = 0.8F + (k % 3) * 0.6F;
                    bx(m, vc, -4.0F + k * 2.0F - 0.3F, rh, 0.2F, -4.0F + k * 2.0F + 0.3F, rh + h, 0.6F, a(0xBFF4FF, 0.8F), l);
                }
            }
            case "cape_storm_god" -> {
                int seed = (int) (t / 3.0F) + i * 7;
                if (rnd(seed) > 0.2F) {
                    float x = rnd(seed * 3) * 4.0F;
                    beam3(m, vc, x, 0, z1, x + rnd(seed * 5) * 1.5F, rh, z1, 0.18F, a(0xDDF4FF, 0.95F), l);
                }
                bx(m, vc, -5.45F, 0, -0.1F, -4.65F, rh, 0.86F, a(0x8FD4FF, 0.3F + 0.5F * pulse(t, 0.5F, i)), l);
                bx(m, vc, 4.65F, 0, -0.1F, 5.45F, rh, 0.86F, a(0x8FD4FF, 0.3F + 0.5F * pulse(t, 0.5F, i + 1)), l);
            }
            case "cape_emerald_king" -> {
                if (i == 2) {
                    for (int k = -1; k <= 1; k++) bx(m, vc, k * 1.6F - 0.5F, 0.0F, z0, k * 1.6F + 0.5F, k == 0 ? 1.8F : 1.2F, z1, a(0xFFD34D, 0.95F), l);
                    bx(m, vc, -2.4F, 1.6F, z0, 2.4F, 2.0F, z1, a(0xFFD34D, 0.95F), l);
                }
                if (i >= 3 && i % 2 == 1) for (int k = 0; k < 3; k++) {
                    float x = -3.0F + k * 3.0F;
                    bx(m, vc, x - 0.5F, 0.5F, z0, x + 0.5F, 1.5F, z1 + 0.1F, a(lerpRgb(0x3AFF8A, 0xC8FFE0, pulse(t, 0.25F, k + i)), 0.9F), l);
                }
            }
            case "cape_starlight_divine" -> {
                for (int k = 0; k < 3; k++) {
                    float x = ((i * 37 + k * 29) % 9) - 4.0F, y = ((i * 13 + k * 7) % 3) * 0.6F + 0.2F;
                    float tw = pulse(t, 0.3F, i * 1.7F + k * 2.3F);
                    bx(m, vc, x - 0.25F, y, z0, x + 0.25F, y + 0.5F, z1 + 0.05F, a(rainbow(t, k * 0.3F + i * 0.05F, 0.3F), 0.4F + 0.6F * tw), l);
                }
                bx(m, vc, -5.45F, 0, -0.1F, -4.65F, rh, 0.86F, a(rainbow(t, i * 0.1F, 0.5F), 0.7F), l);
                bx(m, vc, 4.65F, 0, -0.1F, 5.45F, rh, 0.86F, a(rainbow(t, i * 0.1F + 0.5F, 0.5F), 0.7F), l);
            }
            case "cape_rainbow_dragon_divine" -> {
                for (int k = 0; k < 4; k++) {
                    float x = -3.75F + k * 2.5F + (i % 2 == 0 ? 0 : 1.25F);
                    if (x > 4.2F) continue;
                    bx(m, vc, x - 0.9F, 0.3F, z0, x + 0.9F, rh - 0.2F, z1, a(rainbow(t, i * 0.08F + k * 0.12F, 0.6F), 0.7F), l);
                }
                if (i == 2) for (int sd = -1; sd <= 1; sd += 2) bx(m, vc, sd * 2.0F - 0.6F, 0.6F, z1, sd * 2.0F + 0.6F, 1.4F, z1 + 0.06F, a(0xFFFFFF, 1.0F), l);
            }
            case "cape_arcane" -> {
                if (i == 3) {
                    m.pushPose();
                    m.translate(0.0F, 1.0F, z1 + 0.05F);
                    m.mulPose(Axis.ZP.rotationDegrees(t * 2.0F));
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    rune(m, vc, 2.6F, a(0xD49CFF, 0.95F), l);
                    m.popPose();
                }
                bx(m, vc, -5, 0, z0, 5, rh, z1, a(0x8A3CFF, 0.15F + 0.15F * pulse(t, 0.12F, i * 0.6F)), l);
                if (last) for (int k = 0; k < 4; k++) {
                    float u = frac(t * 0.02F + k * 0.25F);
                    cube(m, vc, -3.5F + k * 2.3F, rh + u * 4.0F, 0.4F, 0.35F * (1 - u) + 0.05F, a(0xB46CFF, 1 - u), l);
                }
            }
            default -> V25Models.capeGlow(id, m, vc, l, t, i, rows, rh, last, trim);
        }
    }

    // ====================================================== SOMBREROS Y ACCESORIOS
    public static boolean isHead(String id) {
        return switch (id) {
            case "hat_coin_crown", "hat_arcane_wizard", "hat_bear", "hat_dragon_skull", "hat_divine_star",
                 "acc_flower_crown", "acc_fire_halo", "acc_dragon_eyes", "acc_divine_feathers", "hat_arcane_crown" -> true;
            default -> false;
        };
    }

    public static void head(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "hat_coin_crown" -> {
                if (!glow) {
                    headBand(m, vc, -9.4F, -8.0F, 0.6F, o(0xE8B020), l);
                    for (int k = 0; k < 8; k++) {
                        float ang = k * (float) (Math.PI / 4);
                        bx(m, vc, Mth.cos(ang) * 4.6F - 0.5F, -11.0F, Mth.sin(ang) * 4.6F - 0.5F, Mth.cos(ang) * 4.6F + 0.5F, -9.4F, Mth.sin(ang) * 4.6F + 0.5F, o(0xFFD34D), l);
                    }
                } else {
                    for (int k = 0; k < 6; k++) {
                        float ang = t * 0.05F + k * 1.047F;
                        spinCoin(m, vc, Mth.cos(ang) * 6.0F, -11.5F + Mth.sin(t * 0.1F + k) * 0.5F, Mth.sin(ang) * 6.0F, 0.9F, t * 6 + k * 30, 0.95F, l);
                    }
                    coin(m, vc, 0.0F, -8.7F, -4.75F, 0.7F, 1.0F, l);
                }
            }
            case "hat_arcane_wizard", "hat_arcane_crown" -> {
                boolean crown = id.equals("hat_arcane_crown");
                int base = crown ? 0x1A0A3A : 0x3A1E7A, star = 0xD49CFF;
                if (!glow) {
                    if (crown) {
                        headBand(m, vc, -9.6F, -8.0F, 0.6F, o(0x2A1458), l);
                        for (int k = 0; k < 4; k++) {
                            float ang = k * 1.571F + 0.785F;
                            beam3(m, vc, Mth.cos(ang) * 4.4F, -9.6F, Mth.sin(ang) * 4.4F, Mth.cos(ang) * 4.8F, -13.0F, Mth.sin(ang) * 4.8F, 0.5F, o(0x5A2AA8), l);
                        }
                    } else {
                        bx(m, vc, -6.5F, -8.9F, -6.5F, 6.5F, -8.2F, 6.5F, o(base), l);
                        bx(m, vc, -4.2F, -11.0F, -4.2F, 4.2F, -8.9F, 4.2F, o(base), l);
                        bx(m, vc, -3.0F, -13.0F, -2.6F, 3.0F, -11.0F, 3.4F, o(base), l);
                        bx(m, vc, -1.8F, -15.0F, -0.8F, 1.8F, -13.0F, 2.8F, o(base), l);
                        bx(m, vc, -0.8F, -16.6F, 1.2F, 0.8F, -15.0F, 3.2F, o(base), l);
                        bx(m, vc, -4.3F, -9.6F, -4.3F, 4.3F, -8.9F, 4.3F, o(0xFFD34D), l);
                    }
                } else {
                    for (int k = 0; k < 5; k++) {
                        float ang = t * 0.06F + k * 1.257F;
                        cube(m, vc, Mth.cos(ang) * 5.5F, -12.0F + Mth.sin(t * 0.12F + k) * 1.2F, Mth.sin(ang) * 5.5F, 0.35F, a(star, 0.95F), l);
                    }
                    if (crown) {
                        cube(m, vc, 0, -15.0F + Mth.sin(t * 0.1F) * 0.4F, 0, 1.0F, a(0xB46CFF, 0.9F), l);
                        m.pushPose();
                        m.translate(0.0F, -11.0F, 0.0F);
                        m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                        rune(m, vc, 5.4F, a(0xD49CFF, 0.6F + 0.3F * pulse(t, 0.2F, 0)), l);
                        m.popPose();
                    }
                }
            }
            case "hat_bear" -> {
                if (glow) return;
                headBand(m, vc, -9.0F, -5.0F, 0.6F, o(0x7A4E2A), l);
                bx(m, vc, -4.6F, -9.4F, -4.6F, 4.6F, -8.6F, 4.6F, o(0x7A4E2A), l);
                for (int s = -1; s <= 1; s += 2) {
                    bx(m, vc, s * 3.0F - 1.3F, -11.0F, -1.0F, s * 3.0F + 1.3F, -9.0F, 0.6F, o(0x7A4E2A), l);
                    bx(m, vc, s * 3.0F - 0.7F, -10.5F, -1.05F, s * 3.0F + 0.7F, -9.4F, -0.9F, o(0xE0A880), l);
                }
                bx(m, vc, -1.0F, -8.4F, -5.4F, 1.0F, -7.2F, -4.6F, o(0xC89060), l);
                bx(m, vc, -0.4F, -8.4F, -5.5F, 0.4F, -7.9F, -5.4F, o(0x1A100A), l);
            }
            case "hat_dragon_skull" -> {
                int bone = 0xE9DEC4, dark = 0x1A1410;
                if (!glow) {
                    headBand(m, vc, -9.4F, -6.8F, 0.6F, o(bone), l);
                    bx(m, vc, -4.6F, -9.6F, -4.6F, 4.6F, -8.6F, 4.6F, o(bone), l);
                    bx(m, vc, -2.6F, -9.4F, -8.0F, 2.6F, -7.0F, -4.4F, o(bone), l);
                    for (int k = -2; k <= 2; k++) bx(m, vc, k * 1.0F - 0.2F, -7.0F, -7.8F, k * 1.0F + 0.2F, -6.2F, -7.4F, o(0xFFFFFF), l);
                    bx(m, vc, -2.4F, -8.8F, -4.75F, -1.0F, -7.6F, -4.6F, o(dark), l);
                    bx(m, vc, 1.0F, -8.8F, -4.75F, 2.4F, -7.6F, -4.6F, o(dark), l);
                    for (int s = -1; s <= 1; s += 2) {
                        beam3(m, vc, s * 3.0F, -9.4F, 1.0F, s * 5.0F, -12.0F, 3.6F, 0.55F, o(0x3A3028), l);
                        beam3(m, vc, s * 5.0F, -12.0F, 3.6F, s * 5.6F, -12.6F, 6.6F, 0.35F, o(0x2A2420), l);
                    }
                } else {
                    int e = a(0x5AE6FF, 0.7F + 0.3F * pulse(t, 0.3F, 0));
                    bx(m, vc, -2.1F, -8.5F, -4.8F, -1.3F, -7.9F, -4.76F, e, l);
                    bx(m, vc, 1.3F, -8.5F, -4.8F, 2.1F, -7.9F, -4.76F, e, l);
                    float u = frac(t * 0.03F);
                    cube(m, vc, 0, -10.0F - u * 4, -6.0F, 0.4F * (1 - u) + 0.05F, a(0x5AE6FF, 0.6F * (1 - u)), l);
                }
            }
            case "hat_divine_star" -> {
                if (!glow) {
                    headBand(m, vc, -9.4F, -8.0F, 0.6F, o(0xFFE07A), l);
                } else {
                    m.pushPose();
                    m.translate(0.0F, -13.0F + Mth.sin(t * 0.08F) * 0.5F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                    for (int k = 0; k < 5; k++) {
                        m.pushPose();
                        m.mulPose(Axis.ZP.rotationDegrees(k * 72.0F));
                        bx(m, vc, -0.5F, -3.0F, -0.4F, 0.5F, 0.0F, 0.4F, a(rainbow(t, k * 0.2F, 0.5F), 0.95F), l);
                        m.popPose();
                    }
                    cube(m, vc, 0, 0, 0, 0.9F, a(0xFFFFFF, 1.0F), l);
                    m.popPose();
                    for (int k = 0; k < 8; k++) {
                        float ang = -t * 0.04F + k * 0.785F;
                        cube(m, vc, Mth.cos(ang) * 5.2F, -9.8F, Mth.sin(ang) * 5.2F, 0.3F, a(rainbow(t, k / 8.0F, 0.5F), 0.9F), l);
                    }
                }
            }
            case "acc_flower_crown" -> {
                if (glow) return;
                headBand(m, vc, -8.9F, -8.1F, 0.55F, o(0x3A8A2A), l);
                int[] cols = {0xFF8AC8, 0xFFFFFF, 0xFFE04A, 0xB48AFF, 0xFF6A6A};
                for (int k = 0; k < 10; k++) {
                    float ang = k * 0.628F;
                    float x = Mth.cos(ang) * 4.9F, z = Mth.sin(ang) * 4.9F;
                    bx(m, vc, x - 0.6F, -9.2F, z - 0.6F, x + 0.6F, -8.0F, z + 0.6F, o(cols[k % cols.length]), l);
                    bx(m, vc, x - 0.25F, -9.35F, z - 0.25F, x + 0.25F, -8.9F, z + 0.25F, o(0xFFD34D), l);
                }
            }
            case "acc_fire_halo" -> {
                if (!glow) return;
                m.pushPose();
                m.translate(0.0F, -11.5F + Mth.sin(t * 0.1F) * 0.4F, 0.0F);
                ring(m, vc, 3.4F, 4.2F, a(0xFF8A1A, 0.9F), l);
                for (int k = 0; k < 10; k++) {
                    float ang = k * 0.628F + t * 0.03F;
                    float h = 0.8F + 1.2F * Mth.abs(Mth.sin(t * 0.3F + k));
                    bx(m, vc, Mth.cos(ang) * 3.8F - 0.3F, -h, Mth.sin(ang) * 3.8F - 0.3F, Mth.cos(ang) * 3.8F + 0.3F, 0, Mth.sin(ang) * 3.8F + 0.3F, a(0xFFE070, 0.85F), l);
                }
                m.popPose();
            }
            case "acc_dragon_eyes" -> {
                if (!glow) return;
                int e = a(lerpRgb(0xFF6A1A, 0xFFE04A, pulse(t, 0.25F, 0)), 1.0F);
                bx(m, vc, -3.2F, -5.0F, -4.7F, -1.2F, -4.0F, -4.6F, e, l);
                bx(m, vc, 1.2F, -5.0F, -4.7F, 3.2F, -4.0F, -4.6F, e, l);
                bx(m, vc, -2.4F, -5.0F, -4.75F, -2.0F, -4.0F, -4.7F, a(0x140404, 1.0F), l);
                bx(m, vc, 2.0F, -5.0F, -4.75F, 2.4F, -4.0F, -4.7F, a(0x140404, 1.0F), l);
                float u = frac(t * 0.05F);
                cube(m, vc, -3.6F - u * 2.0F, -4.5F, -4.8F - u, 0.3F * (1 - u) + 0.05F, a(0xFF6A1A, 1 - u), l);
                cube(m, vc, 3.6F + u * 2.0F, -4.5F, -4.8F - u, 0.3F * (1 - u) + 0.05F, a(0xFF6A1A, 1 - u), l);
            }
            case "acc_divine_feathers" -> {
                float flap = Mth.sin(t * 0.2F) * 15.0F;
                for (int s = -1; s <= 1; s += 2) {
                    for (int k = 0; k < 4; k++) {
                        m.pushPose();
                        m.translate(s * 4.6F, -6.0F, 1.0F);
                        m.mulPose(Axis.YP.rotationDegrees(s * (30.0F + flap)));
                        m.mulPose(Axis.ZP.rotationDegrees(s * (-40.0F - k * 18.0F)));
                        if (!glow) feather(m, vc, 4.0F - k * 0.5F, o(0xFFFFFF), l);
                        else feather(m, vc, 1.2F, a(rainbow(t, k * 0.2F, 0.5F), 0.9F), l);
                        m.popPose();
                    }
                }
                if (glow) cube(m, vc, 0, -6.0F, -4.9F, 0.6F + 0.15F * pulse(t, 0.3F, 0), a(rainbow(t, 0, 0.4F), 1.0F), l);
            }
            default -> { }
        }
    }

    // ================================================================== HECHIZOS
    public static boolean isHandSpell(String id) {
        return switch (id) {
            case "spell_soul_fire", "spell_ender", "spell_lava", "spell_arcane_storm" -> true;
            default -> false;
        };
    }

    /** Ya trasladado a la mano; solo pasada brillante. */
    public static void handSpell(String id, PoseStack m, VertexConsumer vc, int l, Ctx c, int side) {
        float t = c.t();
        switch (id) {
            case "spell_soul_fire", "spell_lava" -> {
                boolean soul = id.equals("spell_soul_fire");
                int inner = soul ? 0xC8FFFF : 0xFFF0A0, outer = soul ? 0x2AB8E8 : 0xE8400A;
                cube(m, vc, 0, 0, 0, 0.9F + 0.15F * Mth.sin(t * 0.6F + side), a(inner, 0.95F), l);
                cube(m, vc, 0, 0, 0, 1.5F, a(outer, 0.4F), l);
                for (int k = 0; k < 6; k++) {
                    float u = frac(t * 0.06F + k / 6.0F);
                    cube(m, vc, Mth.sin(k * 2.7F) * 0.9F, 1.0F + u * 3.5F, Mth.cos(k * 2.7F) * 0.9F, 0.4F * (1 - u) + 0.06F, a(lerpRgb(inner, outer, u), 1 - u), l);
                }
            }
            case "spell_ender", "spell_arcane_storm" -> {
                boolean arc = id.equals("spell_arcane_storm");
                int col = arc ? 0xB46CFF : 0xCC00FA;
                cube(m, vc, 0, 0, 0, 0.8F, a(arc ? 0xFFFFFF : 0x3ACCA0, 0.95F), l);
                cube(m, vc, 0, 0, 0, 1.4F + 0.2F * Mth.sin(t * 0.4F), a(col, 0.4F), l);
                for (int k = 0; k < 3; k++) {
                    float ang = t * 0.15F * side + k * 2.094F;
                    cube(m, vc, Mth.cos(ang) * 2.2F, Mth.sin(t * 0.2F + k) * 0.6F, Mth.sin(ang) * 2.2F, 0.3F, a(col, 0.95F), l);
                }
            }
            default -> { }
        }
    }

    public static boolean isSpell(String id) {
        return switch (id) {
            case "spell_coin_storm", "spell_soul_fire", "spell_ender", "spell_sand", "spell_heal", "spell_lava",
                 "spell_vines", "spell_dragon_ice", "spell_galaxy_divine", "spell_angel_divine", "spell_arcane_storm" -> true;
            default -> false;
        };
    }

    /** Origen = raíz del modelo, y=24 en los pies. */
    public static void spell(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "spell_coin_storm" -> {
                if (!glow) return;
                for (int k = 0; k < 14; k++) {
                    float ang = t * 0.06F + k * 0.449F;
                    float r = 9.0F + (k % 3) * 2.0F;
                    float y = 20.0F - ((t * 0.3F + k * 3.7F) % 30.0F);
                    spinCoin(m, vc, Mth.cos(ang) * r, y, Mth.sin(ang) * r, 1.0F, t * 7.0F + k * 25.0F, 0.95F, l);
                }
            }
            case "spell_soul_fire", "spell_lava" -> {
                if (!glow) return;
                boolean soul = id.equals("spell_soul_fire");
                for (int k = 0; k < 12; k++) {
                    float ang = k * 0.524F + t * 0.02F;
                    float h = 1.5F + 2.0F * Mth.abs(Mth.sin(t * 0.25F + k * 1.3F));
                    float x = Mth.cos(ang) * 8.0F, z = Mth.sin(ang) * 8.0F;
                    bx(m, vc, x - 0.6F, 24.0F - h, z - 0.6F, x + 0.6F, 24.0F, z + 0.6F, a(soul ? 0x2AB8E8 : 0xE8400A, 0.75F), l);
                    bx(m, vc, x - 0.3F, 24.0F - h * 0.6F, z - 0.3F, x + 0.3F, 24.0F, z + 0.3F, a(soul ? 0xC8FFFF : 0xFFF0A0, 0.95F), l);
                }
            }
            case "spell_ender" -> {
                if (!glow) return;
                for (int k = 0; k < 4; k++) {
                    float ang = t * 0.04F + k * 1.571F;
                    float x = Mth.cos(ang) * 10.0F, z = Mth.sin(ang) * 10.0F, y = 4.0F + Mth.sin(t * 0.1F + k) * 2.0F;
                    cube(m, vc, x, y, z, 1.0F, a(0x1A4A3A, 0.9F), l);
                    cube(m, vc, x, y, z, 0.6F, a(0x3ACCA0, 1.0F), l);
                    cube(m, vc, x, y, z, 0.25F, a(0x0A0A0A, 1.0F), l);
                }
            }
            case "spell_sand" -> {
                if (!glow) return;
                for (int k = 0; k < 30; k++) {
                    float u = frac(t * 0.01F + k / 30.0F);
                    float ang = u * 12.0F + k;
                    float r = 4.0F + u * 9.0F;
                    cube(m, vc, Mth.cos(ang) * r, 24.0F - u * 28.0F, Mth.sin(ang) * r, 0.35F, a(lerpRgb(0xE8C878, 0xC8A050, rnd(k)), 0.8F * (1 - u * 0.6F)), l);
                }
            }
            case "spell_heal" -> {
                if (!glow) return;
                for (int k = 0; k < 8; k++) {
                    float u = frac(t * 0.012F + k / 8.0F);
                    float ang = k * 0.785F;
                    float x = Mth.cos(ang) * 8.0F, z = Mth.sin(ang) * 8.0F, y = 24.0F - u * 30.0F;
                    int col = a(0x5AFF7A, 1 - u);
                    bx(m, vc, x - 0.25F, y - 0.9F, z - 0.25F, x + 0.25F, y + 0.9F, z + 0.25F, col, l);
                    bx(m, vc, x - 0.9F, y - 0.25F, z - 0.25F, x + 0.9F, y + 0.25F, z + 0.25F, col, l);
                }
                m.pushPose();
                m.translate(0.0F, 23.8F, 0.0F);
                ring(m, vc, 7.0F, 7.6F, a(0x5AFF7A, 0.5F + 0.3F * pulse(t, 0.15F, 0)), l);
                m.popPose();
            }
            case "spell_vines" -> {
                for (int k = 0; k < 4; k++) {
                    float ang = k * 1.571F + 0.785F;
                    float bxp = Mth.cos(ang) * 6.0F, bzp = Mth.sin(ang) * 6.0F;
                    float grow = 0.6F + 0.4F * pulse(t, 0.05F, k);
                    for (int s = 0; s < 6; s++) {
                        float y = 24.0F - s * 3.0F * grow;
                        float x = bxp + Mth.sin(t * 0.06F + s * 0.8F + k) * 1.2F, z = bzp + Mth.cos(t * 0.06F + s * 0.8F + k) * 1.2F;
                        if (!glow) {
                            cube(m, vc, x, y, z, 0.55F, o(0x2E6A1E), l);
                            if (s % 2 == 1) cube(m, vc, x + 0.9F, y, z, 0.35F, o(0x5AA83A), l);
                        } else if (s == 5) cube(m, vc, x, y - 0.8F, z, 0.5F, a(0xFF5AA8, 0.9F), l);
                    }
                }
            }
            case "spell_dragon_ice" -> ExtraModels.serpentDragon(m, vc, glow, l, t, 12.0F, 4.0F, 4.0F, 0.05F, 0xBFE8FF, 0x8FC8F0, 0xFFFFFF, 0xE8F8FF, 0x5AE6FF, 0x9FE0FF, 1.0F);
            case "spell_galaxy_divine" -> {
                if (!glow) return;
                int[] cols = {0xFF8A5A, 0x5AB4FF, 0xFFE07A, 0xB46CFF, 0x5AFFB4};
                for (int k = 0; k < 5; k++) {
                    float ang = t * (0.03F + k * 0.008F) + k * 1.257F;
                    float r = 7.0F + k * 1.6F;
                    float x = Mth.cos(ang) * r, z = Mth.sin(ang) * r, y = 6.0F + Mth.sin(ang * 0.5F) * 2.0F;
                    cube(m, vc, x, y, z, 0.8F + k * 0.15F, a(cols[k], 0.95F), l);
                    if (k == 2) {
                        m.pushPose();
                        m.translate(x, y, z);
                        m.mulPose(Axis.XP.rotationDegrees(70.0F));
                        ring(m, vc, 1.6F, 2.1F, a(0xFFF0C0, 0.8F), l);
                        m.popPose();
                    }
                }
                m.pushPose();
                m.translate(0.0F, 6.0F, 0.0F);
                ring(m, vc, 15.0F, 15.4F, a(rainbow(t, 0, 0.5F), 0.35F), l);
                m.popPose();
            }
            case "spell_angel_divine" -> {
                if (!glow) return;
                for (int k = 0; k < 12; k++) {
                    float u = frac(t * 0.008F + k / 12.0F);
                    float ang = k * 0.524F + u * 3.0F;
                    m.pushPose();
                    m.translate(Mth.cos(ang) * 9.0F, -12.0F + u * 36.0F, Mth.sin(ang) * 9.0F);
                    m.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.1F + k) * 40.0F));
                    feather(m, vc, 2.2F, a(k % 3 == 0 ? rainbow(t, k / 12.0F, 0.4F) : 0xFFFFFF, 0.95F * (1 - u * 0.5F)), l);
                    m.popPose();
                }
                m.pushPose();
                m.translate(0.0F, -11.0F, 0.0F);
                m.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
                ring(m, vc, 3.0F, 3.8F, a(0xFFE07A, 0.95F), l);
                m.popPose();
            }
            case "spell_arcane_storm" -> {
                if (!glow) return;
                for (int r = 0; r < 3; r++) {
                    m.pushPose();
                    m.translate(0.0F, 23.8F - r * 0.05F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * (r % 2 == 0 ? 2.0F : -3.0F)));
                    rune(m, vc, 5.0F + r * 3.0F, a(lerpRgb(0x8A3CFF, 0x5AE6FF, r / 2.0F), 0.75F), l);
                    m.popPose();
                }
                for (int k = 0; k < 6; k++) {
                    float ang = t * 0.05F + k * 1.047F;
                    float y = 8.0F + Mth.sin(t * 0.08F + k) * 6.0F;
                    m.pushPose();
                    m.translate(Mth.cos(ang) * 11.0F, y, Mth.sin(ang) * 11.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 4.0F));
                    rune(m, vc, 1.0F, a(0xD49CFF, 0.95F), l);
                    m.popPose();
                }
            }
            default -> { }
        }
    }

    // ====================================================================== AURAS
    public static boolean isAura(String id) {
        return switch (id) {
            case "aura_coins", "aura_fireflies", "aura_snow", "aura_soul", "aura_toxic", "aura_rainbow_divine",
                 "aura_cosmic_divine", "aura_arcane_rift" -> true;
            default -> false;
        };
    }

    public static void aura(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        if (!glow) return;
        switch (id) {
            case "aura_coins" -> {
                for (int k = 0; k < 12; k++) {
                    float u = frac(t * 0.012F + k / 12.0F);
                    float ang = k * 2.4F + t * 0.01F;
                    spinCoin(m, vc, Mth.cos(ang) * 8.0F, 24.0F - u * 34.0F, Mth.sin(ang) * 8.0F, 0.8F, t * 8.0F + k * 30.0F, 1 - u * 0.7F, l);
                }
                m.pushPose();
                m.translate(0.0F, 23.8F, 0.0F);
                ring(m, vc, 6.0F, 7.0F, a(0xFFD34D, 0.6F + 0.3F * pulse(t, 0.2F, 0)), l);
                m.popPose();
            }
            case "aura_fireflies" -> {
                for (int k = 0; k < 14; k++) {
                    float x = Mth.sin(t * 0.02F + k * 1.7F) * 10.0F, z = Mth.cos(t * 0.025F + k * 2.3F) * 10.0F;
                    float y = 10.0F + Mth.sin(t * 0.03F + k) * 12.0F;
                    cube(m, vc, x, y, z, 0.25F, a(0xE8FF6A, 0.3F + 0.7F * pulse(t, 0.2F, k * 1.3F)), l);
                }
            }
            case "aura_snow" -> {
                for (int k = 0; k < 20; k++) {
                    float u = frac(t * 0.006F + k / 20.0F);
                    float ang = k * 1.1F;
                    float r = 5.0F + (k % 4) * 2.5F;
                    cube(m, vc, Mth.cos(ang) * r + Mth.sin(t * 0.05F + k) * 0.8F, -14.0F + u * 38.0F, Mth.sin(ang) * r, 0.25F, a(0xFFFFFF, 0.9F), l);
                }
            }
            case "aura_soul" -> {
                for (int k = 0; k < 8; k++) {
                    float ang = t * 0.03F + k * 0.785F;
                    float x = Mth.cos(ang) * 9.0F, z = Mth.sin(ang) * 9.0F;
                    float h = 2.0F + 2.0F * Mth.abs(Mth.sin(t * 0.2F + k));
                    bx(m, vc, x - 0.7F, 24.0F - h, z - 0.7F, x + 0.7F, 24.0F, z + 0.7F, a(0x2AB8E8, 0.7F), l);
                    bx(m, vc, x - 0.35F, 24.0F - h * 0.6F, z - 0.35F, x + 0.35F, 24.0F, z + 0.35F, a(0xC8FFFF, 0.95F), l);
                }
                for (int k = 0; k < 3; k++) {
                    float u = frac(t * 0.01F + k / 3.0F);
                    cube(m, vc, Mth.sin(k * 2.1F) * 6.0F, 20.0F - u * 30.0F, Mth.cos(k * 2.1F) * 6.0F, 0.6F, a(0xC8FFFF, 0.6F * (1 - u)), l);
                }
            }
            case "aura_toxic" -> {
                for (int k = 0; k < 12; k++) {
                    float u = frac(t * 0.01F + k / 12.0F);
                    float ang = k * 0.524F;
                    float s = 0.4F + u * 0.8F;
                    cube(m, vc, Mth.cos(ang) * (6.0F + u * 3.0F), 24.0F - u * 14.0F, Mth.sin(ang) * (6.0F + u * 3.0F), s, a(0x9AFF2A, 0.45F * (1 - u)), l);
                }
            }
            case "aura_rainbow_divine" -> {
                for (int r = 0; r < 6; r++) {
                    m.pushPose();
                    m.translate(0.0F, 23.5F - r * 5.5F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * (2.0F + r * 0.5F)));
                    ring(m, vc, 7.0F + Mth.sin(t * 0.05F + r) * 0.8F, 7.6F + Mth.sin(t * 0.05F + r) * 0.8F, a(rainbow(t, r / 6.0F, 0.7F), 0.6F), l);
                    m.popPose();
                }
                for (int k = 0; k < 6; k++) {
                    float ang = -t * 0.04F + k * 1.047F;
                    m.pushPose();
                    m.translate(Mth.cos(ang) * 10.0F, 8.0F + Mth.sin(t * 0.1F + k) * 3.0F, Mth.sin(ang) * 10.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                    crystal(m, vc, 0.8F, 2.2F, a(rainbow(t, k / 6.0F, 0.5F), 0.9F), l);
                    m.popPose();
                }
            }
            case "aura_cosmic_divine" -> {
                m.pushPose();
                m.translate(0.0F, 23.6F, 0.0F);
                m.mulPose(Axis.YP.rotationDegrees(t * 1.5F));
                for (int arm = 0; arm < 3; arm++) {
                    for (int k = 0; k < 14; k++) {
                        float r = 2.0F + k * 0.8F;
                        float ang = arm * 2.094F + k * 0.3F;
                        cube(m, vc, Mth.cos(ang) * r, 0, Mth.sin(ang) * r, 0.35F, a(rainbow(t, k / 14.0F + arm * 0.3F, 0.5F), 0.85F), l);
                    }
                }
                m.popPose();
                for (int k = 0; k < 10; k++) {
                    float x = Mth.sin(k * 3.7F) * 12.0F, z = Mth.cos(k * 2.9F) * 12.0F, y = -6.0F + (k * 37 % 28);
                    cube(m, vc, x, y, z, 0.25F, a(0xFFFFFF, 0.3F + 0.7F * pulse(t, 0.3F, k * 1.9F)), l);
                }
            }
            case "aura_arcane_rift" -> {
                m.pushPose();
                m.translate(0.0F, 8.0F, 8.0F);
                float open = 0.8F + 0.2F * pulse(t, 0.08F, 0);
                for (int k = 0; k < 10; k++) {
                    float y = -10.0F + k * 2.2F;
                    float w = Mth.sin(k / 9.0F * (float) Math.PI) * 5.0F * open;
                    bx(m, vc, -w, y, -0.3F, w, y + 2.2F, 0.3F, a(0x140A2C, 0.9F), l);
                    bx(m, vc, -w - 0.4F, y, -0.35F, -w, y + 2.2F, 0.35F, a(0xB46CFF, 0.95F), l);
                    bx(m, vc, w, y, -0.35F, w + 0.4F, y + 2.2F, 0.35F, a(0xB46CFF, 0.95F), l);
                }
                for (int k = 0; k < 8; k++) {
                    float u = frac(t * 0.02F + k / 8.0F);
                    cube(m, vc, Mth.sin(k * 2.3F) * 3.0F * (1 - u), Mth.cos(k * 1.7F) * 8.0F * (1 - u), -0.5F - u * 4.0F, 0.3F, a(0xD49CFF, 1 - u), l);
                }
                m.popPose();
            }
            default -> { }
        }
    }

    // =================================================================== MASCOTAS
    public static boolean isPet(String id) {
        return switch (id) {
            case "pet_coin", "pet_fox", "pet_gold_slime", "pet_lava_dragon", "pet_angel_divine", "pet_arcane_owl" -> true;
            default -> false;
        };
    }

    public static void pet(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        switch (id) {
            case "pet_coin" -> {
                m.pushPose();
                m.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * 0.05F) * 50.0F));
                if (!glow) {
                    bx(m, vc, -2.6F, -1.6F, -0.5F, 2.6F, 1.6F, 0.5F, o(0xE8B020), l);
                    bx(m, vc, -1.6F, -2.6F, -0.5F, 1.6F, 2.6F, 0.5F, o(0xE8B020), l);
                    bx(m, vc, -1.2F, -1.2F, -0.6F, 1.2F, 1.2F, 0.6F, o(0xFFD34D), l);
                    bx(m, vc, -1.0F, -0.8F, -0.65F, -0.4F, 0.0F, -0.6F, o(0x1A1410), l);
                    bx(m, vc, 0.4F, -0.8F, -0.65F, 1.0F, 0.0F, -0.6F, o(0x1A1410), l);
                    bx(m, vc, -0.6F, 0.5F, -0.65F, 0.6F, 0.8F, -0.6F, o(0x8A4A0A), l);
                } else {
                    cube(m, vc, 0, 0, 0, 3.0F, a(0xFFE070, 0.15F + 0.1F * pulse(t, 0.2F, 0)), l);
                    float u = frac(t * 0.04F);
                    cube(m, vc, Mth.sin(t) * 1.5F, 2.5F + u * 2.0F, 0.0F, 0.25F * (1 - u) + 0.05F, a(0xFFF6B4, 1 - u), l);
                }
                m.popPose();
            }
            case "pet_fox" -> {
                if (glow) return;
                int fur = 0xE8722A, wh = 0xF4F0E6;
                bx(m, vc, -1.6F, -1.0F, -2.2F, 1.6F, 1.4F, 2.4F, o(fur), l);
                bx(m, vc, -2.0F, -3.6F, -4.6F, 2.0F, -0.6F, -1.8F, o(fur), l);
                bx(m, vc, -1.0F, -1.8F, -5.8F, 1.0F, -0.6F, -4.6F, o(wh), l);
                bx(m, vc, -0.3F, -1.8F, -5.9F, 0.3F, -1.3F, -5.8F, o(0x1A1410), l);
                bx(m, vc, -1.6F, -4.8F, -3.4F, -0.6F, -3.6F, -2.6F, o(fur), l);
                bx(m, vc, 0.6F, -4.8F, -3.4F, 1.6F, -3.6F, -2.6F, o(fur), l);
                bx(m, vc, -1.5F, -2.8F, -4.65F, -0.7F, -2.2F, -4.6F, o(0x1A1410), l);
                bx(m, vc, 0.7F, -2.8F, -4.65F, 1.5F, -2.2F, -4.6F, o(0x1A1410), l);
                m.pushPose();
                m.translate(0.0F, -0.4F, 2.4F);
                m.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * 0.15F) * 25.0F));
                m.mulPose(Axis.XP.rotationDegrees(30.0F));
                bx(m, vc, -1.0F, -1.0F, 0.0F, 1.0F, 1.0F, 3.6F, o(fur), l);
                bx(m, vc, -0.9F, -0.9F, 3.6F, 0.9F, 0.9F, 4.8F, o(wh), l);
                m.popPose();
                for (int s = -1; s <= 1; s += 2) for (int f = -1; f <= 1; f += 2)
                    bx(m, vc, s * 1.0F - 0.45F, 1.4F, f * 1.5F - 0.45F, s * 1.0F + 0.45F, 2.6F, f * 1.5F + 0.45F, o(0x2A1A10), l);
            }
            case "pet_gold_slime" -> {
                float sq = 1.0F + 0.15F * Mth.sin(t * 0.25F);
                m.pushPose();
                m.scale(1.0F / sq, sq, 1.0F / sq);
                if (!glow) {
                    bx(m, vc, -1.2F, -1.2F, -1.2F, 1.2F, 1.2F, 1.2F, o(0xC8900A), l);
                    bx(m, vc, -0.9F, -0.6F, -1.3F, -0.3F, 0.0F, -1.2F, o(0x3A2A0A), l);
                    bx(m, vc, 0.3F, -0.6F, -1.3F, 0.9F, 0.0F, -1.2F, o(0x3A2A0A), l);
                } else {
                    bx(m, vc, -2.4F, -2.4F, -2.4F, 2.4F, 2.4F, 2.4F, a(0xFFD34D, 0.45F), l);
                    cube(m, vc, -1.4F, -1.6F, -2.45F, 0.3F, a(0xFFFFFF, 0.8F), l);
                }
                m.popPose();
            }
            case "pet_lava_dragon" -> ExtraPets.babyDragon(m, vc, glow, l, t, 0x2A1410, 0x5A2A14, 0xFF8A1A, 0xC8300A, false);
            case "pet_angel_divine", "pet_arcane_owl" -> {
                boolean owl = id.equals("pet_arcane_owl");
                int body = owl ? 0x3A1E7A : 0xFFFFFF, wingC = owl ? 0x5A2AA8 : 0xF4F0E6, eye = owl ? 0xD49CFF : 0x5AE6FF;
                float flap = Mth.sin(t * 0.4F) * 30.0F;
                if (!glow) {
                    bx(m, vc, -1.6F, -2.0F, -1.4F, 1.6F, 2.0F, 1.4F, o(body), l);
                    bx(m, vc, -1.8F, -4.6F, -1.6F, 1.8F, -1.8F, 1.6F, o(body), l);
                    if (owl) {
                        bx(m, vc, -1.8F, -5.4F, -0.4F, -1.0F, -4.6F, 0.4F, o(body), l);
                        bx(m, vc, 1.0F, -5.4F, -0.4F, 1.8F, -4.6F, 0.4F, o(body), l);
                        bx(m, vc, -0.3F, -3.0F, -1.9F, 0.3F, -2.4F, -1.6F, o(0xFFD34D), l);
                    }
                    for (int s = -1; s <= 1; s += 2) {
                        m.pushPose();
                        m.translate(s * 1.6F, -1.5F, 0.6F);
                        m.mulPose(Axis.YP.rotationDegrees(s * (20.0F + flap)));
                        bx(m, vc, s > 0 ? 0 : -3.6F, -0.8F, -0.2F, s > 0 ? 3.6F : 0, 2.6F, 0.2F, o(wingC), l);
                        m.popPose();
                    }
                } else {
                    bx(m, vc, -1.3F, -3.8F, -1.7F, -0.4F, -3.0F, -1.62F, a(eye, 1.0F), l);
                    bx(m, vc, 0.4F, -3.8F, -1.7F, 1.3F, -3.0F, -1.62F, a(eye, 1.0F), l);
                    m.pushPose();
                    m.translate(0.0F, -6.4F + Mth.sin(t * 0.1F) * 0.3F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                    if (owl) rune(m, vc, 1.4F, a(0xD49CFF, 0.95F), l);
                    else ring(m, vc, 1.2F, 1.7F, a(rainbow(t, 0, 0.45F), 0.95F), l);
                    m.popPose();
                }
            }
            default -> { }
        }
    }

    // ================================================================ ARMADURAS
    /** Recolorea un modelo de armadura existente (colores exactos → nuevos). */
    static ArmorData.E[] recolor(ArmorData.E[] src, int[][] map) {
        ArmorData.E[] out = new ArmorData.E[src.length];
        for (int i = 0; i < src.length; i++) {
            ArmorData.E e = src[i];
            int col = e.color();
            for (int[] p : map) if ((col | 0xFF000000) == (p[0] | 0xFF000000)) { col = (col & 0xFF000000) | (p[1] & 0xFFFFFF); break; }
            out[i] = new ArmorData.E(e.x1(), e.y1(), e.z1(), e.x2(), e.y2(), e.z2(), col, e.glow(), e.anim(), e.ph());
        }
        return out;
    }
}
