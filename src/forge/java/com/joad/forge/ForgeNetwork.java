package com.joad.forge;

import com.joad.JoadMod;
import com.joad.net.CoinRewardPayload;
import com.joad.net.EquipPayload;
import com.joad.net.JoadNetwork;
import com.joad.net.SyncPayload;
import com.joad.net.ShopActionPayload;
import com.joad.net.WalletPayload;
import com.joad.net.CrateResultPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;

/** Canal "joad:main" de Forge. Es opcional: los jugadores sin el mod pueden entrar igual. */
final class ForgeNetwork {
    private static Channel<CustomPacketPayload> CHANNEL;

    private ForgeNetwork() {}

    static void init() {
        CHANNEL = ChannelBuilder.named(JoadMod.id("main"))
            .networkProtocolVersion(2)
            .optional()
            .payloadChannel()
            .play()
                .serverbound()
                    .addMain(EquipPayload.TYPE, EquipPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
                        ServerPlayer sp = ctx.getSender();
                        if (sp != null) JoadNetwork.onEquip(sp.level().getServer(), sp, p);
                        ctx.setPacketHandled(true);
                    })
                    .addMain(ShopActionPayload.TYPE, ShopActionPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
                        ServerPlayer sp = ctx.getSender();
                        if (sp != null) JoadNetwork.onShopAction(sp, p);
                        ctx.setPacketHandled(true);
                    })
                    .addMain(com.joad.net.EmotePayload.TYPE, com.joad.net.EmotePayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
                        ServerPlayer sp = ctx.getSender();
                        if (sp != null) { var srv = sp.level().getServer(); if (srv != null) srv.execute(() -> JoadNetwork.onEmote(srv, sp, p)); }
                        ctx.setPacketHandled(true);
                    })
                .clientbound()
                    .addMain(SyncPayload.TYPE, SyncPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
                        ClientHooks.onSync(p);
                        ctx.setPacketHandled(true);
                    })
                    .addMain(CoinRewardPayload.TYPE, CoinRewardPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
                        ClientHooks.onCoinReward(p);
                        ctx.setPacketHandled(true);
                    })
                    .addMain(WalletPayload.TYPE, WalletPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
                        ClientHooks.onWallet(p);
                        ctx.setPacketHandled(true);
                    })
                    .addMain(CrateResultPayload.TYPE, CrateResultPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
                        ClientHooks.onCrateResult(p);
                        ctx.setPacketHandled(true);
                    })
                    .addMain(com.joad.net.EmoteSyncPayload.TYPE, com.joad.net.EmoteSyncPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
                        ClientHooks.onEmote(p);
                        ctx.setPacketHandled(true);
                    })
            .build();
    }

    static boolean hasMod(ServerPlayer p) {
        return CHANNEL != null && p.connection != null && CHANNEL.isRemotePresent(p.connection.getConnection());
    }

    static void sendToPlayer(ServerPlayer p, CustomPacketPayload m) {
        CHANNEL.send(m, PacketDistributor.PLAYER.with(p));
    }

    static boolean serverHasMod() {
        return CHANNEL != null && ClientHooks.serverHasMod(CHANNEL);
    }

    static void sendToServer(CustomPacketPayload m) {
        CHANNEL.send(m, PacketDistributor.SERVER.noArg());
    }

    /** Separado para que el servidor dedicado no cargue clases de cliente. */
    static final class ClientHooks {
        static void onSync(SyncPayload p) { com.joad.client.net.RemoteCosmetics.onSync(p); }
        static void onEmote(com.joad.net.EmoteSyncPayload p) {
            net.minecraft.client.Minecraft.getInstance().execute(() -> com.joad.client.emote.RemoteEmotes.onSync(p));
        }
        static void onCoinReward(CoinRewardPayload p) { com.joad.client.JoadClient.onCoinReward(p); }
        static void onWallet(WalletPayload p) { com.joad.client.economy.ServerWallet.onWallet(p); }
        static void onCrateResult(CrateResultPayload p) { com.joad.client.CrateScreen.onServerResult(p); }
        static boolean serverHasMod(Channel<?> ch) {
            var conn = net.minecraft.client.Minecraft.getInstance().getConnection();
            return conn != null && ch.isRemotePresent(conn.getConnection());
        }
    }
}
