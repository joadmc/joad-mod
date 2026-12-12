package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

import static com.joad.client.render.Models.*;

/**
 * "Soberano del Abismo": pieza de espalda con marco de energía, halo segmentado que gira,
 * runas en órbita y cuatro tentáculos que se mueven. Todo con cubos 3D, sin partículas.
 */
public final class SovereignSet {
    private SovereignSet() {}

    public static final String BACK_ID = "wings_abyss_sovereign";

    private static final float[][] OUTER = {{2, -3}, {21, -18}, {28, 1}, {16, 17}, {3, 7}};
    private static final float[][] INNER = {{6, -1.5F}, {18, -10.5F}, {22.5F, 1.5F}, {14, 11}, {6, 5.5F}};
    private static final int TEAL = 0x3CFFE0, LIGHT = 0xC8FFF6;
    private static final int GOLD = 0xFFE8B84A, DARK = 0xFF120E1A, DARK2 = 0xFF1E2E36;
    private static final float[][] ROOTS = {{-1.6F, 10.0F, -22.0F}, {1.6F, 10.0F, 22.0F}, {-3.0F, 9.0F, -48.0F}, {3.0F, 9.0F, 48.0F}};

    /** Origen en la espalda del jugador (píxeles, y hacia abajo, +z hacia atrás). */
    public static void back(PoseStack m, VertexConsumer vc, boolean glow, int l, Ctx c) {
        float t = c.t();
        float flap = (c.air() ? 10.0F : 22.0F + c.move() * 6.0F) + Mth.sin(t * 0.08F) * 5.0F;
        float beat = pulse(t, 0.12F, 0.0F);

        // ---- marco de energía (una forma por lado)
        for (int side = -1; side <= 1; side += 2) {
            m.pushPose();
            m.translate(side * 1.5F, 3.0F, 0.6F);
            m.mulPose(Axis.YP.rotationDegrees(-side * flap));
            m.scale(side, 1.0F, 1.0F);
            if (glow) {
                loop(m, vc, OUTER, 0.45F, 0.0F, a(TEAL, 0.7F + 0.25F * beat), l);
                for (int i = 0; i < OUTER.length; i++) {
                    float b = Mth.sin(t * 0.1F + i) * 0.4F;
                    cube(m, vc, OUTER[i][0], OUTER[i][1] + b, 0.0F, 0.85F, a(LIGHT, 0.6F + 0.35F * pulse(t, 0.15F, i)), l);
                }
            } else {
                loop(m, vc, OUTER, 0.22F, 0.0F, DARK, l);
                loop(m, vc, INNER, 0.3F, 0.0F, GOLD, l);
                for (float[] p : OUTER) cube(m, vc, p[0], p[1], 0.0F, 0.5F, DARK2, l);
            }
            m.popPose();
        }

        // ---- halo segmentado detrás de la cabeza
        m.pushPose();
        m.translate(0.0F, -8.0F, 2.5F);
        m.pushPose();
        m.mulPose(Axis.ZP.rotationDegrees(t * 1.2F));
        int seg = 36;
        for (int k = 0; k < seg; k++) {
            if (k % 6 == 5) continue;
            float an = (float) (k * Math.PI * 2.0 / seg);
            float x = Mth.cos(an) * 9.5F, y = Mth.sin(an) * 9.5F;
            if (glow) cube(m, vc, x, y, 0.0F, 0.5F, a(TEAL, 0.65F + 0.3F * beat), l);
            else cube(m, vc, x, y, 0.35F, 0.32F, DARK, l);
        }
        m.popPose();
        // runas que orbitan en sentido contrario
        for (int i = 0; i < 6; i++) {
            float an = (float) Math.toRadians(i * 60.0F - t * 2.0F);
            float r = 12.0F, bob = Mth.sin(t * 0.1F + i) * 0.5F;
            m.pushPose();
            m.translate(Mth.cos(an) * r, Mth.sin(an) * r + bob, 0.0F);
            m.mulPose(Axis.ZP.rotationDegrees(t * 3.0F + i * 30.0F));
            if (glow) cube(m, vc, 0.0F, 0.0F, 0.0F, 0.8F, a(TEAL, 0.45F + 0.3F * pulse(t, 0.2F, i)), l);
            else cube(m, vc, 0.0F, 0.0F, 0.0F, 0.55F, GOLD, l);
            m.popPose();
        }
        m.popPose();

        // ---- tentáculos
        for (int i = 0; i < ROOTS.length; i++) {
            m.pushPose();
            m.translate(ROOTS[i][0], ROOTS[i][1], 0.4F);
            m.mulPose(Axis.ZP.rotationDegrees(ROOTS[i][2]));
            m.mulPose(Axis.XP.rotationDegrees(28.0F));
            for (int k = 0; k < 12; k++) {
                float w = 1.0F - k * 0.055F;
                m.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.09F + i * 1.3F + k * 0.55F) * 8.0F));
                m.mulPose(Axis.XP.rotationDegrees(Mth.sin(t * 0.07F + i + k * 0.4F) * 5.0F));
                if (!glow) bx(m, vc, -w, 0.0F, -w, w, 1.9F, w, DARK, l);
                else if (k % 2 == 1) bx(m, vc, -w - 0.12F, 0.5F, -w - 0.12F, w + 0.12F, 1.0F, w + 0.12F, a(TEAL, 0.75F), l);
                m.translate(0.0F, 1.85F, 0.0F);
            }
            if (glow) cube(m, vc, 0.0F, 0.4F, 0.0F, 0.45F, a(LIGHT, 0.95F), l);
            m.popPose();
        }
    }

    /** Contorno cerrado hecho de cubos pequeños (líneas pixeladas en el plano XY). */
    private static void loop(PoseStack m, VertexConsumer vc, float[][] pts, float h, float z, int col, int l) {
        for (int i = 0; i < pts.length; i++) {
            float[] p = pts[i], q = pts[(i + 1) % pts.length];
            float dx = q[0] - p[0], dy = q[1] - p[1];
            int n = Math.max(1, (int) Math.ceil(Mth.sqrt(dx * dx + dy * dy) / 0.8F));
            for (int j = 0; j < n; j++) {
                float f = j / (float) n;
                cube(m, vc, p[0] + dx * f, p[1] + dy * f, z, h, col, l);
            }
        }
    }
}
