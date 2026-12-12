package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

import static com.joad.client.render.Models.*;

/** Mascotas 3D nuevas (v2.0), animadas con cubos. Origen = centro de la mascota, cara hacia -z. */
public final class ExtraPets {
    private ExtraPets() {}

    private static int o(int rgb) { return 0xFF000000 | (rgb & 0xFFFFFF); }

    public static boolean has(String id) {
        if (V24Models.isPet(id) || V25Models.isPet(id)) return true;
        return switch (id) {
            case "pet_ender_dragon", "pet_frost_dragon", "pet_cat", "pet_bee", "pet_penguin", "pet_owl",
                 "pet_bunny", "pet_axolotl", "pet_jellyfish", "pet_phoenix", "pet_divine_dragon", "pet_seraph" -> true;
            default -> false;
        };
    }

    public static void draw(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        if (V24Models.isPet(id)) { V24Models.pet(id, m, vc, glow, l, c); return; }
        if (V25Models.isPet(id)) { V25Models.pet(id, m, vc, glow, l, c); return; }
        float t = c.t();
        switch (id) {
            case "pet_ender_dragon" -> babyDragon(m, vc, glow, l, t, 0x1E1626, 0x2A1E36, 0xE05CFF, 0x6A1E8A, false);
            case "pet_frost_dragon" -> babyDragon(m, vc, glow, l, t, 0xDDF2FF, 0x9FD4F0, 0x5AE6FF, 0x3A8CC8, false);
            case "pet_divine_dragon" -> babyDragon(m, vc, glow, l, t, 0xF2C04A, 0xFFF6DC, 0x8FF6FF, 0xFFE59A, true);
            case "pet_cat" -> {
                if (glow) return;
                int fur = 0xF0A040, dk = 0xC07020;
                bx(m, vc, -1.6F, -1.2F, -2.4F, 1.6F, 1.4F, 2.4F, o(fur), l);
                for (int k = 0; k < 3; k++) bx(m, vc, -1.65F, -1.0F, -1.6F + k * 1.4F, 1.65F, -0.6F, -1.0F + k * 1.4F, o(dk), l);
                bx(m, vc, -1.8F, -3.8F, -4.4F, 1.8F, -0.8F, -1.6F, o(fur), l);
                bx(m, vc, -1.6F, -4.8F, -3.6F, -0.6F, -3.8F, -2.6F, o(fur), l);
                bx(m, vc, 0.6F, -4.8F, -3.6F, 1.6F, -3.8F, -2.6F, o(fur), l);
                bx(m, vc, -1.2F, -2.9F, -4.5F, -0.4F, -2.1F, -4.4F, o(0x2EA84A), l);
                bx(m, vc, 0.4F, -2.9F, -4.5F, 1.2F, -2.1F, -4.4F, o(0x2EA84A), l);
                bx(m, vc, -0.3F, -1.8F, -4.55F, 0.3F, -1.4F, -4.4F, o(0xFF9AC8), l);
                float sw = Mth.sin(t * 0.15F) * 25.0F;
                m.pushPose();
                m.translate(0.0F, -0.6F, 2.4F);
                m.mulPose(Axis.YP.rotationDegrees(sw));
                m.mulPose(Axis.XP.rotationDegrees(40.0F));
                bx(m, vc, -0.4F, -0.4F, 0.0F, 0.4F, 0.4F, 4.0F, o(dk), l);
                m.popPose();
                for (int s = -1; s <= 1; s += 2) for (int f = -1; f <= 1; f += 2)
                    bx(m, vc, s * 1.0F - 0.5F, 1.4F, f * 1.6F - 0.5F, s * 1.0F + 0.5F, 2.4F, f * 1.6F + 0.5F, o(fur), l);
            }
            case "pet_bee" -> {
                if (glow) return;
                bx(m, vc, -1.8F, -1.6F, -2.4F, 1.8F, 1.6F, 2.4F, o(0xF2C832), l);
                for (int k = 0; k < 2; k++) bx(m, vc, -1.85F, -1.65F, -0.8F + k * 1.6F, 1.85F, 1.65F, -0.2F + k * 1.6F, o(0x3A2A14), l);
                bx(m, vc, -1.2F, -0.8F, -2.5F, -0.4F, 0.2F, -2.4F, o(0x101010), l);
                bx(m, vc, 0.4F, -0.8F, -2.5F, 1.2F, 0.2F, -2.4F, o(0x101010), l);
                bx(m, vc, -0.2F, -0.2F, 2.4F, 0.2F, 0.2F, 3.2F, o(0x2A1A0A), l);
                float flap = Mth.sin(t * 2.2F) * 35.0F;
                for (int s = -1; s <= 1; s += 2) {
                    m.pushPose();
                    m.translate(s * 0.8F, -1.6F, -0.4F);
                    m.mulPose(Axis.ZP.rotationDegrees(s * (20.0F + flap)));
                    bx(m, vc, s * 0.0F, -0.1F, -0.8F, s * 3.4F, 0.1F, 1.2F, 0xC8DDF6FF, l);
                    m.popPose();
                }
            }
            case "pet_penguin" -> {
                if (glow) return;
                float wob = Mth.sin(t * 0.2F) * 6.0F;
                m.pushPose();
                m.mulPose(Axis.ZP.rotationDegrees(wob));
                bx(m, vc, -1.8F, -2.6F, -1.6F, 1.8F, 2.4F, 1.6F, o(0x1A1A24), l);
                bx(m, vc, -1.3F, -1.8F, -1.7F, 1.3F, 2.2F, -1.6F, o(0xF4F4F4), l);
                bx(m, vc, -1.6F, -4.8F, -1.5F, 1.6F, -2.6F, 1.5F, o(0x1A1A24), l);
                bx(m, vc, -0.9F, -4.2F, -1.6F, -0.3F, -3.6F, -1.5F, o(0xFFFFFF), l);
                bx(m, vc, 0.3F, -4.2F, -1.6F, 0.9F, -3.6F, -1.5F, o(0xFFFFFF), l);
                bx(m, vc, -0.5F, -3.5F, -2.4F, 0.5F, -2.9F, -1.5F, o(0xF2A030), l);
                for (int s = -1; s <= 1; s += 2) {
                    bx(m, vc, s * 1.8F - (s > 0 ? 0 : 0.4F), -1.8F, -0.8F, s * 1.8F + (s > 0 ? 0.4F : 0), 1.2F, 0.8F, o(0x1A1A24), l);
                    bx(m, vc, s * 0.9F - 0.6F, 2.4F, -1.8F, s * 0.9F + 0.6F, 2.8F, 0.2F, o(0xF2A030), l);
                }
                m.popPose();
            }
            case "pet_owl" -> {
                if (glow) return;
                bx(m, vc, -2.0F, -2.4F, -1.8F, 2.0F, 2.4F, 1.8F, o(0x8A6440), l);
                bx(m, vc, -1.4F, -0.6F, -1.9F, 1.4F, 2.0F, -1.8F, o(0xD8C0A0), l);
                bx(m, vc, -1.8F, -2.2F, -1.95F, -0.1F, -0.6F, -1.8F, o(0xFFFFFF), l);
                bx(m, vc, 0.1F, -2.2F, -1.95F, 1.8F, -0.6F, -1.8F, o(0xFFFFFF), l);
                float blink = Mth.sin(t * 0.07F) > 0.95F ? 0.0F : 1.0F;
                bx(m, vc, -1.3F, -1.8F + (1 - blink) * 0.4F, -2.0F, -0.6F, -1.0F, -1.95F, o(0xF2A030), l);
                bx(m, vc, 0.6F, -1.8F + (1 - blink) * 0.4F, -2.0F, 1.3F, -1.0F, -1.95F, o(0xF2A030), l);
                bx(m, vc, -0.3F, -0.6F, -2.3F, 0.3F, 0.2F, -1.9F, o(0x3A2A14), l);
                for (int s = -1; s <= 1; s += 2) bx(m, vc, s * 1.4F - 0.4F, -3.4F, -0.4F, s * 1.4F + 0.4F, -2.4F, 0.4F, o(0x6A4A2A), l);
                float flap = Mth.sin(t * 0.5F) * 15.0F;
                for (int s = -1; s <= 1; s += 2) {
                    m.pushPose();
                    m.translate(s * 2.0F, -1.6F, 0.0F);
                    m.mulPose(Axis.ZP.rotationDegrees(s * flap));
                    bx(m, vc, s > 0 ? 0 : -0.6F, 0.0F, -1.2F, s > 0 ? 0.6F : 0, 3.6F, 1.2F, o(0x6A4A2A), l);
                    m.popPose();
                }
            }
            case "pet_bunny" -> {
                if (glow) return;
                float hop = Mth.abs(Mth.sin(t * 0.2F)) * -1.2F;
                m.translate(0.0F, hop, 0.0F);
                bx(m, vc, -1.6F, -1.0F, -1.8F, 1.6F, 1.8F, 2.2F, o(0xF4F0EA), l);
                bx(m, vc, -1.4F, -3.4F, -3.2F, 1.4F, -0.6F, -0.8F, o(0xF4F0EA), l);
                for (int s = -1; s <= 1; s += 2) {
                    bx(m, vc, s * 0.8F - 0.4F, -6.4F, -1.8F, s * 0.8F + 0.4F, -3.4F, -1.2F, o(0xF4F0EA), l);
                    bx(m, vc, s * 0.8F - 0.25F, -6.0F, -1.85F, s * 0.8F + 0.25F, -3.6F, -1.8F, o(0xFFB4D2), l);
                    bx(m, vc, s * 0.7F - 0.3F, -2.4F, -3.3F, s * 0.7F + 0.3F, -1.8F, -3.2F, o(0x101010), l);
                }
                bx(m, vc, -0.2F, -1.6F, -3.3F, 0.2F, -1.2F, -3.2F, o(0xFF9AC8), l);
                bx(m, vc, -0.7F, -0.4F, 2.2F, 0.7F, 1.0F, 3.0F, o(0xFFFFFF), l);
            }
            case "pet_axolotl" -> {
                if (glow) return;
                int p = 0xFFA8CC;
                float sw = Mth.sin(t * 0.25F) * 15.0F;
                bx(m, vc, -1.4F, -1.0F, -2.0F, 1.4F, 1.0F, 2.0F, o(p), l);
                bx(m, vc, -1.8F, -1.4F, -4.4F, 1.8F, 1.2F, -2.0F, o(p), l);
                bx(m, vc, -1.2F, -0.6F, -4.5F, -0.6F, 0.0F, -4.4F, o(0x101010), l);
                bx(m, vc, 0.6F, -0.6F, -4.5F, 1.2F, 0.0F, -4.4F, o(0x101010), l);
                for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++)
                    bx(m, vc, s * 1.8F, -1.6F + k * 1.0F, -3.4F, s * (2.8F - k * 0.2F), -1.0F + k * 1.0F, -3.0F, o(0xE0507A), l);
                m.pushPose();
                m.translate(0.0F, 0.0F, 2.0F);
                m.mulPose(Axis.YP.rotationDegrees(sw));
                bx(m, vc, -0.2F, -1.2F, 0.0F, 0.2F, 1.2F, 3.4F, o(0xFF8AB8), l);
                m.popPose();
            }
            case "pet_jellyfish" -> {
                if (!glow) return;
                float pu = pulse(t, 0.15F, 0);
                bx(m, vc, -2.2F - pu * 0.3F, -3.0F, -2.2F - pu * 0.3F, 2.2F + pu * 0.3F, 0.0F, 2.2F + pu * 0.3F, a(0xC88AFF, 0.6F), l);
                bx(m, vc, -1.4F, -3.6F, -1.4F, 1.4F, -3.0F, 1.4F, a(0xC88AFF, 0.6F), l);
                bx(m, vc, -1.0F, -2.2F, -1.0F, 1.0F, -0.6F, 1.0F, a(0xFFFFFF, 0.5F), l);
                for (int k = 0; k < 6; k++) {
                    float ang = k * 1.047F;
                    float x = Mth.cos(ang) * 1.4F, z = Mth.sin(ang) * 1.4F;
                    for (int s = 0; s < 4; s++) {
                        float w = Mth.sin(t * 0.2F + k + s * 0.6F) * 0.5F;
                        bx(m, vc, x + w - 0.15F, s * 1.1F, z - 0.15F, x + w + 0.15F, s * 1.1F + 1.0F, z + 0.15F, a(0xFF9AFF, 0.75F - s * 0.15F), l);
                    }
                }
            }
            case "pet_phoenix" -> {
                float flap = Mth.sin(t * 0.6F) * 30.0F;
                if (!glow) {
                    bx(m, vc, -1.2F, -1.2F, -2.0F, 1.2F, 1.2F, 2.0F, o(0xE8401E), l);
                    bx(m, vc, -1.0F, -3.0F, -3.4F, 1.0F, -1.0F, -1.4F, o(0xF27A1E), l);
                    bx(m, vc, -0.3F, -2.2F, -4.4F, 0.3F, -1.6F, -3.4F, o(0xFFD84A), l);
                } else {
                    for (int s = -1; s <= 1; s += 2) {
                        m.pushPose();
                        m.translate(s * 1.2F, -0.6F, 0.0F);
                        m.mulPose(Axis.ZP.rotationDegrees(s * (10.0F + flap)));
                        for (int k = 0; k < 4; k++)
                            bx(m, vc, 0.0F, -0.15F, -1.4F + k * 0.6F, s * (4.6F - k * 0.6F), 0.15F, -0.9F + k * 0.6F, a(lerpRgb(0xFFE45C, 0xE8261E, k / 3.0F), 0.9F), l);
                        m.popPose();
                    }
                    for (int k = 0; k < 5; k++) {
                        float u = frac(t * 0.05F + k * 0.2F);
                        cube(m, vc, Mth.sin(k * 2.1F) * 0.6F, u * 2.0F, 2.0F + u * 5.0F, 0.6F * (1 - u) + 0.1F, a(lerpRgb(0xFFE45C, 0xE8261E, u), 0.85F * (1 - u)), l);
                    }
                    bx(m, vc, -0.8F, -2.6F, -3.45F, -0.3F, -2.1F, -3.4F, a(0xFFFFFF, 1.0F), l);
                    bx(m, vc, 0.3F, -2.6F, -3.45F, 0.8F, -2.1F, -3.4F, a(0xFFFFFF, 1.0F), l);
                }
            }
            case "pet_seraph" -> {
                float flap = Mth.sin(t * 0.4F) * 20.0F;
                if (!glow) {
                    for (int s = -1; s <= 1; s += 2) for (int pair = 0; pair < 3; pair++) {
                        m.pushPose();
                        m.translate(s * 1.4F, -1.4F + pair * 1.4F, 0.6F);
                        m.mulPose(Axis.ZP.rotationDegrees(s * (-30.0F + pair * 30.0F + flap)));
                        bx(m, vc, 0.0F, -0.5F, -0.2F, s * (4.4F - pair * 0.8F), 0.5F, 0.2F, o(pair == 1 ? 0xFFF4D8 : 0xFFFFFF), l);
                        bx(m, vc, s * 0.3F, -0.6F, -0.25F, s * (3.0F - pair * 0.5F), -0.4F, 0.25F, o(0xFFE07A), l);
                        m.popPose();
                    }
                } else {
                    m.pushPose();
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                    m.mulPose(Axis.XP.rotationDegrees(t * 2.0F));
                    cube(m, vc, 0, 0, 0, 1.3F, a(0xFFFFFF, 1.0F), l);
                    cube(m, vc, 0, 0, 0, 2.0F, a(0xFFE07A, 0.4F), l);
                    m.popPose();
                    m.pushPose();
                    m.translate(0.0F, -3.4F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 4.0F));
                    ring(m, vc, 1.4F, 2.0F, a(0xFFF0A0, 0.95F), l);
                    m.popPose();
                    bx(m, vc, -0.8F, -0.3F, -1.35F, -0.3F, 0.3F, -1.3F, a(0x8FF6FF, 1.0F), l);
                    bx(m, vc, 0.3F, -0.3F, -1.35F, 0.8F, 0.3F, -1.3F, a(0x8FF6FF, 1.0F), l);
                }
            }
            default -> { }
        }
    }

    static void babyDragon(PoseStack m, VertexConsumer vc, boolean glow, int l, float t, int body, int belly, int eye, int mem, boolean divine) {
        float flap = Mth.sin(t * 0.45F) * 28.0F;
        if (!glow) {
            bx(m, vc, -1.6F, -1.6F, -2.2F, 1.6F, 1.6F, 2.2F, o(body), l);
            bx(m, vc, -1.2F, 0.8F, -1.8F, 1.2F, 1.7F, 1.8F, o(belly), l);
            bx(m, vc, -1.3F, -3.8F, -4.4F, 1.3F, -0.9F, -1.8F, o(body), l);
            bx(m, vc, -1.0F, -2.9F, -5.8F, 1.0F, -1.4F, -4.4F, o(body), l);
            bx(m, vc, -0.7F, -2.8F, -5.9F, -0.3F, -2.5F, -5.8F, o(0x101010), l);
            bx(m, vc, 0.3F, -2.8F, -5.9F, 0.7F, -2.5F, -5.8F, o(0x101010), l);
            int horn = divine ? 0xFFFFFF : 0xE9DEC4;
            beam3(m, vc, -0.8F, -3.8F, -2.6F, -1.3F, -5.4F, -1.0F, 0.3F, o(horn), l);
            beam3(m, vc, 0.8F, -3.8F, -2.6F, 1.3F, -5.4F, -1.0F, 0.3F, o(horn), l);
            for (int k = 0; k < 3; k++) bx(m, vc, -0.25F, -2.4F, -1.2F + k * 1.4F, 0.25F, -1.6F, -0.6F + k * 1.4F, o(mem), l);
            float sw = Mth.sin(t * 0.12F) * 20.0F;
            m.pushPose();
            m.translate(0.0F, 0.0F, 2.2F);
            m.mulPose(Axis.YP.rotationDegrees(sw));
            bx(m, vc, -0.6F, -0.6F, 0.0F, 0.6F, 0.6F, 2.6F, o(body), l);
            bx(m, vc, -0.35F, -0.35F, 2.6F, 0.35F, 0.35F, 4.6F, o(body), l);
            bx(m, vc, -0.8F, -0.1F, 4.0F, 0.8F, 0.1F, 5.4F, o(mem), l);
            m.popPose();
            for (int s = -1; s <= 1; s += 2) {
                m.pushPose();
                m.translate(s * 1.5F, -1.4F, -0.6F);
                m.mulPose(Axis.ZP.rotationDegrees(s * (15.0F + flap)));
                beam(m, vc, 0, 0, s * 3.2F, -1.6F, 0.3F, o(body), l);
                beam(m, vc, s * 3.2F, -1.6F, s * 5.2F, 0.4F, 0.25F, o(body), l);
                tri(m, vc, 0, 0, s * 3.2F, -1.6F, s * 5.2F, 0.4F, s * 0.6F, 1.2F, o(mem), l);
                m.popPose();
            }
        } else {
            int e = a(eye, 0.85F + 0.15F * pulse(t, 0.3F, 0));
            bx(m, vc, -1.15F, -3.2F, -4.5F, -0.4F, -2.5F, -4.42F, e, l);
            bx(m, vc, 0.4F, -3.2F, -4.5F, 1.15F, -2.5F, -4.42F, e, l);
            if (divine) {
                m.pushPose();
                m.translate(0.0F, -6.4F, -2.4F);
                m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                ring(m, vc, 1.2F, 1.8F, a(hsv(t * 0.008F, 0.45F, 1.0F), 0.95F), l);
                m.popPose();
                for (int k = 0; k < 4; k++) {
                    float u = frac(t * 0.03F + k * 0.25F);
                    cube(m, vc, Mth.sin(k * 1.9F) * 2.0F, 2.0F + u * 3.0F, Mth.cos(k * 1.9F) * 2.0F, 0.3F * (1 - u) + 0.05F, a(hsv(k * 0.25F + t * 0.01F, 0.5F, 1.0F), 1 - u), l);
                }
            }
        }
    }
}
