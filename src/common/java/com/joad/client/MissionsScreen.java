package com.joad.client;

import com.joad.client.economy.CoinManager;
import com.joad.client.economy.MissionManager;
import com.joad.economy.Missions.Mission;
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
    /** Filtro: null = todas, si no, la dificultad elegida. */
    private com.joad.economy.Missions.Difficulty filter = null;
    private boolean onlyReady = false;
    private String toast = "";
    private long toastUntil = 0L;

    public MissionsScreen(Screen parent) {
        super(Component.literal(com.joad.cosmetics.Tr.of("gui.joad.missions", "Misiones")));
        this.parent = parent;
    }

    private int listX() { return Math.max(8, (this.width - 360) / 2); }
    private int listW() { return Math.min(360, this.width - 16); }
    private int listY() { return 58; }

    private java.util.List<Mission> visible() {
        java.util.List<Mission> out = new java.util.ArrayList<>();
        for (Mission m : MissionManager.ALL) {
            if (filter != null && m.diff() != filter) continue;
            if (onlyReady && !MissionManager.isComplete(m)) continue;
            out.add(m);
        }
        return out;
    }

    /** Pestañas de filtro: [x, w] por pestaña. 0 = Todas, 1..6 = dificultades, 7 = Listas. */
    private int[][] tabs() {
        com.joad.economy.Missions.Difficulty[] ds = com.joad.economy.Missions.Difficulty.values();
        String[] labels = new String[ds.length + 2];
        labels[0] = com.joad.cosmetics.Tr.of("gui.joad.all", "Todas");
        for (int i = 0; i < ds.length; i++) labels[i + 1] = ds[i].label();
        labels[ds.length + 1] = com.joad.cosmetics.Tr.f("gui.joad.ready_count", "✔ Listas (%s)", MissionManager.claimableCount());
        int[][] r = new int[labels.length][2];
        int total = 0;
        for (String lb : labels) total += this.font.width(lb) + 10;
        total += 3 * (labels.length - 1);
        int x = Math.max(4, (this.width - total) / 2);
        for (int i = 0; i < labels.length; i++) {
            int w = this.font.width(labels[i]) + 10;
            r[i][0] = x;
            r[i][1] = w;
            x += w + 3;
        }
        tabLabels = labels;
        return r;
    }

    private String[] tabLabels = new String[0];
    private int listH() { return this.height - listY() - 8; }

    private int maxScroll() {
        return Math.max(0, visible().size() * (ROW_H + GAP) - GAP - listH());
    }

    private void click() {
        com.joad.client.compat.Mc.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F, 0.25F);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    //? >=1.20.2
    @Override
    //? end
    //? >=26.4
    public void extractBackground(GuiGraphics g) { int mouseX = g.mouseX(), mouseY = g.mouseY(); float pt = g.partialTicks();
    //? elif >=26.1
    public void extractBackground(GuiGraphics g, int mouseX, int mouseY, float pt) {
    //? else
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float pt) {
    //? end
    }

    @Override
    //? >=26.4
    public void extractRenderState(GuiGraphics g) { int mx = g.mouseX(), my = g.mouseY(); float pt = g.partialTicks();
    //? elif >=26.1
    public void extractRenderState(GuiGraphics g, int mx, int my, float pt) {
    //? else
    public void render(GuiGraphics g, int mx, int my, float pt) {
    //? end
        long now = System.currentTimeMillis();
        g.fillGradient(0, 0, this.width, this.height, 0xF2141218, 0xF2080808);
        // cabecera
        g.fill(0, 0, this.width, 24, 0xFF1A1A1A);
        g.fill(0, 24, this.width, 25, 0xFF2C2C2C);
        boolean hb = in(mx, my, 4, 4, 52, 16);
        UiUtil.round(g, 4, 4, 52, 16, hb ? 0xFF383838 : 0xFF2A2A2A);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.back", "← Volver"), 30, 8, TEXT);
        g.drawString(this.font, com.joad.cosmetics.Tr.of("gui.joad.missions_title", "§l§6MISIONES §r§7· más difícil, más monedas"), 64, 8, TEXT, false);
        String c = String.format("%,d", CoinManager.getCoins());
        int cw = this.font.width(c) + 18, cx = this.width - cw - 6;
        UiUtil.round(g, cx, 4, cw, 16, BLUE);
        g.drawString(this.font, c, cx + 6, 8, TEXT, false);
        g.drawString(this.font, "●", cx + cw - 10, 8, 0xFFFFD34D, false);

        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.missions_hint", "§7Juega para completarlas · hasta §e100,000§7 por misión · las §dMíticas§7 dan cosméticos exclusivos"), this.width / 2, 29, TEXT);
        int[][] tb = tabs();
        for (int ti = 0; ti < tb.length; ti++) {
            boolean sel = ti == 0 ? (filter == null && !onlyReady)
                : ti == tb.length - 1 ? onlyReady
                : (!onlyReady && filter == com.joad.economy.Missions.Difficulty.values()[ti - 1]);
            boolean hov = in(mx, my, tb[ti][0], 40, tb[ti][1], 13);
            int col = ti == 0 || ti == tb.length - 1 ? 0x2F6BEA : com.joad.economy.Missions.Difficulty.values()[ti - 1].color;
            UiUtil.round(g, tb[ti][0], 40, tb[ti][1], 13, sel ? UiUtil.argb(col, 0xCC) : (hov ? 0xFF383838 : 0xFF262626));
            g.drawString(this.font, tabLabels[ti], tb[ti][0] + 5, 43, sel ? TEXT : 0xFFBBBBBB, false);
        }

        int x = listX(), w = listW(), y0 = listY(), h = listH();
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        g.enableScissor(x - 2, y0, x + w + 2, y0 + h);
        int i = 0;
        java.util.List<Mission> vis = visible();
        if (vis.isEmpty()) g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.none_ready", "§7No hay misiones listas para reclamar todavía"), x + w / 2, y0 + 20, TEXT);
        for (Mission m : vis) {
            int y = y0 + i * (ROW_H + GAP) - (int) scroll;
            i++;
            if (y + ROW_H < y0 || y > y0 + h) continue;
            long p = MissionManager.getProgress(m);
            boolean done = p >= m.goal();
            int dc = 0xFF000000 | m.diff().color;
            UiUtil.round(g, x, y, w, ROW_H, done ? 0xFF1F2A22 : 0xFF222222);
            g.fill(x, y + 1, x + 2, y + ROW_H - 1, dc);
            // dificultad
            String dl = m.diff().label();
            int dw = this.font.width(dl) + 6;
            UiUtil.round(g, x + 6, y + 4, dw, 10, UiUtil.argb(m.diff().color, 0x55));
            g.drawString(this.font, dl, x + 9, y + 5, dc, false);
            // título y veces completada
            int times = MissionManager.getCompletions(m);
            String title = m.title();
            int maxTitle = w - 60 - 10 - dw - (times > 0 ? this.font.width("×" + times) + 4 : 0);
            if (this.font.width(title) > maxTitle) title = this.font.plainSubstrByWidth(title, maxTitle - this.font.width("…")) + "…";
            int titleW = this.font.width(title);
            g.drawString(this.font, title, x + 10 + dw, y + 5, TEXT, false);
            if (times > 0) g.drawString(this.font, "×" + times, x + 14 + dw + titleW, y + 5, MUTED, false);
            // barra de progreso
            int bx = x + 6, by = y + 19, bw = w - 100;
            g.fill(bx, by, bx + bw, by + 5, 0xFF333333);
            g.fill(bx, by, bx + (int) (bw * (p / (double) m.goal())), by + 5, done ? GREEN : dc);
            String pt2 = String.format("%,d/%,d", p, m.goal());
            g.drawString(this.font, pt2, bx + bw + 4, by - 2, MUTED, false);
            if (m.itemId() != null) {
                com.joad.cosmetics.CosmeticItem gift = com.joad.cosmetics.CosmeticsRegistry.getItem(m.itemId());
                if (gift != null) {
                    boolean has = com.joad.client.cosmetics.CosmeticsConfig.getInstance().isOwnedForReal(gift.getId());
                    String gl = (has ? "§a✔ " : "§d❖ ") + gift.getName();
                    int gx = x + w - 60 - this.font.width(gl);
                    if (gx > x + 14 + dw + titleW + 18) g.drawString(this.font, gl, gx, y + 5, TEXT, false);
                }
            }
            // recompensa / botón
            int rbw = 52, rbx = x + w - rbw - 4, rby = y + 4;
            String rw = "+" + String.format("%,d", m.reward());
            if (done) {
                boolean hov = in(mx, my, rbx, rby, rbw, 22);
                float pl = 0.5F + 0.5F * (float) Math.sin(now / 250.0);
                UiUtil.round(g, rbx, rby, rbw, 22, hov ? 0xFF3FB866 : (0xFF000000 | com.joad.cosmetics.CosmeticRarity.lerp(0x25603A, 0x2F8A4F, pl)));
                g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.claim", "Reclamar"), rbx + rbw / 2, rby + 3, TEXT);
                g.drawCenteredString(this.font, "§e" + rw, rbx + rbw / 2, rby + 12, TEXT);
            } else {
                UiUtil.round(g, rbx, rby, rbw, 22, 0xFF2A2A2A);
                g.drawCenteredString(this.font, "§e" + rw + " ●", rbx + rbw / 2, rby + 7, TEXT);
            }
        }
        g.disableScissor();

        if (now < toastUntil) {
            int tw = this.font.width(toast) + 16, tx = (this.width - tw) / 2, ty = this.height - 22;
            UiUtil.round(g, tx, ty, tw, 16, 0xF0202020);
            UiUtil.outline(g, tx, ty, tw, 16, 0xFF3A3A3A);
            g.drawString(this.font, toast, tx + 8, ty + 4, TEXT, false);
        }
    }

    @Override
    //? >=1.21.9
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
    //? else
    public boolean mouseClicked(double joadX, double joadY, int joadB) { MouseButtonEvent e = new MouseButtonEvent(joadX, joadY, joadB); boolean doubleClick = false;
    //? end
        double mx = e.x(), my = e.y();
        if (e.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(e, doubleClick);
        if (in(mx, my, 4, 4, 52, 16)) { click(); this.onClose(); return true; }
        int[][] tb = tabs();
        for (int ti = 0; ti < tb.length; ti++) {
            if (in(mx, my, tb[ti][0], 40, tb[ti][1], 13)) {
                click();
                if (ti == 0) { filter = null; onlyReady = false; }
                else if (ti == tb.length - 1) { onlyReady = !onlyReady; filter = null; }
                else { filter = com.joad.economy.Missions.Difficulty.values()[ti - 1]; onlyReady = false; }
                scroll = 0;
                return true;
            }
        }
        int x = listX(), w = listW(), y0 = listY();
        if (my >= y0 && my < y0 + listH()) {
            int i = 0;
            for (Mission m : visible()) {
                int y = y0 + i * (ROW_H + GAP) - (int) scroll;
                i++;
                int rbw = 52, rbx = x + w - rbw - 4, rby = y + 4;
                if (in(mx, my, rbx, rby, rbw, 22)) {
                    if (!MissionManager.isComplete(m)) {
                        toast(com.joad.cosmetics.Tr.of("gui.joad.not_done", "§7Aún no completas esta misión"));
                    } else {
                        boolean gift = m.itemId() != null && !com.joad.client.cosmetics.CosmeticsConfig.getInstance().isOwnedForReal(m.itemId());
                        int got = MissionManager.claim(m);
                        com.joad.client.compat.Mc.ui(SoundEvents.PLAYER_LEVELUP, 1.4F, 1.0F);
                        String msg = com.joad.cosmetics.Tr.f("gui.joad.claimed", "§a+%s monedas", String.format("%,d", got));
                        if (gift) {
                            com.joad.cosmetics.CosmeticItem it = com.joad.cosmetics.CosmeticsRegistry.getItem(m.itemId());
                            if (it != null) msg += com.joad.cosmetics.Tr.f("gui.joad.claimed_gift", " §7y §d❖ %s", it.getName());
                        }
                        toast(msg);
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
        com.joad.client.compat.Mc.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
