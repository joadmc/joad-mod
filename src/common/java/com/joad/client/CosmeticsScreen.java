package com.joad.client;

import com.joad.client.cosmetics.*;
import com.joad.cosmetics.*;
import com.joad.client.economy.CoinManager;
import com.joad.client.emote.EmoteManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
//? >=1.21.9
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//? else
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
//? end
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
//? >=1.19.4
import org.joml.Quaternionf;
import org.joml.Vector3f;
//? end

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Guardarropa: categorías, cuadrícula de tarjetas y vista previa 3D giratoria. */
public class CosmeticsScreen extends Screen {
    // Paleta (tema oscuro)
    private static final int BG = 0xF0121212, HEADER = 0xFF1A1A1A, SIDEBAR = 0xFF161616, LINE = 0xFF2C2C2C;
    private static final int CARD = 0xFF242424, CARD_HOVER = 0xFF2E2E2E, CARD_SEL = 0xFFE8E8E8;
    private static final int TEXT = 0xFFFFFFFF, MUTED = 0xFF8A8A8A, BLUE = 0xFF2F6BEA, GREEN = 0xFF3BD16F;

    private static CosmeticCategory lastCategory = CosmeticCategory.WINGS;
    private static boolean sortDesc = false; // false: Común → Divino
    private static CosmeticRarity rarityFilter = null; // v3.6: null = todas las rarezas
    private CosmeticCategory category = lastCategory;
    private double scroll = 0;
    private float yaw = 25.0F;
    private boolean dragging = false;
    private float zoom = 1.0F;          // v3.5: rueda sobre la vista previa = acercar/alejar
    private long lastTouch = 0L, lastFrame = 0L; // gira solo cuando no lo tocas
    private String toast = "";
    /** v3.6: cosmético bloqueado que te estás probando (botón Comprar en la vista previa). */
    private CosmeticItem trying = null;
    private long toastUntil = 0L;

    // layout
    private int headerH, sideW, gridX, gridY, gridW, gridH, prevX, prevW, cardW, cardH, cols, gap;

    public CosmeticsScreen() {
        super(Component.literal(com.joad.cosmetics.Tr.of("gui.joad.wardrobe_title", "Guardarropa Joad")));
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

    /** 1500 → "1.5k", 100000 → "100k" para que el precio quepa en la tarjeta. */
    static String shortPrice(int p) {
        if (p >= 1_000_000) return trimZero(p / 1_000_000.0) + "M";
        if (p >= 10_000) return (p / 1000) + "k";
        if (p >= 1_000) return trimZero(p / 1000.0) + "k";
        return String.valueOf(p);
    }

    private static String trimZero(double v) {
        String t = String.format(java.util.Locale.ROOT, "%.1f", v);
        return t.endsWith(".0") ? t.substring(0, t.length() - 2) : t;
    }

    @Override
    public void removed() {
        // el probador nunca se queda puesto al cerrar
        TryOn.clear();
        trying = null;
        super.removed();
    }

    private void toast(String msg) {
        toast = msg;
        toastUntil = System.currentTimeMillis() + 2500;
    }

    private void click() {
        com.joad.client.compat.Mc.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F, 0.25F);
    }

    // ------------------------------------------------------------- render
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
        layout();
        long now = System.currentTimeMillis();
        g.fillGradient(0, 0, this.width, this.height, 0xF2141218, 0xF2080808);
        renderHeader(g, mx, my);
        renderSidebar(g, mx, my);
        renderGrid(g, mx, my);
        renderPreview(g, mx, my);
        if (System.currentTimeMillis() < toastUntil) {
            int w = this.font.width(toast) + 16;
            int x = gridX + (gridW - w) / 2, y = this.height - 24;
            round(g, x, y, w, 16, 0xF0202020);
            UiUtil.outline(g, x, y, w, 16, 0xFF3A3A3A);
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
        int misW = this.font.width(missionText()) + 12;
        int misX = coinsX - 4 - misW;
        return new int[]{closeX, coinsX, coinsW, misX, misW};
    }

    private String coinText() {
        return String.format("%,d", CoinManager.getCoins());
    }

    private String missionText() {
        int n = com.joad.client.economy.MissionManager.claimableCount();
        return n > 0 ? com.joad.cosmetics.Tr.f("gui.joad.missions_count", "★ Misiones (%s)", n) : com.joad.cosmetics.Tr.of("gui.joad.missions_button", "★ Misiones");
    }

    private void renderHeader(GuiGraphics g, int mx, int my) {
        g.fill(0, 0, this.width, headerH, HEADER);
        g.fill(0, headerH, this.width, headerH + 1, LINE);
        g.drawString(this.font, "§lJOAD", 10, 8, TEXT, false);
        g.drawString(this.font, com.joad.cosmetics.Tr.of("gui.joad.wardrobe_word", "Guardarropa"), 10 + this.font.width("§lJOAD") + 6, 8, MUTED, false);

        int[] b = headerButtons();
        int y = 4, h = 16;
        // cerrar
        round(g, b[0], y, 16, h, in(mx, my, b[0], y, 16, h) ? 0xFF5A2020 : 0xFF2A2A2A);
        g.drawCenteredString(this.font, "✕", b[0] + 8, y + 4, TEXT);
        // monedas (chip azul)
        round(g, b[1], y, b[2], h, BLUE);
        g.drawString(this.font, coinText(), b[1] + 6, y + 4, TEXT, false);
        g.drawString(this.font, "●", b[1] + b[2] - 10, y + 4, 0xFFFFD34D, false);
        // misiones (verde que late si hay recompensas por reclamar)
        boolean ready = com.joad.client.economy.MissionManager.claimableCount() > 0;
        boolean hm = in(mx, my, b[3], y, b[4], h);
        float pm = 0.5F + 0.5F * (float) Math.sin(System.currentTimeMillis() / 250.0);
        int mc = ready ? (0xFF000000 | CosmeticRarity.lerp(0x25603A, 0x35A05A, hm ? 1.0F : pm)) : (hm ? 0xFF383838 : 0xFF2A2A2A);
        round(g, b[3], y, b[4], h, mc);
        g.drawString(this.font, missionText(), b[3] + 6, y + 4, ready ? TEXT : 0xFFFFD34D, false);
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
        long now = System.currentTimeMillis();
        // Cajas (dorado que late)
        int cyb = cratesBtnY();
        boolean hc = in(mx, my, 4, cyb, sideW - 8, 18);
        float pl = 0.5F + 0.5F * (float) Math.sin(now / 300.0);
        int gold = CosmeticRarity.lerp(0xC07A00, 0xFFB52E, hc ? 1.0F : pl);
        round(g, 4, cyb, sideW - 8, 18, 0xFF000000 | gold);
        UiUtil.shine(g, 5, cyb + 1, sideW - 10, 16, now, 2200L);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.crates_header", "§l✦ CAJAS ✦"), sideW / 2, cyb + 5, TEXT);
        // Efectos ON/OFF
        int eyb = effectsBtnY();
        boolean fx = CosmeticsConfig.getInstance().isEffectsEnabled();
        boolean he = in(mx, my, 4, eyb, sideW - 8, 14);
        round(g, 4, eyb, sideW - 8, 14, he ? 0xFF333333 : 0xFF242424);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.f("gui.joad.effects", "Efectos: %s", (fx ? com.joad.cosmetics.Tr.of("gui.joad.on", "§aSÍ") : com.joad.cosmetics.Tr.of("gui.joad.off", "§cNO"))), sideW / 2, eyb + 3, TEXT);
        // Ver cosméticos de otros jugadores ON/OFF
        int oyb = othersBtnY();
        boolean others = CosmeticsConfig.getInstance().isShowOthers();
        boolean ho = in(mx, my, 4, oyb, sideW - 8, 14);
        round(g, 4, oyb, sideW - 8, 14, ho ? 0xFF333333 : 0xFF242424);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.f("gui.joad.others", "Otros: %s", (others ? com.joad.cosmetics.Tr.of("gui.joad.on", "§aSÍ") : com.joad.cosmetics.Tr.of("gui.joad.off", "§cNO"))), sideW / 2, oyb + 3, TEXT);
        // v3.6: conjuntos guardados
        int ob = outfitsBtnY();
        boolean hob = in(mx, my, 4, ob, sideW - 8, 16);
        round(g, 4, ob, sideW - 8, 16, hob ? 0xFF3A4FA0 : 0xFF2A3A78);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.outfits", "Conjuntos"), sideW / 2, ob + 4, TEXT);
        int by = this.height - 22;
        boolean hov = in(mx, my, 4, by, sideW - 8, 16);
        round(g, 4, by, sideW - 8, 16, hov ? 0xFF5A2020 : 0xFF2A1A1A);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.remove_all", "Quitar todo"), sideW / 2, by + 4, 0xFFFF8080);
    }

    private int rowStep() {
        int n = CosmeticCategory.values().length;
        int avail = this.height - headerH - 8 - 96;
        return Math.max(9, Math.min(21, avail / n));
    }

    private int effectsBtnY() { return this.height - 38; }

    private int outfitsBtnY() { return this.height - 93; }

    private int cratesBtnY() { return this.height - 74; }

    private int othersBtnY() { return this.height - 54; }


    /** Lista ordenada de la categoría; solo se reordena si cambia la categoría o el orden. */
    private List<CosmeticItem> items() {
        List<CosmeticItem> sorted = new ArrayList<>();
        for (CosmeticItem it : CosmeticsRegistry.getCategoryItems(category)) {
            if (rarityFilter == null || it.getRarity() == rarityFilter) sorted.add(it);
        }
        Comparator<CosmeticItem> cmp = Comparator.comparingInt((CosmeticItem it) -> it.getRarity().getTier())
            .thenComparingInt(CosmeticItem::getCoinPrice);
        sorted.sort(sortDesc ? cmp.reversed() : cmp);
        // v3.6: los favoritos (clic derecho) van primero
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        List<CosmeticItem> out = new ArrayList<>();
        for (CosmeticItem it : sorted) if (cfg.isFavorite(it.getId())) out.add(it);
        for (CosmeticItem it : sorted) if (!cfg.isFavorite(it.getId())) out.add(it);
        return out;
    }

    private String sortLabel() { return sortDesc ? com.joad.cosmetics.Tr.of("gui.joad.sort_desc", "Rareza ▼") : com.joad.cosmetics.Tr.of("gui.joad.sort_asc", "Rareza ▲"); }

    private int sortBtnX() { return gridX + gridW - this.font.width(sortLabel()) - 10; }

    // v3.6: filtro por rareza (Todas → Común → Raro → ...)
    private String filterLabel() { return rarityFilter == null ? com.joad.cosmetics.Tr.of("gui.joad.filter_all", "Todas") : rarityFilter.getName(); }

    private int filterBtnW() { return this.font.width(filterLabel()) + 8; }

    private int filterBtnX() { return sortBtnX() - filterBtnW() - 4; }

    private int maxScroll() {
        int rows = (items().size() + cols - 1) / cols;
        return Math.max(0, rows * (cardH + gap) - gap - gridH);
    }

    private void renderGrid(GuiGraphics g, int mx, int my) {
        g.drawString(this.font, "§l" + category.getDisplayName(), gridX, headerH + 6, TEXT, false);
        String sub = category.getDescription();
        int subX = gridX + this.font.width("§l" + category.getDisplayName()) + 8;
        int sbx = sortBtnX();
        if (subX + this.font.width(sub) < filterBtnX() - 70) g.drawString(this.font, sub, subX, headerH + 6, MUTED, false);
        // colección
        CosmeticsConfig cfg0 = CosmeticsConfig.getInstance();
        int ownedN = cfg0.getOwnedCount(), total = CosmeticsRegistry.getAllItems().size();
        String col = ownedN + "/" + total;
        int cw = 60, cx0 = filterBtnX() - cw - 6;
        if (cx0 > subX) {
            g.fill(cx0, headerH + 12, cx0 + cw, headerH + 15, 0xFF2A2A2A);
            g.fill(cx0, headerH + 12, cx0 + (int) (cw * (ownedN / (float) Math.max(1, total))), headerH + 15, GREEN);
            g.drawString(this.font, col, cx0 + (cw - this.font.width(col)) / 2, headerH + 3, MUTED, false);
        }
        boolean hs = in(mx, my, sbx, headerH + 3, this.font.width(sortLabel()) + 8, 12);
        round(g, sbx, headerH + 3, this.font.width(sortLabel()) + 8, 12, hs ? 0xFF8A4FF0 : 0xFF7A3FE0);
        g.drawString(this.font, sortLabel(), sbx + 4, headerH + 5, TEXT, false);
        int fbx = filterBtnX(), fbw = filterBtnW();
        boolean hf = in(mx, my, fbx, headerH + 3, fbw, 12);
        int fcol = rarityFilter == null ? 0x3A3A3A : CosmeticRarity.lerp(rarityFilter.getColor(), 0x000000, hf ? 0.2F : 0.4F);
        round(g, fbx, headerH + 3, fbw, 12, 0xFF000000 | (rarityFilter == null && hf ? 0x4A4A4A : fcol));
        g.drawString(this.font, filterLabel(), fbx + 4, headerH + 5, TEXT, false);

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

            long now = System.currentTimeMillis();
            CosmeticRarity rar = it.getRarity();
            if (equipped) round(g, cx - 1, cy - 1, cardW + 2, cardH + 2, CARD_SEL);
            else if (TryOn.isTrying(it.getId())) round(g, cx - 1, cy - 1, cardW + 2, cardH + 2, 0xFF6FA8FF);
            round(g, cx, cy, cardW, cardH, hov ? CARD_HOVER : CARD);
            // fondo de miniatura con degradado según rareza
            int rc = rar.getAnimatedColor(now);
            g.fillGradient(cx + 2, cy + 2, cx + cardW - 2, cy + cardH - 18, 0x10000000, (rc & 0xFFFFFF) | (rar.getTier() >= 4 ? 0x60000000 : 0x40000000));
            // miniatura
            int thumb = Math.min(cardW - 8, cardH - 24);
            int tx = cx + (cardW - thumb) / 2, ty = cy + 4;
            UiUtil.icon(g, it, tx, ty, thumb);
            if (rar.getTier() >= CosmeticRarity.LEGENDARY.getTier()) UiUtil.shine(g, cx + 2, cy + 2, cardW - 4, cardH - 20, now + i * 300L, 2400L);
            // barra inferior de rareza
            g.fill(cx + 1, cy + cardH - 2, cx + cardW - 1, cy + cardH, rc | 0xFF000000);
            if (!equipped) UiUtil.rarityGlow(g, cx, cy, cardW, cardH, rar, now + i * 120L);
            // nombre
            String name = it.getName();
            while (this.font.width(name) > cardW - 6 && name.length() > 3) name = name.substring(0, name.length() - 2) + "…";
            g.drawString(this.font, name, cx + 3, cy + cardH - 13, owned ? TEXT : MUTED, false);
            if (cfg.isFavorite(it.getId())) g.drawString(this.font, "★", cx + 3, cy + 3, 0xFFFFD34D, true);
            // estado
            if (equipped) {
                g.drawString(this.font, "✔", cx + cardW - 9, cy + 3, GREEN, true);
            } else if (!owned && it.isCrateOnly()) {
                String tag = it.getRarity().isExclusive()
                    ? (com.joad.client.economy.MissionManager.missionFor(it.getId()) != null ? com.joad.cosmetics.Tr.of("gui.joad.tag_mission", "MISIÓN") : com.joad.cosmetics.Tr.of("gui.joad.tag_exclusive", "EXCL.")) : com.joad.cosmetics.Tr.of("gui.joad.tag_crate", "CAJA");
                int pw = this.font.width(tag) + 6;
                round(g, cx + cardW - pw - 2, cy + 2, pw, 11, 0xFF000000 | CosmeticRarity.lerp(rc, 0x000000, 0.35F));
                g.drawString(this.font, tag, cx + cardW - pw + 1, cy + 4, TEXT, false);
            } else if (!owned) {
                String price = shortPrice(it.getCoinPrice());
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
                com.joad.client.compat.Gui.tooltip(g, this.font, List.of(
                    Component.literal(it.getName()).getVisualOrderText(),
                    Component.literal(it.getRarity().getLabel()).getVisualOrderText(),
                    Component.literal("§7" + it.getDescription()).getVisualOrderText(),
                    Component.literal(CosmeticsConfig.getInstance().isUnlocked(it.getId()) ? com.joad.cosmetics.Tr.of("gui.joad.in_collection", "§aEn tu colección")
                        : (it.isCrateOnly() ? sourceText(it) : com.joad.cosmetics.Tr.f("gui.joad.price_coins", "§b%s monedas", it.getCoinPrice()))).getVisualOrderText(),
                    Component.literal(CosmeticsConfig.getInstance().isUnlocked(it.getId()) ? com.joad.cosmetics.Tr.of("gui.joad.click_equip", "§8Clic: poner / quitar") : com.joad.cosmetics.Tr.of("gui.joad.click_try", "§8Clic: probártelo gratis")).getVisualOrderText()), mx, my);
            }
        }
    }

    /** Rareza más alta que llevas puesta: da color al escenario. */
    private CosmeticRarity stageRarity() {
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        CosmeticRarity best = null;
        for (CosmeticCategory c : CosmeticCategory.values()) {
            if (!c.isEquippable()) continue;
            CosmeticItem it = CosmeticsRegistry.getItem(cfg.getEquipped(c));
            if (it != null && it.getRarity() != null && (best == null || it.getRarity().getTier() > best.getTier())) best = it.getRarity();
        }
        return best;
    }

    private void renderPreview(GuiGraphics g, int mx, int my) {
        long now = System.currentTimeMillis();
        // v3.5: escenario tipo lobby: fondo con foco, pedestal que brilla del color de tu rareza y chispas que suben
        CosmeticRarity sr = stageRarity();
        int col = sr == null ? 0x6A7AFF : sr.getAnimatedColor(now) & 0xFFFFFF;
        int top0 = headerH + 1;
        g.fillGradient(prevX, top0, this.width, this.height, 0xFF10101A, 0xFF050508);
        g.fill(prevX - 1, top0, prevX, this.height, LINE);
        int cxp = prevX + prevW / 2;
        int top = headerH + 46, bottom = this.height - 34;
        // foco de luz desde arriba
        for (int i = 0; i < 10; i++) {
            int hw = 10 + i * (prevW / 22), al = 0x16 - i;
            if (al > 0) g.fill(cxp - hw, top - 6, cxp + hw, bottom, UiUtil.argb(col, al));
        }
        // pedestal: elipses apiladas
        float pulse = 0.6F + 0.4F * (float) Math.sin(now / 420.0);
        int rx = Math.min(prevW / 2 - 6, 46), ry = 7;
        for (int k = -ry; k <= ry; k++) {
            int w = (int) (rx * Math.sqrt(1.0 - (k * k) / (double) (ry * ry)));
            int c = k < 0 ? 0xFF1C1C26 : 0xFF12121A;
            g.fill(cxp - w, bottom + k, cxp + w, bottom + k + 1, c);
        }
        for (int k = -ry; k <= ry; k++) { // borde que brilla
            int w = (int) (rx * Math.sqrt(1.0 - (k * k) / (double) (ry * ry)));
            int a = (int) (0xB0 * pulse);
            g.fill(cxp - w - 1, bottom + k, cxp - w + 1, bottom + k + 1, UiUtil.argb(col, a));
            g.fill(cxp + w - 1, bottom + k, cxp + w + 1, bottom + k + 1, UiUtil.argb(col, a));
        }
        g.fill(cxp - rx + 4, bottom - ry - 1, cxp + rx - 4, bottom - ry, UiUtil.argb(col, (int) (0x90 * pulse)));
        // chispas que suben alrededor del jugador
        for (int i = 0; i < 18; i++) {
            float ph = (now / 2600.0F + i * 0.137F) % 1.0F;
            int sx = cxp + (int) (Math.sin(i * 2.4 + now / 1700.0) * (rx - 4));
            int sy = bottom - (int) (ph * (bottom - top));
            int a = (int) (0xC0 * Math.sin(ph * Math.PI));
            g.fill(sx, sy, sx + (i % 3 == 0 ? 2 : 1), sy + (i % 3 == 0 ? 2 : 1), UiUtil.argb(i % 4 == 0 ? 0xFFFFFF : col, a));
        }
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.preview", "§lVista previa"), cxp, headerH + 8, TEXT);
        g.drawCenteredString(this.font, trying != null ? com.joad.cosmetics.Tr.f("gui.joad.trying", "§bProbando: §f%s", trying.getName()) : com.joad.cosmetics.Tr.of("gui.joad.preview_hint", "Arrastra: girar · Rueda: zoom"), cxp, headerH + 19, MUTED);
        // v3.6: variante de color del cosmético puesto en esta categoría
        String vid = variantTarget();
        if (vid != null) {
            String vl = variantLabel(vid);
            int vw = this.font.width(vl) + 10, vx = cxp - vw / 2, vy = headerH + 31;
            boolean hv = in(mx, my, vx, vy, vw, 12);
            round(g, vx, vy, vw, 12, hv ? 0xFF3A3A50 : 0xFF26263A);
            g.drawCenteredString(this.font, vl, cxp, vy + 2, TEXT);
        }

        // gira solo cuando no lo tocas
        if (lastFrame != 0L && !dragging && now - lastTouch > 2500L) yaw += Math.min(100L, now - lastFrame) * 0.03F;
        lastFrame = now;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            int size = (int) (Math.max(30, Math.min(70, (bottom - top) / 3)) * zoom);
            try {
                renderPlayer(g, prevX + 4, top, this.width - 4, bottom, size, mc.player);
            } catch (Throwable ignored) {
            }
            String nm = mc.player.getName().getString();
            if (trying == null) {
            int nw = this.font.width(nm) + 12;
            UiUtil.round(g, cxp - nw / 2, bottom + 10, nw, 13, 0xC0101016);
            UiUtil.outline(g, cxp - nw / 2, bottom + 10, nw, 13, UiUtil.argb(col, 0x90));
            g.drawCenteredString(this.font, nm, cxp, bottom + 13, TEXT);
            }
        }
        if (trying != null) { renderTryBar(g, mx, my, bottom); return; }
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        int eq = 0;
        for (CosmeticCategory c : CosmeticCategory.values()) if (c.isEquippable() && CosmeticsRegistry.getItem(cfg.getEquipped(c)) != null) eq++;
        String sub = eq == 1 ? com.joad.cosmetics.Tr.of("gui.joad.equipped_one", "1 cosmético equipado") : com.joad.cosmetics.Tr.f("gui.joad.equipped_many", "%s cosméticos equipados", eq);
        if (sr != null) sub += " · " + sr.getName();
        g.drawCenteredString(this.font, sub, cxp, bottom + 26, MUTED);
    }

    // ------------------------------------------------------------- probador
    private int[] buyBtn() { // x, y, w, h
        int bottom = this.height - 34;
        int w = Math.min(prevW - 16, 150);
        return new int[]{prevX + (prevW - w) / 2, bottom + 6, w, 16};
    }

    private int[] cancelBtn() {
        int[] b = buyBtn();
        return new int[]{b[0], b[1] + 18, b[2], 11};
    }

    private boolean canBuy(CosmeticItem it) { return !it.isCrateOnly(); }

    private void renderTryBar(GuiGraphics g, int mx, int my, int bottom) {
        CosmeticItem it = trying;
        int[] b = buyBtn();
        boolean afford = CoinManager.getCoins() >= it.getCoinPrice();
        boolean hov = in(mx, my, b[0], b[1], b[2], b[3]);
        if (canBuy(it)) {
            int c = afford ? (hov ? 0xFF3FD27A : 0xFF2FB765) : 0xFF3A3A3A;
            round(g, b[0], b[1], b[2], b[3], c);
            String label = afford ? com.joad.cosmetics.Tr.f("gui.joad.buy_price", "Comprar · %s ●", com.joad.cosmetics.Tr.n(it.getCoinPrice())) : com.joad.cosmetics.Tr.f("gui.joad.missing_coins_short", "Te faltan %s ●", com.joad.cosmetics.Tr.n(it.getCoinPrice() - CoinManager.getCoins()));
            g.drawCenteredString(this.font, label, b[0] + b[2] / 2, b[1] + 4, afford ? TEXT : 0xFFFF9A9A);
        } else {
            round(g, b[0], b[1], b[2], b[3], 0xFF2A2440);
            g.drawCenteredString(this.font, sourceText(it), b[0] + b[2] / 2, b[1] + 4, TEXT);
        }
        int[] x = cancelBtn();
        boolean hx = in(mx, my, x[0], x[1], x[2], x[3]);
        g.drawCenteredString(this.font, (hx ? "§f" : "§7") + com.joad.cosmetics.Tr.of("gui.joad.stop_try", "✕ Quitar prueba"), x[0] + x[2] / 2, x[1] + 1, TEXT);
    }

    private void startTry(CosmeticItem it) {
        if (trying != null) TryOn.set(trying.getCategory(), null);
        trying = it;
        if (it.getCategory().isEquippable()) TryOn.set(it.getCategory(), it.getId());
        else EmoteManager.preview(it.getId());
        toast(com.joad.cosmetics.Tr.of("gui.joad.trying_toast", "§bTe lo estás probando §7· solo lo ves tú"));
    }

    private void stopTry() {
        if (trying != null) {
            if (trying.getCategory().isEquippable()) TryOn.set(trying.getCategory(), null);
            else if (trying.getId().equals(EmoteManager.getCurrent())) EmoteManager.stop();
        }
        trying = null;
    }

    private void buyTrying() {
        CosmeticItem it = trying;
        if (it == null || !canBuy(it)) return;
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        if (CoinManager.getCoins() < it.getCoinPrice()) {
            toast(com.joad.cosmetics.Tr.f("gui.joad.need_coins", "Te faltan %s monedas · haz misiones", com.joad.cosmetics.Tr.n(it.getCoinPrice() - CoinManager.getCoins())));
            return;
        }
        if (com.joad.client.economy.ServerWallet.isActive()) {
            stopTry();
            com.joad.client.economy.ServerWallet.buy(it.getId());
            toast(com.joad.cosmetics.Tr.f("gui.joad.buying", "Comprando %s…", it.getName()));
            return;
        }
        if (!CoinManager.spendCoins(it.getCoinPrice())) { toast(com.joad.cosmetics.Tr.of("gui.joad.buy_failed", "No se pudo comprar")); return; }
        cfg.unlock(it.getId());
        stopTry();
        com.joad.client.fx.JoadSounds.unlock();
        toast("§a" + com.joad.cosmetics.Tr.f("gui.joad.unlocked", "¡%s desbloqueado!", it.getName()));
        if (it.getCategory().isEquippable()) cfg.setEquipped(it.getCategory(), it.getId());
    }

    private void renderPlayer(GuiGraphics g, int x1, int y1, int x2, int y2, int size, LivingEntity entity) {
        //? >=1.21.9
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
        //? else
        float oBody = entity.yBodyRot, oYRot = entity.getYRot(), oXRot = entity.getXRot(), oHead = entity.yHeadRot, oHeadO = entity.yHeadRotO;
        entity.yBodyRot = 180.0F + yaw;
        entity.setYRot(180.0F + yaw);
        entity.setXRot(0.0F);
        entity.yHeadRot = entity.getYRot();
        entity.yHeadRotO = entity.getYRot();
        //? >=1.19.4
        Quaternionf rot = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf cam = new Quaternionf().rotateX((float) Math.toRadians(-8));
        rot.mul(cam);
        Vector3f offset = new Vector3f(0.0F, entity.getBbHeight() / 2.0F + 0.0625F, 0.0F);
        //? end
        try {
            //? >=1.21.6
            InventoryScreen.renderEntityInInventory(g, x1, y1, x2, y2, size, offset, rot, cam, entity);
            //? elif >=1.20.2
            InventoryScreen.renderEntityInInventory(g, (x1 + x2) / 2.0F, (y1 + y2) / 2.0F, size, offset, rot, cam, entity);
            //? elif >=1.19.4
            InventoryScreen.renderEntityInInventory(g, (int) ((x1 + x2) / 2.0F), (int) ((y1 + y2) / 2.0F + offset.y() * size), (int) size, rot, cam, entity);
            //? else
            com.joad.client.compat.EntityPreview.render(g, (int) ((x1 + x2) / 2.0F), (int) ((y1 + y2) / 2.0F + (entity.getBbHeight() / 2.0F + 0.0625F) * size), (int) size, entity);
            //? end
        } finally {
            entity.yBodyRot = oBody;
            entity.setYRot(oYRot);
            entity.setXRot(oXRot);
            entity.yHeadRot = oHead;
            entity.yHeadRotO = oHeadO;
        }
        //? end
    }

    // ------------------------------------------------------------- input
    @Override
    //? >=1.21.9
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
    //? else
    public boolean mouseClicked(double joadX, double joadY, int joadB) { MouseButtonEvent e = new MouseButtonEvent(joadX, joadY, joadB); boolean doubleClick = false;
    //? end
        double mx = e.x(), my = e.y();
        // v3.6: clic derecho en una tarjeta = marcar/desmarcar favorito; en el color = color anterior
        if (e.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT) {
            if (variantClick(mx, my, -1)) return true;
            if (in(mx, my, gridX, gridY, gridW, gridH)) {
                List<CosmeticItem> list = items();
                for (int i = 0; i < list.size(); i++) {
                    int cx = gridX + (i % cols) * (cardW + gap);
                    int cyy = gridY + (i / cols) * (cardH + gap) - (int) scroll;
                    if (in(mx, my, cx, cyy, cardW, cardH)) {
                        click();
                        CosmeticItem it = list.get(i);
                        CosmeticsConfig.getInstance().toggleFavorite(it.getId());
                        toast(CosmeticsConfig.getInstance().isFavorite(it.getId()) ? com.joad.cosmetics.Tr.f("gui.joad.fav_added", "★ %s en favoritos", it.getName()) : com.joad.cosmetics.Tr.f("gui.joad.fav_removed", "%s ya no es favorito", it.getName()));
                        return true;
                    }
                }
            }
            return super.mouseClicked(e, doubleClick);
        }
        if (e.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(e, doubleClick);
        if (variantClick(mx, my, 1)) return true;
        if (in(mx, my, 4, outfitsBtnY(), sideW - 8, 16)) {
            click();
            com.joad.client.compat.Mc.setScreen(new OutfitsScreen(this));
            return true;
        }
        if (in(mx, my, filterBtnX(), headerH + 3, filterBtnW(), 12)) {
            click();
            CosmeticRarity[] rs = CosmeticRarity.values();
            rarityFilter = rarityFilter == null ? rs[0] : (rarityFilter.ordinal() + 1 < rs.length ? rs[rarityFilter.ordinal() + 1] : null);
            scroll = 0;
            return true;
        }
        int[] b = headerButtons();
        int y = 4, h = 16;
        if (in(mx, my, b[0], y, 16, h)) { click(); this.onClose(); return true; }
        if (in(mx, my, b[3], y, b[4], h)) {
            click();
            com.joad.client.compat.Mc.setScreen(new MissionsScreen(this));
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
        if (in(mx, my, 4, cratesBtnY(), sideW - 8, 18)) {
            click();
            com.joad.client.compat.Mc.setScreen(new CrateScreen(this));
            return true;
        }
        if (in(mx, my, 4, effectsBtnY(), sideW - 8, 14)) {
            click();
            CosmeticsConfig.getInstance().toggleEffects();
            toast(CosmeticsConfig.getInstance().isEffectsEnabled() ? com.joad.cosmetics.Tr.of("gui.joad.effects_on", "Efectos activados") : com.joad.cosmetics.Tr.of("gui.joad.effects_off", "Efectos desactivados"));
            return true;
        }
        if (in(mx, my, 4, othersBtnY(), sideW - 8, 14)) {
            click();
            CosmeticsConfig.getInstance().toggleShowOthers();
            toast(CosmeticsConfig.getInstance().isShowOthers() ? com.joad.cosmetics.Tr.of("gui.joad.others_shown", "Ves los cosméticos de los demás") : com.joad.cosmetics.Tr.of("gui.joad.others_hidden", "Cosméticos de los demás ocultos"));
            return true;
        }
        if (in(mx, my, 4, othersBtnY(), sideW - 8, 14)) {
            click();
            CosmeticsConfig.getInstance().toggleShowOthers();
            toast(CosmeticsConfig.getInstance().isShowOthers() ? com.joad.cosmetics.Tr.of("gui.joad.others_shown", "Ves los cosméticos de los demás") : com.joad.cosmetics.Tr.of("gui.joad.others_hidden", "Cosméticos de los demás ocultos"));
            return true;
        }
        if (in(mx, my, sortBtnX(), headerH + 3, this.font.width(sortLabel()) + 8, 12)) {
            click();
            sortDesc = !sortDesc;
            scroll = 0;
            return true;
        }
        if (in(mx, my, 4, this.height - 22, sideW - 8, 16)) {
            click();
            stopTry();
            CosmeticsConfig.getInstance().unequipAll();
            EmoteManager.stop();
            toast(com.joad.cosmetics.Tr.of("gui.joad.removed", "Cosméticos quitados"));
            return true;
        }
        // probador: comprar / quitar prueba
        if (trying != null) {
            int[] bb = buyBtn(), xb = cancelBtn();
            if (in(mx, my, bb[0], bb[1], bb[2], bb[3])) { click(); buyTrying(); return true; }
            if (in(mx, my, xb[0], xb[1], xb[2], xb[3])) { click(); stopTry(); return true; }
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

    /** v3.6: cosmético al que se le cambia el color (el que llevas en la categoría abierta). */
    private String variantTarget() {
        if (!category.isEquippable()) return null;
        String id = CosmeticsConfig.getInstance().getEquipped(category);
        return CosmeticsRegistry.getItem(id) == null ? null : id;
    }

    private String variantLabel(String id) {
        return "◀ " + com.joad.cosmetics.Tr.of("gui.joad.color", "Color") + ": " + com.joad.client.render.Variants.name(CosmeticsConfig.getInstance().getVariant(id)) + " ▶";
    }

    /** De dónde sale un objeto que no se compra. */
    private static String sourceText(CosmeticItem it) {
        com.joad.crate.CrateType ex = com.joad.crate.CrateType.exclusiveCrateOf(it.getId());
        if (ex != null) return com.joad.cosmetics.Tr.f("gui.joad.source_crate", "§dExclusivo de la %s", ex.getName());
        com.joad.economy.Missions.Mission ms = com.joad.client.economy.MissionManager.missionFor(it.getId());
        if (ms != null) return com.joad.cosmetics.Tr.f("gui.joad.source_mission", "§dPremio de misión: %s", ms.title());
        if (com.joad.cosmetics.SeasonGift.isGiftItem(it.getId())) return com.joad.cosmetics.Tr.of("gui.joad.source_season_gift", "§bRegalo de Año Nuevo · gratis para todos del 24 dic al 15 ene");
        if ("cape_community".equals(it.getId())) return com.joad.cosmetics.Tr.of("gui.joad.source_community", "§dCódigo de la comunidad · únete al Discord de Joad y usa /joad codigo");
        return com.joad.cosmetics.Tr.of("gui.joad.source_crates", "§eSolo en Cajas");
    }

    private boolean variantClick(double mx, double my, int dir) {
        String vid = variantTarget();
        if (vid == null) return false;
        String vl = variantLabel(vid);
        int vw = this.font.width(vl) + 10, cxp = prevX + prevW / 2;
        if (!in(mx, my, cxp - vw / 2, headerH + 31, vw, 12)) return false;
        click();
        int n = com.joad.client.render.Variants.count();
        int v = (CosmeticsConfig.getInstance().getVariant(vid) + dir + n) % n;
        CosmeticsConfig.getInstance().setVariant(vid, v);
        return true;
    }

    private void onCardClicked(CosmeticItem it) {
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        if (!cfg.isUnlocked(it.getId())) {
            // v3.6: un clic en algo que no tienes te lo prueba (gratis, solo lo ves tú); se compra con el botón verde
            if (trying != null && trying.getId().equals(it.getId())) { stopTry(); return; }
            startTry(it);
            return;
        }
        if (trying != null && trying.getCategory() == it.getCategory()) stopTry();
        if (it.getCategory().isEquippable()) {
            if (it.getId().equals(cfg.getEquipped(it.getCategory()))) {
                cfg.unequip(it.getCategory());
                com.joad.client.fx.JoadSounds.unequip();
            } else {
                cfg.setEquipped(it.getCategory(), it.getId());
                com.joad.client.fx.JoadSounds.equip();
                String clash = cfg.takeLastClash();
                if (clash != null) toast(com.joad.cosmetics.Tr.f("gui.joad.slot_clash", "Se quitó %s: va en la misma parte del cuerpo", clash));
            }
        } else {
            if (it.getId().equals(EmoteManager.getCurrent())) EmoteManager.stop();
            else EmoteManager.play(it.getId(), false);
        }
    }

    @Override
    //? >=1.21.9
    public boolean mouseReleased(MouseButtonEvent e) {
    //? else
    public boolean mouseReleased(double joadX, double joadY, int joadB) { MouseButtonEvent e = new MouseButtonEvent(joadX, joadY, joadB); 
    //? end
        dragging = false;
        return super.mouseReleased(e);
    }

    @Override
    //? >=1.21.9
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
    //? else
    public boolean mouseDragged(double joadX, double joadY, int joadB, double dx, double dy) { MouseButtonEvent e = new MouseButtonEvent(joadX, joadY, joadB); 
    //? end
        if (dragging) {
            yaw -= (float) dx * 2.0F;
            lastTouch = System.currentTimeMillis();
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
            zoom = Math.max(0.6F, Math.min(1.8F, zoom + (float) v * 0.1F));
            lastTouch = System.currentTimeMillis();
            return true;
        }
        return super.mouseScrolled(mx, my, h, v);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
