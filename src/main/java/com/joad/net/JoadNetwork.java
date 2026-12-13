package com.joad.net;

import com.joad.JoadMod;
import com.joad.economy.ServerEconomy;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sincroniza los cosméticos entre jugadores. El servidor (o el mundo LAN/singleplayer) guarda lo que cada
 * jugador lleva puesto y se lo reenvía a los demás jugadores que tengan el mod.
 */
public final class JoadNetwork {
    public static final int MAX_ENTRIES = 32;
    private static final Map<UUID, Map<String, String>> EQUIPPED = new ConcurrentHashMap<>();

    private JoadNetwork() {}

    public static void init() {
        PayloadTypeRegistry.playC2S().register(EquipPayload.TYPE, EquipPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncPayload.TYPE, SyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CoinRewardPayload.TYPE, CoinRewardPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ShopActionPayload.TYPE, ShopActionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(WalletPayload.TYPE, WalletPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CrateResultPayload.TYPE, CrateResultPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ShopActionPayload.TYPE, (payload, context) ->
            ServerEconomy.handle(context.player(), payload));

        ServerPlayNetworking.registerGlobalReceiver(EquipPayload.TYPE, (payload, context) -> {
            ServerPlayer sender = context.player();
            Map<String, String> clean = ServerEconomy.filterEquipped(sender, sanitize(payload.equipped()));
            if (clean.isEmpty()) EQUIPPED.remove(sender.getUUID());
            else EQUIPPED.put(sender.getUUID(), clean);
            broadcast(context.server(), new SyncPayload(sender.getUUID(), clean), sender);
        });

        ServerPlayConnectionEvents.JOIN.register((handler, packetSender, server) -> {
            ServerPlayer joined = handler.getPlayer();
            ServerEconomy.onJoin(joined);
            if (!ServerPlayNetworking.canSend(joined, SyncPayload.TYPE)) return;
            for (Map.Entry<UUID, Map<String, String>> e : EQUIPPED.entrySet()) {
                if (!e.getKey().equals(joined.getUUID())) {
                    ServerPlayNetworking.send(joined, new SyncPayload(e.getKey(), e.getValue()));
                }
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.getPlayer().getUUID();
            if (EQUIPPED.remove(id) != null) broadcast(server, new SyncPayload(id, Map.of()), handler.getPlayer());
        });

        ServerLifecycleEvents.SERVER_STARTED.register(ServerEconomy::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(ServerEconomy::onServerStopping);
        ServerTickEvents.END_SERVER_TICK.register(ServerEconomy::onServerTick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ServerPlayer sp && entity instanceof LivingEntity) ServerEconomy.onHit(sp);
            return InteractionResult.PASS;
        });

        JoadMod.LOGGER.info("Joad: sincronización multijugador de cosméticos activa");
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
        for (ServerPlayer p : PlayerLookup.all(server)) {
            if (p == except) continue;
            if (ServerPlayNetworking.canSend(p, SyncPayload.TYPE)) ServerPlayNetworking.send(p, payload);
        }
    }
}
