package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Utilidades de geometría para dibujar cosméticos. */
public final class Geo {
    public static final int FULL_BRIGHT = 15728880;

    private Geo() {}

    /** v3.6: variante de color activa mientras se dibuja un cosmético (0 = original). La pone Sink. */
    public static int variant = 0;

    public static void v(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float u, float v,
                         int color, int light, float nx, float ny, float nz) {
        if (variant != 0) color = Variants.apply(color, variant);
        //? >=1.21
        vc.addVertex(p, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light).setNormal(p, nx, ny, nz);
        //? else
        //? >=1.19.3
        org.joml.Vector3f n = p.normal().transform(new org.joml.Vector3f(nx, ny, nz));
        //? else
        com.mojang.math.Vector3f n = new com.mojang.math.Vector3f(nx, ny, nz);
        n.transform(p.normal());
        //? end
        vc.vertex(p.pose(), x, y, z).color((color >> 16) & 255, (color >> 8) & 255, color & 255, (color >>> 24) & 255)
            .uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n.x(), n.y(), n.z()).endVertex();
        //? end
    }

    /** Caja sólida con textura blanca y color por vértice (coordenadas en píxeles). */
    public static void box(VertexConsumer vc, PoseStack.Pose p, float x1, float y1, float z1,
                           float x2, float y2, float z2, int color, int light) {
        // -Z (frente)
        v(vc, p, x1, y1, z1, 0, 0, color, light, 0, 0, -1);
        v(vc, p, x2, y1, z1, 1, 0, color, light, 0, 0, -1);
        v(vc, p, x2, y2, z1, 1, 1, color, light, 0, 0, -1);
        v(vc, p, x1, y2, z1, 0, 1, color, light, 0, 0, -1);
        // +Z
        v(vc, p, x1, y1, z2, 0, 0, color, light, 0, 0, 1);
        v(vc, p, x1, y2, z2, 0, 1, color, light, 0, 0, 1);
        v(vc, p, x2, y2, z2, 1, 1, color, light, 0, 0, 1);
        v(vc, p, x2, y1, z2, 1, 0, color, light, 0, 0, 1);
        // -X
        v(vc, p, x1, y1, z1, 0, 0, color, light, -1, 0, 0);
        v(vc, p, x1, y2, z1, 0, 1, color, light, -1, 0, 0);
        v(vc, p, x1, y2, z2, 1, 1, color, light, -1, 0, 0);
        v(vc, p, x1, y1, z2, 1, 0, color, light, -1, 0, 0);
        // +X
        v(vc, p, x2, y1, z1, 0, 0, color, light, 1, 0, 0);
        v(vc, p, x2, y1, z2, 1, 0, color, light, 1, 0, 0);
        v(vc, p, x2, y2, z2, 1, 1, color, light, 1, 0, 0);
        v(vc, p, x2, y2, z1, 0, 1, color, light, 1, 0, 0);
        // -Y (arriba, en el espacio del modelo Y apunta hacia abajo)
        v(vc, p, x1, y1, z1, 0, 0, color, light, 0, -1, 0);
        v(vc, p, x1, y1, z2, 0, 1, color, light, 0, -1, 0);
        v(vc, p, x2, y1, z2, 1, 1, color, light, 0, -1, 0);
        v(vc, p, x2, y1, z1, 1, 0, color, light, 0, -1, 0);
        // +Y
        v(vc, p, x1, y2, z1, 0, 0, color, light, 0, 1, 0);
        v(vc, p, x2, y2, z1, 1, 0, color, light, 0, 1, 0);
        v(vc, p, x2, y2, z2, 1, 1, color, light, 0, 1, 0);
        v(vc, p, x1, y2, z2, 0, 1, color, light, 0, 1, 0);
    }

    /** Caja duplicada en espejo en el eje X (para pares izquierda/derecha). */
    public static void boxMirror(VertexConsumer vc, PoseStack.Pose p, float x1, float y1, float z1,
                                 float x2, float y2, float z2, int color, int light) {
        box(vc, p, x1, y1, z1, x2, y2, z2, color, light);
        box(vc, p, -x2, y1, z1, -x1, y2, z2, color, light);
    }

    /** Quad texturizado completo de cuatro esquinas. */
    public static void quad(VertexConsumer vc, PoseStack.Pose p,
                            float ax, float ay, float az, float bx, float by, float bz,
                            float cx, float cy, float cz, float dx, float dy, float dz,
                            float u0, float v0, float u1, float v1, int color, int light,
                            float nx, float ny, float nz) {
        v(vc, p, ax, ay, az, u0, v0, color, light, nx, ny, nz);
        v(vc, p, bx, by, bz, u0, v1, color, light, nx, ny, nz);
        v(vc, p, cx, cy, cz, u1, v1, color, light, nx, ny, nz);
        v(vc, p, dx, dy, dz, u1, v0, color, light, nx, ny, nz);
    }
}
