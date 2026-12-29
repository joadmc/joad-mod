package com.joad.forge;

//? >=1.20.5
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
//? else
import com.joad.JoadMod;
import com.joad.net.CoinRewardPayload;
import com.joad.net.CrateResultPayload;
import com.joad.net.EmotePayload;
import com.joad.net.EmoteSyncPayload;
import com.joad.net.EquipPayload;
import com.joad.net.JoadNetwork;
import com.joad.net.ShopActionPayload;
import com.joad.net.SyncPayload;
import com.joad.net.WalletPayload;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;

/** 1.20–1.20.4: canal "joad:main" con SimpleChannel. Es opcional: los jugadores sin el mod pueden entrar igual. */
final class ForgeNetwork {
    //? >=1.20.2
    private static net.minecraftforge.network.SimpleChannel CHANNEL;
    //? else
    private static net.minecraftforge.network.simple.SimpleChannel CHANNEL;
    //? end
    private static int nextId = 0;

    interface Handler<T> { void handle(T payload, ServerPlayer sender); }

    private ForgeNetwork() {}

    private static <T extends CustomPacketPayload> void add(Class<T> cls, StreamCodec<ByteBuf, T> codec, NetworkDirection dir, Handler<T> h) {
        CHANNEL.messageBuilder(cls, nextId++, dir)
            .encoder((m, buf) -> codec.encode(buf, m))
            .decoder(buf -> codec.decode(buf))
            //? >=1.20.2
            .consumerMainThread((m, ctx) -> { h.handle(m, ctx.getSender()); ctx.setPacketHandled(true); })
            //? elif >=1.19
            .consumerMainThread((m, ctx) -> { h.handle(m, ctx.get().getSender()); ctx.get().setPacketHandled(true); })
            //? else
            .consumer((m, ctx) -> { var c = ctx.get(); c.enqueueWork(() -> h.handle(m, c.getSender())); c.setPacketHandled(true); })
            //? end
            .add();
    }

    static void init() {
        //? >=1.20.2
        CHANNEL = net.minecraftforge.network.ChannelBuilder.named(JoadMod.id("main")).networkProtocolVersion(2).optional().simpleChannel();
        //? else
        CHANNEL = net.minecraftforge.network.NetworkRegistry.newSimpleChannel(JoadMod.id("main"), () -> "2",
            net.minecraftforge.network.NetworkRegistry.acceptMissingOr("2"), net.minecraftforge.network.NetworkRegistry.acceptMissingOr("2"));
        //? end
        NetworkDirection toServer = NetworkDirection.PLAY_TO_SERVER, toClient = NetworkDirection.PLAY_TO_CLIENT;
        add(EquipPayload.class, EquipPayload.CODEC, toServer, (p, sp) -> { if (sp != null) JoadNetwork.onEquip(sp.level().getServer(), sp, p); });
        add(ShopActionPayload.class, ShopActionPayload.CODEC, toServer, (p, sp) -> { if (sp != null) JoadNetwork.onShopAction(sp, p); });
        add(EmotePayload.class, EmotePayload.CODEC, toServer, (p, sp) -> { if (sp != null) JoadNetwork.onEmote(sp.level().getServer(), sp, p); });
        add(SyncPayload.class, SyncPayload.CODEC, toClient, (p, sp) -> ClientHooks.onSync(p));
        add(CoinRewardPayload.class, CoinRewardPayload.CODEC, toClient, (p, sp) -> ClientHooks.onCoinReward(p));
        add(WalletPayload.class, WalletPayload.CODEC, toClient, (p, sp) -> ClientHooks.onWallet(p));
        add(CrateResultPayload.class, CrateResultPayload.CODEC, toClient, (p, sp) -> ClientHooks.onCrateResult(p));
        add(EmoteSyncPayload.class, EmoteSyncPayload.CODEC, toClient, (p, sp) -> ClientHooks.onEmote(p));
    }

    static boolean hasMod(ServerPlayer p) {
        if (CHANNEL == null || p.connection == null) return false;
        //? >=1.20.2
        return CHANNEL.isRemotePresent(p.connection.getConnection());
        //? else
        return CHANNEL.isRemotePresent(p.connection.connection);
        //? end
    }

    static void sendToPlayer(ServerPlayer p, CustomPacketPayload m) {
        //? >=1.20.2
        CHANNEL.send(m, PacketDistributor.PLAYER.with(p));
        //? else
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), m);
        //? end
    }

    static boolean serverHasMod() {
        return CHANNEL != null && ClientHooks.serverHasMod();
    }

    static void sendToServer(CustomPacketPayload m) {
        //? >=1.20.2
        CHANNEL.send(m, PacketDistributor.SERVER.noArg());
        //? else
        CHANNEL.sendToServer(m);
        //? end
    }

    /** Separado para que el servidor dedicado no cargue clases de cliente. */
    static final class ClientHooks {
        static void onSync(SyncPayload p) { com.joad.client.net.RemoteCosmetics.onSync(p); }
        static void onEmote(EmoteSyncPayload p) { com.joad.client.emote.RemoteEmotes.onSync(p); }
        static void onCoinReward(CoinRewardPayload p) { com.joad.client.JoadClient.onCoinReward(p); }
        static void onWallet(WalletPayload p) { com.joad.client.economy.ServerWallet.onWallet(p); }
        static void onCrateResult(CrateResultPayload p) { com.joad.client.CrateScreen.onServerResult(p); }
        static boolean serverHasMod() {
            var conn = net.minecraft.client.Minecraft.getInstance().getConnection();
            return conn != null && CHANNEL.isRemotePresent(conn.getConnection());
        }
    }
}
//? end
