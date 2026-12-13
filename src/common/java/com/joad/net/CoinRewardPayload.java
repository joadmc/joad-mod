package com.joad.net;

import com.joad.JoadMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Servidor → cliente: "minaste una mena de monedas, te tocan estas monedas". */
public record CoinRewardPayload(int amount) implements CustomPacketPayload {
    public static final Type<CoinRewardPayload> TYPE = new Type<>(JoadMod.id("coin_reward"));
    public static final StreamCodec<ByteBuf, CoinRewardPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, CoinRewardPayload::amount,
        CoinRewardPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
