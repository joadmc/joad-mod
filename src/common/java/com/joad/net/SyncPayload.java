package com.joad.net;

import com.joad.JoadMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Servidor → clientes: cosméticos de un jugador. Mapa vacío = el jugador se fue o se quitó todo. */
public record SyncPayload(UUID player, Map<String, String> equipped) implements CustomPacketPayload {
    public static final Type<SyncPayload> TYPE = new Type<>(JoadMod.id("sync"));
    public static final StreamCodec<ByteBuf, SyncPayload> CODEC = StreamCodec.composite(
        UUIDUtil.STREAM_CODEC, SyncPayload::player,
        ByteBufCodecs.map(HashMap::new, ByteBufCodecs.stringUtf8(32), ByteBufCodecs.stringUtf8(64), JoadNetwork.MAX_ENTRIES),
        SyncPayload::equipped,
        SyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
