package com.joad.forge;

import com.joad.JoadMod;
import com.joad.Platform;
import com.joad.net.JoadNetwork;
import net.minecraft.server.level.ServerPlayer;
//? >=1.19.3
import net.minecraft.world.item.CreativeModeTabs;
//? end
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import com.joad.economy.ServerEconomy;
//? >=1.20
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
//? elif >=1.19.3
import net.minecraftforge.event.CreativeModeTabEvent;
//? end
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
//? >=1.19
import net.minecraftforge.event.level.BlockEvent;
//? else
import net.minecraftforge.event.world.BlockEvent;
//? end
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.ForgeRegistries;
//? >=1.19
import net.minecraftforge.registries.RegisterEvent;
//? else
import net.minecraftforge.event.RegistryEvent;
//? end
//? >=1.21.6
import net.minecraftforge.eventbus.api.bus.BusGroup;
//? else
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
//? end

@Mod(JoadMod.MOD_ID)
public final class JoadForge {
    //? >=1.20
    public JoadForge(FMLJavaModLoadingContext context) {
    //? else
    public JoadForge() {
        FMLJavaModLoadingContext context = FMLJavaModLoadingContext.get();
    //? end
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
        //? >=1.19
        modBus.addListener(JoadForge::onRegister);
        //? else
        modBus.addGenericListener(net.minecraft.world.level.block.Block.class, (RegistryEvent.Register<net.minecraft.world.level.block.Block> e) ->
            JoadMod.registerBlocks((name, b) -> e.getRegistry().register(b.setRegistryName(JoadMod.id(name)))));
        modBus.addGenericListener(net.minecraft.world.item.Item.class, (RegistryEvent.Register<net.minecraft.world.item.Item> e) ->
            JoadMod.registerItems((name, i) -> e.getRegistry().register(i.setRegistryName(JoadMod.id(name)))));
        modBus.addGenericListener(net.minecraft.sounds.SoundEvent.class, (RegistryEvent.Register<net.minecraft.sounds.SoundEvent> e) ->
            JoadMod.registerSounds((name, s) -> e.getRegistry().register(s.setRegistryName(JoadMod.id(name)))));
        modBus.addGenericListener(net.minecraft.world.level.levelgen.feature.Feature.class, (RegistryEvent.Register<net.minecraft.world.level.levelgen.feature.Feature<?>> e) ->
            JoadMod.registerFeatures((name, f) -> e.getRegistry().register(f.setRegistryName(JoadMod.id(name)))));
        //? end
        //? >=1.19.3
        modBus.addListener(JoadForge::onCreativeTabs);
        //? end
        MinecraftForge.EVENT_BUS.addListener(JoadForge::onBreak);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onJoin(sp); });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onLeave(sp.level().getServer(), sp); });
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent e) -> ServerEconomy.onServerStarted(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> ServerEconomy.onServerStopping(e.getServer()));
        //? >=1.20.4
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent.Post e) -> ServerEconomy.onServerTick(e.getServer()));
        //? else
        //? >=1.19
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> { if (e.phase == TickEvent.Phase.END) ServerEconomy.onServerTick(e.getServer()); });
        //? else
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> { if (e.phase == TickEvent.Phase.END) ServerEconomy.onServerTick(net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer()); });
        //? end
        //? end
        MinecraftForge.EVENT_BUS.addListener((AttackEntityEvent e) -> { if (e.getEntity() instanceof ServerPlayer sp) JoadNetwork.onAttack(sp, e.getTarget()); });
        //? <1.19
        // Antes de 1.19 no hay biome_modifier: la mena se añade al cargar cada bioma
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.world.BiomeLoadingEvent e) -> {
            var c = e.getCategory();
            if (c == net.minecraft.world.level.biome.Biome.BiomeCategory.NETHER || c == net.minecraft.world.level.biome.Biome.BiomeCategory.THEEND
                || c == net.minecraft.world.level.biome.Biome.BiomeCategory.NONE) return;
            e.getGeneration().addFeature(net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_DECORATION, com.joad.LegacyOreGen.feature());
        });
        //? end
        //? end

        if (FMLEnvironment.dist == Dist.CLIENT) JoadForgeClient.init(modBus);
        JoadNetwork.logReady();
    }

    //? >=1.19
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
    //? end

    //? >=1.20
    private static void onCreativeTabs(BuildCreativeModeTabContentsEvent e) {
        var tab = e.getTabKey();
    //? elif >=1.19.3
    private static void onCreativeTabs(CreativeModeTabEvent.BuildContents e) {
        var tab = e.getTab();
    //? end
    //? >=1.19.3
        if (tab == CreativeModeTabs.COMBAT) {
            e.accept(JoadMod.ALAS);
            e.accept(JoadMod.AURICULARES);
        } else if (tab == CreativeModeTabs.NATURAL_BLOCKS) {
            e.accept(JoadMod.COIN_ORE_ITEM);
            e.accept(JoadMod.DEEPSLATE_COIN_ORE_ITEM);
        }
    }
    //? end

    private static void onBreak(BlockEvent.BreakEvent e) {
        //? >=1.19
        if (e.getPlayer() instanceof ServerPlayer sp && e.getLevel() instanceof Level level) {
        //? else
        if (e.getPlayer() instanceof ServerPlayer sp && e.getWorld() instanceof Level level) {
        //? end
            JoadMod.onBlockBroken(level, sp, e.getPos(), e.getState());
        }
    }
}
