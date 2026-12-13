package com.joad.client.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

/** Sonidos de la interfaz con una pequeña variación de tono para que no suenen siempre iguales. */
public final class JoadSounds {
    private JoadSounds() {}

    private static final RandomSource R = RandomSource.create();

    /** Toca un sonido de interfaz con ±6% de variación de tono. */
    public static void ui(SoundEvent ev, float pitch, float volume) {
        float p = pitch * (0.94F + R.nextFloat() * 0.12F);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ev, p, volume));
    }

    public static void equip() { ui(SoundEvents.ARMOR_EQUIP_ELYTRA.value(), 1.15F, 0.6F); }

    public static void unequip() { ui(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.85F, 0.5F); }

    public static void unlock() { ui(SoundEvents.AMETHYST_BLOCK_CHIME, 1.3F, 0.9F); }

    public static void emote() { ui(SoundEvents.AMETHYST_CLUSTER_STEP, 1.4F, 0.6F); }
}
