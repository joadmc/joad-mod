package com.joad.net;

import com.joad.JoadMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.HashMap;
import java.util.Map;

/** Cliente → servidor: "estos son mis cosméticos equipados" (categoría → id). */
public record EquipPayload(Map<String, String> equipped) implements CustomPacketPayload {
    public static final Type<EquipPayload> TYPE = new Type<>(JoadMod.id("equip"));
    public static final StreamCodec<ByteBuf, EquipPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.map(HashMap::new, ByteBufCodecs.stringUtf8(32), ByteBufCodecs.stringUtf8(64), JoadNetwork.MAX_ENTRIES),
        EquipPayload::equipped,
        EquipPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
