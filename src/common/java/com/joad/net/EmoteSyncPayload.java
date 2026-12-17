package com.joad.net;

import com.joad.JoadMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

/** Servidor → clientes: un jugador empezó (o paró, texto vacío) un emote, para que todos lo vean. */
public record EmoteSyncPayload(UUID player, String emote) implements CustomPacketPayload {
    public static final Type<EmoteSyncPayload> TYPE = new Type<>(JoadMod.id("emote_sync"));
    public static final StreamCodec<ByteBuf, EmoteSyncPayload> CODEC = StreamCodec.composite(
        UUIDUtil.STREAM_CODEC, EmoteSyncPayload::player,
        ByteBufCodecs.stringUtf8(64), EmoteSyncPayload::emote,
        EmoteSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
