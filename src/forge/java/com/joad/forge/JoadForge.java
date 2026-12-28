package com.joad.forge;

import com.joad.JoadMod;
import com.joad.Platform;
import com.joad.net.JoadNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import com.joad.economy.ServerEconomy;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
//? >=1.21.6
import net.minecraftforge.eventbus.api.bus.BusGroup;
//? else
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
//? end

@Mod(JoadMod.MOD_ID)
public final class JoadForge {
    public JoadForge(FMLJavaModLoadingContext context) {
        if (Platform.get() == null) Platform.set(new ForgePlatform());
        JoadMod.init();
        ForgeNetwork.init();

        //? >=1.21.6
        BusGroup modBus = context.getModBusGroup();
        RegisterEvent.getBus(modBus).addListener(JoadForge::onRegister);
        //? >=1.21.9
        BuildCreativeModeTabContentsEvent.BUS.addListener(JoadForge::onCreativeTabs);
        //? else
        BuildCreativeModeTabContentsEvent.getBus(modBus).addListener(JoadForge::onCreativeTabs);
        //? end
        BlockEvent.BreakEvent.BUS.addListener(JoadForge::onBreak);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(e -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onJoin(sp); });
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(e -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onLeave(sp.level().getServer(), sp); });
        ServerStartedEvent.BUS.addListener(e -> ServerEconomy.onServerStarted(e.getServer()));
        ServerStoppingEvent.BUS.addListener(e -> ServerEconomy.onServerStopping(e.getServer()));
        //? >=1.21.9
        TickEvent.ServerTickEvent.Post.BUS.addListener(e -> ServerEconomy.onServerTick(e.server()));
        //? else
        TickEvent.ServerTickEvent.Post.BUS.addListener(e -> ServerEconomy.onServerTick(e.getServer()));
        //? end
        AttackEntityEvent.BUS.addListener(e -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onAttack(sp, e.getTarget()); });
        //? else
        IEventBus modBus = context.getModEventBus();
        modBus.addListener(JoadForge::onRegister);
        modBus.addListener(JoadForge::onCreativeTabs);
        MinecraftForge.EVENT_BUS.addListener(JoadForge::onBreak);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onJoin(sp); });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onLeave(sp.level().getServer(), sp); });
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent e) -> ServerEconomy.onServerStarted(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> ServerEconomy.onServerStopping(e.getServer()));
        //? >=1.20.4
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent.Post e) -> ServerEconomy.onServerTick(e.getServer()));
        //? else
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> { if (e.phase == TickEvent.Phase.END) ServerEconomy.onServerTick(e.getServer()); });
        //? end
        MinecraftForge.EVENT_BUS.addListener((AttackEntityEvent e) -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onAttack(sp, e.getTarget()); });
        //? end

        if (FMLEnvironment.dist == Dist.CLIENT) JoadForgeClient.init(modBus);
        JoadNetwork.logReady();
    }

    private static void onRegister(RegisterEvent e) {
        e.register(ForgeRegistries.Keys.BLOCKS, h -> JoadMod.registerBlocks((name, b) -> h.register(JoadMod.id(name), b)));
        e.register(ForgeRegistries.Keys.ITEMS, h -> JoadMod.registerItems((name, i) -> h.register(JoadMod.id(name), i)));
        e.register(ForgeRegistries.Keys.SOUND_EVENTS, h -> JoadMod.registerSounds((name, s) -> h.register(JoadMod.id(name), s)));
        //? >=26.3
        e.register(net.minecraft.core.registries.Registries.FEATURE_TYPE, h -> JoadMod.registerFeatures((name, f) -> h.register(JoadMod.id(name), f)));
        //? else
        e.register(ForgeRegistries.Keys.FEATURES, h -> JoadMod.registerFeatures((name, f) -> h.register(JoadMod.id(name), f)));
        //? end
    }

    private static void onCreativeTabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.COMBAT) {
            e.accept(JoadMod.ALAS);
            e.accept(JoadMod.AURICULARES);
        } else if (e.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            e.accept(JoadMod.COIN_ORE_ITEM);
            e.accept(JoadMod.DEEPSLATE_COIN_ORE_ITEM);
        }
    }

    private static void onBreak(BlockEvent.BreakEvent e) {
        if (e.getPlayer() instanceof ServerPlayer sp && e.getLevel() instanceof Level level) {
            JoadMod.onBlockBroken(level, sp, e.getPos(), e.getState());
        }
    }
}
