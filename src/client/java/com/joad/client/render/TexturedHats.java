package com.joad.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Sombreros hechos en Blockbench que se dibujan con su propia textura (no con cubos de color),
 * para que se vean igual que en el modelo original.
 */
public final class TexturedHats {
    private TexturedHats() {}

    private record Hat(Supplier<LayerDefinition> layer, Identifier texture) {}
    private record Baked(ModelPart root, Identifier texture) {}

    private static final Map<String, Hat> HATS = Map.of(
        "hat_nightmare_raider", new Hat(TexturedHats::nightmareRaider,
            Identifier.fromNamespaceAndPath("joad", "textures/cosmetics/hats/nightmare_raider_helmet.png"))
    );
    private static final Map<String, Baked> BAKED = new ConcurrentHashMap<>();

    public static boolean has(String id) { return HATS.containsKey(id); }

    /** Dibuja el sombrero; la pose debe estar ya en el espacio de la cabeza del jugador (sin escalar a 1/16). */
    public static void submit(String id, PoseStack ps, SubmitNodeCollector c, int light) {
        Hat hat = HATS.get(id);
        if (hat == null) return;
        Baked b = BAKED.computeIfAbsent(id, k -> new Baked(hat.layer().get().bakeRoot(), hat.texture()));
        c.submitModelPart(b.root(), ps, RenderTypes.entityCutoutNoCull(b.texture()), light, OverlayTexture.NO_OVERLAY, null);
    }

    /** Nightmare Raider Helmet (Blockbench 5.2.4). Se omite el cubo "Head" de referencia, que es la cabeza del jugador. */
    static LayerDefinition nightmareRaider() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition raider = root.addOrReplaceChild("NightmareRaider", CubeListBuilder.create(), PartPose.offset(1.0F, -9.0F, 3.0F));
        PartDefinition head2 = raider.addOrReplaceChild("head2", CubeListBuilder.create(), PartPose.offset(-1.0F, 0.5F, 2.0F));
        PartDefinition bone = head2.addOrReplaceChild("head_bone", CubeListBuilder.create().texOffs(0, 16)
            .addBox(-4.0F, -7.0F, -7.0F, 8.0F, 7.0F, 6.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 1.0F, 0.0F));
        bone.addOrReplaceChild("head_r1", CubeListBuilder.create()
            .texOffs(4, 42).addBox(-3.5F, 0.4844F, -5.0F, 5.0F, 1.0F, 6.0F, CubeDeformation.NONE)
            .texOffs(0, 29).addBox(-3.5F, -1.5156F, -5.0F, 5.0F, 2.0F, 6.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(1.0F, -2.5F, -7.0F, -0.0873F, 0.0F, 0.0F));
        bone.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(32, 0)
            .addBox(-3.0F, -3.5F, -1.0F, 3.0F, 3.0F, 1.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-2.0F, -6.5F, -4.0F, -0.2182F, 0.0F, -0.4363F));
        bone.addOrReplaceChild("head_r3", CubeListBuilder.create()
            .texOffs(28, 16).addBox(-4.0F, -0.5F, -3.0F, 6.0F, 4.0F, 6.0F, CubeDeformation.NONE)
            .texOffs(28, 16).addBox(-4.0F, -5.5F, -3.0F, 6.0F, 5.0F, 6.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(1.0F, 1.5F, -1.0F, 0.3054F, 0.0F, 0.0F));
        bone.addOrReplaceChild("head_r4", CubeListBuilder.create()
            .texOffs(28, 16).addBox(-4.0F, -5.5F, -3.0F, 3.0F, 5.0F, 6.0F, CubeDeformation.NONE)
            .texOffs(28, 16).addBox(5.0F, -5.5F, -3.0F, 3.0F, 5.0F, 6.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-2.0F, 2.5F, -2.0F, 0.1745F, 0.0F, 0.0F));
        bone.addOrReplaceChild("head0", CubeListBuilder.create(), PartPose.offset(1.0F, -0.5F, -6.0F));
        PartDefinition head1 = bone.addOrReplaceChild("head1", CubeListBuilder.create(), PartPose.offset(4.0F, -7.5F, -5.0F));
        head1.addOrReplaceChild("head_r5", CubeListBuilder.create().texOffs(32, 4)
            .addBox(0.0F, -3.5F, -1.0F, 3.0F, 3.0F, 1.0F, CubeDeformation.NONE),
            PartPose.offsetAndRotation(-2.0F, 1.0F, 1.0F, -0.2182F, 0.0F, 0.4363F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
