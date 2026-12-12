package com.joad.client.net;

import com.joad.client.cosmetics.CosmeticCategory;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.net.EquipPayload;
import com.joad.net.SyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/** Cosméticos de los demás jugadores recibidos del servidor, y envío de los tuyos. */
public final class RemoteCosmetics {
    private static final Map<UUID, Map<CosmeticCategory, String>> REMOTE = new ConcurrentHashMap<>();
    private static volatile boolean dirty = true;

    private RemoteCosmetics() {}

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE, (payload, context) -> {
            Map<CosmeticCategory, String> map = new EnumMap<>(CosmeticCategory.class);
            for (Map.Entry<String, String> e : payload.equipped().entrySet()) {
                try { map.put(CosmeticCategory.valueOf(e.getKey()), e.getValue()); } catch (IllegalArgumentException ignored) { }
            }
            if (map.isEmpty()) REMOTE.remove(payload.player()); else REMOTE.put(payload.player(), map);
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> dirty = true);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> { REMOTE.clear(); dirty = true; });
        CosmeticsConfig.setEquipListener(() -> dirty = true);
    }

    /** Se llama cada tick: envía tus cosméticos cuando cambian (solo si el servidor tiene el mod). */
    public static void onClientTick(Minecraft client) {
        if (!dirty || client.player == null || client.getConnection() == null) return;
        if (!ClientPlayNetworking.canSend(EquipPayload.TYPE)) return;
        Map<String, String> out = new HashMap<>();
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        for (CosmeticCategory c : CosmeticCategory.values()) {
            if (!c.isEquippable()) continue;
            String id = cfg.getEquipped(c);
            if (id != null && !"none".equals(id)) out.put(c.name(), id);
        }
        ClientPlayNetworking.send(new EquipPayload(out));
        dirty = false;
    }

    /** Cosméticos de la entidad dibujada: los tuyos (config) o los que mandó el servidor. Null = no dibujar nada. */
    public static Function<CosmeticCategory, String> lookup(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        if (entityId == mc.player.getId()) {
            CosmeticsConfig cfg = CosmeticsConfig.getInstance();
            return cfg::getEquipped;
        }
        if (REMOTE.isEmpty() || mc.level == null) return null;
        Entity e = mc.level.getEntity(entityId);
        if (!(e instanceof Player p)) return null;
        Map<CosmeticCategory, String> map = REMOTE.get(p.getUUID());
        if (map == null) return null;
        return c -> map.getOrDefault(c, "none");
    }
}
