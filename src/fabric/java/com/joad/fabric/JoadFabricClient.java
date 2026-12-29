package com.joad.fabric;

import com.joad.Platform;
import com.joad.client.JoadClient;
import com.joad.client.net.RemoteCosmetics;
import com.joad.client.render.JoadCosmeticsLayer;
import com.joad.net.CoinRewardPayload;
import com.joad.net.EquipPayload;
import com.joad.net.SyncPayload;
import net.fabricmc.api.ClientModInitializer;
//? >=1.19
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
//? end
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? >=26.1
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//? else
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//? end
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//? >=26.1
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
//? else
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
//? end
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class JoadFabricClient implements ClientModInitializer {
    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void onInitializeClient() {
        Platform.set(new JoadFabric.FabricPlatform() {
            //? >=1.20.5
            @Override public boolean serverHasMod() { return ClientPlayNetworking.canSend(EquipPayload.TYPE); }
            @Override public void sendToServer(CustomPacketPayload m) { ClientPlayNetworking.send(m); }
            @Override public boolean serverAccepts(CustomPacketPayload.Type<?> t) { return ClientPlayNetworking.canSend(t); }
            //? else
            @Override public boolean serverHasMod() { return ClientPlayNetworking.canSend(EquipPayload.TYPE.id()); }
            @Override public void sendToServer(CustomPacketPayload m) { ClientPlayNetworking.send(m.type().id(), LegacyNet.encode(m)); }
            @Override public boolean serverAccepts(CustomPacketPayload.Type<?> t) { return ClientPlayNetworking.canSend(t.id()); }
            //? end
        });
        JoadClient.init();
        //? >=26.1
        for (KeyMapping k : JoadClient.createKeys()) KeyMappingHelper.registerKeyMapping(k);
        //? else
        for (KeyMapping k : JoadClient.createKeys()) KeyBindingHelper.registerKeyBinding(k);
        //? end

        //? >=1.20.5
        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE, (payload, context) ->
            context.client().execute(() -> RemoteCosmetics.onSync(payload)));
        ClientPlayNetworking.registerGlobalReceiver(com.joad.net.EmoteSyncPayload.TYPE, (payload, context) ->
            context.client().execute(() -> com.joad.client.emote.RemoteEmotes.onSync(payload)));
        ClientPlayNetworking.registerGlobalReceiver(CoinRewardPayload.TYPE, (payload, context) ->
            context.client().execute(() -> JoadClient.onCoinReward(payload)));
        ClientPlayNetworking.registerGlobalReceiver(com.joad.net.WalletPayload.TYPE, (payload, context) ->
            context.client().execute(() -> com.joad.client.economy.ServerWallet.onWallet(payload)));
        ClientPlayNetworking.registerGlobalReceiver(com.joad.net.CrateResultPayload.TYPE, (payload, context) ->
            context.client().execute(() -> com.joad.client.CrateScreen.onServerResult(payload)));
        //? else
        LegacyNetClient.receiver(SyncPayload.TYPE, SyncPayload.CODEC, RemoteCosmetics::onSync);
        LegacyNetClient.receiver(com.joad.net.EmoteSyncPayload.TYPE, com.joad.net.EmoteSyncPayload.CODEC, com.joad.client.emote.RemoteEmotes::onSync);
        LegacyNetClient.receiver(CoinRewardPayload.TYPE, CoinRewardPayload.CODEC, JoadClient::onCoinReward);
        LegacyNetClient.receiver(com.joad.net.WalletPayload.TYPE, com.joad.net.WalletPayload.CODEC, com.joad.client.economy.ServerWallet::onWallet);
        LegacyNetClient.receiver(com.joad.net.CrateResultPayload.TYPE, com.joad.net.CrateResultPayload.CODEC, com.joad.client.CrateScreen::onServerResult);
        //? end
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> JoadClient.onJoin(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> JoadClient.onDisconnect());

        // Capa 3D de cosméticos sobre el jugador
        //? >=26.1
        LivingEntityRenderLayerRegistrationCallback.EVENT.register(
        //? else
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
        //? end
(type, renderer, helper, ctx) -> {
            if (renderer instanceof AvatarRenderer avatar) helper.register(new JoadCosmeticsLayer(avatar));
        });

        ClientTickEvents.END_CLIENT_TICK.register(JoadClient::onClientTick);
        //? >=1.19
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            JoadClient.<FabricClientCommandSource>registerCommands(dispatcher,
                FabricClientCommandSource::sendFeedback, FabricClientCommandSource::sendError));
        //? else
        JoadClient.<FabricClientCommandSource>registerCommands(net.fabricmc.fabric.api.client.command.v1.ClientCommandManager.DISPATCHER,
            FabricClientCommandSource::sendFeedback, FabricClientCommandSource::sendError);
        //? end
    }
}
