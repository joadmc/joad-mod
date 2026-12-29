package com.joad.neoforge;

import com.joad.net.CoinRewardPayload;
import com.joad.net.CrateResultPayload;
import com.joad.net.EmotePayload;
import com.joad.net.EmoteSyncPayload;
import com.joad.net.EquipPayload;
import com.joad.net.JoadNetwork;
import com.joad.net.ShopActionPayload;
import com.joad.net.SyncPayload;
import com.joad.net.WalletPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Paquetes de Joad en NeoForge. Son opcionales: los jugadores sin el mod pueden entrar igual. */
final class NeoNetwork {
    private NeoNetwork() {}

    static void register(RegisterPayloadHandlersEvent e) {
        PayloadRegistrar r = e.registrar("2").optional();
        r.playToServer(EquipPayload.TYPE, EquipPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) ctx.enqueueWork(() -> JoadNetwork.onEquip(sp.level().getServer(), sp, p));
        });
        r.playToServer(ShopActionPayload.TYPE, ShopActionPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) ctx.enqueueWork(() -> JoadNetwork.onShopAction(sp, p));
        });
        r.playToServer(EmotePayload.TYPE, EmotePayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) ctx.enqueueWork(() -> JoadNetwork.onEmote(sp.level().getServer(), sp, p));
        });
        r.playToClient(SyncPayload.TYPE, SyncPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> ctx.enqueueWork(() -> ClientHooks.onSync(p)));
        r.playToClient(CoinRewardPayload.TYPE, CoinRewardPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> ctx.enqueueWork(() -> ClientHooks.onCoinReward(p)));
        r.playToClient(WalletPayload.TYPE, WalletPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> ctx.enqueueWork(() -> ClientHooks.onWallet(p)));
        r.playToClient(CrateResultPayload.TYPE, CrateResultPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> ctx.enqueueWork(() -> ClientHooks.onCrateResult(p)));
        r.playToClient(EmoteSyncPayload.TYPE, EmoteSyncPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> ctx.enqueueWork(() -> ClientHooks.onEmote(p)));
    }

    static boolean hasMod(ServerPlayer p) { return canReceive(p, SyncPayload.TYPE); }

    static boolean canReceive(ServerPlayer p, CustomPacketPayload.Type<?> t) {
        return p.connection != null && p.connection.hasChannel(t);
    }

    static void sendToPlayer(ServerPlayer p, CustomPacketPayload m) {
        PacketDistributor.sendToPlayer(p, m);
    }

    static boolean serverHasMod() { return serverAccepts(EquipPayload.TYPE); }

    static boolean serverAccepts(CustomPacketPayload.Type<?> t) { return ClientHooks.serverAccepts(t); }

    static void sendToServer(CustomPacketPayload m) {
        //? >=1.21.6
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(m);
        //? else
        PacketDistributor.sendToServer(m);
        //? end
    }

    /** Separado para que el servidor dedicado no cargue clases de cliente. */
    static final class ClientHooks {
        static void onSync(SyncPayload p) { com.joad.client.net.RemoteCosmetics.onSync(p); }
        static void onEmote(EmoteSyncPayload p) { com.joad.client.emote.RemoteEmotes.onSync(p); }
        static void onCoinReward(CoinRewardPayload p) { com.joad.client.JoadClient.onCoinReward(p); }
        static void onWallet(WalletPayload p) { com.joad.client.economy.ServerWallet.onWallet(p); }
        static void onCrateResult(CrateResultPayload p) { com.joad.client.CrateScreen.onServerResult(p); }
        static boolean serverAccepts(CustomPacketPayload.Type<?> t) {
            var conn = net.minecraft.client.Minecraft.getInstance().getConnection();
            return conn != null && conn.hasChannel(t);
        }
    }
}
