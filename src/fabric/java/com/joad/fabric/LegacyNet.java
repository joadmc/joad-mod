package com.joad.fabric;

//? <1.20.5
import com.joad.compat.net.CustomPacketPayload;
import com.joad.compat.net.StreamCodec;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;

/** 1.20–1.20.4: los paquetes de Joad viajan por canales con id (API vieja de Fabric), con el mismo formato que en 1.20.5+. */
final class LegacyNet {
    private static final Map<ResourceLocation, StreamCodec<ByteBuf, ?>> CODECS = new HashMap<>();

    interface ServerHandler<T> { void handle(MinecraftServer server, ServerPlayer player, T payload); }

    private LegacyNet() {}

    static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, StreamCodec<ByteBuf, T> codec) {
        CODECS.put(type.id(), codec);
    }

    @SuppressWarnings("unchecked")
    static FriendlyByteBuf encode(CustomPacketPayload m) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        ((StreamCodec<ByteBuf, CustomPacketPayload>) CODECS.get(m.type().id())).encode(buf, m);
        return buf;
    }

    static <T extends CustomPacketPayload> void serverReceiver(CustomPacketPayload.Type<T> type, StreamCodec<ByteBuf, T> codec,
                                                                ServerHandler<T> h) {
        register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type.id(), (server, player, handler, buf, sender) -> {
            T p = codec.decode(buf);
            server.execute(() -> h.handle(server, player, p));
        });
    }
}
//? end
