package com.joad.client;

import com.joad.client.cosmetics.*;
import com.joad.cosmetics.*;
import com.joad.crate.CrateType;
import com.joad.client.economy.CoinManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Cajas sorpresa con ruleta animada, rarezas y revelación con efectos. */
public class CrateScreen extends Screen {
    private enum State { SELECT, SPIN, REVEAL }

    private static final int TEXT = 0xFFFFFFFF, MUTED = 0xFF8A8A8A, BLUE = 0xFF2F6BEA;
    private static final long SPIN_MS = 5200L;
    private static final int REEL_LEN = 48, WIN_INDEX = 40;

    private final Screen parent;
    private final Random rnd = new Random();
    private State state = State.SELECT;
    private CrateType crate = CrateType.BASIC;
    private final List<CosmeticItem> reel = new ArrayList<>();
    private CosmeticItem won;
    private boolean duplicate;
    private int refund;
    private long spinStart, revealStart;
    private float jitter;
    private int lastTickTile = -1;
    private String toast = "";
    private long toastUntil = 0L;

    // chispas de la revelación
    private final List<float[]> sparks = new ArrayList<>(); // x, y, vx, vy, life, color
    private long lastFrame = 0L;

    public CrateScreen(Screen parent) {
        super(Component.literal(com.joad.cosmetics.Tr.of("gui.joad.crates_narrator", "Cajas Joad")));
        this.parent = parent;
    }

    @Override
    public void onClose() {
        if (state == State.SPIN) finishSpin();
        com.joad.client.compat.Mc.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    //? >=1.20.2
    @Override
    //? end
    //? >=26.4
    public void extractBackground(GuiGraphics g) { int mouseX = g.mouseX(), mouseY = g.mouseY(); float pt = g.partialTicks(); }
    //? elif >=26.1
    public void extractBackground(GuiGraphics g, int mouseX, int mouseY, float pt) { }
    //? else
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float pt) { }
    //? end

    private void sound(SoundEvent ev, float pitch, float vol) {
        com.joad.client.fx.JoadSounds.ui(ev, pitch, vol);
    }

    private void toast(String s) {
        toast = s;
        toastUntil = System.currentTimeMillis() + 2500;
    }

    private boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ================================================================= render
    @Override
    //? >=26.4
    public void extractRenderState(GuiGraphics g) { int mx = g.mouseX(), my = g.mouseY(); float pt = g.partialTicks();
    //? elif >=26.1
    public void extractRenderState(GuiGraphics g, int mx, int my, float pt) {
    //? else
    public void render(GuiGraphics g, int mx, int my, float pt) {
    //? end
        long now = System.currentTimeMillis();
        if (waitingServer && now - waitingSince > 5000L) {
            waitingServer = false;
            toast(com.joad.cosmetics.Tr.of("gui.joad.server_timeout", "§cEl servidor no respondió. Inténtalo de nuevo"));
        }
        // fondo con degradado
        g.fillGradient(0, 0, this.width, this.height, 0xF2100C18, 0xF2060608);
        int glowCol = state == State.SELECT ? 0x2F6BEA : (won != null && state == State.REVEAL ? won.getRarity().getAnimatedColor(now) : crate.getColor());
        g.fillGradient(0, this.height / 2, this.width, this.height, 0x00000000, UiUtil.argb(glowCol, 0x30));
        renderHeader(g, mx, my);
        switch (state) {
            case SELECT -> renderSelect(g, mx, my, now);
            case SPIN -> renderSpin(g, now);
            case REVEAL -> renderReveal(g, mx, my, now);
        }
        if (now < toastUntil) {
            int w = this.font.width(toast) + 16, x = (this.width - w) / 2, y = this.height - 22;
            UiUtil.round(g, x, y, w, 16, 0xF0202020);
            UiUtil.outline(g, x, y, w, 16, 0xFF3A3A3A);
            g.drawString(this.font, toast, x + 8, y + 4, TEXT, false);
        }
        lastFrame = now;
    }

    private String coinText() {
        return String.format("%,d", CoinManager.getCoins());
    }

    private void renderHeader(GuiGraphics g, int mx, int my) {
        g.fill(0, 0, this.width, 24, 0xFF1A1A1A);
        g.fill(0, 24, this.width, 25, 0xFF2C2C2C);
        boolean hb = in(mx, my, 4, 4, 52, 16);
        UiUtil.round(g, 4, 4, 52, 16, hb ? 0xFF383838 : 0xFF2A2A2A);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.back", "← Volver"), 30, 8, TEXT);
        String title = com.joad.cosmetics.Tr.f("gui.joad.crates_title", "§l§6CAJAS §r§7· %s abiertas", CosmeticsConfig.getInstance().getCratesOpened());
        g.drawString(this.font, title, 64, 8, TEXT, false);
        String c = coinText();
        int cw = this.font.width(c) + 18;
        UiUtil.round(g, this.width - cw - 6, 4, cw, 16, BLUE);
        g.drawString(this.font, c, this.width - cw, 8, TEXT, false);
        g.drawString(this.font, "●", this.width - 16, 8, 0xFFFFD34D, false);
    }

    // ------------------------------------------------------------ selección
    private int[] crateRect(int i) {
        int n = CrateType.values().length;
        int gap = 6, top = 32;
        int rows = n > 4 ? 2 : 1;
        int cols = (n + rows - 1) / rows;
        int row = i / cols, col = i % cols;
        int inRow = row == rows - 1 ? n - cols * (rows - 1) : cols;
        int avail = this.width - 16;
        int w = Math.min(120, (avail - gap * (cols - 1)) / cols);
        int total = w * inRow + gap * (inRow - 1);
        int x0 = (this.width - total) / 2;
        int h = Math.min(150, (this.height - top - 22 - gap * (rows - 1)) / rows);
        return new int[]{x0 + col * (w + gap), top + row * (h + gap), w, h};
    }

    private void renderSelect(GuiGraphics g, int mx, int my, long now) {
        CrateType[] types = CrateType.values();
        for (int i = 0; i < types.length; i++) {
            CrateType t = types[i];
            int[] r = crateRect(i);
            int x = r[0], y = r[1], w = r[2], h = r[3];
            boolean hov = in(mx, my, x, y, w, h);
            UiUtil.round(g, x, y, w, h, hov ? 0xFF262626 : 0xFF1C1C1C);
            g.fillGradient(x + 1, y + 1, x + w - 1, y + h / 2, UiUtil.argb(t.getColor(), 0x40), 0x00000000);
            float pulse = 0.5F + 0.5F * (float) Math.sin(now / 400.0 + i);
            UiUtil.outline(g, x, y, w, h, UiUtil.argb(t.getAccent(), (int) (0x50 + 0x70 * (hov ? 1.0F : pulse * 0.6F))));

            int boxS = Math.min(w - 24, Math.max(16, h / 3));
            int bob = (int) (Math.sin(now / 350.0 + i * 1.3) * (hov ? 3 : 1.5));
            drawCrate(g, x + (w - boxS) / 2, y + 6 + bob, boxS, (int) (boxS * 0.8F), t, now, hov);

            int ty = y + 10 + (int) (boxS * 0.8F) + 4;
            g.drawCenteredString(this.font, "§l" + t.getName(), x + w / 2, ty, UiUtil.argb(t.getAccent(), 0xFF));
            ty += 11;
            // exclusivos: lista de objetos en vez de probabilidades
            if (t.hasExclusives()) {
                for (CosmeticItem ex : t.exclusiveItems()) {
                    if (ty + 9 > y + h - 18) break;
                    boolean has = CosmeticsConfig.getInstance().isOwnedForReal(ex.getId());
                    String nm = (has ? "§a✔ §7" : "§d❖ §f") + ex.getName();
                    while (this.font.width(nm) > w - 10 && nm.length() > 6) nm = nm.substring(0, nm.length() - 2) + "…";
                    g.drawString(this.font, nm, x + 5, ty, TEXT, false);
                    ty += 9;
                }
            }
            // probabilidades
            for (CosmeticRarity rr : CosmeticRarity.values()) {
                if (t.hasExclusives()) break;
                int ch = t.getChance(rr);
                if (ch <= 0) continue;
                if (ty + 9 > y + h - 18) break;
                int col = rr.getAnimatedColor(now);
                g.fill(x + 6, ty + 2, x + 10, ty + 6, 0xFF000000 | col);
                g.drawString(this.font, rr.getName(), x + 13, ty, 0xFFBBBBBB, false);
                String pc = ch + "%";
                g.drawString(this.font, pc, x + w - 6 - this.font.width(pc), ty, 0xFF000000 | col, false);
                ty += 9;
            }
            // precio
            String price = String.format("%,d", t.getPrice());
            int pw = this.font.width(price) + 18;
            int px = x + (w - pw) / 2, py = y + h - 16;
            UiUtil.round(g, px, py, pw, 13, hov ? 0xFF3B7BFF : BLUE);
            g.drawString(this.font, price, px + 5, py + 3, TEXT, false);
            g.drawString(this.font, "●", px + pw - 10, py + 3, 0xFFFFD34D, false);
        }
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.crates_hint", "§7Toca una caja · §cMíticos§7 y §fDivinos§7 solo en cajas · los §d❖ Exclusivos§7 solo en su caja"), this.width / 2, this.height - 12, MUTED);
    }

    /** Dibuja una caja "3D" con tapa, correas, cerradura y brillo. */
    private void drawCrate(GuiGraphics g, int x, int y, int w, int h, CrateType t, long now, boolean hov) {
        int base = t.getColor(), acc = t.getAccent();
        int dark = CosmeticRarity.lerp(base, 0x000000, 0.55F), mid = CosmeticRarity.lerp(base, 0x000000, 0.25F);
        // sombra
        g.fill(x + 2, y + h + 1, x + w - 2, y + h + 3, 0x50000000);
        // brillo detrás
        float p = 0.5F + 0.5F * (float) Math.sin(now / 250.0);
        for (int i = 3; i >= 1; i--) g.fill(x - i * 2, y - i * 2, x + w + i * 2, y + h + i * 2, UiUtil.argb(acc, (int) ((hov ? 22 : 12) * p / i)));
        // cuerpo
        g.fillGradient(x, y + h / 3, x + w, y + h, 0xFF000000 | mid, 0xFF000000 | dark);
        // cara lateral (profundidad)
        g.fill(x + w - 3, y + h / 3, x + w, y + h, 0x40000000);
        // tapa
        int lidLift = hov ? 2 : 0;
        g.fillGradient(x - 1, y - lidLift, x + w + 1, y + h / 3 - lidLift, 0xFF000000 | base, 0xFF000000 | mid);
        g.fill(x - 1, y + h / 3 - lidLift - 1, x + w + 1, y + h / 3 - lidLift, 0xFF000000 | dark);
        // correas
        int sw = Math.max(2, w / 10);
        g.fill(x + w / 4 - sw / 2, y - lidLift, x + w / 4 + sw / 2, y + h, 0xFF000000 | acc);
        g.fill(x + 3 * w / 4 - sw / 2, y - lidLift, x + 3 * w / 4 + sw / 2, y + h, 0xFF000000 | acc);
        // cerradura con gema
        int lw = Math.max(6, w / 5), lh = Math.max(6, h / 4);
        int lx = x + (w - lw) / 2, ly = y + h / 3 - lh / 2;
        g.fill(lx, ly, lx + lw, ly + lh, 0xFF000000 | acc);
        int gem = t.isExclusive() ? CosmeticRarity.hsv((now % 3000L) / 3000.0F, 0.6F, 1.0F) : CosmeticRarity.lerp(base, 0xFFFFFF, 0.3F + 0.5F * p);
        g.fill(lx + 2, ly + 2, lx + lw - 2, ly + lh - 2, 0xFF000000 | gem);
        // destello
        UiUtil.shine(g, x, y - lidLift, w, h + lidLift, now + t.ordinal() * 700L, 2600L);
        // borde
        UiUtil.outline(g, x - 1, y - lidLift, w + 2, h + lidLift, 0x80000000);
    }

    // ---------------------------------------------------------------- ruleta
    private boolean waitingServer = false;
    private long waitingSince = 0L;
    /** false mientras hay un premio de la ruleta sin guardar. */
    private boolean settled = true;

    private void open(CrateType t) {
        if (com.joad.client.economy.ServerWallet.isActive()) {
            // en servidores la caja la sortea el servidor: pedimos y esperamos el resultado
            if (waitingServer) return;
            if (CoinManager.getCoins() < t.getPrice()) {
                toast(com.joad.cosmetics.Tr.of("gui.joad.not_enough", "§cNo tienes suficientes monedas"));
                return;
            }
            waitingServer = true;
            waitingSince = System.currentTimeMillis();
            com.joad.client.economy.ServerWallet.openCrate(t.name());
            toast(com.joad.cosmetics.Tr.of("gui.joad.opening", "§7Abriendo…"));
            return;
        }
        if (!CoinManager.spendCoins(t.getPrice(), "crate:" + t.name())) {
            toast(com.joad.cosmetics.Tr.of("gui.joad.not_enough", "§cNo tienes suficientes monedas"));
            return;
        }
        com.joad.client.economy.MissionManager.onCrateOpened();
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        CosmeticItem prize = t.rollPrize(rnd, cfg::isOwnedForReal);
        boolean dup = cfg.isOwnedForReal(prize.getId());
        startSpin(t, prize, dup, dup ? prize.getRarity().getDuplicateRefund() : 0);
    }

    /** Respuesta del servidor a una caja pedida desde esta pantalla. */
    public static void onServerResult(com.joad.net.CrateResultPayload r) {
        if (!(com.joad.client.compat.Mc.screen() instanceof CrateScreen cs)) return;
        cs.waitingServer = false;
        CosmeticItem prize = r.itemId().isEmpty() ? null : CosmeticsRegistry.getItem(r.itemId());
        CrateType t;
        try { t = CrateType.valueOf(r.crate()); } catch (IllegalArgumentException e) { t = null; }
        if (prize == null || t == null) return; // el servidor ya avisó el motivo
        cs.startSpin(t, prize, r.duplicate(), r.refund());
    }

    private void startSpin(CrateType t, CosmeticItem prize, boolean dup, int refundCoins) {
        settle(); // por si quedaba un premio anterior pendiente
        settled = false;
        crate = t;
        won = prize;
        duplicate = dup;
        refund = refundCoins;
        reel.clear();
        for (int i = 0; i < REEL_LEN; i++) reel.add(i == WIN_INDEX ? won : t.roll(rnd));
        // un "casi" legendario justo después del ganador para dar emoción
        if (won.getRarity().getTier() < CosmeticRarity.LEGENDARY.getTier()) {
            CosmeticItem tease = t.roll(rnd);
            for (int k = 0; k < 8 && tease.getRarity().getTier() < CosmeticRarity.LEGENDARY.getTier(); k++) tease = t.roll(rnd);
            reel.set(WIN_INDEX + 1, tease);
        }
        jitter = (rnd.nextFloat() - 0.5F) * 0.7F;
        spinStart = System.currentTimeMillis();
        lastTickTile = -1;
        state = State.SPIN;
        sound(com.joad.JoadSoundEvents.CRATE_OPEN, 1.0F, 0.9F);
    }

    private int tileW() { return Math.max(40, Math.min(60, this.height / 4)); }

    private void renderSpin(GuiGraphics g, long now) {
        float p = Math.min(1.0F, (now - spinStart) / (float) SPIN_MS);
        float eased = 1.0F - (float) Math.pow(1.0F - p, 4);
        int tw = tileW(), th = (int) (tw * 1.25F), gap = 4, step = tw + gap;
        int cy = this.height / 2 - th / 2 + 6;
        int cx = this.width / 2;
        float target = WIN_INDEX * step + tw / 2.0F + jitter * tw;
        float offset = eased * target;
        int tile = (int) (offset / step);
        if (tile != lastTickTile) {
            lastTickTile = tile;
            sound(com.joad.JoadSoundEvents.CRATE_TICK, 0.9F + p * 0.5F, 0.5F);
        }
        g.drawCenteredString(this.font, "§l" + crate.getName(), cx, 34, UiUtil.argb(crate.getAccent(), 0xFF));
        // franja
        g.fill(0, cy - 8, this.width, cy + th + 8, 0xC0080808);
        g.fill(0, cy - 9, this.width, cy - 8, UiUtil.argb(crate.getAccent(), 0x80));
        g.fill(0, cy + th + 8, this.width, cy + th + 9, UiUtil.argb(crate.getAccent(), 0x80));
        g.enableScissor(0, cy - 8, this.width, cy + th + 8);
        for (int i = 0; i < reel.size(); i++) {
            int x = (int) (cx + i * step - offset);
            if (x + tw < 0 || x > this.width) continue;
            drawTile(g, reel.get(i), x, cy, tw, th, now, false);
        }
        // oscurecer bordes
        int fade = Math.min(80, this.width / 5);
        g.fillGradient(0, cy - 8, fade, cy + th + 8, 0xC0000000, 0xC0000000);
        g.fillGradient(this.width - fade, cy - 8, this.width, cy + th + 8, 0xC0000000, 0xC0000000);
        g.disableScissor();
        // marcador central
        g.fill(cx - 1, cy - 14, cx + 1, cy + th + 14, 0xFFFFD34D);
        g.fill(cx - 4, cy - 14, cx + 4, cy - 11, 0xFFFFD34D);
        g.fill(cx - 4, cy + th + 11, cx + 4, cy + th + 14, 0xFFFFD34D);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.skip", "§7Toca para saltar"), cx, cy + th + 20, MUTED);
        if (p >= 1.0F) finishSpin();
    }

    private void drawTile(GuiGraphics g, CosmeticItem it, int x, int y, int w, int h, long now, boolean big) {
        CosmeticRarity r = it.getRarity();
        int col = r.getAnimatedColor(now);
        UiUtil.round(g, x, y, w, h, 0xFF1E1E1E);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0x10000000, UiUtil.argb(col, 0x70));
        int s = Math.min(w - 8, h - 18);
        UiUtil.icon(g, it, x + (w - s) / 2, y + 4, s);
        if (r.getTier() >= CosmeticRarity.LEGENDARY.getTier()) UiUtil.shine(g, x + 1, y + 1, w - 2, h - 2, now, 1800L);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, 0xFF000000 | col);
        String name = it.getName();
        while (this.font.width(name) > w - 4 && name.length() > 3) name = name.substring(0, name.length() - 2) + "…";
        g.drawCenteredString(this.font, name, x + w / 2, y + h - 13, TEXT);
        UiUtil.rarityGlow(g, x, y, w, h, r, now);
    }

    /** Entrega el premio una sola vez. */
    private void settle() {
        if (settled) return;
        settled = true;
        if (com.joad.client.economy.ServerWallet.isActive()) return; // en servidores ya lo guardó el servidor
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        // la nube comprueba que el premio salga de esa caja y que la caja se pagó
        if (duplicate) CoinManager.addCoins(refund, "crate_dup:" + crate.name() + ":" + won.getId());
        else cfg.unlock(won.getId(), "crate:" + crate.name());
        cfg.addCrateOpened();
    }

    /** Si otra pantalla reemplaza a esta a media ruleta, el premio ya pagado no se pierde. */
    @Override
    public void removed() {
        settle();
        super.removed();
    }

    private void finishSpin() {
        if (state != State.SPIN) return;
        settle();
        state = State.REVEAL;
        revealStart = System.currentTimeMillis();
        boolean high = won.getRarity().getTier() >= CosmeticRarity.LEGENDARY.getTier();
        sound(high ? com.joad.JoadSoundEvents.CRATE_JACKPOT : com.joad.JoadSoundEvents.CRATE_WIN, 1.0F, 0.9F);
        if (won.getRarity() == CosmeticRarity.DIVINE) sound(SoundEvents.TOTEM_USE, 1.2F, 0.6F);
        sparks.clear();
        int n = 30 + won.getRarity().getTier() * 18;
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            float sp = 40 + rnd.nextFloat() * 140;
            int c = won.getRarity() == CosmeticRarity.DIVINE ? CosmeticRarity.hsv(rnd.nextFloat(), 0.6F, 1.0F)
                : CosmeticRarity.lerp(won.getRarity().getColor(), 0xFFFFFF, rnd.nextFloat() * 0.6F);
            sparks.add(new float[]{this.width / 2.0F, this.height / 2.0F - 10, (float) Math.cos(a) * sp, (float) Math.sin(a) * sp - 40, 1.0F + rnd.nextFloat() * 0.8F, c});
        }
        lastFrame = System.currentTimeMillis();
    }

    // ------------------------------------------------------------- revelación
    private int[] revealButtons() {
        int bw = 74, bh = 18, gap = 6;
        int total = bw * 3 + gap * 2;
        int x0 = (this.width - total) / 2, y = this.height - 30;
        return new int[]{x0, x0 + bw + gap, x0 + (bw + gap) * 2, y, bw, bh};
    }

    private void renderReveal(GuiGraphics g, int mx, int my, long now) {
        CosmeticRarity r = won.getRarity();
        int col = r.getAnimatedColor(now);
        int cx = this.width / 2, cy = this.height / 2 - 10;
        float age = (now - revealStart) / 1000.0F;
        float pop = Math.min(1.0F, age * 3.0F);
        float scale = 1.0F + 0.25F * (float) Math.sin(pop * Math.PI) ;

        // rayos giratorios
        int rays = 12;
        int len = Math.min(this.width, this.height);
        com.joad.client.compat.Gui.push(g);
        com.joad.client.compat.Gui.translate(g, cx, cy);
        com.joad.client.compat.Gui.rotate(g, age * 0.6F);
        for (int i = 0; i < rays; i++) {
            com.joad.client.compat.Gui.rotate(g, (float) (Math.PI * 2 / rays));
            g.fillGradient(-3, 0, 3, len / 2, UiUtil.argb(col, 0x60), 0x00000000);
        }
        com.joad.client.compat.Gui.pop(g);
        // halo
        for (int i = 6; i >= 1; i--) {
            int s = (int) ((22 + i * 6) * pop);
            g.fill(cx - s, cy - s, cx + s, cy + s, UiUtil.argb(col, 10));
        }

        // chispas
        float dt = Math.min(0.05F, (now - lastFrame) / 1000.0F);
        for (int i = sparks.size() - 1; i >= 0; i--) {
            float[] s = sparks.get(i);
            s[0] += s[2] * dt; s[1] += s[3] * dt; s[3] += 90 * dt; s[2] *= 0.985F; s[4] -= dt;
            if (s[4] <= 0) { sparks.remove(i); continue; }
            int al = (int) (Math.min(1.0F, s[4]) * 255);
            int sz = s[4] > 0.6F ? 2 : 1;
            g.fill((int) s[0] - sz, (int) s[1] - sz, (int) s[0] + sz, (int) s[1] + sz, UiUtil.argb((int) s[5], al));
        }

        // objeto
        int size = (int) (Math.min(64, this.height / 3) * scale * pop);
        if (size > 2) {
            int bx = cx - size / 2 - 6, by = cy - size / 2 - 6;
            UiUtil.round(g, bx, by, size + 12, size + 12, 0xE0141414);
            g.fillGradient(bx + 1, by + 1, bx + size + 11, by + size + 11, 0x10000000, UiUtil.argb(col, 0x80));
            UiUtil.icon(g, won, cx - size / 2, cy - size / 2, size);
            UiUtil.shine(g, bx + 1, by + 1, size + 10, size + 10, now, 1500L);
            UiUtil.rarityGlow(g, bx, by, size + 12, size + 12, r, now);
        }
        int ty = cy + Math.min(64, this.height / 3) / 2 + 12;
        // nombre grande
        com.joad.client.compat.Gui.push(g);
        com.joad.client.compat.Gui.translate(g, cx, ty);
        com.joad.client.compat.Gui.scale(g, 1.5F, 1.5F);
        g.drawCenteredString(this.font, "§l" + won.getName(), 0, 0, 0xFF000000 | col);
        com.joad.client.compat.Gui.pop(g);
        ty += 15;
        g.drawCenteredString(this.font, r.getLabel() + " §8· §7" + won.getCategory().getDisplayName(), cx, ty, TEXT);
        ty += 11;
        if (duplicate) g.drawCenteredString(this.font, com.joad.cosmetics.Tr.f("gui.joad.duplicate", "§7Ya lo tenías · §e+%s monedas", refund), cx, ty, TEXT);
        else g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.new", "§a§l¡NUEVO!"), cx, ty, TEXT);

        if (age > 0.6F) {
            int[] b = revealButtons();
            boolean eq = won.getCategory().isEquippable();
            button(g, mx, my, b[0], b[3], b[4], b[5], eq ? com.joad.cosmetics.Tr.of("gui.joad.equip", "Equipar") : "OK", 0xFF25603A, 0xFF2F7A47);
            button(g, mx, my, b[1], b[3], b[4], b[5], com.joad.cosmetics.Tr.f("gui.joad.again", "Otra (%s)", shortPrice(crate.getPrice())), BLUE, 0xFF3B7BFF);
            button(g, mx, my, b[2], b[3], b[4], b[5], com.joad.cosmetics.Tr.of("gui.joad.crates", "Cajas"), 0xFF2A2A2A, 0xFF383838);
        }
    }

    private String shortPrice(int p) {
        return p >= 1000 ? (p / 1000) + (p % 1000 == 0 ? "" : "." + (p % 1000) / 100) + "k" : String.valueOf(p);
    }

    private void button(GuiGraphics g, int mx, int my, int x, int y, int w, int h, String label, int c, int hc) {
        boolean hov = in(mx, my, x, y, w, h);
        UiUtil.round(g, x, y, w, h, hov ? hc : c);
        g.drawCenteredString(this.font, label, x + w / 2, y + (h - 8) / 2, TEXT);
    }

    // ================================================================= input
    @Override
    //? >=1.21.9
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
    //? else
    public boolean mouseClicked(double joadX, double joadY, int joadB) { MouseButtonEvent e = new MouseButtonEvent(joadX, joadY, joadB); boolean doubleClick = false;
    //? end
        double mx = e.x(), my = e.y();
        if (e.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(e, doubleClick);
        if (in(mx, my, 4, 4, 52, 16) && state != State.SPIN) {
            click();
            if (state == State.REVEAL) state = State.SELECT;
            else onClose();
            return true;
        }
        switch (state) {
            case SELECT -> {
                CrateType[] types = CrateType.values();
                for (int i = 0; i < types.length; i++) {
                    int[] r = crateRect(i);
                    if (in(mx, my, r[0], r[1], r[2], r[3])) {
                        open(types[i]);
                        return true;
                    }
                }
            }
            case SPIN -> {
                finishSpin();
                return true;
            }
            case REVEAL -> {
                if ((System.currentTimeMillis() - revealStart) < 600L) return true;
                int[] b = revealButtons();
                if (in(mx, my, b[0], b[3], b[4], b[5])) {
                    click();
                    if (won.getCategory().isEquippable()) {
                        CosmeticsConfig.getInstance().setEquipped(won.getCategory(), won.getId());
                        toast(com.joad.cosmetics.Tr.f("gui.joad.equipped_item", "§a%s equipado", won.getName()));
                    }
                    state = State.SELECT;
                    return true;
                }
                if (in(mx, my, b[1], b[3], b[4], b[5])) { click(); open(crate); return true; }
                if (in(mx, my, b[2], b[3], b[4], b[5])) { click(); state = State.SELECT; return true; }
            }
        }
        return super.mouseClicked(e, doubleClick);
    }

    private void click() {
        com.joad.client.compat.Mc.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F, 0.25F);
    }
}
