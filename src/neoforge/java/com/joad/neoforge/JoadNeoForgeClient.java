package com.joad.neoforge;

import com.joad.client.JoadClient;
import com.joad.client.render.JoadCosmeticsLayer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Parte de cliente en NeoForge: teclas, ticks, comandos, capa 3D y conexión. */
final class JoadNeoForgeClient {
    private JoadNeoForgeClient() {}

    static void init(IEventBus modBus) {
        JoadClient.init();
        modBus.addListener(JoadNeoForgeClient::onKeys);
        modBus.addListener(JoadNeoForgeClient::onLayers);
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> JoadClient.onClientTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(JoadNeoForgeClient::onCommands);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> JoadClient.onJoin(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> JoadClient.onDisconnect());
    }

    private static void onKeys(RegisterKeyMappingsEvent e) {
        for (KeyMapping k : JoadClient.createKeys()) e.register(k);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void onLayers(EntityRenderersEvent.AddLayers e) {
        //? >=1.21.9
        for (var type : e.getSkins()) {
            if (e.getPlayerRenderer(type) instanceof AvatarRenderer r) r.addLayer(new JoadCosmeticsLayer(r));
        }
        //? else
        for (var skin : e.getSkins()) {
            if (e.getSkin(skin) instanceof AvatarRenderer r) r.addLayer(new JoadCosmeticsLayer(r));
        }
        //? end
    }

    private static void onCommands(RegisterClientCommandsEvent e) {
        JoadClient.<CommandSourceStack>registerCommands(e.getDispatcher(),
            (src, msg) -> src.sendSuccess(() -> msg, false),
            CommandSourceStack::sendFailure);
    }
}
