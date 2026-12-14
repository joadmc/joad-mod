package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

/** Armaduras por piezas y mascotas: modelos 3D de cubos con animaciones (generado). */
public final class ArmorData {
    private ArmorData() {}

    public static final int SOLID = 0, PULSE = 2, FLAME = 3, BOB = 4, FLAME_DOWN = 5, SPIN = 6;

    public record E(float x1, float y1, float z1, float x2, float y2, float z2, int color, boolean glow, int anim, float ph) {}

    private static final Map<String, E[]> MODELS = new HashMap<>();

    public static E[] get(String id) { return id == null ? null : MODELS.get(id); }

    public static void draw(E[] es, PoseStack m, VertexConsumer vc, boolean glow, int l, float t) {
        if (es == null) return;
        for (E e : es) {
            if (e.glow() != glow) continue;
            float x1 = e.x1(), y1 = e.y1(), z1 = e.z1(), x2 = e.x2(), y2 = e.y2(), z2 = e.z2();
            int col = e.color();
            switch (e.anim()) {
                case PULSE -> {
                    float a = ((col >>> 24) & 255) / 255.0F * Math.max(0.35F, 0.5F + 0.5F * Mth.sin(t * 0.15F + e.ph()));
                    col = ((int) (a * 255.0F) << 24) | (col & 0xFFFFFF);
                }
                case FLAME -> y1 = y2 - (y2 - y1) * (0.5F + 0.6F * Mth.abs(Mth.sin(t * 0.3F + e.ph())));
                case FLAME_DOWN -> y2 = y1 + (y2 - y1) * (0.5F + 0.6F * Mth.abs(Mth.sin(t * 0.3F + e.ph())));
                case BOB -> { float d = Mth.sin(t * 0.1F + e.ph()) * 0.6F; y1 += d; y2 += d; }
                default -> { }
            }
            if (e.anim() == SPIN) {
                float cx = (x1 + x2) / 2, cy = (y1 + y2) / 2, cz = (z1 + z2) / 2;
                m.pushPose();
                m.translate(cx, cy, cz);
                m.mulPose(Axis.YP.rotationDegrees(t * 4.0F + e.ph() * 57.3F));
                Models.bx(m, vc, x1 - cx, y1 - cy, z1 - cz, x2 - cx, y2 - cy, z2 - cz, col, l);
                m.popPose();
            } else {
                Models.bx(m, vc, x1, y1, z1, x2, y2, z2, col, l);
            }
        }
    }
    private static final E[] DRAGON_HEAD = {
        new E(-4.9F, -8.9F, -4.9F, 4.9F, -7.2F, 4.9F, 0xFFB3261E, false, 0, 0.00F),
        new E(4.1F, -7.2F, -4.9F, 4.9F, -0.6F, 4.9F, 0xFFB3261E, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, -4.1F, -0.6F, 4.9F, 0xFFB3261E, false, 0, 0.00F),
        new E(-4.9F, -7.2F, 4.1F, 4.9F, -0.6F, 4.9F, 0xFFB3261E, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, 4.9F, -5.7F, -4.1F, 0xFFB3261E, false, 0, 0.00F),
        new E(2.4F, -5.7F, -4.95F, 4.9F, -0.6F, -4.1F, 0xFF5A1410, false, 0, 0.00F),
        new E(-4.9F, -5.7F, -4.95F, -2.4F, -0.6F, -4.1F, 0xFF5A1410, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, 5.05F, -6.9F, -4.7F, 0xFFE0A33A, false, 0, 0.00F),
        new E(-5.05F, -7.4F, 4.7F, 5.05F, -6.9F, 5.05F, 0xFFE0A33A, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, -4.7F, -6.9F, 5.05F, 0xFFE0A33A, false, 0, 0.00F),
        new E(4.7F, -7.4F, -5.05F, 5.05F, -6.9F, 5.05F, 0xFFE0A33A, false, 0, 0.00F),
        new E(-2.4F, -3.6F, -4.95F, 2.4F, -0.6F, -4.3F, 0xFF5A1410, false, 0, 0.00F),
        new E(0.7F, -5.3F, -5F, 2.9F, -4.5F, -4.9F, 0xFFFF7A1A, true, 2, 0.00F),
        new E(-2.9F, -5.3F, -5F, -0.7F, -4.5F, -4.9F, 0xFFFF7A1A, true, 2, 0.00F),
        new E(-3.65F, -10.7F, 0.4F, -2.35F, -8.9F, 1.7F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(-3.8F, -12.1F, 1.6F, -2.7F, -10.5F, 2.9F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(-3.95F, -13.3F, 2.8F, -3.05F, -11.9F, 4.1F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(-4.05F, -14.3F, 4F, -3.45F, -13.1F, 5.3F, 0xFF3A3530, false, 0, 0.00F),
        new E(2.35F, -10.7F, 0.4F, 3.65F, -8.9F, 1.7F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(2.7F, -12.1F, 1.6F, 3.8F, -10.5F, 2.9F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(3.05F, -13.3F, 2.8F, 3.95F, -11.9F, 4.1F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(3.45F, -14.3F, 4F, 4.05F, -13.1F, 5.3F, 0xFF3A3530, false, 0, 0.00F),
        new E(-0.45F, -10.5F, -3.5F, 0.45F, -8.9F, -2.3F, 0xFF5A1410, false, 0, 0.00F),
        new E(-0.45F, -10.25F, -1.3F, 0.45F, -8.9F, -0.1F, 0xFF5A1410, false, 0, 0.00F),
        new E(-0.45F, -10F, 0.9F, 0.45F, -8.9F, 2.1F, 0xFF5A1410, false, 0, 0.00F),
        new E(-0.45F, -9.75F, 3.1F, 0.45F, -8.9F, 4.3F, 0xFF5A1410, false, 0, 0.00F)
    };
    private static final E[] DRAGON_CHEST = {
        new E(-4.8F, -0.4F, -2.8F, 4.8F, 8.6F, 2.8F, 0xFFB3261E, false, 0, 0.00F),
        new E(-3.7F, 8.6F, -2.7F, 3.7F, 11.2F, 2.7F, 0xFF5A1410, false, 0, 0.00F),
        new E(-5F, -0.7F, -3F, 5F, 0.6F, 3F, 0xFFE0A33A, false, 0, 0.00F),
        new E(-4.9F, 11.2F, -2.9F, 4.9F, 12.4F, 2.9F, 0xFFE0A33A, false, 0, 0.00F),
        new E(-0.6F, 8.8F, -2.85F, 0.6F, 11F, -2.7F, 0xFFE0A33A, false, 0, 0.00F),
        new E(-1.1F, 2F, -3F, 1.1F, 4.4F, -2.82F, 0xFFFF7A1A, true, 2, 0.00F),
        new E(-0.5F, 0.8F, 2.8F, 0.5F, 2F, 4.6F, 0xFF5A1410, false, 0, 0.00F),
        new E(-0.35F, 1F, 4F, 0.35F, 1.8F, 5.1F, 0xFFFF7A1A, true, 3, 0.00F),
        new E(-0.5F, 2.6F, 2.8F, 0.5F, 3.8F, 4.4F, 0xFF5A1410, false, 0, 0.00F),
        new E(-0.35F, 2.8F, 3.8F, 0.35F, 3.6F, 4.9F, 0xFFFF7A1A, true, 3, 1.00F),
        new E(-0.5F, 4.4F, 2.8F, 0.5F, 5.6F, 4.2F, 0xFF5A1410, false, 0, 0.00F),
        new E(-0.35F, 4.6F, 3.6F, 0.35F, 5.4F, 4.7F, 0xFFFF7A1A, true, 3, 2.00F),
        new E(-0.5F, 6.2F, 2.8F, 0.5F, 7.4F, 4F, 0xFF5A1410, false, 0, 0.00F),
        new E(-0.35F, 6.4F, 3.4F, 0.35F, 7.2F, 4.5F, 0xFFFF7A1A, true, 3, 3.00F),
        new E(-0.5F, 8F, 2.8F, 0.5F, 9.2F, 3.8F, 0xFF5A1410, false, 0, 0.00F),
        new E(-0.35F, 8.2F, 3.2F, 0.35F, 9F, 4.3F, 0xFFFF7A1A, true, 3, 4.00F),
        new E(-0.5F, 9.8F, 2.8F, 0.5F, 11F, 3.6F, 0xFF5A1410, false, 0, 0.00F),
        new E(-0.35F, 10F, 3F, 0.35F, 10.8F, 4.1F, 0xFFFF7A1A, true, 3, 5.00F),
        new E(1.6F, 2.5F, -2.95F, 4.2F, 3.5F, -2.82F, 0xFF7A1A14, false, 0, 0.00F),
        new E(-4.2F, 2.5F, -2.95F, -1.6F, 3.5F, -2.82F, 0xFF7A1A14, false, 0, 0.00F),
        new E(1.6F, 5F, -2.95F, 4.2F, 6F, -2.82F, 0xFF7A1A14, false, 0, 0.00F),
        new E(-4.2F, 5F, -2.95F, -1.6F, 6F, -2.82F, 0xFF7A1A14, false, 0, 0.00F),
        new E(1.6F, 7.5F, -2.95F, 4.2F, 8.5F, -2.82F, 0xFF7A1A14, false, 0, 0.00F),
        new E(-4.2F, 7.5F, -2.95F, -1.6F, 8.5F, -2.82F, 0xFF7A1A14, false, 0, 0.00F)
    };
    private static final E[] DRAGON_ARM = {
        new E(-4.6F, -3F, -3.2F, 1.8F, 1.2F, 3.2F, 0xFFB3261E, false, 0, 0.00F),
        new E(-4.7F, -0.3F, -3.3F, 1.9F, 0.3F, 3.3F, 0xFFE0A33A, false, 0, 0.00F),
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 5.4F, 2.7F, 0xFF5A1410, false, 0, 0.00F),
        new E(-3.8F, 5.4F, -2.8F, 1.8F, 10.5F, 2.8F, 0xFFB3261E, false, 0, 0.00F),
        new E(-3.85F, 5.4F, -2.85F, 1.85F, 6F, 2.85F, 0xFFE0A33A, false, 0, 0.00F),
        new E(-3.92F, 7F, -0.5F, -3.84F, 9.6F, 0.5F, 0xFFFF7A1A, true, 2, 1.00F),
        new E(-4.3F, -4.6F, -0.5F, -3.3F, -3F, 0.5F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(-2.3F, -4.3F, -0.5F, -1.3F, -3F, 0.5F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(-0.3F, -4F, -0.5F, 0.7F, -3F, 0.5F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(-3.5F, -6.2F, -0.4F, -2.7F, -3F, 0.4F, 0xFFFF7A1A, true, 3, 0.00F),
        new E(-1.6F, -6.2F, -0.4F, -0.8F, -3F, 0.4F, 0xFFFF7A1A, true, 3, 2.00F),
        new E(0.3F, -6.2F, -0.4F, 1.1F, -3F, 0.4F, 0xFFFF7A1A, true, 3, 4.00F),
        new E(-1.6F, 10.5F, -2.4F, -1.1F, 11.6F, -1.9F, 0xFF3A3530, false, 0, 0.00F),
        new E(-0.5F, 10.5F, -2.4F, 0F, 11.6F, -1.9F, 0xFF3A3530, false, 0, 0.00F),
        new E(0.6F, 10.5F, -2.4F, 1.1F, 11.6F, -1.9F, 0xFF3A3530, false, 0, 0.00F)
    };
    private static final E[] DRAGON_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 5.2F, 2.7F, 0xFF5A1410, false, 0, 0.00F),
        new E(-2.8F, 6.2F, -2.8F, 2.8F, 12.4F, 2.8F, 0xFFB3261E, false, 0, 0.00F),
        new E(-1.7F, 4.6F, -3.1F, 1.7F, 6.9F, -2.6F, 0xFFE0A33A, false, 0, 0.00F),
        new E(-2.85F, 10.9F, -3.5F, 2.85F, 12.45F, -2.8F, 0xFF5A1410, false, 0, 0.00F),
        new E(-0.6F, 5.2F, -3.22F, 0.6F, 6.3F, -3.1F, 0xFFFF7A1A, true, 2, 2.00F),
        new E(-2F, 7.5F, -2.95F, 2F, 8.3F, -2.82F, 0xFF7A1A14, false, 0, 0.00F),
        new E(-2F, 9.5F, -2.95F, 2F, 10.3F, -2.82F, 0xFF7A1A14, false, 0, 0.00F)
    };
    private static final E[] ROYAL_HEAD = {
        new E(-4.9F, -8.9F, -4.9F, 4.9F, -7.2F, 4.9F, 0xFFC8D0DC, false, 0, 0.00F),
        new E(4.1F, -7.2F, -4.9F, 4.9F, -0.6F, 4.9F, 0xFFC8D0DC, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, -4.1F, -0.6F, 4.9F, 0xFFC8D0DC, false, 0, 0.00F),
        new E(-4.9F, -7.2F, 4.1F, 4.9F, -0.6F, 4.9F, 0xFFC8D0DC, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, 4.9F, -5.7F, -4.1F, 0xFFC8D0DC, false, 0, 0.00F),
        new E(2.4F, -5.7F, -4.95F, 4.9F, -0.6F, -4.1F, 0xFF6A7080, false, 0, 0.00F),
        new E(-4.9F, -5.7F, -4.95F, -2.4F, -0.6F, -4.1F, 0xFF6A7080, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, 5.05F, -6.9F, -4.7F, 0xFFFFC832, false, 0, 0.00F),
        new E(-5.05F, -7.4F, 4.7F, 5.05F, -6.9F, 5.05F, 0xFFFFC832, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, -4.7F, -6.9F, 5.05F, 0xFFFFC832, false, 0, 0.00F),
        new E(4.7F, -7.4F, -5.05F, 5.05F, -6.9F, 5.05F, 0xFFFFC832, false, 0, 0.00F),
        new E(-2.4F, -3.6F, -4.95F, 2.4F, -0.6F, -4.3F, 0xFF6A7080, false, 0, 0.00F),
        new E(0.7F, -5.3F, -5F, 2.9F, -4.5F, -4.9F, 0xFF4A9CFF, true, 2, 0.00F),
        new E(-2.9F, -5.3F, -5F, -0.7F, -4.5F, -4.9F, 0xFF4A9CFF, true, 2, 0.00F),
        new E(-0.6F, -11.2F, -3F, 0.6F, -8.9F, -1.4F, 0xFFB01E2A, false, 4, 0.00F),
        new E(-0.6F, -11.8F, -1.2F, 0.6F, -8.9F, 0.4F, 0xFFD0283A, false, 4, 0.40F),
        new E(-0.6F, -11.8F, 0.6F, 0.6F, -8.9F, 2.2F, 0xFFB01E2A, false, 4, 0.80F),
        new E(-0.6F, -11.2F, 2.4F, 0.6F, -8.9F, 4F, 0xFFD0283A, false, 4, 1.20F),
        new E(-0.6F, -10.6F, 4.2F, 0.6F, -8.9F, 5.8F, 0xFFB01E2A, false, 4, 1.60F),
        new E(-2.3F, -4.2F, -5F, 2.3F, -3.85F, -4.9F, 0xFF2A2E36, false, 0, 0.00F),
        new E(-2.3F, -3.2F, -5F, 2.3F, -2.85F, -4.9F, 0xFF2A2E36, false, 0, 0.00F),
        new E(-2.3F, -2.2F, -5F, 2.3F, -1.85F, -4.9F, 0xFF2A2E36, false, 0, 0.00F)
    };
    private static final E[] ROYAL_CHEST = {
        new E(-4.8F, -0.4F, -2.8F, 4.8F, 8.6F, 2.8F, 0xFFC8D0DC, false, 0, 0.00F),
        new E(-3.7F, 8.6F, -2.7F, 3.7F, 11.2F, 2.7F, 0xFF6A7080, false, 0, 0.00F),
        new E(-5F, -0.7F, -3F, 5F, 0.6F, 3F, 0xFFFFC832, false, 0, 0.00F),
        new E(-4.9F, 11.2F, -2.9F, 4.9F, 12.4F, 2.9F, 0xFFFFC832, false, 0, 0.00F),
        new E(-0.6F, 8.8F, -2.85F, 0.6F, 11F, -2.7F, 0xFFFFC832, false, 0, 0.00F),
        new E(-1.1F, 2F, -3F, 1.1F, 4.4F, -2.82F, 0xFF4A9CFF, true, 2, 0.00F),
        new E(-2.2F, 4.6F, -2.95F, 2.2F, 12.6F, -2.82F, 0xFF2A4AA8, false, 0, 0.00F),
        new E(-0.4F, 5.6F, -3F, 0.4F, 10.6F, -2.9F, 0xFFFFC832, false, 0, 0.00F),
        new E(-1.6F, 7F, -3F, 1.6F, 7.8F, -2.9F, 0xFFFFC832, false, 0, 0.00F)
    };
    private static final E[] ROYAL_ARM = {
        new E(-4.6F, -3F, -3.2F, 1.8F, 1.2F, 3.2F, 0xFFC8D0DC, false, 0, 0.00F),
        new E(-4.7F, -0.3F, -3.3F, 1.9F, 0.3F, 3.3F, 0xFFFFC832, false, 0, 0.00F),
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 5.4F, 2.7F, 0xFF6A7080, false, 0, 0.00F),
        new E(-3.8F, 5.4F, -2.8F, 1.8F, 10.5F, 2.8F, 0xFFC8D0DC, false, 0, 0.00F),
        new E(-3.85F, 5.4F, -2.85F, 1.85F, 6F, 2.85F, 0xFFFFC832, false, 0, 0.00F),
        new E(-3.92F, 7F, -0.5F, -3.84F, 9.6F, 0.5F, 0xFF4A9CFF, true, 2, 1.00F),
        new E(-5.2F, -3.6F, -3.6F, 0.6F, -1.8F, 3.6F, 0xFFB8C0CC, false, 0, 0.00F),
        new E(-5.3F, -2.2F, -3.7F, 0.7F, -1.8F, 3.7F, 0xFFFFC832, false, 0, 0.00F)
    };
    private static final E[] ROYAL_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 5.2F, 2.7F, 0xFF6A7080, false, 0, 0.00F),
        new E(-2.8F, 6.2F, -2.8F, 2.8F, 12.4F, 2.8F, 0xFFC8D0DC, false, 0, 0.00F),
        new E(-1.7F, 4.6F, -3.1F, 1.7F, 6.9F, -2.6F, 0xFFFFC832, false, 0, 0.00F),
        new E(-2.85F, 10.9F, -3.5F, 2.85F, 12.45F, -2.8F, 0xFF6A7080, false, 0, 0.00F),
        new E(-0.6F, 5.2F, -3.22F, 0.6F, 6.3F, -3.1F, 0xFF4A9CFF, true, 2, 2.00F)
    };
    private static final E[] VOID_HEAD = {
        new E(-4.9F, -8.9F, -4.9F, 4.9F, -7.2F, 4.9F, 0xFF1A0B2E, false, 0, 0.00F),
        new E(4.1F, -7.2F, -4.9F, 4.9F, -0.6F, 4.9F, 0xFF1A0B2E, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, -4.1F, -0.6F, 4.9F, 0xFF1A0B2E, false, 0, 0.00F),
        new E(-4.9F, -7.2F, 4.1F, 4.9F, -0.6F, 4.9F, 0xFF1A0B2E, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, 4.9F, -5.7F, -4.1F, 0xFF1A0B2E, false, 0, 0.00F),
        new E(2.4F, -5.7F, -4.95F, 4.9F, -0.6F, -4.1F, 0xFF0D0618, false, 0, 0.00F),
        new E(-4.9F, -5.7F, -4.95F, -2.4F, -0.6F, -4.1F, 0xFF0D0618, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, 5.05F, -6.9F, -4.7F, 0xFF8A3CFF, false, 0, 0.00F),
        new E(-5.05F, -7.4F, 4.7F, 5.05F, -6.9F, 5.05F, 0xFF8A3CFF, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, -4.7F, -6.9F, 5.05F, 0xFF8A3CFF, false, 0, 0.00F),
        new E(4.7F, -7.4F, -5.05F, 5.05F, -6.9F, 5.05F, 0xFF8A3CFF, false, 0, 0.00F),
        new E(-2.4F, -3.6F, -4.95F, 2.4F, -0.6F, -4.3F, 0xFF0D0618, false, 0, 0.00F),
        new E(0.7F, -5.3F, -5F, 2.9F, -4.5F, -4.9F, 0xFFC08CFF, true, 2, 0.00F),
        new E(-2.9F, -5.3F, -5F, -0.7F, -4.5F, -4.9F, 0xFFC08CFF, true, 2, 0.00F),
        new E(-3.6F, -12.5F, -1.6F, -2.4F, -10.5F, -0.4F, 0xD8B04CFF, true, 4, 0.00F),
        new E(-0.6F, -12.5F, 0.9F, 0.6F, -10.5F, 2.1F, 0xD8B04CFF, true, 4, 2.00F),
        new E(2.4F, -12.5F, -1.6F, 3.6F, -10.5F, -0.4F, 0xD8B04CFF, true, 4, 4.00F),
        new E(-0.5F, -14.6F, -0.5F, 0.5F, -13.6F, 0.5F, 0xE5FFFFFF, true, 6, 0.00F)
    };
    private static final E[] VOID_CHEST = {
        new E(-4.8F, -0.4F, -2.8F, 4.8F, 8.6F, 2.8F, 0xFF1A0B2E, false, 0, 0.00F),
        new E(-3.7F, 8.6F, -2.7F, 3.7F, 11.2F, 2.7F, 0xFF0D0618, false, 0, 0.00F),
        new E(-5F, -0.7F, -3F, 5F, 0.6F, 3F, 0xFF8A3CFF, false, 0, 0.00F),
        new E(-4.9F, 11.2F, -2.9F, 4.9F, 12.4F, 2.9F, 0xFF8A3CFF, false, 0, 0.00F),
        new E(-0.6F, 8.8F, -2.85F, 0.6F, 11F, -2.7F, 0xFF8A3CFF, false, 0, 0.00F),
        new E(-1.1F, 2F, -3F, 1.1F, 4.4F, -2.82F, 0xFFC08CFF, true, 2, 0.00F),
        new E(-7.2F, 2.3F, -1F, -5.8F, 3.7F, 0.4F, 0xE52A8A6A, true, 4, 0.00F),
        new E(5.8F, 4.3F, -1F, 7.2F, 5.7F, 0.4F, 0xE52A8A6A, true, 4, 1.70F),
        new E(-6.7F, 8.3F, -1F, -5.3F, 9.7F, 0.4F, 0xE52A8A6A, true, 4, 3.40F),
        new E(2.6F, 0.6F, -2.95F, 2.9F, 8.4F, -2.82F, 0xFF8A3CFF, true, 2, 0.00F),
        new E(-2.9F, 0.6F, -2.95F, -2.6F, 8.4F, -2.82F, 0xFF8A3CFF, true, 2, 0.00F)
    };
    private static final E[] VOID_ARM = {
        new E(-4.6F, -3F, -3.2F, 1.8F, 1.2F, 3.2F, 0xFF1A0B2E, false, 0, 0.00F),
        new E(-4.7F, -0.3F, -3.3F, 1.9F, 0.3F, 3.3F, 0xFF8A3CFF, false, 0, 0.00F),
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 5.4F, 2.7F, 0xFF0D0618, false, 0, 0.00F),
        new E(-3.8F, 5.4F, -2.8F, 1.8F, 10.5F, 2.8F, 0xFF1A0B2E, false, 0, 0.00F),
        new E(-3.85F, 5.4F, -2.85F, 1.85F, 6F, 2.85F, 0xFF8A3CFF, false, 0, 0.00F),
        new E(-3.92F, 7F, -0.5F, -3.84F, 9.6F, 0.5F, 0xFFC08CFF, true, 2, 1.00F),
        new E(-5.6F, -6F, -0.5F, -4.6F, -4F, 0.5F, 0xD8B04CFF, true, 4, 1.00F),
        new E(-4.3F, -7.2F, 1.2F, -3.5F, -5.6F, 2F, 0xD8E0A0FF, true, 4, 2.50F)
    };
    private static final E[] VOID_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 5.2F, 2.7F, 0xFF0D0618, false, 0, 0.00F),
        new E(-2.8F, 6.2F, -2.8F, 2.8F, 12.4F, 2.8F, 0xFF1A0B2E, false, 0, 0.00F),
        new E(-1.7F, 4.6F, -3.1F, 1.7F, 6.9F, -2.6F, 0xFF8A3CFF, false, 0, 0.00F),
        new E(-2.85F, 10.9F, -3.5F, 2.85F, 12.45F, -2.8F, 0xFF0D0618, false, 0, 0.00F),
        new E(-0.6F, 5.2F, -3.22F, 0.6F, 6.3F, -3.1F, 0xFFC08CFF, true, 2, 2.00F),
        new E(-2.9F, 6.2F, -0.2F, -2.82F, 12F, 0.2F, 0xFF8A3CFF, true, 2, 3.00F)
    };
    private static final E[] MECHA_HEAD = {
        new E(-4.9F, -8.9F, -4.9F, 4.9F, -7.2F, 4.9F, 0xFFE6E8F0, false, 0, 0.00F),
        new E(4.1F, -7.2F, -4.9F, 4.9F, -0.6F, 4.9F, 0xFFE6E8F0, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, -4.1F, -0.6F, 4.9F, 0xFFE6E8F0, false, 0, 0.00F),
        new E(-4.9F, -7.2F, 4.1F, 4.9F, -0.6F, 4.9F, 0xFFE6E8F0, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, 4.9F, -5.7F, -4.1F, 0xFFE6E8F0, false, 0, 0.00F),
        new E(2.4F, -5.7F, -4.95F, 4.9F, -0.6F, -4.1F, 0xFF2E3446, false, 0, 0.00F),
        new E(-4.9F, -5.7F, -4.95F, -2.4F, -0.6F, -4.1F, 0xFF2E3446, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, 5.05F, -6.9F, -4.7F, 0xFF8A93A3, false, 0, 0.00F),
        new E(-5.05F, -7.4F, 4.7F, 5.05F, -6.9F, 5.05F, 0xFF8A93A3, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, -4.7F, -6.9F, 5.05F, 0xFF8A93A3, false, 0, 0.00F),
        new E(4.7F, -7.4F, -5.05F, 5.05F, -6.9F, 5.05F, 0xFF8A93A3, false, 0, 0.00F),
        new E(-2.4F, -3.6F, -4.95F, 2.4F, -0.6F, -4.3F, 0xFF2E3446, false, 0, 0.00F),
        new E(0.7F, -5.3F, -5F, 2.9F, -4.5F, -4.9F, 0xFF5CE8FF, true, 2, 0.00F),
        new E(-2.9F, -5.3F, -5F, -0.7F, -4.5F, -4.9F, 0xFF5CE8FF, true, 2, 0.00F),
        new E(-4.2F, -5.4F, -5.05F, 4.2F, -4F, -4.95F, 0xFF5CE8FF, true, 2, 0.00F),
        new E(4.9F, -6F, -1F, 5.6F, -3F, 1F, 0xFF2E3446, false, 0, 0.00F),
        new E(-5.6F, -6F, -1F, -4.9F, -3F, 1F, 0xFF2E3446, false, 0, 0.00F),
        new E(4.9F, -12F, 0.2F, 5.3F, -6F, 0.6F, 0xFF8A93A3, false, 0, 0.00F),
        new E(4.8F, -12.8F, 0F, 5.4F, -12F, 0.8F, 0xFFFF3A3A, true, 2, 2.00F)
    };
    private static final E[] MECHA_CHEST = {
        new E(-4.8F, -0.4F, -2.8F, 4.8F, 8.6F, 2.8F, 0xFFE6E8F0, false, 0, 0.00F),
        new E(-3.7F, 8.6F, -2.7F, 3.7F, 11.2F, 2.7F, 0xFF2E3446, false, 0, 0.00F),
        new E(-5F, -0.7F, -3F, 5F, 0.6F, 3F, 0xFF8A93A3, false, 0, 0.00F),
        new E(-4.9F, 11.2F, -2.9F, 4.9F, 12.4F, 2.9F, 0xFF8A93A3, false, 0, 0.00F),
        new E(-0.6F, 8.8F, -2.85F, 0.6F, 11F, -2.7F, 0xFF8A93A3, false, 0, 0.00F),
        new E(-1.1F, 2F, -3F, 1.1F, 4.4F, -2.82F, 0xFF5CE8FF, true, 2, 0.00F),
        new E(-1.6F, 1.6F, -3.05F, 1.6F, 4.8F, -2.85F, 0xFF2E3446, false, 0, 0.00F),
        new E(-1F, 2.2F, -3.15F, 1F, 4.2F, -3F, 0xFF5CE8FF, true, 2, 0.00F),
        new E(-3F, 1F, 2.8F, 3F, 8F, 4.4F, 0xFF2E3446, false, 0, 0.00F),
        new E(1.2F, 8F, 3F, 2.6F, 9F, 4.2F, 0xFF8A93A3, false, 0, 0.00F),
        new E(-2.6F, 8F, 3F, -1.2F, 9F, 4.2F, 0xFF8A93A3, false, 0, 0.00F),
        new E(1.3F, 9F, 3.1F, 2.5F, 12.5F, 4.1F, 0xCC5CE8FF, true, 5, 0.00F),
        new E(-2.5F, 9F, 3.1F, -1.3F, 12.5F, 4.1F, 0xCC5CE8FF, true, 5, 0.00F)
    };
    private static final E[] MECHA_ARM = {
        new E(-4.6F, -3F, -3.2F, 1.8F, 1.2F, 3.2F, 0xFFE6E8F0, false, 0, 0.00F),
        new E(-4.7F, -0.3F, -3.3F, 1.9F, 0.3F, 3.3F, 0xFF8A93A3, false, 0, 0.00F),
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 5.4F, 2.7F, 0xFF2E3446, false, 0, 0.00F),
        new E(-3.8F, 5.4F, -2.8F, 1.8F, 10.5F, 2.8F, 0xFFE6E8F0, false, 0, 0.00F),
        new E(-3.85F, 5.4F, -2.85F, 1.85F, 6F, 2.85F, 0xFF8A93A3, false, 0, 0.00F),
        new E(-3.92F, 7F, -0.5F, -3.84F, 9.6F, 0.5F, 0xFF5CE8FF, true, 2, 1.00F),
        new E(-3.2F, 10.5F, -1F, -1.8F, 13.5F, 1F, 0xCC5CE8FF, true, 5, 1.00F)
    };
    private static final E[] MECHA_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 5.2F, 2.7F, 0xFF2E3446, false, 0, 0.00F),
        new E(-2.8F, 6.2F, -2.8F, 2.8F, 12.4F, 2.8F, 0xFFE6E8F0, false, 0, 0.00F),
        new E(-1.7F, 4.6F, -3.1F, 1.7F, 6.9F, -2.6F, 0xFF8A93A3, false, 0, 0.00F),
        new E(-2.85F, 10.9F, -3.5F, 2.85F, 12.45F, -2.8F, 0xFF2E3446, false, 0, 0.00F),
        new E(-0.6F, 5.2F, -3.22F, 0.6F, 6.3F, -3.1F, 0xFF5CE8FF, true, 2, 2.00F),
        new E(-1.2F, 12.4F, -1.2F, 1.2F, 15F, 1.2F, 0xBF5CE8FF, true, 5, 2.00F)
    };
    private static final E[] SAMURAI_HEAD = {
        new E(-4.9F, -8.9F, -4.9F, 4.9F, -7.2F, 4.9F, 0xFFA81C1C, false, 0, 0.00F),
        new E(4.1F, -7.2F, -4.9F, 4.9F, -0.6F, 4.9F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, -4.1F, -0.6F, 4.9F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-4.9F, -7.2F, 4.1F, 4.9F, -0.6F, 4.9F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, 4.9F, -5.7F, -4.1F, 0xFFA81C1C, false, 0, 0.00F),
        new E(2.4F, -5.7F, -4.95F, 4.9F, -0.6F, -4.1F, 0xFF1A1A1E, false, 0, 0.00F),
        new E(-4.9F, -5.7F, -4.95F, -2.4F, -0.6F, -4.1F, 0xFF1A1A1E, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, 5.05F, -6.9F, -4.7F, 0xFFD9A437, false, 0, 0.00F),
        new E(-5.05F, -7.4F, 4.7F, 5.05F, -6.9F, 5.05F, 0xFFD9A437, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, -4.7F, -6.9F, 5.05F, 0xFFD9A437, false, 0, 0.00F),
        new E(4.7F, -7.4F, -5.05F, 5.05F, -6.9F, 5.05F, 0xFFD9A437, false, 0, 0.00F),
        new E(-2.4F, -3.6F, -4.95F, 2.4F, -0.6F, -4.3F, 0xFF1A1A1E, false, 0, 0.00F),
        new E(0.7F, -5.3F, -5F, 2.9F, -4.5F, -4.9F, 0xFFFF3A3A, true, 2, 0.00F),
        new E(-2.9F, -5.3F, -5F, -0.7F, -4.5F, -4.9F, 0xFFFF3A3A, true, 2, 0.00F),
        new E(4.9F, -7.6F, -3.5F, 7F, -6.2F, 4.5F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-7F, -7.6F, -3.5F, -4.9F, -6.2F, 4.5F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-6F, -7.2F, 4.8F, 6F, -3F, 5.6F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-1.55F, -11.8F, -5.2F, -0.45F, -8.9F, -4.7F, 0xFFD9A437, false, 0, 0.00F),
        new E(-2.65F, -10.8F, -5.2F, -1.55F, -8.9F, -4.7F, 0xFFD9A437, false, 0, 0.00F),
        new E(-3.75F, -9.8F, -5.2F, -2.65F, -8.9F, -4.7F, 0xFFD9A437, false, 0, 0.00F),
        new E(0.45F, -11.8F, -5.2F, 1.55F, -8.9F, -4.7F, 0xFFD9A437, false, 0, 0.00F),
        new E(1.55F, -10.8F, -5.2F, 2.65F, -8.9F, -4.7F, 0xFFD9A437, false, 0, 0.00F),
        new E(2.65F, -9.8F, -5.2F, 3.75F, -8.9F, -4.7F, 0xFFD9A437, false, 0, 0.00F),
        new E(-0.8F, -9.8F, -5.3F, 0.8F, -8.6F, -4.7F, 0xFFD9A437, false, 0, 0.00F)
    };
    private static final E[] SAMURAI_CHEST = {
        new E(-4.8F, -0.4F, -2.8F, 4.8F, 8.6F, 2.8F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-3.7F, 8.6F, -2.7F, 3.7F, 11.2F, 2.7F, 0xFF1A1A1E, false, 0, 0.00F),
        new E(-5F, -0.7F, -3F, 5F, 0.6F, 3F, 0xFFD9A437, false, 0, 0.00F),
        new E(-4.9F, 11.2F, -2.9F, 4.9F, 12.4F, 2.9F, 0xFFD9A437, false, 0, 0.00F),
        new E(-0.6F, 8.8F, -2.85F, 0.6F, 11F, -2.7F, 0xFFD9A437, false, 0, 0.00F),
        new E(-1.1F, 2F, -3F, 1.1F, 4.4F, -2.82F, 0xFFFF3A3A, true, 2, 0.00F),
        new E(-4.95F, 1.5F, -2.95F, 4.95F, 1.95F, 2.95F, 0xFFD9A437, false, 0, 0.00F),
        new E(-4.95F, 3.5F, -2.95F, 4.95F, 3.95F, 2.95F, 0xFFD9A437, false, 0, 0.00F),
        new E(-4.95F, 5.5F, -2.95F, 4.95F, 5.95F, 2.95F, 0xFFD9A437, false, 0, 0.00F),
        new E(-4.95F, 7.5F, -2.95F, 4.95F, 7.95F, 2.95F, 0xFFD9A437, false, 0, 0.00F),
        new E(-4.9F, 12.4F, -2.9F, 4.9F, 15F, 2.9F, 0xFF1A1A1E, false, 0, 0.00F),
        new E(-3.6F, 12.4F, -2.95F, -1.4F, 14.8F, -2.85F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-1.2F, 12.4F, -2.95F, 1F, 14.8F, -2.85F, 0xFFA81C1C, false, 0, 0.00F),
        new E(1.2F, 12.4F, -2.95F, 3.4F, 14.8F, -2.85F, 0xFFA81C1C, false, 0, 0.00F)
    };
    private static final E[] SAMURAI_ARM = {
        new E(-4.6F, -3F, -3.2F, 1.8F, 1.2F, 3.2F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-4.7F, -0.3F, -3.3F, 1.9F, 0.3F, 3.3F, 0xFFD9A437, false, 0, 0.00F),
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 5.4F, 2.7F, 0xFF1A1A1E, false, 0, 0.00F),
        new E(-3.8F, 5.4F, -2.8F, 1.8F, 10.5F, 2.8F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-3.85F, 5.4F, -2.85F, 1.85F, 6F, 2.85F, 0xFFD9A437, false, 0, 0.00F),
        new E(-3.92F, 7F, -0.5F, -3.84F, 9.6F, 0.5F, 0xFFFF3A3A, true, 2, 1.00F),
        new E(-5.4F, -2.6F, -3.4F, -4F, -1F, 3.4F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-5.7F, -1F, -3.4F, -4F, 0.6F, 3.4F, 0xFF1A1A1E, false, 0, 0.00F),
        new E(-6F, 0.6F, -3.4F, -4F, 2.2F, 3.4F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-5.5F, 2.4F, -3.5F, -5.3F, 2.9F, 3.5F, 0xFFD9A437, false, 0, 0.00F)
    };
    private static final E[] SAMURAI_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 5.2F, 2.7F, 0xFF1A1A1E, false, 0, 0.00F),
        new E(-2.8F, 6.2F, -2.8F, 2.8F, 12.4F, 2.8F, 0xFFA81C1C, false, 0, 0.00F),
        new E(-1.7F, 4.6F, -3.1F, 1.7F, 6.9F, -2.6F, 0xFFD9A437, false, 0, 0.00F),
        new E(-2.85F, 10.9F, -3.5F, 2.85F, 12.45F, -2.8F, 0xFF1A1A1E, false, 0, 0.00F),
        new E(-0.6F, 5.2F, -3.22F, 0.6F, 6.3F, -3.1F, 0xFFFF3A3A, true, 2, 2.00F),
        new E(-2.85F, 1F, -2.85F, 2.85F, 1.4F, 2.85F, 0xFFD9A437, false, 0, 0.00F),
        new E(-2.85F, 3F, -2.85F, 2.85F, 3.4F, 2.85F, 0xFFD9A437, false, 0, 0.00F),
        new E(-2.85F, 5F, -2.85F, 2.85F, 5.4F, 2.85F, 0xFFD9A437, false, 0, 0.00F)
    };
    private static final E[] ANGEL_HEAD = {
        new E(-4.9F, -8.9F, -4.9F, 4.9F, -7.2F, 4.9F, 0xFFF4F4FA, false, 0, 0.00F),
        new E(4.1F, -7.2F, -4.9F, 4.9F, -0.6F, 4.9F, 0xFFF4F4FA, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, -4.1F, -0.6F, 4.9F, 0xFFF4F4FA, false, 0, 0.00F),
        new E(-4.9F, -7.2F, 4.1F, 4.9F, -0.6F, 4.9F, 0xFFF4F4FA, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, 4.9F, -5.7F, -4.1F, 0xFFF4F4FA, false, 0, 0.00F),
        new E(2.4F, -5.7F, -4.95F, 4.9F, -0.6F, -4.1F, 0xFFC8C8D8, false, 0, 0.00F),
        new E(-4.9F, -5.7F, -4.95F, -2.4F, -0.6F, -4.1F, 0xFFC8C8D8, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, 5.05F, -6.9F, -4.7F, 0xFFFFC832, false, 0, 0.00F),
        new E(-5.05F, -7.4F, 4.7F, 5.05F, -6.9F, 5.05F, 0xFFFFC832, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, -4.7F, -6.9F, 5.05F, 0xFFFFC832, false, 0, 0.00F),
        new E(4.7F, -7.4F, -5.05F, 5.05F, -6.9F, 5.05F, 0xFFFFC832, false, 0, 0.00F),
        new E(0.7F, -5.3F, -5F, 2.9F, -4.5F, -4.9F, 0xFFFFF2B0, true, 2, 0.00F),
        new E(-2.9F, -5.3F, -5F, -0.7F, -4.5F, -4.9F, 0xFFFFF2B0, true, 2, 0.00F),
        new E(-6.8F, -8F, -1F, -4.9F, -7F, 0F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(-7.45F, -6.7F, -0.4F, -4.9F, -5.7F, 0.6F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(-7.6F, -5.4F, 0.2F, -4.9F, -4.4F, 1.2F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(-7.25F, -4.1F, 0.8F, -4.9F, -3.1F, 1.8F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(4.9F, -8F, -1F, 6.8F, -7F, 0F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(4.9F, -6.7F, -0.4F, 7.45F, -5.7F, 0.6F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(4.9F, -5.4F, 0.2F, 7.6F, -4.4F, 1.2F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(4.9F, -4.1F, 0.8F, 7.25F, -3.1F, 1.8F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(3.65F, -12.3F, -0.55F, 4.75F, -11.7F, 0.55F, 0xFFFFE070, true, 4, 0.00F),
        new E(3.087F, -12.3F, 1.55F, 4.187F, -11.7F, 2.65F, 0xFFFFE070, true, 4, 0.00F),
        new E(1.55F, -12.3F, 3.087F, 2.65F, -11.7F, 4.187F, 0xFFFFE070, true, 4, 0.00F),
        new E(-0.55F, -12.3F, 3.65F, 0.55F, -11.7F, 4.75F, 0xFFFFE070, true, 4, 0.00F),
        new E(-2.65F, -12.3F, 3.087F, -1.55F, -11.7F, 4.187F, 0xFFFFE070, true, 4, 0.00F),
        new E(-4.187F, -12.3F, 1.55F, -3.087F, -11.7F, 2.65F, 0xFFFFE070, true, 4, 0.00F),
        new E(-4.75F, -12.3F, -0.55F, -3.65F, -11.7F, 0.55F, 0xFFFFE070, true, 4, 0.00F),
        new E(-4.187F, -12.3F, -2.65F, -3.087F, -11.7F, -1.55F, 0xFFFFE070, true, 4, 0.00F),
        new E(-2.65F, -12.3F, -4.187F, -1.55F, -11.7F, -3.087F, 0xFFFFE070, true, 4, 0.00F),
        new E(-0.55F, -12.3F, -4.75F, 0.55F, -11.7F, -3.65F, 0xFFFFE070, true, 4, 0.00F),
        new E(1.55F, -12.3F, -4.187F, 2.65F, -11.7F, -3.087F, 0xFFFFE070, true, 4, 0.00F),
        new E(3.087F, -12.3F, -2.65F, 4.187F, -11.7F, -1.55F, 0xFFFFE070, true, 4, 0.00F)
    };
    private static final E[] ANGEL_CHEST = {
        new E(-4.8F, -0.4F, -2.8F, 4.8F, 8.6F, 2.8F, 0xFFF4F4FA, false, 0, 0.00F),
        new E(-3.7F, 8.6F, -2.7F, 3.7F, 11.2F, 2.7F, 0xFFC8C8D8, false, 0, 0.00F),
        new E(-5F, -0.7F, -3F, 5F, 0.6F, 3F, 0xFFFFC832, false, 0, 0.00F),
        new E(-4.9F, 11.2F, -2.9F, 4.9F, 12.4F, 2.9F, 0xFFFFC832, false, 0, 0.00F),
        new E(-0.6F, 8.8F, -2.85F, 0.6F, 11F, -2.7F, 0xFFFFC832, false, 0, 0.00F),
        new E(-1.1F, 2F, -3F, 1.1F, 4.4F, -2.82F, 0xFFFFF2B0, true, 2, 0.00F),
        new E(-4F, 1F, 2.8F, -1F, 2F, 3.6F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(-5.3F, 2.6F, 2.8F, -1F, 3.6F, 3.9F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(-6.6F, 4.2F, 2.8F, -1F, 5.2F, 4.2F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(-7.9F, 5.8F, 2.8F, -1F, 6.8F, 4.5F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(1F, 1F, 2.8F, 4F, 2F, 3.6F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(1F, 2.6F, 2.8F, 5.3F, 3.6F, 3.9F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(1F, 4.2F, 2.8F, 6.6F, 5.2F, 4.2F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(1F, 5.8F, 2.8F, 7.9F, 6.8F, 4.5F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(-0.3F, 1F, -3.05F, 0.3F, 6F, -2.9F, 0xFFFFC832, true, 2, 0.00F),
        new E(-1.6F, 2.2F, -3.05F, 1.6F, 2.8F, -2.9F, 0xFFFFC832, true, 2, 0.00F)
    };
    private static final E[] ANGEL_ARM = {
        new E(-4.6F, -3F, -3.2F, 1.8F, 1.2F, 3.2F, 0xFFF4F4FA, false, 0, 0.00F),
        new E(-4.7F, -0.3F, -3.3F, 1.9F, 0.3F, 3.3F, 0xFFFFC832, false, 0, 0.00F),
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 5.4F, 2.7F, 0xFFC8C8D8, false, 0, 0.00F),
        new E(-3.8F, 5.4F, -2.8F, 1.8F, 10.5F, 2.8F, 0xFFF4F4FA, false, 0, 0.00F),
        new E(-3.85F, 5.4F, -2.85F, 1.85F, 6F, 2.85F, 0xFFFFC832, false, 0, 0.00F),
        new E(-3.92F, 7F, -0.5F, -3.84F, 9.6F, 0.5F, 0xFFFFF2B0, true, 2, 1.00F),
        new E(-5.2F, -3.4F, -3F, -4.6F, -2.4F, 3F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(-5.4F, -2.2F, -3F, -4.6F, -1.2F, 3F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(-5.6F, -1F, -3F, -4.6F, 0F, 3F, 0xFFFFFFFF, false, 0, 0.00F)
    };
    private static final E[] ANGEL_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 5.2F, 2.7F, 0xFFC8C8D8, false, 0, 0.00F),
        new E(-2.8F, 6.2F, -2.8F, 2.8F, 12.4F, 2.8F, 0xFFF4F4FA, false, 0, 0.00F),
        new E(-1.7F, 4.6F, -3.1F, 1.7F, 6.9F, -2.6F, 0xFFFFC832, false, 0, 0.00F),
        new E(-2.85F, 10.9F, -3.5F, 2.85F, 12.45F, -2.8F, 0xFFC8C8D8, false, 0, 0.00F),
        new E(-0.6F, 5.2F, -3.22F, 0.6F, 6.3F, -3.1F, 0xFFFFF2B0, true, 2, 2.00F),
        new E(2.8F, 7F, -0.3F, 3.8F, 10F, 1.5F, 0xFFFFFFFF, false, 0, 0.00F),
        new E(-3.8F, 7F, -0.3F, -2.8F, 10F, 1.5F, 0xFFFFFFFF, false, 0, 0.00F)
    };
    private static final E[] FROST_HEAD = {
        new E(-4.9F, -8.9F, -4.9F, 4.9F, -7.2F, 4.9F, 0xFFBFE6F5, false, 0, 0.00F),
        new E(4.1F, -7.2F, -4.9F, 4.9F, -0.6F, 4.9F, 0xFFBFE6F5, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, -4.1F, -0.6F, 4.9F, 0xFFBFE6F5, false, 0, 0.00F),
        new E(-4.9F, -7.2F, 4.1F, 4.9F, -0.6F, 4.9F, 0xFFBFE6F5, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, 4.9F, -5.7F, -4.1F, 0xFFBFE6F5, false, 0, 0.00F),
        new E(2.4F, -5.7F, -4.95F, 4.9F, -0.6F, -4.1F, 0xFF7FB8D6, false, 0, 0.00F),
        new E(-4.9F, -5.7F, -4.95F, -2.4F, -0.6F, -4.1F, 0xFF7FB8D6, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, 5.05F, -6.9F, -4.7F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(-5.05F, -7.4F, 4.7F, 5.05F, -6.9F, 5.05F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, -4.7F, -6.9F, 5.05F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(4.7F, -7.4F, -5.05F, 5.05F, -6.9F, 5.05F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(-2.4F, -3.6F, -4.95F, 2.4F, -0.6F, -4.3F, 0xFF7FB8D6, false, 0, 0.00F),
        new E(0.7F, -5.3F, -5F, 2.9F, -4.5F, -4.9F, 0xFF8FF6FF, true, 2, 0.00F),
        new E(-2.9F, -5.3F, -5F, -0.7F, -4.5F, -4.9F, 0xFF8FF6FF, true, 2, 0.00F),
        new E(-4.45F, -10.9F, -4.4F, -3.55F, -8.9F, -3.6F, 0xCC8FF6FF, true, 2, 0.00F),
        new E(-3.12F, -11.8F, -4.4F, -2.22F, -8.9F, -3.6F, 0xCC8FF6FF, true, 2, 1.00F),
        new E(-1.79F, -12.7F, -4.4F, -0.89F, -8.9F, -3.6F, 0xCC8FF6FF, true, 2, 2.00F),
        new E(-0.46F, -13.6F, -4.4F, 0.44F, -8.9F, -3.6F, 0xCC8FF6FF, true, 2, 3.00F),
        new E(0.87F, -12.7F, -4.4F, 1.77F, -8.9F, -3.6F, 0xCC8FF6FF, true, 2, 4.00F),
        new E(2.2F, -11.8F, -4.4F, 3.1F, -8.9F, -3.6F, 0xCC8FF6FF, true, 2, 5.00F),
        new E(3.53F, -10.9F, -4.4F, 4.43F, -8.9F, -3.6F, 0xCC8FF6FF, true, 2, 6.00F)
    };
    private static final E[] FROST_CHEST = {
        new E(-4.8F, -0.4F, -2.8F, 4.8F, 8.6F, 2.8F, 0xFFBFE6F5, false, 0, 0.00F),
        new E(-3.7F, 8.6F, -2.7F, 3.7F, 11.2F, 2.7F, 0xFF7FB8D6, false, 0, 0.00F),
        new E(-5F, -0.7F, -3F, 5F, 0.6F, 3F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(-4.9F, 11.2F, -2.9F, 4.9F, 12.4F, 2.9F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(-0.6F, 8.8F, -2.85F, 0.6F, 11F, -2.7F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(-1.1F, 2F, -3F, 1.1F, 4.4F, -2.82F, 0xFF8FF6FF, true, 2, 0.00F),
        new E(-5.2F, -1.2F, -3.3F, 5.2F, 1F, 3.3F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(-3F, 1F, 2.8F, -1.8F, 3.54F, 4.6F, 0xCC8FF6FF, true, 2, 0.00F),
        new E(-0.6F, 1F, 2.8F, 0.6F, 4.5F, 4.6F, 0xCC8FF6FF, true, 2, 1.00F),
        new E(1.8F, 1F, 2.8F, 3F, 3.54F, 4.6F, 0xCC8FF6FF, true, 2, 2.00F)
    };
    private static final E[] FROST_ARM = {
        new E(-4.6F, -3F, -3.2F, 1.8F, 1.2F, 3.2F, 0xFFBFE6F5, false, 0, 0.00F),
        new E(-4.7F, -0.3F, -3.3F, 1.9F, 0.3F, 3.3F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 5.4F, 2.7F, 0xFF7FB8D6, false, 0, 0.00F),
        new E(-3.8F, 5.4F, -2.8F, 1.8F, 10.5F, 2.8F, 0xFFBFE6F5, false, 0, 0.00F),
        new E(-3.85F, 5.4F, -2.85F, 1.85F, 6F, 2.85F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(-3.92F, 7F, -0.5F, -3.84F, 9.6F, 0.5F, 0xFF8FF6FF, true, 2, 1.00F),
        new E(-4F, -6.6F, -0.5F, -3.2F, -3F, 0.5F, 0xCC9FEFFF, true, 2, 0.00F),
        new E(-2.4F, -5.8F, -0.5F, -1.6F, -3F, 0.5F, 0xCC9FEFFF, true, 2, 1.00F),
        new E(-0.8F, -5F, -0.5F, 0F, -3F, 0.5F, 0xCC9FEFFF, true, 2, 2.00F)
    };
    private static final E[] FROST_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 5.2F, 2.7F, 0xFF7FB8D6, false, 0, 0.00F),
        new E(-2.8F, 6.2F, -2.8F, 2.8F, 12.4F, 2.8F, 0xFFBFE6F5, false, 0, 0.00F),
        new E(-1.7F, 4.6F, -3.1F, 1.7F, 6.9F, -2.6F, 0xFFF4FBFF, false, 0, 0.00F),
        new E(-2.85F, 10.9F, -3.5F, 2.85F, 12.45F, -2.8F, 0xFF7FB8D6, false, 0, 0.00F),
        new E(-0.6F, 5.2F, -3.22F, 0.6F, 6.3F, -3.1F, 0xFF8FF6FF, true, 2, 2.00F),
        new E(-2.45F, 12.4F, -3.2F, -1.75F, 13.4F, -2.6F, 0xCC9FEFFF, true, 2, -2.10F),
        new E(-0.35F, 12.4F, -3.2F, 0.35F, 13.4F, -2.6F, 0xCC9FEFFF, true, 2, 0.00F),
        new E(1.75F, 12.4F, -3.2F, 2.45F, 13.4F, -2.6F, 0xCC9FEFFF, true, 2, 2.10F)
    };
    private static final E[] INFERNO_HEAD = {
        new E(-4.9F, -8.9F, -4.9F, 4.9F, -7.2F, 4.9F, 0xFF1E1422, false, 0, 0.00F),
        new E(4.1F, -7.2F, -4.9F, 4.9F, -0.6F, 4.9F, 0xFF1E1422, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, -4.1F, -0.6F, 4.9F, 0xFF1E1422, false, 0, 0.00F),
        new E(-4.9F, -7.2F, 4.1F, 4.9F, -0.6F, 4.9F, 0xFF1E1422, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, 4.9F, -5.7F, -4.1F, 0xFF1E1422, false, 0, 0.00F),
        new E(2.4F, -5.7F, -4.95F, 4.9F, -0.6F, -4.1F, 0xFF0E0A10, false, 0, 0.00F),
        new E(-4.9F, -5.7F, -4.95F, -2.4F, -0.6F, -4.1F, 0xFF0E0A10, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, 5.05F, -6.9F, -4.7F, 0xFF3A1A12, false, 0, 0.00F),
        new E(-5.05F, -7.4F, 4.7F, 5.05F, -6.9F, 5.05F, 0xFF3A1A12, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, -4.7F, -6.9F, 5.05F, 0xFF3A1A12, false, 0, 0.00F),
        new E(4.7F, -7.4F, -5.05F, 5.05F, -6.9F, 5.05F, 0xFF3A1A12, false, 0, 0.00F),
        new E(-2.4F, -3.6F, -4.95F, 2.4F, -0.6F, -4.3F, 0xFF0E0A10, false, 0, 0.00F),
        new E(0.7F, -5.3F, -5F, 2.9F, -4.5F, -4.9F, 0xFFFF7A1A, true, 2, 0.00F),
        new E(-2.9F, -5.3F, -5F, -0.7F, -4.5F, -4.9F, 0xFFFF7A1A, true, 2, 0.00F),
        new E(-5.3F, -10F, -1.2F, -3.9F, -8.5F, 0.2F, 0xFF961419, false, 0, 0.00F),
        new E(-5.75F, -11.5F, -1.2F, -4.65F, -10F, 0.2F, 0xFF961419, false, 0, 0.00F),
        new E(-6.2F, -12.8F, -1.2F, -5.4F, -11.3F, 0.2F, 0xFF961419, false, 0, 0.00F),
        new E(-6.65F, -13.9F, -1.2F, -6.15F, -12.4F, 0.2F, 0xFF2A0405, false, 0, 0.00F),
        new E(3.9F, -10F, -1.2F, 5.3F, -8.5F, 0.2F, 0xFF961419, false, 0, 0.00F),
        new E(4.65F, -11.5F, -1.2F, 5.75F, -10F, 0.2F, 0xFF961419, false, 0, 0.00F),
        new E(5.4F, -12.8F, -1.2F, 6.2F, -11.3F, 0.2F, 0xFF961419, false, 0, 0.00F),
        new E(6.15F, -13.9F, -1.2F, 6.65F, -12.4F, 0.2F, 0xFF2A0405, false, 0, 0.00F),
        new E(-2.8F, -11.6F, -0.5F, -2F, -8.9F, 0.5F, 0xFFFF7A1A, true, 3, 0.00F),
        new E(-1.6F, -11.6F, -0.5F, -0.8F, -8.9F, 0.5F, 0xFFFF7A1A, true, 3, 1.30F),
        new E(-0.4F, -11.6F, -0.5F, 0.4F, -8.9F, 0.5F, 0xFFFF7A1A, true, 3, 2.60F),
        new E(0.8F, -11.6F, -0.5F, 1.6F, -8.9F, 0.5F, 0xFFFF7A1A, true, 3, 3.90F),
        new E(2F, -11.6F, -0.5F, 2.8F, -8.9F, 0.5F, 0xFFFF7A1A, true, 3, 5.20F),
        new E(-2.4F, -1.6F, -5F, 2.4F, -1.2F, -4.9F, 0xFFFF7A1A, true, 2, 0.00F)
    };
    private static final E[] INFERNO_CHEST = {
        new E(-4.8F, -0.4F, -2.8F, 4.8F, 8.6F, 2.8F, 0xFF1E1422, false, 0, 0.00F),
        new E(-3.7F, 8.6F, -2.7F, 3.7F, 11.2F, 2.7F, 0xFF0E0A10, false, 0, 0.00F),
        new E(-5F, -0.7F, -3F, 5F, 0.6F, 3F, 0xFF3A1A12, false, 0, 0.00F),
        new E(-4.9F, 11.2F, -2.9F, 4.9F, 12.4F, 2.9F, 0xFF3A1A12, false, 0, 0.00F),
        new E(-0.6F, 8.8F, -2.85F, 0.6F, 11F, -2.7F, 0xFF3A1A12, false, 0, 0.00F),
        new E(-1.1F, 2F, -3F, 1.1F, 4.4F, -2.82F, 0xFFFF7A1A, true, 2, 0.00F),
        new E(-3.15F, 1F, -2.98F, -1.45F, 3F, -2.86F, 0xFFFF6A1A, true, 2, 0.00F),
        new E(-2.75F, 3F, -2.98F, -1.45F, 5.5F, -2.86F, 0xFFFF6A1A, true, 2, 0.00F),
        new E(-2.75F, 5.5F, -2.98F, -0.45F, 8F, -2.86F, 0xFFFF6A1A, true, 2, 0.00F),
        new E(1.05F, 0.6F, -2.98F, 2.75F, 3.4F, -2.86F, 0xFFFF6A1A, true, 2, 0.00F),
        new E(1.05F, 3.4F, -2.98F, 3.15F, 6F, -2.86F, 0xFFFF6A1A, true, 2, 0.00F)
    };
    private static final E[] INFERNO_ARM = {
        new E(-4.6F, -3F, -3.2F, 1.8F, 1.2F, 3.2F, 0xFF1E1422, false, 0, 0.00F),
        new E(-4.7F, -0.3F, -3.3F, 1.9F, 0.3F, 3.3F, 0xFF3A1A12, false, 0, 0.00F),
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 5.4F, 2.7F, 0xFF0E0A10, false, 0, 0.00F),
        new E(-3.8F, 5.4F, -2.8F, 1.8F, 10.5F, 2.8F, 0xFF1E1422, false, 0, 0.00F),
        new E(-3.85F, 5.4F, -2.85F, 1.85F, 6F, 2.85F, 0xFF3A1A12, false, 0, 0.00F),
        new E(-3.92F, 7F, -0.5F, -3.84F, 9.6F, 0.5F, 0xFFFF7A1A, true, 2, 1.00F),
        new E(-4.2F, -6.4F, -0.7F, -3.2F, -3F, 0.7F, 0xFFFF7A1A, true, 3, 0.00F),
        new E(-2.6F, -6.4F, -0.7F, -1.6F, -3F, 0.7F, 0xFFFF7A1A, true, 3, 1.70F),
        new E(-1F, -6.4F, -0.7F, 0F, -3F, 0.7F, 0xFFFF7A1A, true, 3, 3.40F),
        new E(0.6F, -6.4F, -0.7F, 1.6F, -3F, 0.7F, 0xFFFF7A1A, true, 3, 5.10F)
    };
    private static final E[] INFERNO_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 5.2F, 2.7F, 0xFF0E0A10, false, 0, 0.00F),
        new E(-2.8F, 6.2F, -2.8F, 2.8F, 12.4F, 2.8F, 0xFF1E1422, false, 0, 0.00F),
        new E(-1.7F, 4.6F, -3.1F, 1.7F, 6.9F, -2.6F, 0xFF3A1A12, false, 0, 0.00F),
        new E(-2.85F, 10.9F, -3.5F, 2.85F, 12.45F, -2.8F, 0xFF0E0A10, false, 0, 0.00F),
        new E(-0.6F, 5.2F, -3.22F, 0.6F, 6.3F, -3.1F, 0xFFFF7A1A, true, 2, 2.00F),
        new E(-1F, 7F, -2.98F, -0.7F, 11F, -2.86F, 0xFFFF6A1A, true, 2, 1.00F)
    };
    private static final E[] DRUID_HEAD = {
        new E(-4.9F, -8.9F, -4.9F, 4.9F, -7.2F, 4.9F, 0xFF6B4A2A, false, 0, 0.00F),
        new E(4.1F, -7.2F, -4.9F, 4.9F, -0.6F, 4.9F, 0xFF6B4A2A, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, -4.1F, -0.6F, 4.9F, 0xFF6B4A2A, false, 0, 0.00F),
        new E(-4.9F, -7.2F, 4.1F, 4.9F, -0.6F, 4.9F, 0xFF6B4A2A, false, 0, 0.00F),
        new E(-4.9F, -7.2F, -4.9F, 4.9F, -5.7F, -4.1F, 0xFF6B4A2A, false, 0, 0.00F),
        new E(2.4F, -5.7F, -4.95F, 4.9F, -0.6F, -4.1F, 0xFF3E2A16, false, 0, 0.00F),
        new E(-4.9F, -5.7F, -4.95F, -2.4F, -0.6F, -4.1F, 0xFF3E2A16, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, 5.05F, -6.9F, -4.7F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(-5.05F, -7.4F, 4.7F, 5.05F, -6.9F, 5.05F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(-5.05F, -7.4F, -5.05F, -4.7F, -6.9F, 5.05F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(4.7F, -7.4F, -5.05F, 5.05F, -6.9F, 5.05F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(0.7F, -5.3F, -5F, 2.9F, -4.5F, -4.9F, 0xFF35FF9A, true, 2, 0.00F),
        new E(-2.9F, -5.3F, -5F, -0.7F, -4.5F, -4.9F, 0xFF35FF9A, true, 2, 0.00F),
        new E(-3.8F, -12F, -0.4F, -3F, -8.9F, 0.4F, 0xFF8A6A42, false, 0, 0.00F),
        new E(-5.6F, -11.4F, -0.4F, -3F, -10.7F, 0.4F, 0xFF8A6A42, false, 0, 0.00F),
        new E(-5.6F, -13F, -0.4F, -4.9F, -10.7F, 0.4F, 0xFF8A6A42, false, 0, 0.00F),
        new E(-3F, -14F, -0.4F, -2F, -11.4F, 0.4F, 0xFF8A6A42, false, 0, 0.00F),
        new E(3F, -12F, -0.4F, 3.8F, -8.9F, 0.4F, 0xFF8A6A42, false, 0, 0.00F),
        new E(3F, -11.4F, -0.4F, 5.6F, -10.7F, 0.4F, 0xFF8A6A42, false, 0, 0.00F),
        new E(4.9F, -13F, -0.4F, 5.6F, -10.7F, 0.4F, 0xFF8A6A42, false, 0, 0.00F),
        new E(2F, -14F, -0.4F, 3F, -11.4F, 0.4F, 0xFF8A6A42, false, 0, 0.00F),
        new E(-2.8F, -9.4F, -3.6F, -1.2F, -8.9F, -2.4F, 0xFF4CAF50, false, 0, 0.00F),
        new E(0.7F, -9.4F, -3.1F, 2.3F, -8.9F, -1.9F, 0xFF4CAF50, false, 0, 0.00F),
        new E(2.2F, -9.4F, 1.4F, 3.8F, -8.9F, 2.6F, 0xFF4CAF50, false, 0, 0.00F),
        new E(-3.8F, -9.4F, 1.9F, -2.2F, -8.9F, 3.1F, 0xFF4CAF50, false, 0, 0.00F),
        new E(-0.8F, -9.4F, 2.9F, 0.8F, -8.9F, 4.1F, 0xFF4CAF50, false, 0, 0.00F),
        new E(-0.6F, -7.2F, -5.05F, 0.6F, -6F, -4.95F, 0xFF35FF9A, true, 2, 0.00F)
    };
    private static final E[] DRUID_CHEST = {
        new E(-4.8F, -0.4F, -2.8F, 4.8F, 8.6F, 2.8F, 0xFF6B4A2A, false, 0, 0.00F),
        new E(-3.7F, 8.6F, -2.7F, 3.7F, 11.2F, 2.7F, 0xFF3E2A16, false, 0, 0.00F),
        new E(-5F, -0.7F, -3F, 5F, 0.6F, 3F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(-4.9F, 11.2F, -2.9F, 4.9F, 12.4F, 2.9F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(-0.6F, 8.8F, -2.85F, 0.6F, 11F, -2.7F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(-1.1F, 2F, -3F, 1.1F, 4.4F, -2.82F, 0xFF35FF9A, true, 2, 0.00F),
        new E(-6.7F, 1.85F, -0.5F, -5.3F, 2.15F, 0.5F, 0xFF7BD148, false, 4, 0.00F),
        new E(5.3F, 3.85F, -0.5F, 6.7F, 4.15F, 0.5F, 0xFF7BD148, false, 4, 1.50F),
        new E(-6.2F, 7.85F, -0.5F, -4.8F, 8.15F, 0.5F, 0xFF7BD148, false, 4, 3.00F),
        new E(5.1F, 9.85F, -0.5F, 6.5F, 10.15F, 0.5F, 0xFF7BD148, false, 4, 4.50F),
        new E(-3F, 1.4F, -2.95F, 3F, 1.9F, -2.82F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(-3F, 4.8F, -2.95F, 3F, 5.3F, -2.82F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(-3F, 8.2F, -2.95F, 3F, 8.7F, -2.82F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(1.6F, 5.5F, -3F, 2.6F, 7.4F, -2.9F, 0xFF35FF9A, true, 2, 1.50F),
        new E(-2.6F, 5.5F, -3F, -1.6F, 7.4F, -2.9F, 0xFF35FF9A, true, 2, 1.50F)
    };
    private static final E[] DRUID_ARM = {
        new E(-4.6F, -3F, -3.2F, 1.8F, 1.2F, 3.2F, 0xFF6B4A2A, false, 0, 0.00F),
        new E(-4.7F, -0.3F, -3.3F, 1.9F, 0.3F, 3.3F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 5.4F, 2.7F, 0xFF3E2A16, false, 0, 0.00F),
        new E(-3.8F, 5.4F, -2.8F, 1.8F, 10.5F, 2.8F, 0xFF6B4A2A, false, 0, 0.00F),
        new E(-3.85F, 5.4F, -2.85F, 1.85F, 6F, 2.85F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(-3.92F, 7F, -0.5F, -3.84F, 9.6F, 0.5F, 0xFF35FF9A, true, 2, 1.00F),
        new E(-5F, -3.6F, -2F, -3F, -3F, 2F, 0xFF4CAF50, false, 0, 0.00F),
        new E(-3.92F, 6.2F, -1.5F, -3.84F, 6.8F, 1.5F, 0xFF35FF9A, true, 2, 2.00F)
    };
    private static final E[] DRUID_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 5.2F, 2.7F, 0xFF3E2A16, false, 0, 0.00F),
        new E(-2.8F, 6.2F, -2.8F, 2.8F, 12.4F, 2.8F, 0xFF6B4A2A, false, 0, 0.00F),
        new E(-1.7F, 4.6F, -3.1F, 1.7F, 6.9F, -2.6F, 0xFF2E8B3A, false, 0, 0.00F),
        new E(-2.85F, 10.9F, -3.5F, 2.85F, 12.45F, -2.8F, 0xFF3E2A16, false, 0, 0.00F),
        new E(-0.6F, 5.2F, -3.22F, 0.6F, 6.3F, -3.1F, 0xFF35FF9A, true, 2, 2.00F)
    };
    private static final E[] SHADOW_HEAD = {
        new E(-4.8F, -9F, -4.8F, 4.8F, -7.4F, 4.8F, 0xFF141018, false, 0, 0.00F),
        new E(3.6F, -7.4F, -4.8F, 4.8F, 0.4F, 4.8F, 0xFF141018, false, 0, 0.00F),
        new E(-4.8F, -7.4F, -4.8F, -3.6F, 0.4F, 4.8F, 0xFF141018, false, 0, 0.00F),
        new E(-4.8F, -7.4F, 3.6F, 4.8F, 0.4F, 4.8F, 0xFF141018, false, 0, 0.00F),
        new E(-4.8F, -7.4F, -5.2F, 4.8F, -6F, -4.6F, 0xFF141018, false, 0, 0.00F),
        new E(-4.6F, -3.4F, -4.9F, 4.6F, 0.4F, -4.2F, 0xFF0A080C, false, 0, 0.00F),
        new E(-3F, -9.6F, 3F, 3F, -8.4F, 6.2F, 0xFF141018, false, 0, 0.00F),
        new E(1F, -5.2F, -4.95F, 3F, -4.4F, -4.85F, 0xFFB04CFF, true, 2, 0.00F),
        new E(-3F, -5.2F, -4.95F, -1F, -4.4F, -4.85F, 0xFFB04CFF, true, 2, 0.00F)
    };
    private static final E[] SHADOW_CHEST = {
        new E(-4.8F, -0.4F, -2.8F, 4.8F, 8.6F, 2.8F, 0xFF141018, false, 0, 0.00F),
        new E(-3.7F, 8.6F, -2.7F, 3.7F, 11.2F, 2.7F, 0xFF0A080C, false, 0, 0.00F),
        new E(-5F, -0.7F, -3F, 5F, 0.6F, 3F, 0xFF5A2A7A, false, 0, 0.00F),
        new E(-4.9F, 11.2F, -2.9F, 4.9F, 12.4F, 2.9F, 0xFF5A2A7A, false, 0, 0.00F),
        new E(-0.6F, 8.8F, -2.85F, 0.6F, 11F, -2.7F, 0xFF5A2A7A, false, 0, 0.00F),
        new E(-1.1F, 2F, -3F, 1.1F, 4.4F, -2.82F, 0xFFB04CFF, true, 2, 0.00F),
        new E(-5F, -0.8F, -3.2F, 5F, 1.4F, 3.2F, 0xFF5A2A7A, false, 0, 0.00F),
        new E(3F, 1.4F, -3.3F, 4.4F, 7F, -3.1F, 0xFF5A2A7A, false, 4, 0.00F)
    };
    private static final E[] SHADOW_ARM = {
        new E(-4.6F, -3F, -3.2F, 1.8F, 1.2F, 3.2F, 0xFF141018, false, 0, 0.00F),
        new E(-4.7F, -0.3F, -3.3F, 1.9F, 0.3F, 3.3F, 0xFF5A2A7A, false, 0, 0.00F),
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 5.4F, 2.7F, 0xFF0A080C, false, 0, 0.00F),
        new E(-3.8F, 5.4F, -2.8F, 1.8F, 10.5F, 2.8F, 0xFF141018, false, 0, 0.00F),
        new E(-3.85F, 5.4F, -2.85F, 1.85F, 6F, 2.85F, 0xFF5A2A7A, false, 0, 0.00F),
        new E(-3.92F, 7F, -0.5F, -3.84F, 9.6F, 0.5F, 0xFFB04CFF, true, 2, 1.00F),
        new E(-4.4F, 5.6F, -0.25F, -3.8F, 13F, 0.25F, 0xD8B04CFF, true, 2, 0.00F),
        new E(-4.6F, 5.6F, -0.6F, -3.7F, 6.4F, 0.6F, 0xFF2A2A30, false, 0, 0.00F)
    };
    private static final E[] SHADOW_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 5.2F, 2.7F, 0xFF0A080C, false, 0, 0.00F),
        new E(-2.8F, 6.2F, -2.8F, 2.8F, 12.4F, 2.8F, 0xFF141018, false, 0, 0.00F),
        new E(-1.7F, 4.6F, -3.1F, 1.7F, 6.9F, -2.6F, 0xFF5A2A7A, false, 0, 0.00F),
        new E(-2.85F, 10.9F, -3.5F, 2.85F, 12.45F, -2.8F, 0xFF0A080C, false, 0, 0.00F),
        new E(-0.6F, 5.2F, -3.22F, 0.6F, 6.3F, -3.1F, 0xFFB04CFF, true, 2, 2.00F)
    };
    private static final E[] PET_DRAGON = {
        new E(-1.5F, -1.5F, -2F, 1.5F, 1.5F, 2F, 0xFFC0302A, false, 0, 0.00F),
        new E(-1.2F, -3.5F, -4.2F, 1.2F, -0.8F, -1.6F, 0xFFC0302A, false, 0, 0.00F),
        new E(-1F, -2.8F, -5.4F, 1F, -1.4F, -4.2F, 0xFFA0281F, false, 0, 0.00F),
        new E(0.3F, -3F, -4.25F, 0.9F, -2.4F, -4.15F, 0xFFFFD25A, true, 2, 0.00F),
        new E(-0.9F, -3F, -4.25F, -0.3F, -2.4F, -4.15F, 0xFFFFD25A, true, 2, 0.00F),
        new E(0.6F, -4.6F, -2.4F, 1F, -3.5F, -1.8F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(-1F, -4.6F, -2.4F, -0.6F, -3.5F, -1.8F, 0xFFE9DEC4, false, 0, 0.00F),
        new E(1.5F, -1.4F, -1F, 5F, -1F, 1.4F, 0xFF7A1A14, false, 4, 0.00F),
        new E(-5F, -1.4F, -1F, -1.5F, -1F, 1.4F, 0xFF7A1A14, false, 4, 0.00F),
        new E(-0.6F, -0.6F, 2F, 0.6F, 0.6F, 4.5F, 0xFFC0302A, false, 0, 0.00F),
        new E(-0.3F, -0.3F, 4.5F, 0.3F, 0.3F, 6F, 0xFFA0281F, false, 0, 0.00F),
        new E(-0.4F, -0.4F, 6F, 0.4F, 0.4F, 7F, 0xFFFF7A1A, true, 3, 0.00F)
    };
    private static final E[] PET_GHOST = {
        new E(-2.2F, -2.6F, -2.2F, 2.2F, 1.8F, 2.2F, 0xBFF4F8FF, true, 2, 0.00F),
        new E(-2.2F, 1.8F, -2.2F, -1.5F, 3F, 2.2F, 0x99F4F8FF, true, 2, 0.00F),
        new E(-1.1F, 1.8F, -2.2F, -0.4F, 2.4F, 2.2F, 0x99F4F8FF, true, 2, 1.00F),
        new E(0F, 1.8F, -2.2F, 0.7F, 3F, 2.2F, 0x99F4F8FF, true, 2, 2.00F),
        new E(1.1F, 1.8F, -2.2F, 1.8F, 2.4F, 2.2F, 0x99F4F8FF, true, 2, 3.00F),
        new E(0.5F, -1.4F, -2.3F, 1.3F, -0.4F, -2.2F, 0xFF101020, false, 0, 0.00F),
        new E(-1.3F, -1.4F, -2.3F, -0.5F, -0.4F, -2.2F, 0xFF101020, false, 0, 0.00F),
        new E(-0.5F, 0F, -2.3F, 0.5F, 0.6F, -2.2F, 0xFF101020, false, 0, 0.00F)
    };
    private static final E[] PET_DRONE = {
        new E(-2F, -1.4F, -2F, 2F, 1.4F, 2F, 0xFFB8C0CC, false, 0, 0.00F),
        new E(-1.6F, -1F, -2.1F, 1.6F, 0.4F, -2F, 0xFF1A1F2E, false, 0, 0.00F),
        new E(0.4F, -0.8F, -2.2F, 1.2F, 0F, -2.12F, 0xFF5CE8FF, true, 2, 0.00F),
        new E(-1.2F, -0.8F, -2.2F, -0.4F, 0F, -2.12F, 0xFF5CE8FF, true, 2, 0.00F),
        new E(-0.2F, -2.8F, -0.2F, 0.2F, -1.4F, 0.2F, 0xFF6A7080, false, 0, 0.00F),
        new E(-3F, -3F, -0.3F, 3F, -2.8F, 0.3F, 0xFF2E3446, false, 6, 0.00F),
        new E(-0.3F, -3F, -3F, 0.3F, -2.8F, 3F, 0xFF2E3446, false, 6, 0.00F),
        new E(-1F, 1.4F, -1F, 1F, 2.6F, 1F, 0x995CE8FF, true, 5, 0.00F)
    };
    private static final E[] PET_SLIME = {
        new E(-2.2F, -2.2F, -2.2F, 2.2F, 2.2F, 2.2F, 0xB25ED46A, true, 2, 0.00F),
        new E(-1F, -1F, -1F, 1F, 1F, 1F, 0xFF3E9A48, false, 0, 0.00F),
        new E(0.6F, -1F, -2.3F, 1.4F, -0.2F, -2.2F, 0xFF123A16, false, 0, 0.00F),
        new E(-1.4F, -1F, -2.3F, -0.6F, -0.2F, -2.2F, 0xFF123A16, false, 0, 0.00F)
    };
    private static final E[] PET_FIRE = {
        new E(0.7F, -1F, -0.5F, 1.7F, 1.5F, 0.5F, 0xFFFF7A1A, true, 3, 0.00F),
        new E(-0.129F, -1F, 0.641F, 0.871F, 1.5F, 1.641F, 0xFFFF7A1A, true, 3, 1.30F),
        new E(-1.471F, -1F, 0.205F, -0.471F, 1.5F, 1.205F, 0xFFFF7A1A, true, 3, 2.60F),
        new E(-1.471F, -1F, -1.205F, -0.471F, 1.5F, -0.205F, 0xFFFF7A1A, true, 3, 3.90F),
        new E(-0.129F, -1F, -1.641F, 0.871F, 1.5F, -0.641F, 0xFFFF7A1A, true, 3, 5.20F),
        new E(-1F, -0.5F, -1F, 1F, 1.5F, 1F, 0xFFFFF4A0, true, 2, 0.00F),
        new E(-1.4F, 1.5F, -1.4F, 1.4F, 2.2F, 1.4F, 0xFF2A1A12, false, 0, 0.00F)
    };
    private static final E[] PET_FAIRY = {
        new E(-1F, -2.6F, -1F, 1F, 1.4F, 1F, 0xD88FF6FF, true, 6, 0.00F),
        new E(-0.5F, -3.6F, -0.5F, 0.5F, -2.6F, 0.5F, 0xE5FFFFFF, true, 6, 0.00F),
        new E(1F, -2F, 0F, 3.6F, 0.4F, 0.3F, 0x99D46CFF, true, 4, 0.00F),
        new E(-3.6F, -2F, 0F, -1F, 0.4F, 0.3F, 0x99D46CFF, true, 4, 0.00F)
    };
    private static final E[] SOVEREIGN_HEAD = {
        new E(-4.7F, -8.7F, -4.7F, 4.7F, -7.9F, 4.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(-4.7F, -1.3F, -4.7F, 4.7F, -0.5F, 4.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(-4.7F, -7.9F, -4.7F, -3.9F, -1.3F, 4.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(3.9F, -7.9F, -4.7F, 4.7F, -1.3F, 4.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(-3.9F, -7.9F, 3.9F, 3.9F, -1.3F, 4.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(-3.9F, -7.9F, -4.7F, 3.9F, -1.3F, -3.9F, 0xFF0C1216, false, 0, 0.00F),
        new E(-4.8F, -8.85F, -4.8F, 4.8F, -8.4F, 4.8F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-4.85F, -1F, -4.85F, 4.85F, -0.4F, 4.85F, 0xFFE8B84A, false, 0, 0.00F),
        new E(-4.85F, -6.2F, -4.85F, 4.85F, -5.8F, -4.75F, 0xFFE8B84A, false, 0, 0.00F),
        new E(-3.6F, -4.9F, -4.95F, -1F, -3.9F, -4.7F, 0xF23CFFE0, true, 2, 0.00F),
        new E(1F, -4.9F, -4.95F, 3.6F, -3.9F, -4.7F, 0xF23CFFE0, true, 2, 0.00F),
        new E(-0.4F, -5.8F, -4.95F, 0.4F, -1F, -4.75F, 0xFF16222A, false, 0, 0.00F),
        new E(-2.6F, -2.6F, -4.92F, 2.6F, -2.2F, -4.75F, 0xC81FB8C8, true, 2, 1.50F),
        new E(-2.6F, -1.8F, -4.92F, 2.6F, -1.4F, -4.75F, 0xC81FB8C8, true, 2, 2.00F),
        new E(-4.3F, -10.05F, -2.1F, -2.1F, -8.8F, 0.1F, 0xFF16222A, false, 0, 0.00F),
        new E(-4.68F, -11.3F, -2.28F, -2.82F, -10.05F, -0.42F, 0xFF16222A, false, 0, 0.00F),
        new E(-4.261F, -11.35F, -2.327F, -3.239F, -10F, -2.234F, 0xF23CFFE0, true, 2, 0.60F),
        new E(-5.06F, -12.55F, -2.46F, -3.54F, -11.3F, -0.94F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-4.718F, -12.6F, -2.498F, -3.882F, -11.25F, -2.422F, 0xF23CFFE0, true, 2, 1.20F),
        new E(-5.44F, -13.8F, -2.64F, -4.26F, -12.55F, -1.46F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-5.175F, -13.85F, -2.67F, -4.526F, -12.5F, -2.611F, 0xF23CFFE0, true, 2, 1.80F),
        new E(-5.82F, -15.05F, -2.82F, -4.98F, -13.8F, -1.98F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-5.631F, -15.1F, -2.841F, -5.169F, -13.75F, -2.799F, 0xF23CFFE0, true, 2, 2.40F),
        new E(-6.3F, -15.6F, -2.9F, -5.6F, -14.9F, -2.2F, 0xF23CFFE0, true, 2, 3.00F),
        new E(2.1F, -10.05F, -2.1F, 4.3F, -8.8F, 0.1F, 0xFF16222A, false, 0, 0.00F),
        new E(2.82F, -11.3F, -2.28F, 4.68F, -10.05F, -0.42F, 0xFF16222A, false, 0, 0.00F),
        new E(3.239F, -11.35F, -2.327F, 4.261F, -10F, -2.234F, 0xF23CFFE0, true, 2, 0.60F),
        new E(3.54F, -12.55F, -2.46F, 5.06F, -11.3F, -0.94F, 0xFF1E2E36, false, 0, 0.00F),
        new E(3.882F, -12.6F, -2.498F, 4.718F, -11.25F, -2.422F, 0xF23CFFE0, true, 2, 1.20F),
        new E(4.26F, -13.8F, -2.64F, 5.44F, -12.55F, -1.46F, 0xFF1E2E36, false, 0, 0.00F),
        new E(4.526F, -13.85F, -2.67F, 5.175F, -12.5F, -2.611F, 0xF23CFFE0, true, 2, 1.80F),
        new E(4.98F, -15.05F, -2.82F, 5.82F, -13.8F, -1.98F, 0xFF1E2E36, false, 0, 0.00F),
        new E(5.169F, -15.1F, -2.841F, 5.631F, -13.75F, -2.799F, 0xF23CFFE0, true, 2, 2.40F),
        new E(5.6F, -15.6F, -2.9F, 6.3F, -14.9F, -2.2F, 0xF23CFFE0, true, 2, 3.00F),
        new E(-0.5F, -10.2F, -2.2F, 0.5F, -8.8F, 2.2F, 0xFFE8B84A, false, 0, 0.00F),
        new E(-0.25F, -10.6F, -1.4F, 0.25F, -10.2F, 1.4F, 0xFFB07A22, false, 0, 0.00F),
        new E(-2.65F, -12.6F, -0.45F, -1.75F, -11.7F, 0.45F, 0xF23CFFE0, true, 4, 0.00F),
        new E(-0.45F, -12.6F, -0.85F, 0.45F, -11.7F, 0.05F, 0xF23CFFE0, true, 4, 2.10F),
        new E(1.75F, -12.6F, -0.45F, 2.65F, -11.7F, 0.45F, 0xF23CFFE0, true, 4, 4.20F)
    };
    private static final E[] SOVEREIGN_CHEST = {
        new E(-4.7F, -0.4F, -2.7F, 4.7F, 0.3F, 2.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(-4.7F, 11.6F, -2.7F, 4.7F, 12.3F, 2.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(-4.7F, 0.3F, -2.7F, -4F, 11.6F, 2.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(4F, 0.3F, -2.7F, 4.7F, 11.6F, 2.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(-4F, 0.3F, 2F, 4F, 11.6F, 2.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(-4F, 0.3F, -2.7F, 4F, 11.6F, -2F, 0xFF0C1216, false, 0, 0.00F),
        new E(-4.9F, -0.7F, -2.9F, 4.9F, 0.6F, 2.9F, 0xFFE8B84A, false, 0, 0.00F),
        new E(-4.85F, 10.6F, -2.9F, 4.85F, 11.6F, 2.9F, 0xFFB07A22, false, 0, 0.00F),
        new E(-1.1F, 10.4F, -3.05F, 1.1F, 11.8F, -2.85F, 0xFFE8B84A, false, 0, 0.00F),
        new E(-3.8F, 1F, -2.85F, 3.8F, 9.6F, -2.72F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-1.3F, 3.2F, -3.05F, 1.3F, 5.8F, -2.85F, 0xF23CFFE0, true, 2, 0.00F),
        new E(-0.7F, 3.8F, -3.12F, 0.7F, 5.2F, -3F, 0xFFE8FFFF, true, 2, 0.00F),
        new E(-0.3F, 5.8F, -2.98F, 0.3F, 10.4F, -2.86F, 0xC81FB8C8, true, 2, 0.80F),
        new E(-1.75F, 2.7F, -2.96F, -1.25F, 3.3F, -2.84F, 0xC81FB8C8, true, 2, 0.30F),
        new E(-2.2F, 2.32F, -2.96F, -1.7F, 2.92F, -2.84F, 0xC81FB8C8, true, 2, 0.55F),
        new E(-2.65F, 1.94F, -2.96F, -2.15F, 2.54F, -2.84F, 0xC81FB8C8, true, 2, 0.80F),
        new E(-3.1F, 1.56F, -2.96F, -2.6F, 2.16F, -2.84F, 0xC81FB8C8, true, 2, 1.05F),
        new E(-3.55F, 1.18F, -2.96F, -3.05F, 1.78F, -2.84F, 0xC81FB8C8, true, 2, 1.30F),
        new E(-4F, 0.8F, -2.96F, -3.5F, 1.4F, -2.84F, 0xC81FB8C8, true, 2, 1.55F),
        new E(-1.85F, 5.65F, -2.96F, -1.35F, 6.35F, -2.84F, 0xC81FB8C8, true, 2, 1.20F),
        new E(-2.25F, 6.4F, -2.96F, -1.75F, 7.1F, -2.84F, 0xC81FB8C8, true, 2, 1.45F),
        new E(-2.65F, 7.15F, -2.96F, -2.15F, 7.85F, -2.84F, 0xC81FB8C8, true, 2, 1.70F),
        new E(-3.05F, 7.9F, -2.96F, -2.55F, 8.6F, -2.84F, 0xC81FB8C8, true, 2, 1.95F),
        new E(-3.45F, 8.65F, -2.96F, -2.95F, 9.35F, -2.84F, 0xC81FB8C8, true, 2, 2.20F),
        new E(1.25F, 2.7F, -2.96F, 1.75F, 3.3F, -2.84F, 0xC81FB8C8, true, 2, 0.30F),
        new E(1.7F, 2.32F, -2.96F, 2.2F, 2.92F, -2.84F, 0xC81FB8C8, true, 2, 0.55F),
        new E(2.15F, 1.94F, -2.96F, 2.65F, 2.54F, -2.84F, 0xC81FB8C8, true, 2, 0.80F),
        new E(2.6F, 1.56F, -2.96F, 3.1F, 2.16F, -2.84F, 0xC81FB8C8, true, 2, 1.05F),
        new E(3.05F, 1.18F, -2.96F, 3.55F, 1.78F, -2.84F, 0xC81FB8C8, true, 2, 1.30F),
        new E(3.5F, 0.8F, -2.96F, 4F, 1.4F, -2.84F, 0xC81FB8C8, true, 2, 1.55F),
        new E(1.35F, 5.65F, -2.96F, 1.85F, 6.35F, -2.84F, 0xC81FB8C8, true, 2, 1.20F),
        new E(1.75F, 6.4F, -2.96F, 2.25F, 7.1F, -2.84F, 0xC81FB8C8, true, 2, 1.45F),
        new E(2.15F, 7.15F, -2.96F, 2.65F, 7.85F, -2.84F, 0xC81FB8C8, true, 2, 1.70F),
        new E(2.55F, 7.9F, -2.96F, 3.05F, 8.6F, -2.84F, 0xC81FB8C8, true, 2, 1.95F),
        new E(2.95F, 8.65F, -2.96F, 3.45F, 9.35F, -2.84F, 0xC81FB8C8, true, 2, 2.20F),
        new E(-0.6F, 1F, 2.7F, 0.6F, 10.2F, 2.95F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-0.4F, 1.6F, 2.92F, 0.4F, 2.4F, 3.05F, 0xF23CFFE0, true, 2, 0.00F),
        new E(-0.4F, 3.9F, 2.92F, 0.4F, 4.7F, 3.05F, 0xF23CFFE0, true, 2, 0.70F),
        new E(-0.4F, 6.2F, 2.92F, 0.4F, 7F, 3.05F, 0xF23CFFE0, true, 2, 1.40F),
        new E(-0.4F, 8.5F, 2.92F, 0.4F, 9.3F, 3.05F, 0xF23CFFE0, true, 2, 2.10F)
    };
    private static final E[] SOVEREIGN_ARM = {
        new E(-3.7F, 1.2F, -2.7F, 1.7F, 6F, 2.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(-3.85F, 6F, -2.85F, 1.85F, 10.5F, 2.85F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-3.9F, 6.6F, -2.9F, 1.9F, 7.1F, 2.9F, 0xC81FB8C8, true, 2, 0.50F),
        new E(-3.9F, 8.4F, -2.9F, 1.9F, 8.9F, 2.9F, 0xC81FB8C8, true, 2, 1.30F),
        new E(-3.95F, 10F, -2.95F, 1.95F, 10.55F, 2.95F, 0xFFE8B84A, false, 0, 0.00F),
        new E(-4.8F, -3F, -3.3F, 1.6F, 0.6F, 3.3F, 0xFF16222A, false, 0, 0.00F),
        new E(-5.2F, -0.4F, -3.4F, 0.8F, 1.4F, 3.4F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-5.3F, -3.2F, -3.45F, 1F, -2.7F, 3.45F, 0xFFE8B84A, false, 0, 0.00F),
        new E(-5.32F, 0.9F, -3.42F, 0.82F, 1.4F, 3.42F, 0xC81FB8C8, true, 2, 2.00F),
        new E(-4.1F, -4.6F, -0.5F, -3.1F, -3F, 0.5F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-3.9F, -4.75F, -0.3F, -3.3F, -4F, 0.3F, 0xF23CFFE0, true, 2, 0.00F),
        new E(-2.5F, -5.6F, -0.5F, -1.5F, -3F, 0.5F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-2.3F, -5.75F, -0.3F, -1.7F, -5F, 0.3F, 0xF23CFFE0, true, 2, 0.90F),
        new E(-0.9F, -4.6F, -0.5F, 0.1F, -3F, 0.5F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-0.7F, -4.75F, -0.3F, -0.1F, -4F, 0.3F, 0xF23CFFE0, true, 2, 1.80F),
        new E(-5.6F, 6.6F, -0.5F, -4.6F, 8.4F, 0.5F, 0xF23CFFE0, true, 4, 1.00F)
    };
    private static final E[] SOVEREIGN_LEG = {
        new E(-2.7F, -0.2F, -2.7F, 2.7F, 6F, 2.7F, 0xFF0C1216, false, 0, 0.00F),
        new E(-2.8F, 6F, -2.8F, 2.8F, 10.6F, 2.8F, 0xFF1E2E36, false, 0, 0.00F),
        new E(-2.95F, 10.6F, -3.6F, 2.95F, 12.45F, 2.95F, 0xFF16222A, false, 0, 0.00F),
        new E(-3F, 12F, -3.65F, 3F, 12.5F, 3F, 0xC81FB8C8, true, 2, 0.40F),
        new E(-1.8F, 4.8F, -3.15F, 1.8F, 7F, -2.7F, 0xFFE8B84A, false, 0, 0.00F),
        new E(-0.6F, 5.4F, -3.25F, 0.6F, 6.4F, -3.1F, 0xF23CFFE0, true, 2, 1.00F),
        new E(-0.25F, 7.2F, -2.95F, 0.25F, 10.4F, -2.82F, 0xC81FB8C8, true, 2, 1.70F),
        new E(-0.25F, 0.6F, -2.85F, 0.25F, 4.6F, -2.72F, 0xC81FB8C8, true, 2, 2.40F)
    };
    static {
        // v2.4: Rey Moneda (desde la armadura real) y Mago Arcano (desde la de ángel)
        int[][] coin = {{0xC8D0DC, 0xE8B020}, {0x6A7080, 0x8A5A0A}, {0xFFC832, 0xFFF6C0}, {0x4A9CFF, 0xFFD34D},
            {0x2A2E36, 0x3A2A0A}, {0x2A4AA8, 0x7A1020}, {0xB8C0CC, 0xD8A018}};
        int[][] arcane = {{0xFFFFFF, 0x2A1458}, {0xFFC832, 0xB46CFF}, {0xFFE070, 0xD49CFF}, {0xF4F4FA, 0x3A1E7A},
            {0xC8C8D8, 0x140A2C}, {0xFFF2B0, 0x8A3CFF}};
        String[] parts = {"head", "chest", "arm", "leg"};
        E[][] royal = {ROYAL_HEAD, ROYAL_CHEST, ROYAL_ARM, ROYAL_LEG};
        E[][] angel = {ANGEL_HEAD, ANGEL_CHEST, ANGEL_ARM, ANGEL_LEG};
        for (int i = 0; i < 4; i++) {
            MODELS.put("armor_coin_" + parts[i], V24Models.recolor(royal[i], coin));
            MODELS.put("armor_arcane_" + parts[i], V24Models.recolor(angel[i], arcane));
        }
        // v2.5: 20 armaduras nuevas pintadas sobre los modelos existentes
        E[][][] bases = {{DRAGON_HEAD, DRAGON_CHEST, DRAGON_ARM, DRAGON_LEG}, {ROYAL_HEAD, ROYAL_CHEST, ROYAL_ARM, ROYAL_LEG},
            {VOID_HEAD, VOID_CHEST, VOID_ARM, VOID_LEG}, {MECHA_HEAD, MECHA_CHEST, MECHA_ARM, MECHA_LEG},
            {SAMURAI_HEAD, SAMURAI_CHEST, SAMURAI_ARM, SAMURAI_LEG}, {ANGEL_HEAD, ANGEL_CHEST, ANGEL_ARM, ANGEL_LEG},
            {FROST_HEAD, FROST_CHEST, FROST_ARM, FROST_LEG}, {INFERNO_HEAD, INFERNO_CHEST, INFERNO_ARM, INFERNO_LEG},
            {DRUID_HEAD, DRUID_CHEST, DRUID_ARM, DRUID_LEG}, {SHADOW_HEAD, SHADOW_CHEST, SHADOW_ARM, SHADOW_LEG},
            {SOVEREIGN_HEAD, SOVEREIGN_CHEST, SOVEREIGN_ARM, SOVEREIGN_LEG}};
        for (V25Models.A a : V25Models.ARMOR)
            for (int i = 0; i < 4; i++) MODELS.put("armor_" + a.name() + "_" + parts[i], V25Models.tint(bases[a.base()][i], a.c1(), a.c2(), a.c3()));
        MODELS.put("armor_dragon_head", DRAGON_HEAD);
        MODELS.put("armor_dragon_chest", DRAGON_CHEST);
        MODELS.put("armor_dragon_arm", DRAGON_ARM);
        MODELS.put("armor_dragon_leg", DRAGON_LEG);
        MODELS.put("armor_royal_head", ROYAL_HEAD);
        MODELS.put("armor_royal_chest", ROYAL_CHEST);
        MODELS.put("armor_royal_arm", ROYAL_ARM);
        MODELS.put("armor_royal_leg", ROYAL_LEG);
        MODELS.put("armor_void_head", VOID_HEAD);
        MODELS.put("armor_void_chest", VOID_CHEST);
        MODELS.put("armor_void_arm", VOID_ARM);
        MODELS.put("armor_void_leg", VOID_LEG);
        MODELS.put("armor_mecha_head", MECHA_HEAD);
        MODELS.put("armor_mecha_chest", MECHA_CHEST);
        MODELS.put("armor_mecha_arm", MECHA_ARM);
        MODELS.put("armor_mecha_leg", MECHA_LEG);
        MODELS.put("armor_samurai_head", SAMURAI_HEAD);
        MODELS.put("armor_samurai_chest", SAMURAI_CHEST);
        MODELS.put("armor_samurai_arm", SAMURAI_ARM);
        MODELS.put("armor_samurai_leg", SAMURAI_LEG);
        MODELS.put("armor_angel_head", ANGEL_HEAD);
        MODELS.put("armor_angel_chest", ANGEL_CHEST);
        MODELS.put("armor_angel_arm", ANGEL_ARM);
        MODELS.put("armor_angel_leg", ANGEL_LEG);
        MODELS.put("armor_frost_head", FROST_HEAD);
        MODELS.put("armor_frost_chest", FROST_CHEST);
        MODELS.put("armor_frost_arm", FROST_ARM);
        MODELS.put("armor_frost_leg", FROST_LEG);
        MODELS.put("armor_inferno_head", INFERNO_HEAD);
        MODELS.put("armor_inferno_chest", INFERNO_CHEST);
        MODELS.put("armor_inferno_arm", INFERNO_ARM);
        MODELS.put("armor_inferno_leg", INFERNO_LEG);
        MODELS.put("armor_druid_head", DRUID_HEAD);
        MODELS.put("armor_druid_chest", DRUID_CHEST);
        MODELS.put("armor_druid_arm", DRUID_ARM);
        MODELS.put("armor_druid_leg", DRUID_LEG);
        MODELS.put("armor_shadow_head", SHADOW_HEAD);
        MODELS.put("armor_shadow_chest", SHADOW_CHEST);
        MODELS.put("armor_shadow_arm", SHADOW_ARM);
        MODELS.put("armor_shadow_leg", SHADOW_LEG);
        MODELS.put("pet_dragon", PET_DRAGON);
        MODELS.put("pet_ghost", PET_GHOST);
        MODELS.put("pet_drone", PET_DRONE);
        MODELS.put("pet_slime", PET_SLIME);
        MODELS.put("pet_fire", PET_FIRE);
        MODELS.put("pet_fairy", PET_FAIRY);
        MODELS.put("armor_sovereign_head", SOVEREIGN_HEAD);
        MODELS.put("armor_sovereign_chest", SOVEREIGN_CHEST);
        MODELS.put("armor_sovereign_arm", SOVEREIGN_ARM);
        MODELS.put("armor_sovereign_leg", SOVEREIGN_LEG);
    }
}
