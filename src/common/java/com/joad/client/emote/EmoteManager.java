package com.joad.client.emote;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
//? >=1.21.2
import net.minecraft.world.entity.player.Input;
//? end

public class EmoteManager {
    private static String current = null;
    private static long startMs = 0L;
    private static CameraType previousCamera = null;
    private static boolean changeCamera = true;
    private static boolean previewOnly = false;
    /** Emote que se cortó y se está desvaneciendo (vuelve a la pose normal sin saltos). */
    private static String fading = null;
    private static long fadeStartMs = 0L, fadeFromMs = 0L;
    private static final float FADE_S = 0.25F;

    public static void play(String id, boolean switchCamera) {
        previewOnly = false;
        fading = null;
        current = id;
        startMs = System.currentTimeMillis();
        try { com.joad.client.fx.JoadSounds.emote(); } catch (Throwable ignored) { }
        RemoteEmotes.sendLocal(id);
        Minecraft mc = Minecraft.getInstance();
        if (switchCamera && mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            previousCamera = CameraType.FIRST_PERSON;
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        }
    }

    public static void play(String id) { play(id, true); }

    /** Prueba un emote en el guardarropa: solo en tu pantalla, no se manda a nadie. */
    public static void preview(String id) {
        fading = null;
        current = id;
        startMs = System.currentTimeMillis();
        previewOnly = true;
    }

    public static void stop() {
        if (current != null) {
            if (!previewOnly) RemoteEmotes.sendLocal(null);
            if (getSeconds() < EmoteAnimator.getDuration(current)) {
                fading = current;
                fadeFromMs = startMs;
                fadeStartMs = System.currentTimeMillis();
            }
        }
        current = null;
        previewOnly = false;
        if (previousCamera != null) {
            Minecraft.getInstance().options.setCameraType(previousCamera);
            previousCamera = null;
        }
    }

    public static String getCurrent() { return current; }

    /** Emote que hay que dibujar (el actual o el que se está desvaneciendo). */
    public static String animId() {
        if (current != null) return current;
        if (fading != null && fadeWeight() <= 0.0F) fading = null;
        return fading;
    }

    public static float animSeconds() {
        return current != null ? getSeconds() : (System.currentTimeMillis() - fadeFromMs) / 1000.0F;
    }

    public static float animWeight() { return current != null ? 1.0F : fadeWeight(); }

    private static float fadeWeight() {
        float k = (System.currentTimeMillis() - fadeStartMs) / 1000.0F / FADE_S;
        return 1.0F - EmoteAnimator.smooth(k);
    }

    public static boolean isPlaying() { return current != null; }

    public static float getSeconds() {
        return (System.currentTimeMillis() - startMs) / 1000.0F;
    }

    public static void onClientTick(Minecraft client) {
        if (current == null) return;
        LocalPlayer player = client.player;
        if (player == null) { current = null; previousCamera = null; return; }
        float t = getSeconds();
        if (t > EmoteAnimator.getDuration(current)) { stop(); return; }
        if (t > 0.3F && com.joad.client.compat.Mc.screen() == null) {
            //? >=1.21.2
            Input in = player.input.keyPresses;
            boolean moving = in.forward() || in.backward() || in.left() || in.right() || in.jump() || in.shift();
            //? else
            var in = player.input;
            boolean moving = in.up || in.down || in.left || in.right || in.jumping || in.shiftKeyDown;
            //? end
            if (moving) {
                stop();
            }
        }
    }
}
