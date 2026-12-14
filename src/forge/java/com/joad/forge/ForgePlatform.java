package com.joad.forge;

import com.joad.Platform;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;

final class ForgePlatform implements Platform {
    @Override public Path configDir() { return FMLPaths.CONFIGDIR.get(); }
    @Override public boolean hasMod(ServerPlayer p) { return ForgeNetwork.hasMod(p); }
    @Override public void sendToPlayer(ServerPlayer p, CustomPacketPayload m) { ForgeNetwork.sendToPlayer(p, m); }
    @Override public boolean serverHasMod() { return ForgeNetwork.serverHasMod(); }
    @Override public void sendToServer(CustomPacketPayload m) { ForgeNetwork.sendToServer(m); }
}
