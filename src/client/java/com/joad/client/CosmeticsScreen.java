package com.joad.client;

import com.joad.client.cosmetics.*;
import com.joad.client.economy.CoinManager;
import com.joad.client.emote.EmoteManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

/** Guardarropa estilo Essential: categorías, cuadrícula de tarjetas y vista previa 3D giratoria. */
public class CosmeticsScreen extends Screen {
    // Paleta (estilo Essential oscuro)
    private static final int BG = 0xF0121212, HEADER = 0xFF1A1A1A, SIDEBAR = 0xFF161616, LINE = 0xFF2C2C2C;
    private static final int CARD = 0xFF242424, CARD_HOVER = 0xFF2E2E2E, CARD_SEL = 0xFFE8E8E8;
    private static final int TEXT = 0xFFFFFFFF, MUTED = 0xFF8A8A8A, BLUE = 0xFF2F6BEA, GREEN = 0xFF3BD16F;

    private static CosmeticCategory lastCategory = CosmeticCategory.WINGS;
    private CosmeticCategory category = lastCategory;
    private double scroll = 0;
    private float yaw = 25.0F;
    private boolean dragging = false;
    private String toast = "";
    private long toastUntil = 0L;

    // layout
    private int headerH, sideW, gridX, gridY, gridW, gridH, prevX, prevW, cardW, cardH, cols, gap;

    public CosmeticsScreen() {
        super(Component.literal("Joad Wardrobe"));
    }

    @Override
    protected void init() {
        super.init();
        layout();
    }

    private void layout() {
        headerH = 24;
        sideW = 76;
        prevW = Math.max(110, (int) (this.width * 0.30));
        prevX = this.width - prevW;
        gridX = sideW + 6;
        gridY = headerH + 18;
        gridW = prevX - gridX - 6;
        gridH = this.height - gridY - 6;
        gap = 4;
        cardW = 56;
        cardH = 68;
        cols = Math.max(1, (gridW + gap) / (cardW + gap));
        cardW = (gridW - gap * (cols - 1)) / cols;
        cardW = Math.min(cardW, 76);
    }

    private void toast(String msg) {
        toast = msg;
        toastUntil = System.currentTimeMillis() + 2500;
    }

    private void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    // ------------------------------------------------------------- render
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float pt) {
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        layout();
        g.fill(0, 0, this.width, this.height, BG);
        renderHeader(g, mx, my);
        renderSidebar(g, mx, my);
        renderGrid(g, mx, my);
        renderPreview(g, mx, my);
        if (System.currentTimeMillis() < toastUntil) {
            int w = this.font.width(toast) + 16;
            int x = gridX + (gridW - w) / 2, y = this.height - 24;
            round(g, x, y, w, 16, 0xF0202020);
            g.renderOutline(x, y, w, 16, 0xFF3A3A3A);
            g.drawString(this.font, toast, x + 8, y + 4, TEXT, false);
        }
    }

    private void round(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x + 1, y, x + w - 1, y + h, c);
        g.fill(x, y + 1, x + w, y + h - 1, c);
    }

    private boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // Botones de la cabecera: devuelve x inicial de cada uno (de derecha a izquierda)
    private int[] headerButtons() {
        int closeX = this.width - 22;
        int coinsW = this.font.width(coinText()) + 18;
        int coinsX = closeX - 6 - coinsW;
        int infW = this.font.width("∞") + 12;
        int infX = coinsX - 4 - infW;
        int addW = this.font.width("+50k") + 12;
        int addX = infX - 4 - addW;
        String daily = dailyText();
        int dayW = this.font.width(daily) + 12;
        int dayX = addX - 4 - dayW;
        return new int[]{closeX, coinsX, coinsW, infX, infW, addX, addW, dayX, dayW};
    }

    private String coinText() {
        return CoinManager.isInfinite() ? "∞" : String.format("%,d", CoinManager.getCoins());
    }

    private String dailyText() {
        return CoinManager.canClaimDailyReward() ? "Regalo +500" : CoinManager.getDailyCooldownFormatted();
    }

    private void renderHeader(GuiGraphics g, int mx, int my) {
        g.fill(0, 0, this.width, headerH, HEADER);
        g.fill(0, headerH, this.width, headerH + 1, LINE);
        g.drawString(this.font, "§lJOAD", 10, 8, TEXT, false);
        g.drawString(this.font, "Wardrobe", 10 + this.font.width("§lJOAD") + 6, 8, MUTED, false);

        int[] b = headerButtons();
        int y = 4, h = 16;
        // cerrar
        round(g, b[0], y, 16, h, in(mx, my, b[0], y, 16, h) ? 0xFF5A2020 : 0xFF2A2A2A);
        g.drawCenteredString(this.font, "✕", b[0] + 8, y + 4, TEXT);
        // monedas (chip azul como en Essential)
        round(g, b[1], y, b[2], h, BLUE);
        g.drawString(this.font, coinText(), b[1] + 6, y + 4, TEXT, false);
        g.drawString(this.font, "●", b[1] + b[2] - 10, y + 4, 0xFFFFD34D, false);
        // infinito
        boolean inf = CoinManager.isInfinite();
        round(g, b[3], y, b[4], h, inf ? 0xFF7A3FE0 : (in(mx, my, b[3], y, b[4], h) ? 0xFF383838 : 0xFF2A2A2A));
        g.drawString(this.font, "∞", b[3] + 6, y + 4, TEXT, false);
        // +50k
        round(g, b[5], y, b[6], h, in(mx, my, b[5], y, b[6], h) ? 0xFF383838 : 0xFF2A2A2A);
        g.drawString(this.font, "+50k", b[5] + 6, y + 4, 0xFFFFD34D, false);
        // diario
        boolean can = CoinManager.canClaimDailyReward();
        round(g, b[7], y, b[8], h, can ? (in(mx, my, b[7], y, b[8], h) ? 0xFF2F7A47 : 0xFF25603A) : 0xFF222222);
        g.drawString(this.font, dailyText(), b[7] + 6, y + 4, can ? TEXT : MUTED, false);
    }

    private void renderSidebar(GuiGraphics g, int mx, int my) {
        g.fill(0, headerH + 1, sideW, this.height, SIDEBAR);
        g.fill(sideW, headerH + 1, sideW + 1, this.height, LINE);
        int y = headerH + 8;
        int step = rowStep(), rh = step - 2;
        for (CosmeticCategory cat : CosmeticCategory.values()) {
            boolean sel = cat == category;
            boolean hov = in(mx, my, 4, y, sideW - 8, rh);
            if (sel || hov) round(g, 4, y, sideW - 8, rh, sel ? 0xFF2C2C2C : 0xFF1F1F1F);
            if (sel) g.fill(4, y + 2, 6, y + rh - 2, TEXT);
            g.drawString(this.font, cat.getDisplayName(), 11, y + (rh - 8) / 2, sel ? TEXT : MUTED, false);
            y += step;
        }
        int by = this.height - 26;
        boolean hov = in(mx, my, 4, by, sideW - 8, 18);
        round(g, 4, by, sideW - 8, 18, hov ? 0xFF5A2020 : 0xFF2A1A1A);
        g.drawCenteredString(this.font, "Quitar todo", sideW / 2, by + 5, 0xFFFF8080);
        g.drawCenteredString(this.font, "§8[B] Emotes", sideW / 2, by - 14, MUTED);
    }

    private int rowStep() {
        int n = CosmeticCategory.values().length;
        int avail = this.height - headerH - 8 - 46;
        return Math.max(11, Math.min(21, avail / n));
    }

    private List<CosmeticItem> items() {
        return CosmeticsRegistry.getCategoryItems(category);
    }

    private int maxScroll() {
        int rows = (items().size() + cols - 1) / cols;
        return Math.max(0, rows * (cardH + gap) - gap - gridH);
    }

    private void renderGrid(GuiGraphics g, int mx, int my) {
        g.drawString(this.font, "§l" + category.getDisplayName(), gridX, headerH + 6, TEXT, false);
        String sub = category.getDescription();
        g.drawString(this.font, sub, gridX + this.font.width("§l" + category.getDisplayName()) + 8, headerH + 6, MUTED, false);

        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        List<CosmeticItem> list = items();
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        g.enableScissor(gridX, gridY, gridX + gridW, gridY + gridH);
        for (int i = 0; i < list.size(); i++) {
            CosmeticItem it = list.get(i);
            int cx = gridX + (i % cols) * (cardW + gap);
            int cy = gridY + (i / cols) * (cardH + gap) - (int) scroll;
            if (cy + cardH < gridY || cy > gridY + gridH) continue;
            boolean hov = in(mx, my, cx, cy, cardW, cardH) && my >= gridY && my < gridY + gridH;
            boolean equipped = it.getCategory().isEquippable()
                ? it.getId().equals(cfg.getEquipped(it.getCategory()))
                : it.getId().equals(EmoteManager.getCurrent());
            boolean owned = cfg.isUnlocked(it.getId());

            if (equipped) round(g, cx - 1, cy - 1, cardW + 2, cardH + 2, CARD_SEL);
            round(g, cx, cy, cardW, cardH, hov ? CARD_HOVER : CARD);
            // fondo de miniatura con degradado según rareza
            int rc = it.getRarity().getColor();
            g.fillGradient(cx + 2, cy + 2, cx + cardW - 2, cy + cardH - 18, 0x00000000 | 0x10000000, (rc & 0xFFFFFF) | 0x40000000);
            // miniatura
            int thumb = Math.min(cardW - 8, cardH - 24);
            int tx = cx + (cardW - thumb) / 2, ty = cy + 4;
            if (it.getCategory() == CosmeticCategory.WINGS) {
                int half = thumb / 2;
                g.blit(it.getIcon(), tx, ty, tx + half, ty + thumb, 1.0F, 0.0F, 0.0F, 1.0F);
                g.blit(it.getIcon(), tx + half, ty, tx + half * 2, ty + thumb, 0.0F, 1.0F, 0.0F, 1.0F);
            } else {
                g.blit(it.getIcon(), tx, ty, tx + thumb, ty + thumb, 0.0F, 1.0F, 0.0F, 1.0F);
            }
            // barra inferior de rareza
            g.fill(cx + 1, cy + cardH - 2, cx + cardW - 1, cy + cardH, rc | 0xFF000000);
            // nombre
            String name = it.getName();
            while (this.font.width(name) > cardW - 6 && name.length() > 3) name = name.substring(0, name.length() - 2) + "…";
            g.drawString(this.font, name, cx + 3, cy + cardH - 13, owned ? TEXT : MUTED, false);
            // estado
            if (equipped) {
                g.drawString(this.font, "✔", cx + cardW - 9, cy + 3, GREEN, true);
            } else if (!owned) {
                String price = String.valueOf(it.getCoinPrice());
                int pw = this.font.width(price) + 12;
                round(g, cx + cardW - pw - 2, cy + 2, pw, 11, BLUE);
                g.drawString(this.font, price, cx + cardW - pw + 1, cy + 4, TEXT, false);
                g.drawString(this.font, "●", cx + cardW - 10, cy + 4, 0xFFFFD34D, false);
            } else if (owned && hov) {
                g.drawString(this.font, it.getCategory().isEquippable() ? "+" : "▶", cx + cardW - 9, cy + 3, TEXT, true);
            }
        }
        g.disableScissor();

        // tooltip
        for (int i = 0; i < list.size(); i++) {
            int cx = gridX + (i % cols) * (cardW + gap);
            int cy = gridY + (i / cols) * (cardH + gap) - (int) scroll;
            if (in(mx, my, cx, cy, cardW, cardH) && my >= gridY && my < gridY + gridH) {
                CosmeticItem it = list.get(i);
                g.setTooltipForNextFrame(this.font, List.of(
                    Component.literal(it.getName()).getVisualOrderText(),
                    Component.literal(it.getRarity().getLabel()).getVisualOrderText(),
                    Component.literal("§7" + it.getDescription()).getVisualOrderText()), mx, my);
            }
        }
    }

    private void renderPreview(GuiGraphics g, int mx, int my) {
        g.fill(prevX, headerH + 1, this.width, this.height, 0xFF0E0E0E);
        g.fill(prevX - 1, headerH + 1, prevX, this.height, LINE);
        g.drawCenteredString(this.font, "§lVista previa", prevX + prevW / 2, headerH + 8, TEXT);
        g.drawCenteredString(this.font, "Arrastra para girar", prevX + prevW / 2, headerH + 19, MUTED);

        int top = headerH + 30, bottom = this.height - 34;
        // pedestal
        int cxp = prevX + prevW / 2;
        g.fill(cxp - 36, bottom - 2, cxp + 36, bottom, 0x55FFFFFF);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            int size = Math.max(30, Math.min(70, (bottom - top) / 3));
            try {
                renderPlayer(g, prevX + 4, top, this.width - 4, bottom, size, mc.player);
            } catch (Throwable ignored) {
            }
            g.drawCenteredString(this.font, mc.player.getName().getString(), cxp, bottom + 6, TEXT);
        }
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        int eq = 0;
        for (CosmeticCategory c : CosmeticCategory.values()) if (c.isEquippable() && CosmeticsRegistry.getItem(cfg.getEquipped(c)) != null) eq++;
        g.drawCenteredString(this.font, eq + " cosmético" + (eq == 1 ? "" : "s") + " equipado" + (eq == 1 ? "" : "s"), cxp, bottom + 18, MUTED);
    }

    private void renderPlayer(GuiGraphics g, int x1, int y1, int x2, int y2, int size, LivingEntity entity) {
        var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        var renderer = dispatcher.getRenderer(entity);
        EntityRenderState state = renderer.createRenderState(entity, 1.0F);
        state.lightCoords = 15728880;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        if (state instanceof LivingEntityRenderState ls) {
            ls.bodyRot = 180.0F + yaw;
            ls.yRot = 0.0F;
            ls.xRot = 0.0F;
            ls.boundingBoxWidth = ls.boundingBoxWidth / ls.scale;
            ls.boundingBoxHeight = ls.boundingBoxHeight / ls.scale;
            ls.scale = 1.0F;
        }
        Quaternionf rot = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf cam = new Quaternionf().rotateX((float) Math.toRadians(-8));
        rot.mul(cam);
        Vector3f offset = new Vector3f(0.0F, state.boundingBoxHeight / 2.0F + 0.0625F, 0.0F);
        g.submitEntityRenderState(state, size, offset, rot, cam, x1, y1, x2, y2);
    }

    // ------------------------------------------------------------- input
    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        double mx = e.x(), my = e.y();
        if (e.button() != 0) return super.mouseClicked(e, doubleClick);
        int[] b = headerButtons();
        int y = 4, h = 16;
        if (in(mx, my, b[0], y, 16, h)) { click(); this.onClose(); return true; }
        if (in(mx, my, b[3], y, b[4], h)) {
            click();
            CoinManager.toggleInfinite();
            toast(CoinManager.isInfinite() ? "Monedas infinitas activadas" : "Monedas infinitas desactivadas");
            return true;
        }
        if (in(mx, my, b[5], y, b[6], h)) { click(); CoinManager.addCoins(50000, "menu"); toast("+50,000 monedas"); return true; }
        if (in(mx, my, b[7], y, b[8], h)) {
            if (CoinManager.claimDailyReward()) { click(); toast("¡+500 monedas reclamadas!"); }
            return true;
        }
        // categorías
        int cy = headerH + 8;
        int step = rowStep();
        for (CosmeticCategory cat : CosmeticCategory.values()) {
            if (in(mx, my, 4, cy, sideW - 8, step - 2)) {
                click();
                category = cat;
                lastCategory = cat;
                scroll = 0;
                return true;
            }
            cy += step;
        }
        if (in(mx, my, 4, this.height - 26, sideW - 8, 18)) {
            click();
            CosmeticsConfig.getInstance().unequipAll();
            EmoteManager.stop();
            toast("Cosméticos quitados");
            return true;
        }
        // tarjetas
        if (in(mx, my, gridX, gridY, gridW, gridH)) {
            List<CosmeticItem> list = items();
            for (int i = 0; i < list.size(); i++) {
                int cx = gridX + (i % cols) * (cardW + gap);
                int cyy = gridY + (i / cols) * (cardH + gap) - (int) scroll;
                if (in(mx, my, cx, cyy, cardW, cardH)) {
                    click();
                    onCardClicked(list.get(i));
                    return true;
                }
            }
        }
        // vista previa
        if (in(mx, my, prevX, headerH, prevW, this.height - headerH)) {
            dragging = true;
            return true;
        }
        return super.mouseClicked(e, doubleClick);
    }

    private void onCardClicked(CosmeticItem it) {
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        if (!cfg.isUnlocked(it.getId())) {
            if (CoinManager.spendCoins(it.getCoinPrice())) {
                cfg.unlock(it.getId());
                toast("¡" + it.getName() + " desbloqueado!");
            } else {
                toast("No tienes suficientes monedas");
                return;
            }
        }
        if (it.getCategory().isEquippable()) {
            if (it.getId().equals(cfg.getEquipped(it.getCategory()))) {
                cfg.unequip(it.getCategory());
            } else {
                cfg.setEquipped(it.getCategory(), it.getId());
            }
        } else {
            if (it.getId().equals(EmoteManager.getCurrent())) EmoteManager.stop();
            else EmoteManager.play(it.getId(), false);
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        dragging = false;
        return super.mouseReleased(e);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (dragging) {
            yaw -= (float) dx * 2.0F;
            return true;
        }
        return super.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        if (in(mx, my, gridX, gridY, gridW, gridH)) {
            scroll -= v * 20;
            return true;
        }
        if (in(mx, my, prevX, headerH, prevW, this.height - headerH)) {
            yaw += (float) v * 15.0F;
            return true;
        }
        return super.mouseScrolled(mx, my, h, v);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
