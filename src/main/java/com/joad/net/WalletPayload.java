package com.joad.net;

import com.joad.JoadMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servidor → cliente: el saldo real del jugador en este servidor, los cosméticos que tiene,
 * el progreso de cada misión y cuántas veces la completó. El cliente solo lo muestra.
 */
public record WalletPayload(long coins, List<String> owned, Map<String, Long> progress, Map<String, Integer> completions,
                            String message) implements CustomPacketPayload {
    public static final int MAX_ITEMS = 4096;

    public static final Type<WalletPayload> TYPE = new Type<>(JoadMod.id("wallet"));
    public static final StreamCodec<ByteBuf, WalletPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_LONG, WalletPayload::coins,
        ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.stringUtf8(64), MAX_ITEMS), WalletPayload::owned,
        ByteBufCodecs.map(HashMap::new, ByteBufCodecs.stringUtf8(64), ByteBufCodecs.VAR_LONG, 512), WalletPayload::progress,
        ByteBufCodecs.map(HashMap::new, ByteBufCodecs.stringUtf8(64), ByteBufCodecs.VAR_INT, 512), WalletPayload::completions,
        ByteBufCodecs.stringUtf8(256), WalletPayload::message,
        WalletPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
