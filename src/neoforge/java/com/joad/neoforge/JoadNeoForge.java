package com.joad.neoforge;

import com.joad.JoadMod;
import com.joad.Platform;
import com.joad.economy.ServerEconomy;
import com.joad.net.JoadNetwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
//? >=26.1
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
//? else
import net.neoforged.neoforge.event.level.BlockEvent;
//? end
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(JoadMod.MOD_ID)
public final class JoadNeoForge {
    public JoadNeoForge(IEventBus modBus, Dist dist) {
        if (Platform.get() == null) Platform.set(new NeoPlatform());
        JoadMod.init();

        modBus.addListener(JoadNeoForge::onRegister);
        modBus.addListener(JoadNeoForge::onCreativeTabs);
        modBus.addListener(NeoNetwork::register);
        NeoForge.EVENT_BUS.addListener(JoadNeoForge::onBreak);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onJoin(sp); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onLeave(sp.level().getServer(), sp); });
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> ServerEconomy.onServerStarted(e.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> ServerEconomy.onServerStopping(e.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> ServerEconomy.onServerTick(e.getServer()));
        NeoForge.EVENT_BUS.addListener((AttackEntityEvent e) -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onAttack(sp, e.getTarget()); });

        if (dist == Dist.CLIENT) JoadNeoForgeClient.init(modBus);
        JoadNetwork.logReady();
    }

    private static void onRegister(RegisterEvent e) {
        e.register(Registries.BLOCK, h -> JoadMod.registerBlocks((name, b) -> h.register(JoadMod.id(name), b)));
        e.register(Registries.ITEM, h -> JoadMod.registerItems((name, i) -> h.register(JoadMod.id(name), i)));
        e.register(Registries.SOUND_EVENT, h -> JoadMod.registerSounds((name, s) -> h.register(JoadMod.id(name), s)));
        //? >=26.3
        e.register(Registries.FEATURE_TYPE, h -> JoadMod.registerFeatures((name, f) -> h.register(JoadMod.id(name), f)));
        //? else
        e.register(Registries.FEATURE, h -> JoadMod.registerFeatures((name, f) -> h.register(JoadMod.id(name), f)));
        //? end
    }

    private static void onCreativeTabs(BuildCreativeModeTabContentsEvent e) {
        var tab = e.getTabKey();
        if (tab == CreativeModeTabs.COMBAT) {
            e.accept(JoadMod.ALAS);
            e.accept(JoadMod.AURICULARES);
        } else if (tab == CreativeModeTabs.NATURAL_BLOCKS) {
            e.accept(JoadMod.COIN_ORE_ITEM);
            e.accept(JoadMod.DEEPSLATE_COIN_ORE_ITEM);
        }
    }

    //? >=26.1
    private static void onBreak(BreakBlockEvent e) {
    //? else
    private static void onBreak(BlockEvent.BreakEvent e) {
    //? end
        if (e.getPlayer() instanceof ServerPlayer sp && e.getLevel() instanceof Level level) {
            JoadMod.onBlockBroken(level, sp, e.getPos(), e.getState());
        }
    }
}
