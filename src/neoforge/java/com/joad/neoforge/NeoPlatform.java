package com.joad.neoforge;

import com.joad.Platform;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

final class NeoPlatform implements Platform {
    @Override public Path configDir() { return FMLPaths.CONFIGDIR.get(); }
    @Override public boolean hasMod(ServerPlayer p) { return NeoNetwork.hasMod(p); }
    @Override public void sendToPlayer(ServerPlayer p, CustomPacketPayload m) { NeoNetwork.sendToPlayer(p, m); }
    @Override public boolean canReceive(ServerPlayer p, CustomPacketPayload.Type<?> t) { return NeoNetwork.canReceive(p, t); }
    @Override public boolean serverHasMod() { return NeoNetwork.serverHasMod(); }
    @Override public void sendToServer(CustomPacketPayload m) { NeoNetwork.sendToServer(m); }
    @Override public boolean serverAccepts(CustomPacketPayload.Type<?> t) { return NeoNetwork.serverAccepts(t); }
}
