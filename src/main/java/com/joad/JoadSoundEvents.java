package com.joad;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Sonidos propios del mod (archivos .ogg en assets/joad/sounds). */
public final class JoadSoundEvents {
    private JoadSoundEvents() {}

    public static final SoundEvent EQUIP = reg("equip");
    public static final SoundEvent UNEQUIP = reg("unequip");
    public static final SoundEvent UNLOCK = reg("unlock");
    public static final SoundEvent EMOTE = reg("emote");
    public static final SoundEvent CRATE_TICK = reg("crate_tick");
    public static final SoundEvent CRATE_OPEN = reg("crate_open");
    public static final SoundEvent CRATE_WIN = reg("crate_win");
    public static final SoundEvent CRATE_JACKPOT = reg("crate_jackpot");
    public static final SoundEvent COIN = reg("coin");

    private static SoundEvent reg(String name) {
        var id = JoadMod.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    /** Fuerza el registro al iniciar el mod. */
    public static void init() {}
}
