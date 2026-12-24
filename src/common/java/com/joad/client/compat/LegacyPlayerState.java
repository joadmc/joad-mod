package com.joad.client.compat;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Minecraft 1.21 y 1.21.1 no tienen "render states": se dibuja directo desde la entidad.
 * Esta clase copia los mismos campos que usa el código (nombres de PlayerRenderState) para no duplicarlo.
 */
public final class LegacyPlayerState {
    public int id;
    public boolean isInvisible, isSpectator, isFallFlying, isCrouching;
    public float ageInTicks, walkAnimationSpeed, bodyRot;
    public double y;
    public float elytraRotX, elytraRotY, elytraRotZ;
    public ItemStack chestItem = ItemStack.EMPTY, headItem = ItemStack.EMPTY, legsItem = ItemStack.EMPTY, feetItem = ItemStack.EMPTY;

    //? <1.21.2
    public static LegacyPlayerState of(AbstractClientPlayer p, float ageInTicks, float limbSwingAmount) {
        LegacyPlayerState s = new LegacyPlayerState();
        s.id = p.getId();
        s.isInvisible = p.isInvisible();
        s.isSpectator = p.isSpectator();
        s.isFallFlying = p.isFallFlying();
        s.ageInTicks = ageInTicks;
        s.walkAnimationSpeed = limbSwingAmount;
        float partial = ageInTicks - p.tickCount;
        s.bodyRot = net.minecraft.util.Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot);
        s.y = net.minecraft.util.Mth.lerp(partial, p.yo, p.getY());
        s.elytraRotX = p.elytraRotX;
        s.elytraRotY = p.elytraRotY;
        s.elytraRotZ = p.elytraRotZ;
        s.chestItem = p.getItemBySlot(EquipmentSlot.CHEST);
        s.headItem = p.getItemBySlot(EquipmentSlot.HEAD);
        s.legsItem = p.getItemBySlot(EquipmentSlot.LEGS);
        s.feetItem = p.getItemBySlot(EquipmentSlot.FEET);
        s.isCrouching = p.isCrouching();
        return s;
    }
    //? end
}
