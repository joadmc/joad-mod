package com.joad.forge;

import com.joad.JoadMod;
import com.joad.net.CoinRewardPayload;
import com.joad.net.EquipPayload;
import com.joad.net.JoadNetwork;
import com.joad.net.SyncPayload;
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
            .networkProtocolVersion(1)
            .optional()
            .payloadChannel()
            .play()
                .serverbound()
                    .addMain(EquipPayload.TYPE, EquipPayload.CODEC.<RegistryFriendlyByteBuf>cast(), (p, ctx) -> {
                        ServerPlayer sp = ctx.getSender();
                        if (sp != null) JoadNetwork.onEquip(sp.level().getServer(), sp, p);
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
        static void onCoinReward(CoinRewardPayload p) { com.joad.client.JoadClient.onCoinReward(p); }
        static boolean serverHasMod(Channel<?> ch) {
            var conn = net.minecraft.client.Minecraft.getInstance().getConnection();
            return conn != null && ch.isRemotePresent(conn.getConnection());
        }
    }
}
