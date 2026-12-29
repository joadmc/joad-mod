//? <1.20
package com.joad.client.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * Antes de 1.20 no existía GuiGraphics: se dibujaba con PoseStack y los métodos de GuiComponent.
 * Esta copia ofrece los mismos métodos que usa el mod, para que las pantallas no cambien.
 */
public final class GuiGraphics {
    private static final class H extends GuiComponent {
        void grad(PoseStack ps, int x1, int y1, int x2, int y2, int c1, int c2) { fillGradient(ps, x1, y1, x2, y2, c1, c2); }
    }
    private static final H H = new H();
    private final PoseStack ps;

    public GuiGraphics(PoseStack ps) { this.ps = ps; }

    public PoseStack pose() { return ps; }

    public void fill(int x1, int y1, int x2, int y2, int color) { GuiComponent.fill(ps, x1, y1, x2, y2, color); }

    public void fillGradient(int x1, int y1, int x2, int y2, int c1, int c2) { H.grad(ps, x1, y1, x2, y2, c1, c2); }

    public int drawString(Font f, String s, int x, int y, int c) { return drawString(f, s, x, y, c, true); }
    public int drawString(Font f, String s, int x, int y, int c, boolean shadow) {
        if (s == null) return 0;
        return shadow ? f.drawShadow(ps, s, x, y, c) : f.draw(ps, s, x, y, c);
    }
    public int drawString(Font f, Component s, int x, int y, int c) { return drawString(f, s, x, y, c, true); }
    public int drawString(Font f, Component s, int x, int y, int c, boolean shadow) {
        return shadow ? f.drawShadow(ps, s, x, y, c) : f.draw(ps, s, x, y, c);
    }
    public int drawString(Font f, FormattedCharSequence s, int x, int y, int c) { return drawString(f, s, x, y, c, true); }
    public int drawString(Font f, FormattedCharSequence s, int x, int y, int c, boolean shadow) {
        return shadow ? f.drawShadow(ps, s, x, y, c) : f.draw(ps, s, x, y, c);
    }

    public void drawCenteredString(Font f, String s, int x, int y, int c) { GuiComponent.drawCenteredString(ps, f, s, x, y, c); }
    public void drawCenteredString(Font f, Component s, int x, int y, int c) { GuiComponent.drawCenteredString(ps, f, s, x, y, c); }
    public void drawCenteredString(Font f, FormattedCharSequence s, int x, int y, int c) { GuiComponent.drawCenteredString(ps, f, s, x, y, c); }

    public void blit(ResourceLocation tex, int x, int y, float u, float v, int w, int h, int tw, int th) {
        RenderSystem.setShaderTexture(0, tex);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        GuiComponent.blit(ps, x, y, u, v, w, h, tw, th);
    }

    public void enableScissor(int x1, int y1, int x2, int y2) {
        var win = Minecraft.getInstance().getWindow();
        double s = win.getGuiScale();
        int h = win.getHeight();
        RenderSystem.enableScissor((int) (x1 * s), (int) (h - y2 * s), Math.max(0, (int) ((x2 - x1) * s)), Math.max(0, (int) ((y2 - y1) * s)));
    }

    public void disableScissor() { RenderSystem.disableScissor(); }

    public void renderTooltip(Font f, List<? extends FormattedCharSequence> lines, int mx, int my) {
        var screen = Minecraft.getInstance().screen;
        if (screen != null) screen.renderTooltip(ps, lines, mx, my);
    }
}
//? end
