package com.joad;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

/** Lo que cambia entre Fabric y Forge. Cada cargador pone su implementación en {@link #INSTANCE} al arrancar. */
public interface Platform {
    Path configDir();

    /** ¿El cliente de este jugador tiene Joad? */
    boolean hasMod(ServerPlayer player);
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);
    /** ¿El cliente de este jugador entiende este paquete? (versiones viejas del mod no conocen los nuevos) */
    default boolean canReceive(ServerPlayer player, CustomPacketPayload.Type<?> type) { return hasMod(player); }

    /** Cliente: ¿el servidor tiene Joad? */
    boolean serverHasMod();
    void sendToServer(CustomPacketPayload payload);
    /** Cliente: ¿el servidor entiende este paquete? */
    default boolean serverAccepts(CustomPacketPayload.Type<?> type) { return serverHasMod(); }

    Platform[] HOLDER = new Platform[1];

    static Platform get() { return HOLDER[0]; }
    static void set(Platform p) { HOLDER[0] = p; }
}
