package com.joad.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
//? >=1.21.9
import net.minecraft.client.renderer.SubmitNodeCollector;
//? else
import net.minecraft.client.renderer.MultiBufferSource;
//? end

/**
 * Envoltorio de dibujo igual en todas las versiones. Desde 1.21.9 Minecraft "encola" la geometría
 * (SubmitNodeCollector); antes se dibujaba directo en un MultiBufferSource.
 */
public final class Sink {
    @FunctionalInterface
    public interface Geom { void draw(PoseStack.Pose pose, VertexConsumer vc); }

    //? >=1.21.9
    private final SubmitNodeCollector c;
    public Sink(SubmitNodeCollector c) { this.c = c; }
    //? else
    private final MultiBufferSource c;
    public Sink(MultiBufferSource c) { this.c = c; }
    //? end

    /** v3.6: variante de color para lo que se dibuje a continuación (0 = original). */
    public int variant = 0;

    public void submitCustomGeometry(PoseStack ps, RenderType type, Geom g0) {
        final int v = variant;
        final Geom g = v == 0 ? g0 : (pose, vc) -> {
            int old = com.joad.client.render.Geo.variant;
            com.joad.client.render.Geo.variant = v;
            try { g0.draw(pose, vc); } finally { com.joad.client.render.Geo.variant = old; }
        };
        //? >=1.21.9
        c.submitCustomGeometry(ps, type, g::draw);
        //? else
        g.draw(ps.last(), c.getBuffer(type));
        //? end
    }

    public void submitModelPart(ModelPart part, PoseStack ps, RenderType type, int light, int overlay) {
        //? >=1.21.9
        c.submitModelPart(part, ps, type, light, overlay, null);
        //? else
        part.render(ps, c.getBuffer(type), light, overlay);
        //? end
    }

    /** Copia una "pose" (matrices) a la cima de una PoseStack nueva. */
    public static void load(PoseStack s, PoseStack.Pose p) {
        //? >=1.21.9
        s.last().set(p);
        //? else
        s.last().pose().set(p.pose());
        s.last().normal().set(p.normal());
        //? end
    }
}
