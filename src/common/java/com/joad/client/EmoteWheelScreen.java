package com.joad.client;

import com.joad.cosmetics.CosmeticCategory;
import com.joad.cosmetics.CosmeticItem;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.cosmetics.CosmeticsRegistry;
import com.joad.client.emote.EmoteManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Rueda rápida de emotes (tecla B). */
public class EmoteWheelScreen extends Screen {
    private final List<CosmeticItem> emotes = new ArrayList<>();

    public EmoteWheelScreen() {
        super(Component.literal(com.joad.cosmetics.Tr.of("gui.joad.emotes", "Emotes")));
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        for (CosmeticItem it : CosmeticsRegistry.getCategoryItems(CosmeticCategory.EMOTES)) {
            emotes.add(it);
        }
    }

    //? >=1.20.2
    @Override
    //? end
    //? >=26.4
    public void extractBackground(GuiGraphics g) { int mx = g.mouseX(), my = g.mouseY(); float pt = g.partialTicks();
    //? elif >=26.1
    public void extractBackground(GuiGraphics g, int mx, int my, float pt) {
    //? else
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
    //? end
        g.fill(0, 0, this.width, this.height, 0x88000000);
    }

    /** Posiciones {x, y, tamaño} de cada emote: una rueda, o dos anillos si hay muchos. */
    private int[][] slots() {
        int n = emotes.size(), cx = this.width / 2, cy = this.height / 2;
        int[][] out = new int[n][3];
        if (n <= 16) {
            int radius = Math.min(n > 12 ? 104 : 78, this.height / 2 - 30);
            int base = Math.max(22, Math.min(34, (int) (radius * 2 * Math.PI / Math.max(1, n)) - 6));
            for (int i = 0; i < n; i++) {
                double a = -Math.PI / 2 + i * Math.PI * 2 / n;
                out[i] = new int[]{cx + (int) (Math.cos(a) * radius), cy + (int) (Math.sin(a) * radius), base};
            }
            return out;
        }
        int outerR = Math.max(70, Math.min(140, this.height / 2 - 26));
        int innerR = Math.max(42, outerR - Math.max(26, outerR / 2 - 4));
        int n1 = Math.max(6, (int) Math.round(n * innerR / (double) (innerR + outerR))), n2 = n - n1;
        int base = Math.max(14, Math.min(30, Math.min((int) (innerR * 2 * Math.PI / n1), (int) (outerR * 2 * Math.PI / n2)) - 3));
        base = Math.min(base, outerR - innerR - 2);
        for (int i = 0; i < n; i++) {
            boolean inner = i < n1;
            int k = inner ? i : i - n1, cnt = inner ? n1 : n2, r = inner ? innerR : outerR;
            double a = -Math.PI / 2 + k * Math.PI * 2 / cnt;
            out[i] = new int[]{cx + (int) (Math.cos(a) * r), cy + (int) (Math.sin(a) * r), base};
        }
        return out;
    }

    private int hovered(double mx, double my) {
        if (emotes.isEmpty()) return -1;
        double dx = mx - this.width / 2.0, dy = my - this.height / 2.0;
        if (dx * dx + dy * dy < 22 * 22) return -1;
        int[][] sl = slots();
        int best = -1;
        double bd = Double.MAX_VALUE;
        for (int i = 0; i < sl.length; i++) {
            double ex = mx - sl[i][0], ey = my - sl[i][1], d = ex * ex + ey * ey;
            if (d < bd) { bd = d; best = i; }
        }
        // un clic lejos de todos los iconos no elige nada (así cierra la rueda)
        if (best >= 0 && bd > (double) sl[best][2] * sl[best][2]) return -1;
        return best;
    }

    @Override
    //? >=26.4
    public void extractRenderState(GuiGraphics g) { int mx = g.mouseX(), my = g.mouseY(); float pt = g.partialTicks();
    //? elif >=26.1
    public void extractRenderState(GuiGraphics g, int mx, int my, float pt) {
    //? else
    public void render(GuiGraphics g, int mx, int my, float pt) {
    //? end
        //? >=26.4
        extractBackground(g);
        //? elif >=26.1
        extractBackground(g, mx, my, pt);
        //? else
        renderBackground(g, mx, my, pt);
        //? end
        int cx = this.width / 2, cy = this.height / 2;
        int n = emotes.size();
        int[][] sl = slots();
        int hov = hovered(mx, my);
        for (int i = 0; i < n; i++) {
            int x = sl[i][0], y = sl[i][1], base = sl[i][2];
            boolean h = i == hov;
            int s = h ? base + 6 : base;
            g.fill(x - s / 2 - 1, y - s / 2 - 1, x + s / 2 + 1, y + s / 2 + 1, h ? 0xFFE8E8E8 : 0xFF3A3A3A);
            g.fill(x - s / 2, y - s / 2, x + s / 2, y + s / 2, h ? 0xFF2E2E2E : 0xEE1E1E1E);
            int t = Math.max(8, s - 6);
            com.joad.client.compat.Gui.texture(g, emotes.get(i).getIcon(), x - t / 2, y - t / 2, x + t / 2, y + t / 2, false);
            if (!CosmeticsConfig.getInstance().isUnlocked(emotes.get(i).getId())) {
                g.fill(x - s / 2, y - s / 2, x + s / 2, y + s / 2, 0xAA000000);
                if (h || base >= 24) g.drawCenteredString(this.font, emotes.get(i).getCoinPrice() + "", x, y - 4, 0xFFFFD54F);
            }
        }
        g.fill(cx - 20, cy - 20, cx + 20, cy + 20, 0xEE141414);
        String label = hov >= 0 ? emotes.get(hov).getName() : com.joad.cosmetics.Tr.of("gui.joad.emotes", "Emotes");
        if (hov >= 0 && !CosmeticsConfig.getInstance().isUnlocked(emotes.get(hov).getId()))
            g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.emote_locked", "Bloqueado · desbloquéalo en el menú (J)"), cx, cy + 26, 0xFFFF7070);
        g.drawCenteredString(this.font, label, cx, cy - 4, 0xFFFFFFFF);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.emote_hint", "Haz clic en un emote · ESC para cerrar"), cx, this.height - 20, 0xFF9A9A9A);
    }

    @Override
    //? >=1.21.9
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
    //? else
    public boolean mouseClicked(double joadX, double joadY, int joadB) { MouseButtonEvent e = new MouseButtonEvent(joadX, joadY, joadB); boolean dbl = false;
    //? end
        int h = hovered(e.x(), e.y());
        if (h >= 0) {
            if (!CosmeticsConfig.getInstance().isUnlocked(emotes.get(h).getId())) {
                com.joad.client.compat.Mc.setScreen(new CosmeticsScreen());
                return true;
            }
            this.onClose();
            EmoteManager.play(emotes.get(h).getId());
            return true;
        }
        this.onClose();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
