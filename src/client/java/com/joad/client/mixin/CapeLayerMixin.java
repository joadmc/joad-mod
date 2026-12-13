package com.joad.client.mixin;
import com.joad.client.cosmetics.*;
import com.joad.cosmetics.*;
import com.joad.client.render.BackRenderPolicy;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.component.DataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void joad$oneBackSurface(PoseStack ps, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot, CallbackInfo ci) {
        AvatarRenderState avatar = state;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || avatar.isInvisible || avatar.isSpectator) return;
        java.util.function.Function<CosmeticCategory, String> look = com.joad.client.net.RemoteCosmetics.lookup(avatar.id);
        boolean managed = look != null;
        boolean cape = managed && CosmeticsRegistry.getItem(look.apply(CosmeticCategory.CAPES)) != null;
        if (BackRenderPolicy.replaceVanillaCape(managed, cape)) ci.cancel();
    }
}
