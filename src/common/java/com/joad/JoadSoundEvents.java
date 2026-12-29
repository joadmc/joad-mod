package com.joad;

import net.minecraft.sounds.SoundEvent;

/** Sonidos propios del mod (archivos .ogg en assets/joad/sounds). */
public final class JoadSoundEvents {
    private JoadSoundEvents() {}

    public static SoundEvent EQUIP;
    public static SoundEvent UNEQUIP;
    public static SoundEvent UNLOCK;
    public static SoundEvent EMOTE;
    public static SoundEvent CRATE_TICK;
    public static SoundEvent CRATE_OPEN;
    public static SoundEvent CRATE_WIN;
    public static SoundEvent CRATE_JACKPOT;
    public static SoundEvent COIN;

    /** Lo llama cada cargador cuando su registro de sonidos está abierto. */
    public static void register(JoadMod.Registrar<SoundEvent> r) {
        EQUIP = reg(r, "equip");
        UNEQUIP = reg(r, "unequip");
        UNLOCK = reg(r, "unlock");
        EMOTE = reg(r, "emote");
        CRATE_TICK = reg(r, "crate_tick");
        CRATE_OPEN = reg(r, "crate_open");
        CRATE_WIN = reg(r, "crate_win");
        CRATE_JACKPOT = reg(r, "crate_jackpot");
        COIN = reg(r, "coin");
    }

    private static SoundEvent reg(JoadMod.Registrar<SoundEvent> r, String name) {
        var id = JoadMod.id(name);
        //? >=1.19.3
        SoundEvent ev = SoundEvent.createVariableRangeEvent(id);
        //? else
        SoundEvent ev = new SoundEvent(id);
        //? end
        r.accept(name, ev);
        return ev;
    }
}
