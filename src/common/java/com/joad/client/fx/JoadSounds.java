package com.joad.client.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import com.joad.JoadSoundEvents;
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

    public static void equip() { ui(JoadSoundEvents.EQUIP, 1.0F, 0.6F); }

    public static void unequip() { ui(JoadSoundEvents.UNEQUIP, 1.0F, 0.5F); }

    public static void unlock() { ui(JoadSoundEvents.UNLOCK, 1.0F, 0.8F); }

    public static void emote() { ui(JoadSoundEvents.EMOTE, 1.0F, 0.5F); }

    public static void coin() { ui(JoadSoundEvents.COIN, 1.0F, 0.7F); }
}
