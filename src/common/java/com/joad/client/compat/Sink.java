package com.joad.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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

    public void submitCustomGeometry(PoseStack ps, RenderType type, Geom g) {
        //? >=1.21.9
        c.submitCustomGeometry(ps, type, g::draw);
        //? else
        g.draw(ps.last(), c.getBuffer(type));
        //? end
    }
}
