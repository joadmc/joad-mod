package com.joad.client.mixin;

import com.joad.client.emote.EmoteAnimator;
import com.joad.client.emote.EmoteManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
//? >=1.21.2
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//? end
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    //? >=1.21.2
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void joad$applyEmote(AvatarRenderState state, CallbackInfo ci) {
        int joadId = state.id;
    //? else
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void joad$applyEmote(net.minecraft.world.entity.LivingEntity joadEntity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        int joadId = joadEntity.getId();
    //? end
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (joadId == mc.player.getId()) {
            String emote = EmoteManager.getCurrent();
            if (emote != null) EmoteAnimator.apply((PlayerModel) (Object) this, emote, EmoteManager.getSeconds());
            return;
        }
        // Emotes de los demás jugadores (los manda el servidor)
        String remote = com.joad.client.emote.RemoteEmotes.current(joadId);
        if (remote != null) EmoteAnimator.apply((PlayerModel) (Object) this, remote, com.joad.client.emote.RemoteEmotes.seconds(joadId));
    }
}
