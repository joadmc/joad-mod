package com.joad.net;

import com.joad.JoadMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Servidor → cliente: resultado de una caja sorteada en el servidor. itemId vacío = no se pudo abrir. */
public record CrateResultPayload(String crate, String itemId, boolean duplicate, int refund) implements CustomPacketPayload {
    public static final Type<CrateResultPayload> TYPE = new Type<>(JoadMod.id("crate_result"));
    public static final StreamCodec<ByteBuf, CrateResultPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.stringUtf8(64), CrateResultPayload::crate,
        ByteBufCodecs.stringUtf8(64), CrateResultPayload::itemId,
        ByteBufCodecs.BOOL, CrateResultPayload::duplicate,
        ByteBufCodecs.VAR_INT, CrateResultPayload::refund,
        CrateResultPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
