package com.joad.client.net;

import com.joad.cosmetics.CosmeticCategory;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.net.EquipPayload;
import com.joad.net.SyncPayload;
import com.joad.Platform;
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
        CosmeticsConfig.setEquipListener(() -> dirty = true);
    }

    /** Llamar en el hilo del cliente cuando llega un SyncPayload. */
    public static void onSync(SyncPayload payload) {
        Map<CosmeticCategory, String> map = new EnumMap<>(CosmeticCategory.class);
        for (Map.Entry<String, String> e : payload.equipped().entrySet()) {
            try { map.put(CosmeticCategory.valueOf(e.getKey()), e.getValue()); } catch (IllegalArgumentException ignored) { }
        }
        if (map.isEmpty()) REMOTE.remove(payload.player()); else REMOTE.put(payload.player(), map);
    }

    public static void onJoin() { dirty = true; }

    public static void onDisconnect() { REMOTE.clear(); dirty = true; }

    /** Se llama cada tick: envía tus cosméticos cuando cambian (solo si el servidor tiene el mod). */
    public static void onClientTick(Minecraft client) {
        if (!dirty || client.player == null || client.getConnection() == null) return;
        if (!Platform.get().serverHasMod()) return;
        Map<String, String> out = new HashMap<>();
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        for (CosmeticCategory c : CosmeticCategory.values()) {
            if (!c.isEquippable()) continue;
            String id = cfg.getEquipped(c);
            if (id != null && !"none".equals(id)) out.put(c.name(), id);
        }
        Platform.get().sendToServer(new EquipPayload(out));
        dirty = false;
    }

    /** Cosméticos de la entidad dibujada: los tuyos (config) o los que mandó el servidor. Null = no dibujar nada. */
    public static Function<CosmeticCategory, String> lookup(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        if (entityId == mc.player.getId()) {
            // tu personaje: incluye lo que te estás probando en el guardarropa (solo lo ves tú)
            if (!com.joad.client.cosmetics.TryOn.isEmpty()) return com.joad.client.cosmetics.TryOn::look;
            CosmeticsConfig cfg = CosmeticsConfig.getInstance();
            return cfg::getEquipped;
        }
        if (REMOTE.isEmpty() || mc.level == null) return null;
        CosmeticsConfig cfg = CosmeticsConfig.getInstance();
        if (!cfg.isShowOthers()) return null; // el jugador eligió no ver los cosméticos de los demás
        Entity e = mc.level.getEntity(entityId);
        if (!(e instanceof Player p)) return null;
        int maxDist = cfg.getOthersDistance();
        if (maxDist > 0 && mc.player.distanceToSqr(p) > (double) maxDist * maxDist) return null; // lejos: no se dibujan (rendimiento)
        Map<CosmeticCategory, String> map = REMOTE.get(p.getUUID());
        if (map == null) return null;
        return c -> map.getOrDefault(c, "none");
    }
}
