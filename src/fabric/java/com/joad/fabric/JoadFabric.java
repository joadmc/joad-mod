package com.joad.fabric;

import com.joad.JoadMod;
import com.joad.Platform;
import com.joad.net.CoinRewardPayload;
import com.joad.net.EquipPayload;
import com.joad.net.JoadNetwork;
import com.joad.net.SyncPayload;
import com.joad.net.ShopActionPayload;
import com.joad.net.WalletPayload;
import com.joad.net.CrateResultPayload;
import com.joad.economy.ServerEconomy;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
//? >=26.1
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
//? elif >=1.19.3
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
//? end
//? >=1.20.5
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//? end
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
//? >=1.19.3
import net.minecraft.world.item.CreativeModeTabs;
//? end
import net.minecraft.world.level.levelgen.GenerationStep;

import java.nio.file.Path;

public class JoadFabric implements ModInitializer {
    /** Lo de cliente lo completa JoadFabricClient. */
    static class FabricPlatform implements Platform {
        @Override public Path configDir() { return FabricLoader.getInstance().getConfigDir(); }
        //? >=1.20.5
        @Override public boolean hasMod(ServerPlayer p) { return ServerPlayNetworking.canSend(p, SyncPayload.TYPE); }
        @Override public void sendToPlayer(ServerPlayer p, CustomPacketPayload m) { ServerPlayNetworking.send(p, m); }
        @Override public boolean canReceive(ServerPlayer p, CustomPacketPayload.Type<?> t) { return ServerPlayNetworking.canSend(p, t); }
        //? else
        @Override public boolean hasMod(ServerPlayer p) { return ServerPlayNetworking.canSend(p, SyncPayload.TYPE.id()); }
        @Override public void sendToPlayer(ServerPlayer p, CustomPacketPayload m) { ServerPlayNetworking.send(p, m.type().id(), LegacyNet.encode(m)); }
        @Override public boolean canReceive(ServerPlayer p, CustomPacketPayload.Type<?> t) { return ServerPlayNetworking.canSend(p, t.id()); }
        //? end
        @Override public boolean serverHasMod() { return false; }
        @Override public void sendToServer(CustomPacketPayload m) { }
    }

    @Override
    public void onInitialize() {
        if (Platform.get() == null) Platform.set(new FabricPlatform());
        JoadMod.init();

        JoadMod.registerBlocks((name, b) -> Registry.register(BuiltInRegistries.BLOCK, JoadMod.id(name), b));
        JoadMod.registerItems((name, i) -> Registry.register(BuiltInRegistries.ITEM, JoadMod.id(name), i));
        JoadMod.registerSounds((name, e) -> Registry.register(BuiltInRegistries.SOUND_EVENT, JoadMod.id(name), e));
        //? >=26.3
        JoadMod.registerFeatures((name, f) -> Registry.register(BuiltInRegistries.FEATURE_TYPE, JoadMod.id(name), f));
        //? else
        JoadMod.registerFeatures((name, f) -> Registry.register(BuiltInRegistries.FEATURE, JoadMod.id(name), f));
        //? end

        //? >=1.19.3
        //? >=26.1
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
        //? else
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
        //? end
            entries.accept(JoadMod.ALAS);
            entries.accept(JoadMod.AURICULARES);
        });
        //? >=26.1
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> {
        //? else
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> {
        //? end
            entries.accept(JoadMod.COIN_ORE_ITEM);
            entries.accept(JoadMod.DEEPSLATE_COIN_ORE_ITEM);
        });

        //? end

        // Las menas de monedas solo aparecen pegadas a diamantes y otras menas (después de generar las menas normales)
        //? >=1.18
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_DECORATION, JoadMod.COIN_ORE_PLACED);
        //? else
        var coinOre = net.minecraft.resources.ResourceKey.create(net.minecraft.core.Registry.CONFIGURED_FEATURE_REGISTRY, JoadMod.id("coin_ore"));
        net.minecraft.core.Registry.register(net.minecraft.data.BuiltinRegistries.CONFIGURED_FEATURE, coinOre.location(),
            com.joad.LegacyOreGen.<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>>feature());
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_DECORATION, coinOre);
        //? end

        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayer sp) JoadMod.onBlockBroken(level, sp, pos, state);
        });

        //? >=1.20.5
        PayloadTypeRegistry.playC2S().register(EquipPayload.TYPE, EquipPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncPayload.TYPE, SyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CoinRewardPayload.TYPE, CoinRewardPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ShopActionPayload.TYPE, ShopActionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(WalletPayload.TYPE, WalletPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CrateResultPayload.TYPE, CrateResultPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(com.joad.net.EmotePayload.TYPE, com.joad.net.EmotePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(com.joad.net.EmoteSyncPayload.TYPE, com.joad.net.EmoteSyncPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(com.joad.net.EmotePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            //? >=1.21.2
            var server = context.server();
            //? else
            var server = player.server;
            //? end
            server.execute(() -> JoadNetwork.onEmote(server, player, payload));
        });
        ServerPlayNetworking.registerGlobalReceiver(ShopActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            //? >=1.21.2
            var server = context.server();
            //? else
            var server = player.server;
            //? end
            server.execute(() -> JoadNetwork.onShopAction(player, payload));
        });
        ServerPlayNetworking.registerGlobalReceiver(EquipPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            //? >=1.21.2
            var server = context.server();
            //? else
            var server = player.server;
            //? end
            server.execute(() -> JoadNetwork.onEquip(server, player, payload));
        });
        //? else
        LegacyNet.register(SyncPayload.TYPE, SyncPayload.CODEC);
        LegacyNet.register(CoinRewardPayload.TYPE, CoinRewardPayload.CODEC);
        LegacyNet.register(WalletPayload.TYPE, WalletPayload.CODEC);
        LegacyNet.register(CrateResultPayload.TYPE, CrateResultPayload.CODEC);
        LegacyNet.register(com.joad.net.EmoteSyncPayload.TYPE, com.joad.net.EmoteSyncPayload.CODEC);
        LegacyNet.serverReceiver(com.joad.net.EmotePayload.TYPE, com.joad.net.EmotePayload.CODEC, JoadNetwork::onEmote);
        LegacyNet.serverReceiver(ShopActionPayload.TYPE, ShopActionPayload.CODEC, (server, player, p) -> JoadNetwork.onShopAction(player, p));
        LegacyNet.serverReceiver(EquipPayload.TYPE, EquipPayload.CODEC, JoadNetwork::onEquip);
        //? end
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> JoadNetwork.onJoin(handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> JoadNetwork.onLeave(server, handler.getPlayer()));
        ServerLifecycleEvents.SERVER_STARTED.register(ServerEconomy::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(ServerEconomy::onServerStopping);
        ServerTickEvents.END_SERVER_TICK.register(ServerEconomy::onServerTick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ServerPlayer sp) JoadNetwork.onAttack(sp, entity);
            return InteractionResult.PASS;
        });
        JoadNetwork.logReady();
    }
}
