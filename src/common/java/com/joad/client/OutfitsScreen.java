package com.joad.client;

import com.joad.client.cosmetics.CosmeticsConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

/** v3.6: conjuntos guardados con favoritos y cambio con un clic, más las reglas de armadura. */
public class OutfitsScreen extends Screen {
    private static final int TEXT = 0xFFFFFFFF, MUTED = 0xFF8A8A8A, BLUE = 0xFF2F6BEA, GOLD = 0xFFFFD34D;
    private static final int ROW_H = 24, GAP = 3;
    private final Screen parent;
    private String toast = "";
    private long toastUntil = 0L;

    public OutfitsScreen(Screen parent) {
        super(Component.literal(com.joad.cosmetics.Tr.of("gui.joad.outfits", "Conjuntos")));
        this.parent = parent;
    }

    private int listX() { return Math.max(8, (this.width - 320) / 2); }
    private int listW() { return Math.min(320, this.width - 16); }
    private int listY() { return 66; }

    private boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void click() {
        com.joad.client.compat.Mc.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F, 0.25F);
    }

    private void toast(String msg) {
        toast = msg;
        toastUntil = System.currentTimeMillis() + 2500;
    }

    private String armorLabel() {
        return com.joad.cosmetics.Tr.f("gui.joad.armor_btn", "Armadura tapa cosméticos: %s", (CosmeticsConfig.getInstance().isArmorHidesCosmetics() ? com.joad.cosmetics.Tr.of("gui.joad.on", "§aSÍ") : com.joad.cosmetics.Tr.of("gui.joad.off", "§cNO")));
    }

    /** Resumen corto de un conjunto: cuántas piezas lleva. */
    private static String summary(String name) {
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        String cur = cfg.currentOutfit();
        return name.equals(cur) ? com.joad.cosmetics.Tr.of("gui.joad.outfit_wearing", "§a✔ Lo llevas puesto") : com.joad.cosmetics.Tr.of("gui.joad.outfit_click_hint", "§7Clic en Poner para cambiar");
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
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        g.fillGradient(0, 0, this.width, this.height, 0xF2141218, 0xF2080808);
        g.fill(0, 0, this.width, 24, 0xFF1A1A1A);
        g.fill(0, 24, this.width, 25, 0xFF2C2C2C);
        boolean hb = in(mx, my, 4, 4, 52, 16);
        UiUtil.round(g, 4, 4, 52, 16, hb ? 0xFF383838 : 0xFF2A2A2A);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.back", "← Volver"), 30, 8, TEXT);
        g.drawString(this.font, com.joad.cosmetics.Tr.of("gui.joad.outfits_title", "§l§bCONJUNTOS §r§7· guarda lo que llevas y cámbialo con un clic"), 64, 8, TEXT, false);

        int x = listX(), w = listW();
        // guardar lo que llevo
        boolean hs = in(mx, my, x, 32, 150, 16);
        UiUtil.round(g, x, 32, 150, 16, hs ? 0xFF35A05A : 0xFF25603A);
        g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.outfit_save_btn", "+ Guardar lo que llevo"), x + 75, 36, TEXT);
        // regla de armadura
        String al = armorLabel();
        int aw = this.font.width(al) + 10, ax = x + w - aw;
        boolean ha = in(mx, my, ax, 32, aw, 16);
        UiUtil.round(g, ax, 32, aw, 16, ha ? 0xFF383838 : 0xFF262626);
        g.drawString(this.font, al, ax + 5, 36, TEXT, false);
        g.drawString(this.font, com.joad.cosmetics.Tr.of("gui.joad.outfits_help", "§7★ = favorito · §e/joad outfit siguiente§7 cambia entre tus favoritos · códigos: §e/joad codigo <código>"), x, 52, TEXT, false);

        List<String> names = cfg.getOutfitNames();
        if (names.isEmpty()) {
            g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.outfits_empty", "§7Aún no tienes conjuntos. Ponte cosméticos y pulsa §a+ Guardar lo que llevo"), this.width / 2, listY() + 20, TEXT);
        }
        for (int i = 0; i < names.size(); i++) {
            String n = names.get(i);
            int y = listY() + i * (ROW_H + GAP);
            if (y + ROW_H > this.height - 4) break;
            boolean fav = cfg.isFavoriteOutfit(n);
            UiUtil.round(g, x, y, w, ROW_H, in(mx, my, x, y, w, ROW_H) ? 0xFF2A2A2A : 0xFF222222);
            // ★
            boolean hf = in(mx, my, x + 4, y + 4, 16, 16);
            UiUtil.round(g, x + 4, y + 4, 16, 16, hf ? 0xFF3A3A3A : 0xFF2C2C2C);
            g.drawCenteredString(this.font, fav ? "★" : "☆", x + 12, y + 8, fav ? GOLD : MUTED);
            g.drawString(this.font, "§l" + n, x + 26, y + 3, TEXT, false);
            g.drawString(this.font, summary(n), x + 26, y + 13, TEXT, false);
            // poner / borrar
            int bx = x + w - 104;
            boolean hp = in(mx, my, bx, y + 4, 56, 16);
            UiUtil.round(g, bx, y + 4, 56, 16, hp ? 0xFF4A7BFF : BLUE);
            g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.wear", "Poner"), bx + 28, y + 8, TEXT);
            boolean hd = in(mx, my, bx + 60, y + 4, 40, 16);
            UiUtil.round(g, bx + 60, y + 4, 40, 16, hd ? 0xFF5A2020 : 0xFF2A1A1A);
            g.drawCenteredString(this.font, com.joad.cosmetics.Tr.of("gui.joad.delete", "Borrar"), bx + 80, y + 8, 0xFFFF8080);
        }
        if (System.currentTimeMillis() < toastUntil) {
            int tw = this.font.width(toast) + 16, tx = (this.width - tw) / 2, ty = this.height - 24;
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
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        if (in(mx, my, 4, 4, 52, 16)) { click(); this.onClose(); return true; }
        int x = listX(), w = listW();
        if (in(mx, my, x, 32, 150, 16)) {
            click();
            String n = cfg.freeOutfitName();
            if (cfg.saveOutfit(n)) toast(com.joad.cosmetics.Tr.f("gui.joad.outfit_saved_as", "§aGuardado como §f%s §7(o guarda con nombre: /joad outfit guardar <nombre>)", n));
            else toast(com.joad.cosmetics.Tr.f("gui.joad.outfit_max_short", "§cMáximo %s conjuntos: borra uno", CosmeticsConfig.MAX_OUTFITS));
            return true;
        }
        String al = armorLabel();
        int aw = this.font.width(al) + 10;
        if (in(mx, my, x + w - aw, 32, aw, 16)) {
            click();
            cfg.toggleArmorHidesCosmetics();
            toast(cfg.isArmorHidesCosmetics() ? com.joad.cosmetics.Tr.of("gui.joad.armor_hides", "La armadura tapa los cosméticos de su ranura") : com.joad.cosmetics.Tr.of("gui.joad.armor_shows", "Los cosméticos se ven encima de la armadura"));
            return true;
        }
        List<String> names = cfg.getOutfitNames();
        for (int i = 0; i < names.size(); i++) {
            String n = names.get(i);
            int y = listY() + i * (ROW_H + GAP);
            if (in(mx, my, x + 4, y + 4, 16, 16)) {
                click();
                cfg.toggleFavoriteOutfit(n);
                return true;
            }
            int bx = x + w - 104;
            if (in(mx, my, bx, y + 4, 56, 16)) {
                int skipped = cfg.applyOutfit(n);
                com.joad.client.fx.JoadSounds.equip();
                toast(skipped > 0 ? com.joad.cosmetics.Tr.f("gui.joad.outfit_worn_skip", "§eConjunto puesto §7(%s sin desbloquear)", skipped) : com.joad.cosmetics.Tr.f("gui.joad.outfit_worn_ok", "§aConjunto §f%s §apuesto", n));
                return true;
            }
            if (in(mx, my, bx + 60, y + 4, 40, 16)) {
                click();
                cfg.deleteOutfit(n);
                toast(com.joad.cosmetics.Tr.f("gui.joad.outfit_deleted_toast", "Conjunto %s borrado", n));
                return true;
            }
        }
        return super.mouseClicked(e, doubleClick);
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
