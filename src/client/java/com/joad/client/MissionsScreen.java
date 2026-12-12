package com.joad.client;

import com.joad.client.economy.CoinManager;
import com.joad.client.economy.MissionManager;
import com.joad.client.economy.MissionManager.Mission;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/** Lista de misiones: progreso, dificultad, recompensa y botón para reclamar. */
public class MissionsScreen extends Screen {
    private static final int TEXT = 0xFFFFFFFF, MUTED = 0xFF8A8A8A, BLUE = 0xFF2F6BEA, GREEN = 0xFF3BD16F;
    private static final int ROW_H = 30, GAP = 4;
    private final Screen parent;
    private double scroll = 0;
    private String toast = "";
    private long toastUntil = 0L;

    public MissionsScreen(Screen parent) {
        super(Component.literal("Misiones"));
        this.parent = parent;
    }

    private int listX() { return Math.max(8, (this.width - 360) / 2); }
    private int listW() { return Math.min(360, this.width - 16); }
    private int listY() { return 44; }
    private int listH() { return this.height - listY() - 8; }

    private int maxScroll() {
        return Math.max(0, MissionManager.ALL.size() * (ROW_H + GAP) - GAP - listH());
    }

    private void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float pt) {
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        long now = System.currentTimeMillis();
        g.fillGradient(0, 0, this.width, this.height, 0xF2141218, 0xF2080808);
        // cabecera
        g.fill(0, 0, this.width, 24, 0xFF1A1A1A);
        g.fill(0, 24, this.width, 25, 0xFF2C2C2C);
        boolean hb = in(mx, my, 4, 4, 52, 16);
        UiUtil.round(g, 4, 4, 52, 16, hb ? 0xFF383838 : 0xFF2A2A2A);
        g.drawCenteredString(this.font, "← Volver", 30, 8, TEXT);
        g.drawString(this.font, "§l§6MISIONES §r§7· más difícil, más monedas", 64, 8, TEXT, false);
        String c = String.format("%,d / %,d", CoinManager.getCoins(), CoinManager.MAX_COINS);
        int cw = this.font.width(c) + 18, cx = this.width - cw - 6;
        UiUtil.round(g, cx, 4, cw, 16, CoinManager.isFull() ? 0xFF8A5A10 : BLUE);
        g.drawString(this.font, c, cx + 6, 8, TEXT, false);
        g.drawString(this.font, "●", cx + cw - 10, 8, 0xFFFFD34D, false);

        String hint = CoinManager.isFull()
            ? "§6Tienes el máximo de monedas (100,000). Gasta algunas para seguir reclamando."
            : "§7Completa misiones jugando y reclama las monedas. Al reclamar, la misión se reinicia.";
        g.drawCenteredString(this.font, hint, this.width / 2, 30, TEXT);

        int x = listX(), w = listW(), y0 = listY(), h = listH();
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        g.enableScissor(x - 2, y0, x + w + 2, y0 + h);
        int i = 0;
        for (Mission m : MissionManager.ALL) {
            int y = y0 + i * (ROW_H + GAP) - (int) scroll;
            i++;
            if (y + ROW_H < y0 || y > y0 + h) continue;
            long p = MissionManager.getProgress(m);
            boolean done = p >= m.goal();
            int dc = 0xFF000000 | m.diff().color;
            UiUtil.round(g, x, y, w, ROW_H, done ? 0xFF1F2A22 : 0xFF222222);
            g.fill(x, y + 1, x + 2, y + ROW_H - 1, dc);
            // dificultad
            String dl = m.diff().label;
            int dw = this.font.width(dl) + 6;
            UiUtil.round(g, x + 6, y + 4, dw, 10, UiUtil.argb(m.diff().color, 0x55));
            g.drawString(this.font, dl, x + 9, y + 5, dc, false);
            // título y veces completada
            g.drawString(this.font, m.title(), x + 10 + dw, y + 5, TEXT, false);
            int times = MissionManager.getCompletions(m);
            if (times > 0) g.drawString(this.font, "×" + times, x + 14 + dw + this.font.width(m.title()), y + 5, MUTED, false);
            // barra de progreso
            int bx = x + 6, by = y + 19, bw = w - 100;
            g.fill(bx, by, bx + bw, by + 5, 0xFF333333);
            g.fill(bx, by, bx + (int) (bw * (p / (double) m.goal())), by + 5, done ? GREEN : dc);
            String pt2 = String.format("%,d/%,d", p, m.goal());
            g.drawString(this.font, pt2, bx + bw + 4, by - 2, MUTED, false);
            // recompensa / botón
            int rbw = 52, rbx = x + w - rbw - 4, rby = y + 4;
            String rw = "+" + String.format("%,d", m.reward());
            if (done && !CoinManager.isFull()) {
                boolean hov = in(mx, my, rbx, rby, rbw, 22);
                float pl = 0.5F + 0.5F * (float) Math.sin(now / 250.0);
                UiUtil.round(g, rbx, rby, rbw, 22, hov ? 0xFF3FB866 : (0xFF000000 | com.joad.client.cosmetics.CosmeticRarity.lerp(0x25603A, 0x2F8A4F, pl)));
                g.drawCenteredString(this.font, "Reclamar", rbx + rbw / 2, rby + 3, TEXT);
                g.drawCenteredString(this.font, "§e" + rw, rbx + rbw / 2, rby + 12, TEXT);
            } else {
                UiUtil.round(g, rbx, rby, rbw, 22, 0xFF2A2A2A);
                g.drawCenteredString(this.font, done ? "§6Máximo" : "§e" + rw + " ●", rbx + rbw / 2, rby + 7, TEXT);
            }
        }
        g.disableScissor();

        if (now < toastUntil) {
            int tw = this.font.width(toast) + 16, tx = (this.width - tw) / 2, ty = this.height - 22;
            UiUtil.round(g, tx, ty, tw, 16, 0xF0202020);
            g.renderOutline(tx, ty, tw, 16, 0xFF3A3A3A);
            g.drawString(this.font, toast, tx + 8, ty + 4, TEXT, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        double mx = e.x(), my = e.y();
        if (e.button() != 0) return super.mouseClicked(e, doubleClick);
        if (in(mx, my, 4, 4, 52, 16)) { click(); this.onClose(); return true; }
        int x = listX(), w = listW(), y0 = listY();
        if (my >= y0 && my < y0 + listH()) {
            int i = 0;
            for (Mission m : MissionManager.ALL) {
                int y = y0 + i * (ROW_H + GAP) - (int) scroll;
                i++;
                int rbw = 52, rbx = x + w - rbw - 4, rby = y + 4;
                if (in(mx, my, rbx, rby, rbw, 22)) {
                    if (!MissionManager.isComplete(m)) {
                        toast("§7Aún no completas esta misión");
                    } else if (CoinManager.isFull()) {
                        toast("§6Ya tienes el máximo de 100,000 monedas");
                    } else {
                        int got = MissionManager.claim(m);
                        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.4F, 1.0F));
                        toast(got < m.reward() ? "§a+" + String.format("%,d", got) + " monedas §7(llegaste al máximo)" : "§a+" + String.format("%,d", got) + " monedas");
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(e, doubleClick);
    }

    private void toast(String msg) {
        toast = msg;
        toastUntil = System.currentTimeMillis() + 2500;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        scroll -= v * 20;
        return true;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
