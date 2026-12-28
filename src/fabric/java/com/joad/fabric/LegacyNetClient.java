package com.joad.fabric;

//? <1.20.5
import com.joad.compat.net.CustomPacketPayload;
import com.joad.compat.net.StreamCodec;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.function.Consumer;

/** 1.20–1.20.4: receptores del cliente por canal con id. */
final class LegacyNetClient {
    private LegacyNetClient() {}

    static <T extends CustomPacketPayload> void receiver(CustomPacketPayload.Type<T> type, StreamCodec<ByteBuf, T> codec, Consumer<T> h) {
        LegacyNet.register(type, codec);
        ClientPlayNetworking.registerGlobalReceiver(type.id(), (client, handler, buf, sender) -> {
            T p = codec.decode(buf);
            client.execute(() -> h.accept(p));
        });
    }
}
//? end
