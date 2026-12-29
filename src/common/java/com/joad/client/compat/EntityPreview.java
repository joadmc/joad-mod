//? <1.19.4
package com.joad.client.compat;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;

/**
 * Antes de 1.19.4 InventoryScreen giraba al jugador hacia el ratón y no dejaba elegir el giro.
 * Esta copia del dibujo de 1.19.4 respeta el giro que puso la vista previa (arrastrar para girar).
 */
public final class EntityPreview {
    private EntityPreview() {}

    public static void render(GuiGraphics g, int x, int y, int scale, LivingEntity e) {
        Minecraft mc = Minecraft.getInstance();
        PoseStack mv = RenderSystem.getModelViewStack();
        mv.pushPose();
        mv.mulPoseMatrix(g.pose().last().pose());
        mv.translate((double) x, (double) y, 1050.0D);
        mv.scale(1.0F, 1.0F, -1.0F);
        RenderSystem.applyModelViewMatrix();
        PoseStack ps = new PoseStack();
        ps.translate(0.0D, 0.0D, 1000.0D);
        ps.scale((float) scale, (float) scale, (float) scale);
        var rot = Axis.ZP.rotationDegrees(180.0F);
        var cam = Axis.XP.rotationDegrees(-8.0F);
        rot.mul(cam);
        ps.mulPose(rot);
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        //? >=1.19.3
        cam.conjugate();
        //? else
        cam.conj();
        //? end
        d.overrideCameraOrientation(cam);
        d.setRenderShadow(false);
        MultiBufferSource.BufferSource b = mc.renderBuffers().bufferSource();
        RenderSystem.runAsFancy(() -> d.render(e, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, ps, b, 15728880));
        b.endBatch();
        d.setRenderShadow(true);
        mv.popPose();
        RenderSystem.applyModelViewMatrix();
        Lighting.setupFor3DItems();
    }
}
//? end
