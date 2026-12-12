package com.joad.client;

import com.joad.client.cosmetics.CosmeticCategory;
import com.joad.client.cosmetics.CosmeticItem;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.client.cosmetics.CosmeticsRegistry;
import com.joad.client.emote.EmoteManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Rueda rápida de emotes (tecla B), como en Essential. */
public class EmoteWheelScreen extends Screen {
    private final List<CosmeticItem> emotes = new ArrayList<>();

    public EmoteWheelScreen() {
        super(Component.literal("Emotes"));
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        for (CosmeticItem it : CosmeticsRegistry.getCategoryItems(CosmeticCategory.EMOTES)) {
            emotes.add(it);
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, this.width, this.height, 0x88000000);
    }

    private int hovered(double mx, double my) {
        if (emotes.isEmpty()) return -1;
        double dx = mx - this.width / 2.0, dy = my - this.height / 2.0;
        if (dx * dx + dy * dy < 22 * 22) return -1;
        double ang = Math.atan2(dy, dx) + Math.PI / 2;
        if (ang < 0) ang += Math.PI * 2;
        int n = emotes.size();
        return (int) Math.floor((ang + Math.PI / n) / (Math.PI * 2 / n)) % n;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        int cx = this.width / 2, cy = this.height / 2;
        int n = emotes.size();
        // más emotes = rueda más grande y casillas un poco más pequeñas para que no se encimen
        int radius = Math.min(n > 12 ? 104 : 78, this.height / 2 - 30);
        int base = Math.max(22, Math.min(34, (int) (radius * 2 * Math.PI / Math.max(1, n)) - 6));
        int hov = hovered(mx, my);
        for (int i = 0; i < n; i++) {
            double a = -Math.PI / 2 + i * Math.PI * 2 / n;
            int x = cx + (int) (Math.cos(a) * radius), y = cy + (int) (Math.sin(a) * radius);
            boolean h = i == hov;
            int s = h ? base + 6 : base;
            g.fill(x - s / 2 - 1, y - s / 2 - 1, x + s / 2 + 1, y + s / 2 + 1, h ? 0xFFE8E8E8 : 0xFF3A3A3A);
            g.fill(x - s / 2, y - s / 2, x + s / 2, y + s / 2, h ? 0xFF2E2E2E : 0xEE1E1E1E);
            int t = s - 8;
            g.blit(emotes.get(i).getIcon(), x - t / 2, y - t / 2, x + t / 2, y + t / 2, 0.0F, 1.0F, 0.0F, 1.0F);
            if (!CosmeticsConfig.getInstance().isUnlocked(emotes.get(i).getId())) {
                g.fill(x - s / 2, y - s / 2, x + s / 2, y + s / 2, 0xAA000000);
                g.drawCenteredString(this.font, emotes.get(i).getCoinPrice() + "", x, y - 4, 0xFFFFD54F);
            }
        }
        g.fill(cx - 20, cy - 20, cx + 20, cy + 20, 0xEE141414);
        String label = hov >= 0 ? emotes.get(hov).getName() : "Emotes";
        if (hov >= 0 && !CosmeticsConfig.getInstance().isUnlocked(emotes.get(hov).getId()))
            g.drawCenteredString(this.font, "Bloqueado · desbloquéalo en el menú (J)", cx, cy + 26, 0xFFFF7070);
        g.drawCenteredString(this.font, label, cx, cy - 4, 0xFFFFFFFF);
        g.drawCenteredString(this.font, "Haz clic en un emote · ESC para cerrar", cx, this.height - 20, 0xFF9A9A9A);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        int h = hovered(e.x(), e.y());
        if (h >= 0) {
            if (!CosmeticsConfig.getInstance().isUnlocked(emotes.get(h).getId())) {
                this.minecraft.setScreen(new CosmeticsScreen());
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
