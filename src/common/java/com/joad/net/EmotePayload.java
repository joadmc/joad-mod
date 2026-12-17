package com.joad.net;

import com.joad.JoadMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Cliente → servidor: "empecé este emote". Texto vacío = lo paré. */
public record EmotePayload(String emote) implements CustomPacketPayload {
    public static final Type<EmotePayload> TYPE = new Type<>(JoadMod.id("emote"));
    public static final StreamCodec<ByteBuf, EmotePayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.stringUtf8(64), EmotePayload::emote,
        EmotePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
