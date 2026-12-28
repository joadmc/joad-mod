package com.joad.forge;

import com.joad.client.JoadClient;
import com.joad.client.render.JoadCosmeticsLayer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
//? >=1.21.6
import net.minecraftforge.eventbus.api.bus.BusGroup;
//? else
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
//? end

/** Parte de cliente en Forge: teclas, ticks, comandos, capa 3D y conexión. */
final class JoadForgeClient {
    private JoadForgeClient() {}

    //? >=1.21.6
    static void init(BusGroup modBus) {
    //? else
    static void init(IEventBus modBus) {
    //? end
        JoadClient.init();
        //? >=1.21.6
        RegisterKeyMappingsEvent.getBus(modBus).addListener(JoadForgeClient::onKeys);
        EntityRenderersEvent.AddLayers.getBus(modBus).addListener(JoadForgeClient::onLayers);
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> JoadClient.onClientTick(Minecraft.getInstance()));
        RegisterClientCommandsEvent.BUS.addListener(JoadForgeClient::onCommands);
        ClientPlayerNetworkEvent.LoggingIn.BUS.addListener(e -> JoadClient.onJoin(Minecraft.getInstance()));
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(e -> JoadClient.onDisconnect());
        //? else
        modBus.addListener(JoadForgeClient::onKeys);
        modBus.addListener(JoadForgeClient::onLayers);
        //? >=1.20.4
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent.Post e) -> JoadClient.onClientTick(Minecraft.getInstance()));
        //? else
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> { if (e.phase == TickEvent.Phase.END) JoadClient.onClientTick(Minecraft.getInstance()); });
        //? end
        MinecraftForge.EVENT_BUS.addListener(JoadForgeClient::onCommands);
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> JoadClient.onJoin(Minecraft.getInstance()));
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> JoadClient.onDisconnect());
        //? end
    }

    private static void onKeys(RegisterKeyMappingsEvent e) {
        for (KeyMapping k : JoadClient.createKeys()) e.register(k);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void onLayers(EntityRenderersEvent.AddLayers e) {
        //? >=1.21.9
        for (var type : e.getModelTypes()) {
            if (e.getPlayerRenderer(type) instanceof AvatarRenderer r) r.addLayer(new JoadCosmeticsLayer(r));
        }
        //? elif >=1.20.1
        for (var skin : e.getSkins()) {
            if (e.getPlayerSkin(skin) instanceof AvatarRenderer r) r.addLayer(new JoadCosmeticsLayer(r));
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
