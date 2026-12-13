package com.joad.client.emote;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;

public class EmoteManager {
    private static String current = null;
    private static long startMs = 0L;
    private static CameraType previousCamera = null;
    private static boolean changeCamera = true;

    public static void play(String id, boolean switchCamera) {
        current = id;
        startMs = System.currentTimeMillis();
        try { com.joad.client.fx.JoadSounds.emote(); } catch (Throwable ignored) { }
        Minecraft mc = Minecraft.getInstance();
        if (switchCamera && mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            previousCamera = CameraType.FIRST_PERSON;
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        }
    }

    public static void play(String id) { play(id, true); }

    public static void stop() {
        current = null;
        if (previousCamera != null) {
            Minecraft.getInstance().options.setCameraType(previousCamera);
            previousCamera = null;
        }
    }

    public static String getCurrent() { return current; }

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
        if (t > 0.3F && client.screen == null) {
            Input in = player.input.keyPresses;
            if (in.forward() || in.backward() || in.left() || in.right() || in.jump() || in.shift()) {
                stop();
            }
        }
    }
}
