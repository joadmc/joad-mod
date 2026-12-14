package com.joad.client.compat;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
//? <1.21.6
import com.mojang.math.Axis;
//? end
//? >=1.21.2 && <1.21.6
import net.minecraft.client.renderer.RenderType;
//? end

import java.util.List;

/** Dibujo 2D igual en todas las versiones (en 1.21.6 Mojang cambió la pila de matrices del GUI a 2D). */
public final class Gui {
    private Gui() {}

    public static void push(GuiGraphics g) {
        //? >=1.21.6
        g.pose().pushMatrix();
        //? else
        g.pose().pushPose();
        //? end
    }

    public static void pop(GuiGraphics g) {
        //? >=1.21.6
        g.pose().popMatrix();
        //? else
        g.pose().popPose();
        //? end
    }

    public static void translate(GuiGraphics g, float x, float y) {
        //? >=1.21.6
        g.pose().translate(x, y);
        //? else
        g.pose().translate(x, y, 0.0F);
        //? end
    }

    public static void scale(GuiGraphics g, float x, float y) {
        //? >=1.21.6
        g.pose().scale(x, y);
        //? else
        g.pose().scale(x, y, 1.0F);
        //? end
    }

    /** Giro en radianes. */
    public static void rotate(GuiGraphics g, float rad) {
        //? >=1.21.6
        g.pose().rotate(rad);
        //? else
        g.pose().mulPose(Axis.ZP.rotation(rad));
        //? end
    }

    public static void tooltip(GuiGraphics g, Font font, List<FormattedCharSequence> lines, int mx, int my) {
        //? >=1.21.6
        g.setTooltipForNextFrame(font, lines, mx, my);
        //? else
        g.renderTooltip(font, lines, mx, my);
        //? end
    }

    /** Textura completa estirada al rectángulo; mirror = volteada en horizontal. */
    public static void texture(GuiGraphics g, Identifier tex, int x0, int y0, int x1, int y1, boolean mirror) {
        //? >=1.21.6
        if (mirror) g.blit(tex, x0, y0, x1, y1, 1.0F, 0.0F, 0.0F, 1.0F);
        else g.blit(tex, x0, y0, x1, y1, 0.0F, 1.0F, 0.0F, 1.0F);
        //? else
        int w = x1 - x0, h = y1 - y0;
        if (w <= 0 || h <= 0) return;
        push(g);
        if (mirror) { translate(g, x1, y0); scale(g, -1.0F, 1.0F); } else translate(g, x0, y0);
        //? >=1.21.2
        g.blit(RenderType::guiTextured, tex, 0, 0, 0.0F, 0.0F, w, h, w, h);
        //? else
        g.blit(tex, 0, 0, 0.0F, 0.0F, w, h, w, h);
        //? end
        pop(g);
        //? end
    }
}
