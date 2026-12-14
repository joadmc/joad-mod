package com.joad.net;

import com.joad.JoadMod;
import com.joad.Platform;
import com.joad.economy.ServerEconomy;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sincroniza los cosméticos entre jugadores. El servidor (o el mundo LAN/singleplayer) guarda lo que cada
 * jugador lleva puesto y se lo reenvía a los demás jugadores que tengan el mod.
 * Los cargadores llaman a onEquip / onJoin / onLeave desde sus propios eventos.
 */
public final class JoadNetwork {
    public static final int MAX_ENTRIES = 32;
    private static final Map<UUID, Map<String, String>> EQUIPPED = new ConcurrentHashMap<>();

    private JoadNetwork() {}

    public static void logReady() {
        JoadMod.LOGGER.info("Joad: sincronización multijugador de cosméticos activa");
    }

    public static void onEquip(MinecraftServer server, ServerPlayer sender, EquipPayload payload) {
        Map<String, String> clean = ServerEconomy.filterEquipped(sender, sanitize(payload.equipped()));
        if (clean.isEmpty()) EQUIPPED.remove(sender.getUUID());
        else EQUIPPED.put(sender.getUUID(), clean);
        broadcast(server, new SyncPayload(sender.getUUID(), clean), sender);
    }

    public static void onJoin(ServerPlayer joined) {
        ServerEconomy.onJoin(joined);
        Platform pf = Platform.get();
        if (!pf.hasMod(joined)) return;
        for (Map.Entry<UUID, Map<String, String>> e : EQUIPPED.entrySet()) {
            if (!e.getKey().equals(joined.getUUID())) pf.sendToPlayer(joined, new SyncPayload(e.getKey(), e.getValue()));
        }
    }

    /** Compras, cajas y misiones en servidores: el servidor decide y responde con el saldo nuevo. */
    public static void onShopAction(ServerPlayer sender, ShopActionPayload payload) {
        ServerEconomy.handle(sender, payload);
    }

    /** Los cargadores llaman a esto cuando el jugador golpea a una criatura (para las misiones). */
    public static void onAttack(ServerPlayer player, net.minecraft.world.entity.Entity target) {
        if (target instanceof net.minecraft.world.entity.LivingEntity) ServerEconomy.onHit(player);
    }

    public static void onLeave(MinecraftServer server, ServerPlayer player) {
        UUID id = player.getUUID();
        if (EQUIPPED.remove(id) != null) broadcast(server, new SyncPayload(id, Map.of()), player);
    }

    private static Map<String, String> sanitize(Map<String, String> in) {
        Map<String, String> out = new HashMap<>();
        for (Map.Entry<String, String> e : in.entrySet()) {
            if (out.size() >= MAX_ENTRIES) break;
            String k = e.getKey(), v = e.getValue();
            if (k == null || v == null || k.isEmpty() || v.isEmpty() || "none".equals(v)) continue;
            if (!k.matches("[A-Z_]{1,32}") || !v.matches("[a-z0-9_]{1,64}")) continue;
            out.put(k, v);
        }
        return out;
    }

    private static void broadcast(MinecraftServer server, SyncPayload payload, ServerPlayer except) {
        if (server == null) return;
        Platform pf = Platform.get();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p == except) continue;
            if (pf.hasMod(p)) pf.sendToPlayer(p, payload);
        }
    }
}
