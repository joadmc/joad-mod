package com.joad.client.mixin;

import com.joad.client.emote.EmoteAnimator;
import com.joad.client.emote.EmoteManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void joad$applyEmote(AvatarRenderState state, CallbackInfo ci) {
        String emote = EmoteManager.getCurrent();
        if (emote == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || state.id != mc.player.getId()) return;
        EmoteAnimator.apply((PlayerModel) (Object) this, emote, EmoteManager.getSeconds());
    }
}
