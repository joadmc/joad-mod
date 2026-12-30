package com.joad.net;

import com.joad.JoadMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Cliente → servidor: el jugador quiere comprar un cosmético, abrir una caja o reclamar una misión.
 * El servidor decide si se puede y responde con {@link WalletPayload} (y {@link CrateResultPayload} para cajas).
 */
public record ShopActionPayload(int action, String target) implements CustomPacketPayload {
    public static final int BUY = 0, OPEN_CRATE = 1, CLAIM_MISSION = 2, GIFT = 3; // GIFT: target = "<jugador> <cantidad>"

    public static final Type<ShopActionPayload> TYPE = new Type<>(JoadMod.id("shop_action"));
    public static final StreamCodec<ByteBuf, ShopActionPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ShopActionPayload::action,
        ByteBufCodecs.stringUtf8(64), ShopActionPayload::target,
        ShopActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
