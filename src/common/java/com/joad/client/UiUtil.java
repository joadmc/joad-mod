package com.joad.client;

import com.joad.client.cosmetics.CosmeticCategory;
import com.joad.client.cosmetics.CosmeticItem;
import com.joad.client.cosmetics.CosmeticRarity;
import net.minecraft.client.gui.GuiGraphics;

/** Utilidades de dibujo compartidas por los menús. */
public final class UiUtil {
    private UiUtil() {}

    public static void round(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x + 1, y, x + w - 1, y + h, c);
        g.fill(x, y + 1, x + w, y + h - 1, c);
    }

    /** Borde de 1 px (renderOutline cambió de nombre entre versiones; esto funciona en todas). */
    public static void outline(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y + 1, x + 1, y + h - 1, c);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, c);
    }

    public static int argb(int rgb, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    public static void icon(GuiGraphics g, CosmeticItem it, int x, int y, int size) {
        if (it.isHalfIcon()) {
            int half = size / 2;
            com.joad.client.compat.Gui.texture(g, it.getIcon(), x, y, x + half, y + size, true);
            com.joad.client.compat.Gui.texture(g, it.getIcon(), x + half, y, x + half * 2, y + size, false);
        } else {
            com.joad.client.compat.Gui.texture(g, it.getIcon(), x, y, x + size, y + size, false);
        }
    }

    /** Borde brillante según rareza: late en Épico+, arcoíris en Divino. */
    public static void rarityGlow(GuiGraphics g, int x, int y, int w, int h, CosmeticRarity r, long now) {
        int col = r.getAnimatedColor(now);
        if (r.getTier() < CosmeticRarity.EPIC.getTier()) {
            outline(g, x, y, w, h, argb(col, 0x70));
            return;
        }
        float p = 0.5F + 0.5F * (float) Math.sin(now / 300.0);
        int layers = r.getTier() >= CosmeticRarity.MYTHIC.getTier() ? 3 : 2;
        for (int i = 0; i < layers; i++) {
            int al = (int) ((0xC0 - i * 0x40) * (0.55F + 0.45F * p));
            outline(g, x - i, y - i, w + i * 2, h + i * 2, argb(col, al));
        }
    }

    /** Destello diagonal que recorre una zona (para Legendario+). */
    public static void shine(GuiGraphics g, int x, int y, int w, int h, long now, long period) {
        float u = (now % period) / (float) period;
        int sx = x - h + (int) (u * (w + h * 2));
        for (int k = 0; k < h; k++) {
            int lx = sx + k / 2;
            int x0 = Math.max(x, lx), x1 = Math.min(x + w, lx + 3);
            if (x1 > x0) g.fill(x0, y + h - 1 - k, x1, y + h - k, 0x30FFFFFF);
        }
    }
}
