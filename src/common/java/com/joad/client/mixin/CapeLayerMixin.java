package com.joad.client.mixin;

import com.joad.client.cosmetics.CosmeticCategory;
import com.joad.client.cosmetics.CosmeticsRegistry;
import com.joad.client.render.BackRenderPolicy;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
//? >=1.21.9
import net.minecraft.client.renderer.SubmitNodeCollector;
//? else
import net.minecraft.client.renderer.MultiBufferSource;
//? end
//? >=1.21.2
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//? else
import net.minecraft.client.player.AbstractClientPlayer;
//? end
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Si el jugador lleva una capa de Joad, la capa vanilla no se dibuja (BackRenderPolicy). */
@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {
    //? >=1.21.9
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void joad$oneBackSurface(PoseStack ps, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot, CallbackInfo ci) {
        joad$check(state.id, state.isInvisible, state.isSpectator, ci);
    }
    //? elif >=1.21.2
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void joad$oneBackSurface(PoseStack ps, MultiBufferSource buffers, int light, AvatarRenderState state, float yRot, float xRot, CallbackInfo ci) {
        joad$check(state.id, state.isInvisible, state.isSpectator, ci);
    }
    //? else
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V", at = @At("HEAD"), cancellable = true)
    private void joad$oneBackSurface(PoseStack ps, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                     float a, float b, float c, float d, float e, float f, CallbackInfo ci) {
        joad$check(player.getId(), player.isInvisible(), player.isSpectator(), ci);
    }
    //? end

    private static void joad$check(int id, boolean invisible, boolean spectator, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || invisible || spectator) return;
        java.util.function.Function<CosmeticCategory, String> look = com.joad.client.net.RemoteCosmetics.lookup(id);
        boolean managed = look != null;
        boolean cape = managed && CosmeticsRegistry.getItem(look.apply(CosmeticCategory.CAPES)) != null;
        if (BackRenderPolicy.replaceVanillaCape(managed, cape)) ci.cancel();
    }
}
