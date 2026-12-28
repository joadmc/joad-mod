package com.joad.client.mixin;

import com.joad.client.cosmetics.*;
import com.joad.cosmetics.*;
import com.joad.client.render.BackRenderPolicy;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
//? >=1.20.5
import net.minecraft.core.component.DataComponents;
//? end
import net.minecraft.world.item.ItemStack;
//? >=1.21.9
import net.minecraft.client.renderer.SubmitNodeCollector;
//? else
import net.minecraft.client.renderer.MultiBufferSource;
//? end
//? >=1.21.2
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
//? else
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
//? end
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Capa de Joad + élitro: solo se dibuja una cosa en la espalda (BackRenderPolicy). */
@Mixin(WingsLayer.class)
public abstract class WingsLayerMixin {
    //? >=1.21.9
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void joad$oneBackSurface(PoseStack ps, SubmitNodeCollector collector, int light, HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (state instanceof AvatarRenderState avatar) joad$check(avatar.id, avatar.isInvisible, avatar.isSpectator, state.chestEquipment, ci);
    }
    //? elif >=1.21.2
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void joad$oneBackSurface(PoseStack ps, MultiBufferSource buffers, int light, HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (state instanceof AvatarRenderState avatar) joad$check(avatar.id, avatar.isInvisible, avatar.isSpectator, state.chestEquipment, ci);
    }
    //? else
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("HEAD"), cancellable = true)
    private void joad$oneBackSurface(PoseStack ps, MultiBufferSource buffers, int light, LivingEntity entity,
                                     float a, float b, float c, float d, float e, float f, CallbackInfo ci) {
        if (entity instanceof AbstractClientPlayer p) joad$check(p.getId(), p.isInvisible(), p.isSpectator(), p.getItemBySlot(EquipmentSlot.CHEST), ci);
    }
    //? end

    private static void joad$check(int id, boolean invisible, boolean spectator, ItemStack chest, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || invisible || spectator) return;
        java.util.function.Function<CosmeticCategory, String> look = com.joad.client.net.RemoteCosmetics.lookup(id);
        boolean managed = look != null;
        boolean cape = managed && CosmeticsRegistry.getItem(look.apply(CosmeticCategory.CAPES)) != null;
        //? >=1.21.2
        boolean glider = chest.has(DataComponents.GLIDER);
        //? else
        boolean glider = chest.is(net.minecraft.world.item.Items.ELYTRA);
        //? end
        boolean wings = managed && CosmeticsRegistry.getItem(look.apply(CosmeticCategory.WINGS)) != null;
        if (BackRenderPolicy.replaceVanillaWings(managed, cape, wings, glider)) ci.cancel();
    }
}
