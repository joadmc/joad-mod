package com.joad.client.mixin;

import com.joad.client.economy.MissionManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Misiones: bloques rotos y criaturas golpeadas por el jugador local (igual en Fabric y Forge). */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Unique private BlockState joad$breaking;

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void joad$beforeBreak(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        joad$breaking = mc.level != null ? mc.level.getBlockState(pos) : null;
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void joad$afterBreak(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState s = joad$breaking;
        joad$breaking = null;
        if (s != null && Boolean.TRUE.equals(cir.getReturnValue())) {
            try { MissionManager.onBlockBroken(s); } catch (Throwable ignored) { }
        }
    }

    @Inject(method = "attack", at = @At("HEAD"))
    private void joad$attack(Player player, Entity target, CallbackInfo ci) {
        if (target instanceof LivingEntity le) {
            try { MissionManager.onAttack(le); } catch (Throwable ignored) { }
        }
    }
}
