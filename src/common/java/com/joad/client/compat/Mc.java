package com.joad.client.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
//? >=1.18.2
import net.minecraft.core.Holder;
//? end
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;

/** Llamadas del cliente que Mojang cambió en 26.x (pantallas, mensajes y sonidos). */
public final class Mc {
    private Mc() {}

    public static void setScreen(Screen s) {
        //? >=26.2
        Minecraft.getInstance().gui.setScreen(s);
        //? else
        Minecraft.getInstance().setScreen(s);
        //? end
    }

    public static Screen screen() {
        //? >=26.2
        return Minecraft.getInstance().gui.screen();
        //? else
        return Minecraft.getInstance().screen;
        //? end
    }

    /** Mensaje al jugador local; overlay = encima de la barra de objetos. */
    public static void message(Player p, Component c, boolean overlay) {
        //? >=26.1
        if (overlay) p.sendOverlayMessage(c); else p.sendSystemMessage(c);
        //? else
        p.displayClientMessage(c, overlay);
        //? end
    }

    public static SoundEvent ev(SoundEvent e) { return e; }
    //? >=1.18.2
    public static SoundEvent ev(Holder<SoundEvent> h) { return h.value(); }
    //? end

    /** Sonido de interfaz (volumen 0.25 = el de forUI(sonido, tono)). */
    public static void ui(SoundEvent e, float pitch, float volume) {
        //? >=26.4
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(e), pitch, volume));
        //? else
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(e, pitch, volume));
        //? end
    }

    //? >=1.18.2
    public static void ui(Holder<SoundEvent> h, float pitch, float volume) { ui(h.value(), pitch, volume); }
    //? end
}
