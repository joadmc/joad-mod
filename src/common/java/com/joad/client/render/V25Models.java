package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.joad.client.render.Models.*;

/**
 * Cosméticos v2.5: 20 nuevos por módulo. Cada uno usa una plantilla 3D animada
 * con sus propios colores; los datos están en {@link V25Data}.
 */
public final class V25Models {
    private V25Models() {}

    /** Color que cambia como arcoíris. */
    public static final int RB = 0x7F000000;

    record S(char cat, int tpl, int x, int c1, int c2, int c3, int fx) {}
    public record A(String name, int base, int c1, int c2, int c3) {}

    static final Map<String, S> M = new HashMap<>();
    public static final List<A> ARMOR = new ArrayList<>();

    static void put(String id, char cat, int tpl, int x, int c1, int c2, int c3, int fx) { M.put(id, new S(cat, tpl, x, c1, c2, c3, fx)); }
    static void armor(String name, int base, int c1, int c2, int c3) { ARMOR.add(new A(name, base, c1, c2, c3)); }

    static { V25Data.load(); }

    private static S get(String id, char cat) { S s = id == null ? null : M.get(id); return s != null && s.cat == cat ? s : null; }

    private static int col(int c, float t, float off) { return c == RB ? hsv(t * 0.008F + off, 0.6F, 1.0F) : (c & 0xFFFFFF); }
    private static int o(int rgb) { return 0xFF000000 | (rgb & 0xFFFFFF); }
    private static int dark(int rgb, float f) {
        return ((int) (((rgb >> 16) & 255) * f) << 16) | ((int) (((rgb >> 8) & 255) * f) << 8) | (int) ((rgb & 255) * f);
    }
    private static int light(int rgb, float f) { return lerpRgb(rgb, 0xFFFFFF, f); }
    private static boolean divine(S s) { return s.c1 == RB || s.c2 == RB || s.c3 == RB; }

    // ============================================================== PARTÍCULAS
    private static final ParticleOptions[] FX = {
        null, ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.PORTAL, ParticleTypes.END_ROD,
        ParticleTypes.SNOWFLAKE, ParticleTypes.WITCH, ParticleTypes.HEART, ParticleTypes.NOTE, ParticleTypes.HAPPY_VILLAGER,
        ParticleTypes.ENCHANT, ParticleTypes.ELECTRIC_SPARK, ParticleTypes.GLOW, ParticleTypes.WAX_ON, ParticleTypes.TOTEM_OF_UNDYING,
        ParticleTypes.CRIMSON_SPORE, ParticleTypes.CLOUD, ParticleTypes.SOUL, ParticleTypes.FIREWORK, ParticleTypes.REVERSE_PORTAL,
        ParticleTypes.SCULK_SOUL
    };

    public static ParticleOptions particle(String id) {
        S s = id == null ? null : M.get(id);
        return s == null || s.fx <= 0 || s.fx >= FX.length ? null : FX[s.fx];
    }

    // ============================================================ PIEZAS COMUNES
    private static void star(PoseStack m, VertexConsumer vc, float x, float y, float z, float r, int col, int l) {
        bx(m, vc, x - r, y - r * 0.3F, z - r * 0.3F, x + r, y + r * 0.3F, z + r * 0.3F, col, l);
        bx(m, vc, x - r * 0.3F, y - r, z - r * 0.3F, x + r * 0.3F, y + r, z + r * 0.3F, col, l);
        bx(m, vc, x - r * 0.3F, y - r * 0.3F, z - r, x + r * 0.3F, y + r * 0.3F, z + r, col, l);
    }

    private static void heart(PoseStack m, VertexConsumer vc, float x, float y, float z, float r, int col, int l) {
        bx(m, vc, x - r, y - r, z - 0.15F, x - r * 0.1F, y, z + 0.15F, col, l);
        bx(m, vc, x + r * 0.1F, y - r, z - 0.15F, x + r, y, z + 0.15F, col, l);
        bx(m, vc, x - r * 0.75F, y, z - 0.15F, x + r * 0.75F, y + r * 0.6F, z + 0.15F, col, l);
        bx(m, vc, x - r * 0.3F, y + r * 0.6F, z - 0.15F, x + r * 0.3F, y + r, z + 0.15F, col, l);
    }

    private static void sword(PoseStack m, VertexConsumer vc, float len, int blade, int hilt, int l) {
        bx(m, vc, -0.25F, -len, -0.08F, 0.25F, 0.0F, 0.08F, blade, l);
        bx(m, vc, -1.0F, 0.0F, -0.15F, 1.0F, 0.4F, 0.15F, hilt, l);
        bx(m, vc, -0.2F, 0.4F, -0.15F, 0.2F, 1.6F, 0.15F, hilt, l);
    }

    // ===================================================================== ALAS
    public static boolean isWing(String id) { return get(id, 'W') != null; }

    public static void wingCenter(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        S s = get(id, 'W');
        if (s == null) return;
        float t = c.t();
        int c1 = col(s.c1, t, 0), c3 = col(s.c3, t, 0.3F);
        if (!glow) {
            if (s.tpl == 1) bx(m, vc, -1.8F, -1.0F, 0.2F, 1.8F, 5.0F, 1.6F, o(dark(c1, 0.8F)), l);
            else if (s.tpl == 2) bx(m, vc, -0.7F, -1.6F, 0.2F, 0.7F, 6.0F, 1.4F, o(0x1A1418), l);
            else bx(m, vc, -1.6F, -0.6F, 0.2F, 1.6F, 3.4F, 1.4F, o(c1), l);
        } else if (s.tpl == 1) {
            bx(m, vc, -0.8F, 0.0F, 1.62F, 0.8F, 4.0F, 1.75F, a(c3, 0.5F + 0.4F * pulse(t, 0.2F, 0)), l);
        } else if (s.x == 2 || divine(s)) {
            m.pushPose();
            m.translate(0.0F, 1.4F, 1.9F);
            m.mulPose(Axis.ZP.rotationDegrees(t * 2.0F));
            m.mulPose(Axis.XP.rotationDegrees(90.0F));
            ring(m, vc, 1.2F, 1.8F, a(c3, 0.9F), l);
            m.popPose();
        }
    }

    public static void wing(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        S s = get(id, 'W');
        if (s == null) return;
        float t = c.t();
        int c1 = col(s.c1, t, 0), c2 = col(s.c2, t, 0.15F), c3 = col(s.c3, t, 0.3F);
        boolean div = divine(s);
        switch (s.tpl) {
            case 1 -> ExtraModels.dragonWing(m, vc, glow, l, c, dark(c1, 0.8F), c1, lerpRgb(c2, c3, 0.3F * pulse(t, 0.1F, 0)), c3, div);
            case 2 -> ExtraModels.butterflyWing(m, vc, glow, l, c, c1, c2, c3, light(c2, 0.6F), true);
            case 3 -> {
                ExtraModels.featherWing(m, vc, glow, l, c, c1, c2, c3, light(c3, 0.3F), true);
                m.pushPose();
                m.translate(0.0F, -2.0F, -0.8F);
                m.mulPose(Axis.ZP.rotationDegrees(-28.0F));
                m.scale(0.75F, 0.75F, 0.75F);
                ExtraModels.featherWing(m, vc, glow, l, c, c1, c1, c2, c3, true);
                m.popPose();
            }
            default -> ExtraModels.featherWing(m, vc, glow, l, c, c1, c2, c3, light(c3, 0.3F), div);
        }
        if (!glow) return;
        switch (s.x) {
            case 1 -> {
                for (int k = 0; k < 5; k++) {
                    float x = 4.0F + k * 3.0F, y = -4.0F + (k % 2) * 4.0F + Mth.sin(t * 0.1F + k) * 0.6F;
                    V24Models.spinCoin(m, vc, x, y, -1.2F, 0.9F, t * 5.0F + k * 40.0F, 0.95F, l);
                }
            }
            case 2 -> {
                for (int k = 0; k < 4; k++) {
                    m.pushPose();
                    m.translate(6.0F + k * 3.2F, -6.0F + k * 3.0F, -1.0F);
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F + k * 45.0F));
                    V24Models.rune(m, vc, 1.1F, a(col(s.c3, t, k * 0.2F), 0.95F), l);
                    m.popPose();
                }
            }
            case 3 -> {
                for (int k = 0; k < 7; k++) {
                    float u = frac(t * 0.015F + k / 7.0F);
                    float x = 3.0F + rnd(k * 7) * 6.0F + u * 10.0F, y = -6.0F + rnd(k * 3) * 8.0F - u * 3.0F;
                    cube(m, vc, x, y, -0.8F, 0.35F * (1 - u) + 0.08F, a(col(s.c3, t, k * 0.1F), 1 - u * 0.8F), l);
                }
            }
            case 4 -> {
                for (int k = 0; k < 4; k++) {
                    m.pushPose();
                    m.translate(5.0F + k * 3.4F, -5.0F + k * 2.6F + Mth.sin(t * 0.08F + k) * 0.8F, -1.4F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F + k * 50.0F));
                    crystal(m, vc, 0.8F, 1.6F, a(lerpRgb(c2, c3, pulse(t, 0.15F, k)), 0.9F), l);
                    m.popPose();
                }
            }
            case 5 -> {
                for (int k = 0; k < 8; k++) {
                    float u = frac(t * 0.03F + k / 8.0F);
                    float x = 4.0F + k * 1.6F, y = 2.0F - u * 9.0F;
                    cube(m, vc, x, y, -0.6F, 0.5F * (1 - u) + 0.1F, a(lerpRgb(light(c3, 0.5F), c2, u), 1 - u), l);
                }
            }
            default -> { }
        }
    }

    // ===================================================================== CAPAS
    public static int[] capePalette(String id) {
        S s = get(id, 'K');
        if (s == null) return null;
        return new int[]{o(s.c1 == RB ? 0xF4F4FF : s.c1), o(s.c2 == RB ? 0xDCDCF0 : s.c2), o(s.c3 == RB ? 0xFFFFFF : s.c3)};
    }

    public static void capeCollar(String id, PoseStack m, VertexConsumer vc, int l) {
        S s = get(id, 'K');
        if (s == null) return;
        int trim = o(s.c3 == RB ? 0xFFFFFF : s.c3), base = o(dark(s.c2 == RB ? 0xDCDCF0 : s.c2, 0.9F));
        if (s.x == 1) bx(m, vc, -5.6F, -0.9F, -0.4F, 5.6F, 0.9F, 1.3F, trim, l);
        else if (s.x == 2) {
            bx(m, vc, -5.8F, -1.2F, -0.5F, 5.8F, 1.0F, 1.5F, base, l);
            for (int k = -2; k <= 2; k++) bx(m, vc, k * 2.2F - 0.4F, -3.0F + Math.abs(k) * 0.5F, 0.2F, k * 2.2F + 0.4F, -1.2F, 0.9F, trim, l);
        }
    }

    public static void capeGlow(String id, PoseStack m, VertexConsumer vc, int l, float t, int i, int rows, float rh, boolean last, int trimIgnored) {
        S s = get(id, 'K');
        if (s == null) return;
        float z0 = 0.72F, z1 = 0.8F;
        int g = col(s.c3, t, i * 0.06F), b2 = col(s.c2, t, i * 0.06F);
        switch (s.tpl) {
            case 0 -> { // estrellas que parpadean
                for (int k = 0; k < 3; k++) {
                    float x = ((i * 37 + k * 29) % 9) - 4.0F, y = ((i * 13 + k * 7) % 3) * 0.6F + 0.2F;
                    float tw = pulse(t, 0.3F, i * 1.7F + k * 2.3F);
                    bx(m, vc, x - 0.25F, y, z0, x + 0.25F, y + 0.5F, z1 + 0.05F, a(col(s.c3, t, k * 0.3F + i * 0.05F), 0.3F + 0.7F * tw), l);
                }
            }
            case 1 -> { // degradado y emblema
                float f = i / (float) Math.max(1, rows - 1);
                bx(m, vc, -5, 0, z0, 5, rh, z1, a(lerpRgb(g, b2, f), 0.25F + 0.15F * pulse(t, 0.1F, i)), l);
                if (i == 2) {
                    bx(m, vc, -1.8F, -0.6F, z1, 1.8F, rh + 0.6F, z1 + 0.05F, a(g, 0.95F), l);
                    bx(m, vc, -1.0F, 0.0F, z1 + 0.05F, 1.0F, rh, z1 + 0.1F, a(light(g, 0.6F), 1.0F), l);
                }
            }
            case 2 -> { // bordes que laten
                bx(m, vc, -5.45F, 0, -0.1F, -4.65F, rh, 0.86F, a(g, 0.3F + 0.6F * pulse(t, 0.4F, i)), l);
                bx(m, vc, 4.65F, 0, -0.1F, 5.45F, rh, 0.86F, a(g, 0.3F + 0.6F * pulse(t, 0.4F, i + 1)), l);
                if (last) bx(m, vc, -5.45F, rh - 0.6F, -0.1F, 5.45F, rh + 0.2F, 0.86F, a(g, 0.8F), l);
                if (s.x == 1 && i % 2 == 0) {
                    float x = ((i * 23) % 7) - 3.0F;
                    cube(m, vc, x, rh * 0.5F, z1, 0.3F, a(col(s.c3, t, i * 0.2F), 0.4F + 0.6F * pulse(t, 0.3F, i)), l);
                }
            }
            case 3 -> { // gotas
                for (int k = 0; k < 2; k++) {
                    float x = ((i * 31 + k * 47) % 9) - 4.0F;
                    bx(m, vc, x - 0.35F, 0.0F, z0, x + 0.35F, rh * (0.4F + 0.6F * pulse(t, 0.1F, i + k)), z1, a(g, 0.85F), l);
                }
                if (last) for (int k = 0; k < 4; k++) {
                    float u = frac(t * 0.03F + k * 0.25F);
                    cube(m, vc, -3.5F + k * 2.3F, rh + u * 5.0F, 0.4F, 0.3F, a(g, 1 - u), l);
                }
            }
            case 4 -> { // rayos
                int seed = (int) (t / 3.0F) + i * 7;
                if (rnd(seed) > 0.25F) {
                    float x = rnd(seed * 3) * 4.0F;
                    beam3(m, vc, x, 0, z1, x + rnd(seed * 5) * 1.5F, rh, z1, 0.18F, a(g, 0.95F), l);
                }
                bx(m, vc, -5.45F, 0, -0.1F, -4.65F, rh, 0.86F, a(g, 0.2F + 0.5F * pulse(t, 0.5F, i)), l);
                bx(m, vc, 4.65F, 0, -0.1F, 5.45F, rh, 0.86F, a(g, 0.2F + 0.5F * pulse(t, 0.5F, i + 1)), l);
            }
            case 5 -> { // escamas
                for (int k = 0; k < 4; k++) {
                    float x = -3.75F + k * 2.5F + (i % 2 == 0 ? 0 : 1.25F);
                    if (x > 4.2F) continue;
                    bx(m, vc, x - 0.9F, 0.3F, z0, x + 0.9F, rh - 0.2F, z1, a(col(s.c3, t, i * 0.08F + k * 0.12F), 0.35F + 0.35F * pulse(t, 0.15F, i + k)), l);
                }
            }
            case 6 -> { // runa que gira
                if (i == 3) {
                    m.pushPose();
                    m.translate(0.0F, 1.0F, z1 + 0.05F);
                    m.mulPose(Axis.ZP.rotationDegrees(t * 2.0F));
                    m.mulPose(Axis.XP.rotationDegrees(90.0F));
                    V24Models.rune(m, vc, 2.6F, a(g, 0.95F), l);
                    m.popPose();
                }
                bx(m, vc, -5, 0, z0, 5, rh, z1, a(g, 0.1F + 0.12F * pulse(t, 0.12F, i * 0.6F)), l);
                if (last) for (int k = 0; k < 4; k++) {
                    float u = frac(t * 0.02F + k * 0.25F);
                    cube(m, vc, -3.5F + k * 2.3F, rh + u * 4.0F, 0.4F, 0.35F * (1 - u) + 0.05F, a(g, 1 - u), l);
                }
            }
            case 7 -> { // llamas desde abajo
                if (i >= rows - 3) {
                    for (int k = 0; k < 5; k++) {
                        float x = -4.0F + k * 2.0F, h = rh * (0.5F + 0.5F * Mth.abs(Mth.sin(t * 0.3F + k * 1.3F + i)));
                        bx(m, vc, x - 0.7F, rh - h, z0, x + 0.7F, rh, z1, a(lerpRgb(b2, g, pulse(t, 0.2F, k)), 0.8F), l);
                    }
                }
                if (last) for (int k = 0; k < 5; k++) {
                    float u = frac(t * 0.04F + k * 0.2F);
                    cube(m, vc, -4.0F + k * 2.0F + Mth.sin(t * 0.2F + k) * 0.4F, rh + u * 4.0F, 0.4F, 0.4F * (1 - u) + 0.05F, a(g, 1 - u), l);
                }
            }
            case 8 -> { // copos que giran
                for (int k = 0; k < 2; k++) {
                    float x = ((i * 23 + k * 41) % 9) - 4.0F;
                    m.pushPose();
                    m.translate(x, rh * 0.5F, z1);
                    m.mulPose(Axis.ZP.rotationDegrees(t * 2.0F + i * 30));
                    bx(m, vc, -0.8F, -0.1F, 0, 0.8F, 0.1F, 0.05F, a(g, 0.9F), l);
                    bx(m, vc, -0.1F, -0.8F, 0, 0.1F, 0.8F, 0.05F, a(g, 0.9F), l);
                    m.popPose();
                }
            }
            case 9 -> { // rayas que se mueven
                if ((i + (int) (t * 0.1F)) % 2 == 0) bx(m, vc, -5, 0, z0, 5, rh, z1, a(g, s.x == 1 ? 0.75F : 0.45F), l);
            }
            case 10 -> { // monedas
                if (i % 2 == 1) for (int k = 0; k < 2; k++) {
                    float x = k == 0 ? -2.2F : 2.2F;
                    V24Models.spinCoin(m, vc, x + (i % 4 == 1 ? 0.6F : -0.6F), rh * 0.5F, z1 + 0.3F, 0.8F, t * 5 + i * 40 + k * 90, 0.95F, l);
                }
            }
            default -> { }
        }
    }

    // ====================================================== SOMBREROS Y ACCESORIOS
    public static boolean isHead(String id) { return get(id, 'Z') != null || get(id, 'A') != null; }

    public static void head(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        S s = get(id, 'Z');
        if (s == null) s = get(id, 'A');
        if (s == null) return;
        float t = c.t();
        int c1 = col(s.c1, t, 0), c2 = col(s.c2, t, 0.2F), c3 = col(s.c3, t, 0.4F);
        boolean shine = s.x >= 2;
        switch (s.tpl) {
            case 0 -> { // corona
                if (!glow) {
                    headBand(m, vc, -9.4F, -8.0F, 0.6F, o(c1), l);
                    for (int k = 0; k < 8; k++) {
                        float ang = k * (float) (Math.PI / 4), h = k % 2 == 0 ? 2.4F : 1.4F;
                        bx(m, vc, Mth.cos(ang) * 4.5F - 0.5F, -9.4F - h, Mth.sin(ang) * 4.5F - 0.5F, Mth.cos(ang) * 4.5F + 0.5F, -9.4F, Mth.sin(ang) * 4.5F + 0.5F, o(k % 2 == 0 ? c1 : c2), l);
                    }
                } else {
                    for (int k = 0; k < 4; k++) {
                        float ang = k * 1.571F;
                        cube(m, vc, Mth.cos(ang) * 4.7F, -8.7F, Mth.sin(ang) * 4.7F, 0.45F, a(c2, 0.95F), l);
                    }
                    if (s.x >= 1) for (int k = 0; k < 4; k++) {
                        float ang = k * 1.571F + 0.785F, h = Mth.abs(Mth.sin(t * 0.25F + k)) * 1.5F + 0.8F;
                        bx(m, vc, Mth.cos(ang) * 4.5F - 0.35F, -11.8F - h, Mth.sin(ang) * 4.5F - 0.35F, Mth.cos(ang) * 4.5F + 0.35F, -11.8F, Mth.sin(ang) * 4.5F + 0.35F, a(c3, 0.85F), l);
                    }
                    if (s.x >= 3) {
                        m.pushPose();
                        m.translate(0.0F, -13.5F + Mth.sin(t * 0.1F) * 0.4F, 0.0F);
                        ring(m, vc, 4.0F, 5.0F, a(c3, 0.9F), l);
                        m.popPose();
                    }
                }
            }
            case 1 -> { // chistera / sombrero de ala
                if (!glow) {
                    boolean tall = s.x == 0 || s.x == 3;
                    bx(m, vc, -6.5F, -8.9F, -6.5F, 6.5F, -8.2F, 6.5F, o(c1), l);
                    bx(m, vc, -4.2F, tall ? -15.0F : -12.0F, -4.2F, 4.2F, -8.9F, 4.2F, o(c1), l);
                    bx(m, vc, -4.3F, -10.2F, -4.3F, 4.3F, -8.9F, 4.3F, o(c2), l);
                    if (s.x == 2) {
                        bx(m, vc, -1.2F, -11.6F, -4.35F, 1.2F, -10.4F, -4.3F, o(c2), l);
                        bx(m, vc, -0.8F, -11.2F, -4.4F, -0.3F, -10.8F, -4.35F, o(0x141418), l);
                        bx(m, vc, 0.3F, -11.2F, -4.4F, 0.8F, -10.8F, -4.35F, o(0x141418), l);
                    }
                } else if (shine || s.x == 1) {
                    for (int k = 0; k < 5; k++) {
                        float ang = t * 0.06F + k * 1.257F;
                        star(m, vc, Mth.cos(ang) * 5.6F, -13.0F + Mth.sin(t * 0.12F + k) * 1.2F, Mth.sin(ang) * 5.6F, 0.5F, a(col(s.c3, t, k * 0.2F), 0.95F), l);
                    }
                }
            }
            case 2 -> { // cono de mago
                if (!glow) {
                    bx(m, vc, -6.5F, -8.9F, -6.5F, 6.5F, -8.2F, 6.5F, o(c1), l);
                    bx(m, vc, -4.2F, -11.0F, -4.2F, 4.2F, -8.9F, 4.2F, o(c1), l);
                    bx(m, vc, -3.0F, -13.0F, -2.6F, 3.0F, -11.0F, 3.4F, o(c1), l);
                    bx(m, vc, -1.8F, -15.0F, -0.8F, 1.8F, -13.0F, 2.8F, o(c1), l);
                    bx(m, vc, -0.8F, -16.6F, 1.2F, 0.8F, -15.0F, 3.2F, o(c1), l);
                    bx(m, vc, -4.3F, -9.6F, -4.3F, 4.3F, -8.9F, 4.3F, o(c2), l);
                } else {
                    star(m, vc, 0.0F, -12.0F, -3.2F, 0.8F, a(c2, 0.95F), l);
                    for (int k = 0; k < 5; k++) {
                        float ang = t * 0.06F + k * 1.257F;
                        cube(m, vc, Mth.cos(ang) * 5.5F, -12.0F + Mth.sin(t * 0.12F + k) * 1.2F, Mth.sin(ang) * 5.5F, 0.35F, a(col(s.c3, t, k * 0.2F), 0.95F), l);
                    }
                }
            }
            case 3 -> { // cuernos
                if (!glow) for (int sd = -1; sd <= 1; sd += 2) {
                    beam3(m, vc, sd * 3.0F, -8.2F, -1.0F, sd * 4.6F, -10.6F, -0.4F, 0.9F, o(c1), l);
                    beam3(m, vc, sd * 4.6F, -10.6F, -0.4F, sd * 5.4F, -12.8F, 0.6F, 0.65F, o(c2), l);
                    if (s.x == 1) beam3(m, vc, sd * 4.8F, -11.2F, -0.2F, sd * 6.6F, -11.8F, -0.6F, 0.45F, o(c2), l);
                }
                else for (int sd = -1; sd <= 1; sd += 2) {
                    cube(m, vc, sd * 5.4F, -13.2F, 0.6F, 0.45F, a(c3, 0.5F + 0.5F * pulse(t, 0.2F, sd)), l);
                    float u = frac(t * 0.03F + (sd + 1) * 0.25F);
                    cube(m, vc, sd * 5.4F, -13.6F - u * 3.0F, 0.6F, 0.3F * (1 - u) + 0.05F, a(c3, 1 - u), l);
                }
            }
            case 4 -> { // orejas
                if (glow) return;
                boolean bunny = s.x == 1, frog = s.c3 == 0x1A1418 && s.c2 == 0xFFFFFF && s.tpl == 4 && s.cat == 'Z';
                for (int sd = -1; sd <= 1; sd += 2) {
                    if (frog) {
                        bx(m, vc, sd * 2.6F - 1.4F, -10.4F, -3.2F, sd * 2.6F + 1.4F, -7.8F, -0.6F, o(c1), l);
                        bx(m, vc, sd * 2.6F - 0.9F, -9.9F, -3.3F, sd * 2.6F + 0.9F, -8.3F, -3.2F, o(c2), l);
                        bx(m, vc, sd * 2.6F - 0.4F, -9.4F, -3.35F, sd * 2.6F + 0.4F, -8.6F, -3.3F, o(c3), l);
                    } else if (bunny) {
                        m.pushPose();
                        m.translate(sd * 2.0F, -8.0F, 0.0F);
                        m.mulPose(Axis.ZP.rotationDegrees(sd * (8.0F + Mth.sin(t * 0.1F) * 4.0F)));
                        bx(m, vc, -0.9F, -7.0F, -0.4F, 0.9F, 0.0F, 0.4F, o(c1), l);
                        bx(m, vc, -0.5F, -6.4F, -0.45F, 0.5F, -0.6F, -0.4F, o(c2), l);
                        m.popPose();
                    } else {
                        bx(m, vc, sd * 2.6F - 1.4F, -9.6F, -0.6F, sd * 2.6F + 1.4F, -7.8F, 0.6F, o(c1), l);
                        bx(m, vc, sd * 2.6F - 0.8F, -11.0F, -0.4F, sd * 2.6F + 0.8F, -9.6F, 0.4F, o(c1), l);
                        bx(m, vc, sd * 2.6F - 0.6F, -10.2F, -0.65F, sd * 2.6F + 0.6F, -8.2F, -0.6F, o(c2), l);
                    }
                }
                if (frog) headBand(m, vc, -8.6F, -7.6F, 0.4F, o(c1), l);
            }
            case 5 -> { // halo
                if (!glow) return;
                int n = s.x >= 2 ? 3 : 1;
                for (int k = 0; k < n; k++) {
                    m.pushPose();
                    m.translate(0.0F, -11.5F - k * 1.4F + Mth.sin(t * 0.1F + k) * 0.4F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * (2.0F + k)));
                    if (k > 0) m.mulPose(Axis.XP.rotationDegrees(k == 1 ? 25.0F : -25.0F));
                    ring(m, vc, 3.0F + k * 0.6F, 3.9F + k * 0.6F, a(col(s.c1, t, k * 0.3F), 0.95F), l);
                    m.popPose();
                }
                if (s.x == 1) for (int k = 0; k < 6; k++) {
                    float ang = t * 0.05F + k * 1.047F, u = frac(t * 0.04F + k / 6.0F);
                    cube(m, vc, Mth.cos(ang) * 3.4F, -11.5F - u * 3.0F, Mth.sin(ang) * 3.4F, 0.3F * (1 - u) + 0.05F, a(c2, 1 - u), l);
                }
            }
            case 6 -> { // lentes / visor
                if (s.cat == 'Z') { // casco de astronauta
                    if (!glow) {
                        bx(m, vc, -5.0F, -9.0F, -5.0F, 5.0F, 0.5F, 5.0F, o(c1), l);
                        bx(m, vc, -2.0F, -10.4F, 1.0F, -0.8F, -9.0F, 2.2F, o(c3), l);
                        // visor oscuro: deja ver que es un casco y no un cubo blanco
                        bx(m, vc, -3.8F, -6.6F, -5.2F, 3.8F, -1.6F, -5.0F, o(0x16243A), l);
                        bx(m, vc, -4.2F, -7.0F, -5.15F, 4.2F, -6.6F, -5.0F, o(c3), l);
                        bx(m, vc, -4.2F, -1.6F, -5.15F, 4.2F, -1.2F, -5.0F, o(c3), l);
                    } else {
                        bx(m, vc, -3.6F, -6.4F, -5.3F, 3.6F, -1.8F, -5.25F, a(c2, 0.35F + 0.25F * pulse(t, 0.1F, 0)), l);
                        bx(m, vc, -2.8F, -5.8F, -5.35F, -1.6F, -4.6F, -5.3F, a(0xFFFFFF, 0.8F), l);
                    }
                } else if (s.x == 2) {
                    if (!glow) headBand(m, vc, -5.2F, -3.6F, 0.4F, o(c1), l);
                    else {
                        bx(m, vc, -4.3F, -5.0F, -4.55F, 4.3F, -3.8F, -4.45F, a(lerpRgb(c2, c3, pulse(t, 0.1F, 0)), 0.9F), l);
                        float x = Mth.sin(t * 0.15F) * 3.4F;
                        bx(m, vc, x - 0.5F, -5.1F, -4.6F, x + 0.5F, -3.7F, -4.5F, a(0xFFFFFF, 1.0F), l);
                    }
                } else if (s.x == 1) {
                    if (glow) return;
                    for (int sd = -1; sd <= 1; sd += 2) {
                        float cx = sd * 2.1F;
                        bx(m, vc, cx - 1.9F, -5.8F, -4.6F, cx + 1.9F, -5.3F, -4.4F, o(c1), l);
                        bx(m, vc, cx - 1.9F, -2.9F, -4.6F, cx + 1.9F, -2.4F, -4.4F, o(c1), l);
                        bx(m, vc, cx - 1.9F, -5.8F, -4.6F, cx - 1.5F, -2.4F, -4.4F, o(c1), l);
                        bx(m, vc, cx + 1.5F, -5.8F, -4.6F, cx + 1.9F, -2.4F, -4.4F, o(c1), l);
                        bx(m, vc, cx - 1.5F, -5.3F, -4.5F, cx + 1.5F, -2.9F, -4.45F, a(c2, 0.5F), l);
                    }
                    bx(m, vc, -4.3F, -5.0F, -4.4F, -4.1F, -4.6F, 0.0F, o(c1), l);
                    bx(m, vc, 4.1F, -5.0F, -4.4F, 4.3F, -4.6F, 0.0F, o(c1), l);
                } else {
                    if (glow) return;
                    bx(m, vc, -4.4F, -5.2F, -4.6F, 4.4F, -3.4F, -4.4F, o(c1), l);
                    bx(m, vc, -3.8F, -5.0F, -4.65F, -0.5F, -3.6F, -4.6F, o(c2), l);
                    bx(m, vc, 0.5F, -5.0F, -4.65F, 3.8F, -3.6F, -4.6F, o(c2), l);
                    bx(m, vc, -4.4F, -5.0F, -4.4F, -4.2F, -4.6F, 0.0F, o(c1), l);
                    bx(m, vc, 4.2F, -5.0F, -4.4F, 4.4F, -4.6F, 0.0F, o(c1), l);
                }
            }
            case 7 -> { // máscara
                if (!glow) {
                    if (s.x == 0) {
                        bx(m, vc, -4.5F, -4.0F, -4.6F, 4.5F, -0.2F, 4.6F, o(c1), l);
                        bx(m, vc, 3.0F, -3.4F, 4.6F, 3.6F, -1.0F, 6.0F, o(c1), l);
                    } else {
                        bx(m, vc, -4.4F, -7.8F, -4.7F, 4.4F, -0.2F, -4.4F, o(c1), l);
                        bx(m, vc, -1.0F, -4.0F, -5.6F, 1.0F, -1.6F, -4.7F, o(c1), l);
                        for (int sd = -1; sd <= 1; sd += 2) {
                            bx(m, vc, sd * 2.6F - 1.0F, -9.6F, -4.6F, sd * 2.6F + 1.0F, -7.8F, -4.2F, o(c1), l);
                            bx(m, vc, sd * 2.0F - 0.9F, -5.6F, -4.75F, sd * 2.0F + 0.9F, -4.8F, -4.7F, o(c2), l);
                        }
                    }
                } else if (s.x >= 1) {
                    for (int sd = -1; sd <= 1; sd += 2)
                        bx(m, vc, sd * 2.0F - 0.6F, -5.4F, -4.8F, sd * 2.0F + 0.6F, -4.9F, -4.75F, a(c3, 0.6F + 0.4F * pulse(t, 0.2F, sd)), l);
                } else bx(m, vc, -4.6F, -6.2F, -4.62F, 4.6F, -5.6F, 4.62F, a(c3, 0.9F), l);
            }
            case 8 -> { // gorro con pompón
                if (glow) return;
                headBand(m, vc, -9.0F, -6.0F, 0.6F, o(c1), l);
                bx(m, vc, -4.6F, -9.4F, -4.6F, 4.6F, -8.6F, 4.6F, o(c1), l);
                headBand(m, vc, -6.4F, -5.4F, 0.8F, o(c3), l);
                float b = Mth.sin(t * 0.15F) * 0.3F;
                bx(m, vc, -1.2F, -11.4F + b, -1.2F, 1.2F, -9.2F + b, 1.2F, o(c2), l);
            }
            case 9 -> { // casco con cuernos (vikingo / samurái / dragón / trueno)
                if (!glow) {
                    headBand(m, vc, -9.0F, -5.6F, 0.6F, o(c1), l);
                    bx(m, vc, -4.6F, -9.4F, -4.6F, 4.6F, -8.6F, 4.6F, o(c1), l);
                    bx(m, vc, -0.4F, -9.6F, -4.8F, 0.4F, -4.0F, -4.5F, o(c3), l);
                    for (int sd = -1; sd <= 1; sd += 2) {
                        if (s.x == 3) {
                            for (int k = 0; k < 3; k++) bx(m, vc, sd * (4.8F + k * 0.6F), -8.6F - k * 1.0F, -0.8F + k * 0.6F, sd * (5.6F + k * 0.6F), -6.4F - k * 1.0F, 1.4F + k * 0.6F, o(c2), l);
                        } else {
                            beam3(m, vc, sd * 4.6F, -7.6F, 0.0F, sd * 6.8F, -9.6F, 0.0F, 0.9F, o(c2), l);
                            beam3(m, vc, sd * 6.8F, -9.6F, 0.0F, sd * 7.2F, -12.6F, s.x == 2 ? 1.6F : 0.0F, 0.6F, o(c2), l);
                        }
                    }
                } else if (s.x >= 1) {
                    for (int k = 0; k < 4; k++) {
                        int seed = (int) (t / 3.0F) + k * 11;
                        if (rnd(seed) > 0.5F) cube(m, vc, (rnd(seed * 3) - 0.5F) * 10.0F, -10.0F - rnd(seed * 5) * 3.0F, (rnd(seed * 7) - 0.5F) * 10.0F, 0.3F, a(c3, 0.9F), l);
                    }
                }
            }
            case 10 -> { // gemas / monedas / planetas en órbita
                if (!glow) return;
                for (int k = 0; k < 6; k++) {
                    float ang = t * 0.05F + k * 1.047F;
                    float x = Mth.cos(ang) * 6.0F, z = Mth.sin(ang) * 6.0F, y = -11.5F + Mth.sin(t * 0.1F + k) * 0.6F;
                    if (s.x == 1) V24Models.spinCoin(m, vc, x, y, z, 0.9F, t * 6 + k * 30, 0.95F, l);
                    else {
                        int cc = col(k % 3 == 0 ? s.c1 : k % 3 == 1 ? s.c2 : s.c3, t, k * 0.15F);
                        if (s.x == 2) cube(m, vc, x, y, z, 0.9F, a(cc, 0.95F), l);
                        else {
                            m.pushPose();
                            m.translate(x, y, z);
                            m.mulPose(Axis.YP.rotationDegrees(t * 4.0F + k * 40));
                            crystal(m, vc, 0.6F, 1.0F, a(cc, 0.95F), l);
                            m.popPose();
                        }
                    }
                }
                if (s.x == 2) {
                    m.pushPose();
                    m.translate(0.0F, -11.5F, 0.0F);
                    ring(m, vc, 5.6F, 6.0F, a(col(RB, t, 0), 0.5F), l);
                    m.popPose();
                }
            }
            case 11 -> { // audífonos
                if (!glow) {
                    for (int sd = -1; sd <= 1; sd += 2) {
                        bx(m, vc, sd * 4.1F - (sd > 0 ? 0 : 1.2F), -5.6F, -1.8F, sd * 4.1F + (sd > 0 ? 1.2F : 0), -2.2F, 1.8F, o(c1), l);
                        bx(m, vc, sd * 4.5F - 0.4F, -9.0F, -0.5F, sd * 4.5F + 0.4F, -5.6F, 0.5F, o(c2), l);
                    }
                    bx(m, vc, -4.5F, -9.4F, -0.5F, 4.5F, -8.6F, 0.5F, o(c2), l);
                } else {
                    for (int sd = -1; sd <= 1; sd += 2) bx(m, vc, sd * 5.35F - 0.06F, -4.8F, -1.0F, sd * 5.35F + 0.06F, -3.0F, 1.0F, a(c3, 0.6F + 0.4F * pulse(t, 0.3F, sd)), l);
                    for (int k = 0; k < 3; k++) {
                        float u = frac(t * 0.02F + k / 3.0F);
                        int sd = k % 2 == 0 ? 1 : -1;
                        cube(m, vc, sd * (6.0F + u * 2.0F), -5.0F - u * 5.0F, 0.0F, 0.35F, a(c3, 1 - u), l);
                    }
                }
            }
            case 12 -> { // corona de flores
                if (glow) return;
                headBand(m, vc, -8.8F, -8.0F, 0.5F, o(0x3A8A2A), l);
                for (int k = 0; k < 10; k++) {
                    float ang = k * 0.628F;
                    int cc = k % 3 == 0 ? c1 : k % 3 == 1 ? c2 : 0xFFFFFF;
                    cube(m, vc, Mth.cos(ang) * 4.8F, -8.8F, Mth.sin(ang) * 4.8F, 0.65F, o(cc), l);
                    cube(m, vc, Mth.cos(ang) * 4.8F, -8.8F, Mth.sin(ang) * 4.8F, 0.3F, o(0xFFE04A), l);
                }
            }
            case 13 -> { // gorra / champiñón
                if (glow) return;
                if (s.x == 1) {
                    bx(m, vc, -6.0F, -11.0F, -6.0F, 6.0F, -8.4F, 6.0F, o(c1), l);
                    bx(m, vc, -4.0F, -12.2F, -4.0F, 4.0F, -11.0F, 4.0F, o(c1), l);
                    float[][] dots = {{-3, -11.2F, -6.05F}, {2.5F, -10.0F, -6.05F}, {-4.5F, -12.25F, 0}, {1.5F, -12.25F, 2}};
                    for (float[] d : dots) bx(m, vc, d[0] - 0.8F, d[1] - 0.6F, d[2] - 0.05F, d[0] + 0.8F, d[1] + 0.6F, d[2] + 0.05F, o(c2), l);
                    bx(m, vc, -4.6F, -8.6F, -4.6F, 4.6F, -8.0F, 4.6F, o(c3), l);
                } else {
                    headBand(m, vc, -9.0F, -6.6F, 0.6F, o(c1), l);
                    bx(m, vc, -4.6F, -9.4F, -4.6F, 4.6F, -8.6F, 4.6F, o(c1), l);
                    bx(m, vc, -4.4F, -7.2F, -8.2F, 4.4F, -6.6F, -4.4F, o(c3), l);
                    bx(m, vc, -1.0F, -8.4F, -4.75F, 1.0F, -7.4F, -4.7F, o(c2), l);
                }
            }
            default -> { }
        }
    }

    // ================================================================= HECHIZOS
    public static boolean isHandSpell(String id) { S s = get(id, 'S'); return s != null && (s.tpl == 9 || s.x == 1); }

    public static void handSpell(String id, PoseStack m, VertexConsumer vc, int l, Ctx c, int side) {
        S s = get(id, 'S');
        if (s == null) return;
        float t = c.t();
        int c1 = col(s.c1, t, 0), c2 = col(s.c2, t, 0.3F);
        m.pushPose();
        cube(m, vc, 0, 0, 0, 0.8F + 0.15F * Mth.sin(t * 0.5F + side), a(light(c2, 0.4F), 0.95F), l);
        cube(m, vc, 0, 0, 0, 1.4F + 0.2F * Mth.sin(t * 0.3F), a(c1, 0.4F), l);
        for (int k = 0; k < 3; k++) {
            float ang = t * 0.15F * side + k * 2.094F;
            cube(m, vc, Mth.cos(ang) * 2.2F, Mth.sin(t * 0.2F + k) * 0.6F, Mth.sin(ang) * 2.2F, 0.3F, a(c2, 0.95F), l);
        }
        m.popPose();
    }

    public static boolean isSpell(String id) { return get(id, 'S') != null; }

    /** Origen = raíz del modelo, y=24 en los pies. */
    public static void spell(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        S s = get(id, 'S');
        if (s == null) return;
        float t = c.t();
        int c1 = col(s.c1, t, 0), c2 = col(s.c2, t, 0.2F), c3 = col(s.c3, t, 0.4F);
        if (s.tpl == 5) {
            boolean rb = s.c1 == RB;
            ExtraModels.serpentDragon(m, vc, glow, l, t, 13.0F, 8.0F, 4.0F, 0.05F,
                rb ? 0xF4F0FF : dark(c1, 0.9F), rb ? 0xDCD4F0 : dark(c1, 0.6F), c2, 0xF4E6C8, c3, rb ? col(RB, t, 0.5F) : c2, 1.0F);
            return;
        }
        if (!glow) return;
        switch (s.tpl) {
            case 0 -> { // órbita de partículas / notas / destellos
                for (int k = 0; k < 10; k++) {
                    float ang = t * 0.05F + k * 0.628F;
                    float y = 10.0F + Mth.sin(t * 0.1F + k * 0.9F) * 4.0F;
                    int cc = k % 3 == 0 ? c1 : k % 3 == 1 ? c2 : c3;
                    if (s.fx == 8) { // notas
                        float x = Mth.cos(ang) * 10.0F, z = Mth.sin(ang) * 10.0F;
                        bx(m, vc, x - 0.15F, y - 1.8F, z - 0.15F, x + 0.15F, y, z + 0.15F, a(cc, 0.95F), l);
                        cube(m, vc, x - 0.5F, y, z, 0.5F, a(cc, 0.95F), l);
                    } else star(m, vc, Mth.cos(ang) * 10.0F, y, Mth.sin(ang) * 10.0F, 0.6F * (0.5F + 0.5F * pulse(t, 0.3F, k)), a(cc, 0.95F), l);
                }
            }
            case 1 -> { // espiral que sube (burbujas, hojas, corazones, veneno)
                for (int k = 0; k < 16; k++) {
                    float u = frac(t * 0.01F + k / 16.0F);
                    float ang = u * 10.0F + k;
                    float r = 6.0F + u * 6.0F, x = Mth.cos(ang) * r, z = Mth.sin(ang) * r, y = 24.0F - u * 32.0F;
                    int cc = a(lerpRgb(c1, c2, rnd(k)), 0.9F * (1 - u * 0.7F));
                    if (s.fx == 7) heart(m, vc, x, y, z, 0.7F, cc, l);
                    else if (s.fx == 9 && s.c1 == 0x5AC83A) bx(m, vc, x - 0.6F, y - 0.15F, z - 0.6F, x + 0.6F, y + 0.15F, z + 0.6F, cc, l);
                    else cube(m, vc, x, y, z, 0.4F + 0.2F * rnd(k * 3), cc, l);
                }
            }
            case 2 -> { // runa sobre la cabeza
                m.pushPose();
                m.translate(0.0F, -12.0F + Mth.sin(t * 0.08F) * 0.6F, 0.0F);
                m.mulPose(Axis.YP.rotationDegrees(t * 2.5F));
                V24Models.rune(m, vc, 5.0F, a(c1, 0.9F), l);
                m.mulPose(Axis.YP.rotationDegrees(45.0F));
                V24Models.rune(m, vc, 3.4F, a(c2, 0.9F), l);
                m.popPose();
                for (int k = 0; k < (s.x == 1 ? 10 : 5); k++) {
                    float u = frac(t * 0.012F + k / (s.x == 1 ? 10.0F : 5.0F));
                    float ang = k * 2.4F;
                    star(m, vc, Mth.cos(ang) * 6.0F, -12.0F + u * 30.0F, Mth.sin(ang) * 6.0F, 0.5F * (1 - u) + 0.1F, a(col(s.c3, t, k * 0.1F), 1 - u * 0.8F), l);
                }
            }
            case 3 -> { // anillo de fuego en el suelo
                for (int k = 0; k < 14; k++) {
                    float ang = k * 0.449F + t * 0.02F;
                    float h = 1.5F + 2.2F * Mth.abs(Mth.sin(t * 0.25F + k * 1.3F));
                    float x = Mth.cos(ang) * 8.5F, z = Mth.sin(ang) * 8.5F;
                    bx(m, vc, x - 0.6F, 24.0F - h, z - 0.6F, x + 0.6F, 24.0F, z + 0.6F, a(c1, 0.75F), l);
                    bx(m, vc, x - 0.3F, 24.0F - h * 0.6F, z - 0.3F, x + 0.3F, 24.0F, z + 0.3F, a(c3, 0.95F), l);
                }
            }
            case 4 -> { // cristales en órbita
                for (int k = 0; k < 6; k++) {
                    float ang = t * 0.04F + k * 1.047F;
                    m.pushPose();
                    m.translate(Mth.cos(ang) * 10.0F, 10.0F + Mth.sin(t * 0.1F + k) * 2.5F, Mth.sin(ang) * 10.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 4.0F + k * 30));
                    crystal(m, vc, 0.9F, 1.8F, a(lerpRgb(c1, c2, pulse(t, 0.15F, k)), 0.9F), l);
                    m.popPose();
                }
            }
            case 6 -> { // rayos / lluvia de oro desde arriba
                int seed = (int) (t / 4.0F);
                for (int k = 0; k < 3; k++) {
                    if (rnd(seed * 3 + k) < 0.4F) continue;
                    float ang = rnd(seed * 7 + k) * 6.28F, r = 6.0F + rnd(seed * 11 + k) * 6.0F;
                    float x = Mth.cos(ang) * r, z = Mth.sin(ang) * r;
                    float x2 = x + (rnd(seed * 13 + k) - 0.5F) * 3.0F, z2 = z + (rnd(seed * 17 + k) - 0.5F) * 3.0F;
                    beam3(m, vc, x, -24.0F, z, x2, 4.0F, z2, 0.35F, a(c1, 0.9F), l);
                    beam3(m, vc, x2, 4.0F, z2, x, 24.0F, z, 0.35F, a(c1, 0.9F), l);
                    m.pushPose();
                    m.translate(x, 23.8F, z);
                    ring(m, vc, 0.5F, 2.0F, a(c2, 0.7F), l);
                    m.popPose();
                }
                if (s.x == 1) for (int k = 0; k < 8; k++) {
                    float u = frac(t * 0.015F + k / 8.0F), ang = k * 0.785F;
                    V24Models.spinCoin(m, vc, Mth.cos(ang) * 9.0F, -10.0F + u * 34.0F, Mth.sin(ang) * 9.0F, 0.8F, t * 7 + k * 40, 1 - u * 0.5F, l);
                }
            }
            case 7 -> { // espadas en órbita
                for (int k = 0; k < 5; k++) {
                    float ang = t * 0.05F + k * 1.257F;
                    m.pushPose();
                    m.translate(Mth.cos(ang) * 9.0F, 8.0F + Mth.sin(t * 0.1F + k) * 1.5F, Mth.sin(ang) * 9.0F);
                    m.mulPose(Axis.YP.rotation(-ang));
                    m.mulPose(Axis.ZP.rotationDegrees(180.0F));
                    sword(m, vc, 6.0F, a(lerpRgb(c1, c2, pulse(t, 0.2F, k)), 0.9F), a(c3, 0.95F), l);
                    m.popPose();
                }
            }
            case 8 -> { // doble hélice
                for (int k = 0; k < 24; k++) {
                    float u = k / 24.0F, ang = t * 0.08F + u * 12.0F;
                    for (int h = 0; h < 2; h++) {
                        float aa = ang + h * 3.1416F;
                        cube(m, vc, Mth.cos(aa) * 8.0F, 24.0F - u * 30.0F, Mth.sin(aa) * 8.0F, 0.4F, a(h == 0 ? c1 : c2, 0.85F), l);
                    }
                }
            }
            case 9 -> { // orbe en las manos + chispas alrededor
                for (int k = 0; k < 6; k++) {
                    float u = frac(t * 0.015F + k / 6.0F), ang = k * 1.047F + t * 0.03F;
                    cube(m, vc, Mth.cos(ang) * 7.0F, 14.0F - u * 12.0F, Mth.sin(ang) * 7.0F, 0.3F * (1 - u) + 0.05F, a(c3, 1 - u), l);
                }
            }
            default -> { }
        }
    }

    // ==================================================================== AURAS
    public static boolean isAura(String id) { return get(id, 'U') != null; }

    public static void aura(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        S s = get(id, 'U');
        if (s == null || !glow) return;
        float t = c.t();
        int c1 = col(s.c1, t, 0), c2 = col(s.c2, t, 0.2F), c3 = col(s.c3, t, 0.4F);
        switch (s.tpl) {
            case 0 -> { // sube desde el suelo
                for (int k = 0; k < 14; k++) {
                    float u = frac(t * 0.01F + k / 14.0F), ang = k * 2.4F;
                    float r = 5.0F + (k % 3) * 2.0F;
                    cube(m, vc, Mth.cos(ang) * r, 24.0F - u * 30.0F, Mth.sin(ang) * r, 0.5F * (1 - u * 0.5F), a(lerpRgb(c1, c2, rnd(k)), 0.8F * (1 - u)), l);
                }
                m.pushPose();
                m.translate(0.0F, 23.8F, 0.0F);
                ring(m, vc, 6.0F, 7.0F, a(c1, 0.4F + 0.3F * pulse(t, 0.2F, 0)), l);
                m.popPose();
            }
            case 1 -> { // bichitos / notas que vuelan
                for (int k = 0; k < 14; k++) {
                    float x = Mth.sin(t * 0.02F + k * 1.7F) * 10.0F, z = Mth.cos(t * 0.025F + k * 2.3F) * 10.0F;
                    float y = 10.0F + Mth.sin(t * 0.03F + k) * 12.0F;
                    int cc = k % 3 == 0 ? c1 : k % 3 == 1 ? c2 : c3;
                    if (s.fx == 8) {
                        bx(m, vc, x - 0.12F, y - 1.6F, z - 0.12F, x + 0.12F, y, z + 0.12F, a(cc, 0.95F), l);
                        cube(m, vc, x - 0.45F, y, z, 0.45F, a(cc, 0.95F), l);
                    } else cube(m, vc, x, y, z, 0.28F, a(cc, 0.3F + 0.7F * pulse(t, 0.2F, k * 1.3F)), l);
                }
            }
            case 2 -> { // cae desde arriba (pétalos, hojas, lluvia)
                if (s.x == 1) {
                    bx(m, vc, -6.0F, -16.0F, -5.0F, 6.0F, -13.0F, 5.0F, a(c1, 0.75F), l);
                    bx(m, vc, -4.0F, -18.0F, -3.0F, 4.0F, -16.0F, 3.0F, a(c1, 0.75F), l);
                }
                for (int k = 0; k < 20; k++) {
                    float u = frac(t * (s.x == 1 ? 0.03F : 0.006F) + k / 20.0F), ang = k * 1.1F;
                    float r = s.x == 1 ? (k % 5) * 1.1F : 5.0F + (k % 4) * 2.5F;
                    float x = Mth.cos(ang) * r + (s.x == 1 ? 0 : Mth.sin(t * 0.05F + k) * 1.2F), z = Mth.sin(ang) * r, y = -13.0F + u * 37.0F;
                    if (s.x == 1) bx(m, vc, x - 0.1F, y, z - 0.1F, x + 0.1F, y + 1.2F, z + 0.1F, a(c2, 0.8F), l);
                    else {
                        m.pushPose();
                        m.translate(x, y, z);
                        m.mulPose(Axis.ZP.rotationDegrees(t * 3.0F + k * 40));
                        bx(m, vc, -0.5F, -0.1F, -0.35F, 0.5F, 0.1F, 0.35F, a(k % 2 == 0 ? c1 : c2, 0.9F), l);
                        m.popPose();
                    }
                }
            }
            case 3 -> { // pilares de fuego
                for (int k = 0; k < 6; k++) {
                    float ang = t * 0.02F + k * 1.047F, x = Mth.cos(ang) * 10.0F, z = Mth.sin(ang) * 10.0F;
                    float h = 8.0F + 5.0F * Mth.abs(Mth.sin(t * 0.2F + k * 1.7F));
                    bx(m, vc, x - 0.9F, 24.0F - h, z - 0.9F, x + 0.9F, 24.0F, z + 0.9F, a(c1, 0.6F), l);
                    bx(m, vc, x - 0.45F, 24.0F - h * 0.7F, z - 0.45F, x + 0.45F, 24.0F, z + 0.45F, a(c3, 0.9F), l);
                    float u = frac(t * 0.04F + k / 6.0F);
                    cube(m, vc, x, 24.0F - h - u * 4.0F, z, 0.4F * (1 - u) + 0.05F, a(c2, 1 - u), l);
                }
            }
            case 4 -> { // halo con plumas / rayos de luz
                m.pushPose();
                m.translate(0.0F, -12.0F + Mth.sin(t * 0.08F) * 0.5F, 0.0F);
                m.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
                ring(m, vc, 3.4F, 4.4F, a(c1, 0.95F), l);
                m.popPose();
                for (int k = 0; k < 8; k++) {
                    float ang = t * 0.03F + k * 0.785F;
                    float x = Mth.cos(ang) * 7.0F, z = Mth.sin(ang) * 7.0F;
                    if (s.x == 1) beam3(m, vc, x * 0.4F, -16.0F, z * 0.4F, x * 1.6F, 24.0F, z * 1.6F, 0.3F, a(col(s.c3, t, k * 0.12F), 0.25F + 0.25F * pulse(t, 0.2F, k)), l);
                    else {
                        float u = frac(t * 0.008F + k / 8.0F);
                        bx(m, vc, x - 0.4F, -6.0F + u * 30.0F, z - 0.1F, x + 0.4F, -4.2F + u * 30.0F, z + 0.1F, a(c2, 1 - u), l);
                    }
                }
            }
            case 5 -> { // hélice
                for (int k = 0; k < 28; k++) {
                    float u = k / 28.0F, ang = t * 0.06F + u * 14.0F;
                    for (int h = 0; h < 2; h++) {
                        float aa = ang + h * 3.1416F;
                        int cc = s.c1 == RB ? col(RB, t, u + h * 0.5F) : (h == 0 ? c1 : c3);
                        cube(m, vc, Mth.cos(aa) * 9.0F, 24.0F - u * 36.0F, Mth.sin(aa) * 9.0F, 0.35F, a(cc, 0.85F), l);
                    }
                }
                if (s.x == 1) for (int k = 0; k < 4; k++) {
                    float ang = t * 0.06F + k * 1.571F;
                    V24Models.spinCoin(m, vc, Mth.cos(ang) * 9.0F, 6.0F + Mth.sin(t * 0.05F + k) * 10.0F, Mth.sin(ang) * 9.0F, 0.8F, t * 6 + k * 40, 0.95F, l);
                }
            }
            case 6 -> { // anillo inclinado
                m.pushPose();
                m.translate(0.0F, 10.0F, 0.0F);
                m.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
                m.mulPose(Axis.XP.rotationDegrees(25.0F));
                ring(m, vc, 11.0F, 12.0F, a(c1, 0.75F), l);
                ring(m, vc, 12.4F, 12.8F, a(c2, 0.5F), l);
                for (int k = 0; k < 6; k++) {
                    float ang = t * 0.05F + k * 1.047F;
                    cube(m, vc, Mth.cos(ang) * 11.5F, 0.0F, Mth.sin(ang) * 11.5F, 0.6F, a(c3, 0.95F), l);
                }
                m.popPose();
            }
            case 7 -> { // ondas en el suelo
                for (int k = 0; k < 3; k++) {
                    float u = frac(t * 0.02F + k / 3.0F);
                    m.pushPose();
                    m.translate(0.0F, 23.8F, 0.0F);
                    ring(m, vc, 2.0F + u * 12.0F, 2.8F + u * 12.0F, a(k % 2 == 0 ? c1 : c2, 0.9F * (1 - u)), l);
                    m.popPose();
                }
                if (s.x == 2) {
                    int seed = (int) (t / 3.0F);
                    for (int k = 0; k < 2; k++) {
                        float ang = rnd(seed * 5 + k) * 6.28F;
                        beam3(m, vc, 0, 23.0F, 0, Mth.cos(ang) * 12.0F, 23.0F - rnd(seed + k) * 4.0F, Mth.sin(ang) * 12.0F, 0.25F, a(c2, 0.9F), l);
                    }
                }
            }
            case 8 -> { // cristales en órbita
                for (int k = 0; k < 8; k++) {
                    float ang = t * 0.03F + k * 0.785F;
                    m.pushPose();
                    m.translate(Mth.cos(ang) * 11.0F, 16.0F + Mth.sin(t * 0.08F + k) * 3.0F, Mth.sin(ang) * 11.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 3.0F + k * 30));
                    crystal(m, vc, 0.8F, 2.0F, a(lerpRgb(c1, c2, pulse(t, 0.12F, k)), 0.9F), l);
                    m.popPose();
                }
            }
            default -> { }
        }
    }

    // ================================================================= MASCOTAS
    public static boolean isPet(String id) { return get(id, 'M') != null; }

    public static void pet(String id, PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        S s = get(id, 'M');
        if (s == null) return;
        float t = c.t();
        int c1 = col(s.c1, t, 0), c2 = col(s.c2, t, 0.2F), c3 = col(s.c3, t, 0.4F);
        switch (s.tpl) {
            case 0 -> ExtraPets.babyDragon(m, vc, glow, l, t, c1, c2, s.c3 == RB ? 0x5AE6FF : 0x1A1418, c3, s.x == 2);
            case 1 -> { // slime
                float sq = 1.0F + 0.15F * Mth.sin(t * 0.25F);
                m.pushPose();
                m.scale(1.0F / sq, sq, 1.0F / sq);
                if (!glow) {
                    bx(m, vc, -1.2F, -1.2F, -1.2F, 1.2F, 1.2F, 1.2F, o(c2), l);
                    bx(m, vc, -0.9F, -0.6F, -1.3F, -0.3F, 0.0F, -1.2F, o(0x141418), l);
                    bx(m, vc, 0.3F, -0.6F, -1.3F, 0.9F, 0.0F, -1.2F, o(0x141418), l);
                } else {
                    bx(m, vc, -2.4F, -2.4F, -2.4F, 2.4F, 2.4F, 2.4F, a(c1, s.x == 1 ? 0.65F : 0.45F), l);
                    cube(m, vc, -1.4F, -1.6F, -2.45F, 0.3F, a(c3, 0.8F), l);
                }
                m.popPose();
            }
            case 2 -> { // espíritu de luz con anillo
                if (!glow) return;
                cube(m, vc, 0, 0, 0, 1.2F + 0.15F * Mth.sin(t * 0.3F), a(light(c1, 0.5F), 1.0F), l);
                cube(m, vc, 0, 0, 0, 2.2F, a(c1, 0.35F), l);
                for (int k = 0; k < (s.x == 2 ? 3 : 1); k++) {
                    m.pushPose();
                    m.mulPose(Axis.YP.rotationDegrees(t * (3.0F + k)));
                    m.mulPose(Axis.XP.rotationDegrees(60.0F * k + 20.0F));
                    ring(m, vc, 2.8F, 3.3F, a(col(s.c3, t, k * 0.3F), 0.9F), l);
                    m.popPose();
                }
                if (s.x == 1) {
                    int seed = (int) (t / 2.0F);
                    float ang = rnd(seed) * 6.28F;
                    beam3(m, vc, 0, 0, 0, Mth.cos(ang) * 4.0F, rnd(seed * 3) * 3.0F - 1.5F, Mth.sin(ang) * 4.0F, 0.15F, a(c3, 0.9F), l);
                }
                for (int k = 0; k < 4; k++) {
                    float u = frac(t * 0.04F + k / 4.0F);
                    cube(m, vc, Mth.sin(k * 2.1F) * 1.0F, 1.5F + u * 3.0F, Mth.cos(k * 2.1F) * 1.0F, 0.25F * (1 - u) + 0.05F, a(c2, 1 - u), l);
                }
            }
            case 3 -> { // pájaro
                float flap = Mth.sin(t * 0.5F) * 35.0F;
                if (!glow) {
                    bx(m, vc, -1.4F, -1.4F, -1.6F, 1.4F, 1.4F, 1.6F, o(c1), l);
                    bx(m, vc, -1.2F, -3.4F, -2.0F, 1.2F, -1.2F, 0.2F, o(c1), l);
                    if (s.x == 1) bx(m, vc, -1.0F, -0.8F, -1.65F, 1.0F, 1.2F, -1.6F, o(c2), l);
                    bx(m, vc, -0.4F, -2.4F, -2.8F, 0.4F, -1.8F, -2.0F, o(s.x == 1 ? c3 : c2), l);
                    bx(m, vc, -0.9F, -3.0F, -2.05F, -0.4F, -2.5F, -2.0F, o(0x141418), l);
                    bx(m, vc, 0.4F, -3.0F, -2.05F, 0.9F, -2.5F, -2.0F, o(0x141418), l);
                    for (int sd = -1; sd <= 1; sd += 2) bx(m, vc, sd * 0.6F - 0.25F, 1.4F, -0.4F, sd * 0.6F + 0.25F, 2.2F, 0.2F, o(s.x == 1 ? c3 : c2), l);
                }
                for (int sd = -1; sd <= 1; sd += 2) {
                    m.pushPose();
                    m.translate(sd * 1.4F, -0.6F, 0.0F);
                    m.mulPose(Axis.ZP.rotationDegrees(sd * flap));
                    if (!glow) bx(m, vc, sd > 0 ? 0 : -3.0F, -0.2F, -1.2F, sd > 0 ? 3.0F : 0, 0.3F, 1.2F, o(s.x == 1 ? c1 : c2), l);
                    else if (s.x == 2) bx(m, vc, sd > 0 ? 0.2F : -3.6F, -0.3F, -1.4F, sd > 0 ? 3.6F : -0.2F, 0.4F, 1.4F, a(c3, 0.5F), l);
                    m.popPose();
                }
                if (glow && s.x == 2) for (int k = 0; k < 4; k++) {
                    float u = frac(t * 0.05F + k / 4.0F);
                    cube(m, vc, Mth.sin(k * 2.3F) * 0.8F, 1.6F + u * 3.0F, 1.0F + u, 0.3F * (1 - u) + 0.05F, a(c2, 1 - u), l);
                }
            }
            case 4 -> { // gato / lobo de cuatro patas
                if (glow) {
                    if (s.x == 2) for (int sd = -1; sd <= 1; sd += 2)
                        bx(m, vc, sd * 1.1F - 0.4F, -2.8F, -4.65F, sd * 1.1F + 0.4F, -2.2F, -4.6F, a(c3, 0.6F + 0.4F * pulse(t, 0.2F, sd)), l);
                    return;
                }
                bx(m, vc, -1.5F, -1.0F, -2.2F, 1.5F, 1.4F, 2.4F, o(c1), l);
                bx(m, vc, -1.9F, -3.6F, -4.6F, 1.9F, -0.6F, -1.8F, o(c1), l);
                bx(m, vc, -1.0F, -1.8F, -5.4F, 1.0F, -0.6F, -4.6F, o(s.x == 1 ? c2 : c1), l);
                bx(m, vc, -0.3F, -1.8F, -5.5F, 0.3F, -1.3F, -5.4F, o(c3), l);
                for (int sd = -1; sd <= 1; sd += 2) {
                    bx(m, vc, sd * 1.1F - 0.5F, -4.6F, -3.4F, sd * 1.1F + 0.5F, -3.6F, -2.6F, o(c1), l);
                    if (s.x != 2) bx(m, vc, sd * 1.1F - 0.4F, -2.8F, -4.65F, sd * 1.1F + 0.4F, -2.2F, -4.6F, o(0x141418), l);
                }
                m.pushPose();
                m.translate(0.0F, -0.6F, 2.4F);
                m.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * 0.15F) * 25.0F));
                m.mulPose(Axis.XP.rotationDegrees(s.x == 1 ? 20.0F : 50.0F));
                bx(m, vc, -0.5F, -0.5F, 0.0F, 0.5F, 0.5F, 3.6F, o(c1), l);
                bx(m, vc, -0.45F, -0.45F, 3.0F, 0.45F, 0.45F, 3.8F, o(s.x == 0 ? c2 : c1), l);
                m.popPose();
                for (int sd = -1; sd <= 1; sd += 2) for (int f = -1; f <= 1; f += 2)
                    bx(m, vc, sd * 0.9F - 0.4F, 1.4F, f * 1.5F - 0.4F, sd * 0.9F + 0.4F, 2.6F, f * 1.5F + 0.4F, o(s.x == 1 ? c1 : c2), l);
            }
            case 5 -> { // fantasma
                float b = Mth.sin(t * 0.1F) * 0.4F;
                if (!glow) {
                    bx(m, vc, -2.0F, -2.6F + b, -2.0F, 2.0F, 1.4F + b, 2.0F, a(c1, 0.85F), l);
                    for (int k = -1; k <= 1; k++) bx(m, vc, k * 1.3F - 0.6F, 1.4F + b, -1.8F, k * 1.3F + 0.6F, 2.4F + b + 0.3F * Mth.sin(t * 0.3F + k), 1.8F, a(c1, 0.85F), l);
                    bx(m, vc, -1.3F, -1.6F + b, -2.05F, -0.5F, -0.6F + b, -2.0F, o(c3), l);
                    bx(m, vc, 0.5F, -1.6F + b, -2.05F, 1.3F, -0.6F + b, -2.0F, o(c3), l);
                } else bx(m, vc, -2.6F, -3.2F + b, -2.6F, 2.6F, 2.6F + b, 2.6F, a(c2, 0.2F + 0.1F * pulse(t, 0.2F, 0)), l);
            }
            case 6 -> { // robot con hélice
                if (!glow) {
                    bx(m, vc, -1.8F, -1.8F, -1.6F, 1.8F, 1.6F, 1.6F, o(c1), l);
                    bx(m, vc, -0.2F, -3.0F, -0.2F, 0.2F, -1.8F, 0.2F, o(c3), l);
                    m.pushPose();
                    m.translate(0.0F, -3.0F, 0.0F);
                    m.mulPose(Axis.YP.rotationDegrees(t * 30.0F));
                    bx(m, vc, -2.6F, -0.15F, -0.3F, 2.6F, 0.15F, 0.3F, o(c3), l);
                    m.popPose();
                    for (int sd = -1; sd <= 1; sd += 2) bx(m, vc, sd * 2.2F - 0.4F, -0.4F, -0.4F, sd * 2.2F + 0.4F, 1.0F, 0.4F, o(c3), l);
                } else {
                    for (int sd = -1; sd <= 1; sd += 2) bx(m, vc, sd * 0.9F - 0.45F, -0.9F, -1.65F, sd * 0.9F + 0.45F, -0.1F, -1.6F, a(c2, 0.9F), l);
                    bx(m, vc, -1.0F, 0.6F, -1.65F, 1.0F, 0.9F, -1.6F, a(c2, 0.5F + 0.5F * pulse(t, 0.4F, 0)), l);
                }
            }
            case 7 -> { // cristal que gira
                m.pushPose();
                m.mulPose(Axis.YP.rotationDegrees(t * 3.0F));
                if (!glow) crystal(m, vc, 1.4F, 2.6F, o(c1), l);
                else {
                    crystal(m, vc, 1.8F, 3.2F, a(c2, 0.35F), l);
                    for (int k = 0; k < 3; k++) {
                        float ang = t * 0.1F + k * 2.094F;
                        cube(m, vc, Mth.cos(ang) * 3.0F, Mth.sin(t * 0.15F + k) * 1.0F, Mth.sin(ang) * 3.0F, 0.3F, a(c3, 0.95F), l);
                    }
                }
                m.popPose();
            }
            case 8 -> { // medusa
                if (!glow) {
                    bx(m, vc, -2.0F, -2.0F, -2.0F, 2.0F, 0.0F, 2.0F, a(c1, 0.8F), l);
                    bx(m, vc, -1.4F, -2.8F, -1.4F, 1.4F, -2.0F, 1.4F, a(c1, 0.8F), l);
                } else {
                    for (int k = 0; k < 6; k++) {
                        float ang = k * 1.047F, x = Mth.cos(ang) * 1.3F, z = Mth.sin(ang) * 1.3F;
                        float sw = Mth.sin(t * 0.2F + k) * 0.5F;
                        beam3(m, vc, x, 0.0F, z, x + sw, 3.4F + (k % 2), z + sw, 0.18F, a(c2, 0.85F), l);
                    }
                    cube(m, vc, 0.0F, -1.0F, 0.0F, 1.0F, a(c3, 0.6F + 0.3F * pulse(t, 0.2F, 0)), l);
                    if (s.x == 1) for (int k = 0; k < 3; k++) star(m, vc, Mth.sin(k * 2.1F) * 1.4F, -1.0F + Mth.cos(k * 1.3F) * 0.6F, Mth.cos(k * 2.1F) * 1.4F, 0.3F, a(c3, pulse(t, 0.3F, k)), l);
                }
            }
            case 9 -> { // conejito saltarín
                if (glow) return;
                float hop = Mth.abs(Mth.sin(t * 0.25F)) * -1.2F;
                m.pushPose();
                m.translate(0.0F, hop, 0.0F);
                bx(m, vc, -1.4F, -0.8F, -1.8F, 1.4F, 1.8F, 1.8F, o(c1), l);
                bx(m, vc, -1.2F, -2.8F, -2.6F, 1.2F, -0.6F, -0.4F, o(c1), l);
                for (int sd = -1; sd <= 1; sd += 2) {
                    bx(m, vc, sd * 0.6F - 0.35F, -5.4F, -1.6F, sd * 0.6F + 0.35F, -2.8F, -1.0F, o(c1), l);
                    bx(m, vc, sd * 0.6F - 0.2F, -5.0F, -1.65F, sd * 0.6F + 0.2F, -3.0F, -1.6F, o(c2), l);
                    bx(m, vc, sd * 0.6F - 0.3F, -2.2F, -2.65F, sd * 0.6F + 0.1F * sd, -1.7F, -2.6F, o(c3), l);
                }
                bx(m, vc, -0.2F, -1.4F, -2.7F, 0.2F, -1.1F, -2.6F, o(c2), l);
                bx(m, vc, -0.6F, 0.0F, 1.8F, 0.6F, 1.2F, 2.6F, o(0xFFFFFF), l);
                m.popPose();
            }
            default -> { }
        }
    }

    // ================================================================ ARMADURAS
    private static float lum(int c) { return (((c >> 16) & 255) * 0.3F + ((c >> 8) & 255) * 0.59F + (c & 255) * 0.11F) / 255.0F; }

    private static float sat(int c) {
        int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        int mx = Math.max(r, Math.max(g, b)), mn = Math.min(r, Math.min(g, b));
        return mx == 0 ? 0 : (mx - mn) / (float) mx;
    }

    /** Pinta una armadura existente con un color base, uno de detalle y uno de brillo. */
    public static ArmorData.E[] tint(ArmorData.E[] src, int base, int accent, int glow) {
        float lo = 1, hi = 0;
        for (ArmorData.E e : src) if (!e.glow()) { float L = lum(e.color()); lo = Math.min(lo, L); hi = Math.max(hi, L); }
        ArmorData.E[] out = new ArmorData.E[src.length];
        for (int i = 0; i < src.length; i++) {
            ArmorData.E e = src[i];
            int alpha = e.color() & 0xFF000000, col;
            if (e.glow()) col = glow;
            else {
                int c = e.color() & 0xFFFFFF;
                float L = lum(c);
                if (sat(c) > 0.5F && L > 0.45F) col = accent;
                else {
                    float f = hi > lo ? (L - lo) / (hi - lo) : 0.5F;
                    col = f < 0.5F ? lerpRgb(dark(base, 0.35F), base, f * 2.0F) : lerpRgb(base, light(base, 0.45F), (f - 0.5F) * 2.0F);
                }
            }
            out[i] = new ArmorData.E(e.x1(), e.y1(), e.z1(), e.x2(), e.y2(), e.z2(), alpha | (col & 0xFFFFFF), e.glow(), e.anim(), e.ph());
        }
        return out;
    }
}
