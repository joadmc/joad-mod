package com.joad.compat.net;

//? <1.20.5
/** 1.20–1.20.4: copia mínima del CustomPacketPayload de 1.20.5+, para usar los mismos paquetes en todas las versiones. */
public interface CustomPacketPayload {
    Type<? extends CustomPacketPayload> type();

    record Type<T extends CustomPacketPayload>(net.minecraft.resources.ResourceLocation id) {}
}
//? end
