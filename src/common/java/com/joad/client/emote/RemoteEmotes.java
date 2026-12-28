package com.joad.client.emote;

import com.joad.Platform;
import com.joad.net.EmotePayload;
import com.joad.net.EmoteSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Emotes de los demás jugadores (llegan del servidor) y aviso al servidor de los tuyos. */
public final class RemoteEmotes {
    private record Playing(String id, long startMs, long stopMs) {}
    private static final Map<UUID, Playing> PLAYING = new ConcurrentHashMap<>();

    private RemoteEmotes() {}

    /** Tu emote empezó (id) o paró (null): se lo cuenta al servidor para que los demás lo vean. */
    public static void sendLocal(String id) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.getConnection() == null) return;
            Platform pf = Platform.get();
            if (pf == null || !pf.serverAccepts(EmotePayload.TYPE)) return;
            pf.sendToServer(new EmotePayload(id == null ? "" : id));
        } catch (Throwable ignored) { }
    }

    public static void onSync(EmoteSyncPayload p) {
        if (p.emote() == null || p.emote().isEmpty()) {
            // se desvanece en 0.25 s en vez de saltar a la pose normal
            Playing old = PLAYING.get(p.player());
            if (old != null && old.stopMs() == 0L) PLAYING.put(p.player(), new Playing(old.id(), old.startMs(), System.currentTimeMillis()));
            return;
        }
        PLAYING.put(p.player(), new Playing(p.emote(), System.currentTimeMillis(), 0L));
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            Player pl = mc.level.getPlayerByUUID(p.player());
            if (pl != null) com.joad.client.fx.JoadSounds.emoteAt(pl);
        } catch (Throwable ignored) { }
    }

    public static void clear() { PLAYING.clear(); }

    /** Emote que hace la entidad dibujada, o null. */
    public static String current(int entityId) {
        if (PLAYING.isEmpty()) return null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        Entity e = mc.level.getEntity(entityId);
        if (!(e instanceof Player p)) return null;
        Playing pl = PLAYING.get(p.getUUID());
        if (pl == null) return null;
        if (seconds(pl) > EmoteAnimator.getDuration(pl.id()) || weight(pl) <= 0.0F) { PLAYING.remove(p.getUUID()); return null; }
        return pl.id();
    }

    /** 1 mientras suena; baja a 0 en 0.25 s cuando el jugador lo corta. */
    public static float weight(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        Entity e = mc.level == null ? null : mc.level.getEntity(entityId);
        Playing pl = e == null ? null : PLAYING.get(e.getUUID());
        return pl == null ? 0.0F : weight(pl);
    }

    private static float weight(Playing pl) {
        if (pl.stopMs() == 0L) return 1.0F;
        return 1.0F - EmoteAnimator.smooth((System.currentTimeMillis() - pl.stopMs()) / 250.0F);
    }

    public static float seconds(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        Entity e = mc.level == null ? null : mc.level.getEntity(entityId);
        Playing pl = e == null ? null : PLAYING.get(e.getUUID());
        return pl == null ? 0.0F : seconds(pl);
    }

    private static float seconds(Playing pl) { return (System.currentTimeMillis() - pl.startMs()) / 1000.0F; }
}
