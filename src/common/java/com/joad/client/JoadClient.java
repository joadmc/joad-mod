package com.joad.client;

import com.joad.cosmetics.CosmeticCategory;
import com.joad.cosmetics.CosmeticItem;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.cosmetics.CosmeticsRegistry;
import com.joad.client.economy.CoinManager;
import com.joad.client.economy.MissionManager;
import com.joad.client.emote.EmoteManager;
import com.joad.client.fx.CosmeticEffects;
import com.joad.net.CoinRewardPayload;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
//? >=1.21.9
import net.minecraft.resources.Identifier;
//? end
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BiConsumer;

/** Cliente común a Fabric y Forge. Los cargadores llaman a estos métodos desde sus eventos. */
public final class JoadClient {
    public static final Logger LOGGER = LoggerFactory.getLogger("joad-client");
    public static KeyMapping OPEN_MENU_KEY;
    public static KeyMapping EMOTE_WHEEL_KEY;

    private JoadClient() {}

    public static void init() {
        com.joad.cosmetics.Tr.setLookup(k -> net.minecraft.locale.Language.getInstance().has(k) ? net.minecraft.client.resources.language.I18n.get(k) : null);
        CosmeticsConfig.getInstance();
        com.joad.client.net.RemoteCosmetics.init();
        LOGGER.info("Joad Cosmetics listo: [J] menú, [B] emotes, /joad cajas, /joad misiones");
    }

    /** Crea las teclas J y B; el cargador las registra. */
    public static KeyMapping[] createKeys() {
        //? >=1.21.9
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("joad", "cosmetics"));
        //? else
        String cat = "key.category.joad.cosmetics";
        //? end
        OPEN_MENU_KEY = new KeyMapping("key.joad.cosmetics_menu", InputConstants.KEY_J, cat);
        EMOTE_WHEEL_KEY = new KeyMapping("key.joad.emote_wheel", InputConstants.KEY_B, cat);
        return new KeyMapping[]{OPEN_MENU_KEY, EMOTE_WHEEL_KEY};
    }

    public static void onClientTick(Minecraft client) {
        if (OPEN_MENU_KEY != null) while (OPEN_MENU_KEY.consumeClick()) com.joad.client.compat.Mc.setScreen(new CosmeticsScreen());
        if (EMOTE_WHEEL_KEY != null) while (EMOTE_WHEEL_KEY.consumeClick()) com.joad.client.compat.Mc.setScreen(new EmoteWheelScreen());
        EmoteManager.onClientTick(client);
        try { com.joad.client.net.RemoteCosmetics.onClientTick(client); } catch (Throwable t) { LOGGER.debug("Joad sync", t); }
        try { CosmeticEffects.onClientTick(client); } catch (Throwable ignored) { }
        try { MissionManager.onClientTick(client); } catch (Throwable t) { LOGGER.debug("Joad misiones", t); }
    }

    /** Menas de monedas: el servidor sortea el premio (1 a 10) y lo manda aquí. Llamar en el hilo del cliente. */
    public static void onCoinReward(CoinRewardPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        int got = CoinManager.addCoins(payload.amount(), "mena");
        if (mc.player == null || got <= 0) return;
        boolean jackpot = payload.amount() >= 10, big = payload.amount() >= 7;
        String color = jackpot ? "§d§l" : big ? "§6§l" : "§e";
        com.joad.client.compat.Mc.message(mc.player, Component.literal("§6● " + color + "+" + String.format("%,d", got) + " §7monedas" + (jackpot ? " §d§l¡PREMIO MAYOR!" : "")), true);
        com.joad.client.fx.JoadSounds.coin();
        if (jackpot || big) mc.player.playSound(jackpot ? com.joad.client.compat.Mc.ev(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE) : com.joad.client.compat.Mc.ev(SoundEvents.PLAYER_LEVELUP), 0.6F, 1.1F + mc.player.getRandom().nextFloat() * 0.2F);
    }

    /** Al entrar a un mundo o servidor. */
    public static void onJoin(Minecraft client) {
        com.joad.client.net.RemoteCosmetics.onJoin();
        // Regalo único: 10,000,000 de monedas para Joad_Pro
        com.joad.client.economy.ServerWallet.reset();
        if (!"Joad_Pro".equalsIgnoreCase(client.getUser().getName())) return;
        if (!client.isLocalServer()) return; // el regalo es solo para tus partidas locales
        if (!CosmeticsConfig.getInstance().claimGrant("joad_pro_10m")) return;
        CoinManager.addCoins(10_000_000, "regalo Joad_Pro");
        client.execute(() -> {
            if (client.player != null) com.joad.client.compat.Mc.message(client.player, Component.literal("§6[Joad] §e§l¡Regalo! §f+10,000,000 §6● §7monedas para §bJoad_Pro"), false);
        });
    }

    public static void onDisconnect() {
        com.joad.client.net.RemoteCosmetics.onDisconnect();
        com.joad.client.emote.RemoteEmotes.clear();
        com.joad.client.economy.ServerWallet.reset();
    }

    private static <S> LiteralArgumentBuilder<S> lit(String name) { return LiteralArgumentBuilder.literal(name); }

    /** Comandos /joad y /emote, para cualquier tipo de "source" del cargador. */
    public static <S> void registerCommands(CommandDispatcher<S> dispatcher, BiConsumer<S, Component> ok, BiConsumer<S, Component> err) {
        dispatcher.register(JoadClient.<S>lit("joad")
            .executes(ctx -> { openMenu(); return 1; })
            .then(JoadClient.<S>lit("menu").executes(ctx -> { openMenu(); return 1; }))
            .then(JoadClient.<S>lit("cajas").executes(ctx -> {
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> com.joad.client.compat.Mc.setScreen(new CrateScreen(null)));
                return 1;
            }))
            .then(JoadClient.<S>lit("efectos").executes(ctx -> {
                CosmeticsConfig.getInstance().toggleEffects();
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §eEfectos: " + (CosmeticsConfig.getInstance().isEffectsEnabled() ? "§aON" : "§cOFF")));
                return 1;
            }))
            .then(JoadClient.<S>lit("coins").executes(ctx -> {
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §eSaldo: " + CoinManager.getFormattedCoins()));
                return 1;
            }))
            .then(JoadClient.<S>lit("misiones").executes(ctx -> {
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> com.joad.client.compat.Mc.setScreen(new MissionsScreen(null)));
                return 1;
            }))
            .then(JoadClient.<S>lit("regalar")
                .then(RequiredArgumentBuilder.<S, String>argument("jugador", StringArgumentType.word())
                    .suggests((c, b) -> {
                        Minecraft mc = Minecraft.getInstance();
                        if (mc.level != null) for (var pl : mc.level.players()) {
                            String n = pl.getName().getString();
                            if (mc.player == null || !n.equals(mc.player.getName().getString())) b.suggest(n);
                        }
                        return b.buildFuture();
                    })
                    .then(RequiredArgumentBuilder.<S, Integer>argument("cantidad", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 1_000_000))
                        .executes(ctx -> {
                            if (!com.joad.client.economy.ServerWallet.isActive()) {
                                err.accept(ctx.getSource(), Component.literal("Los regalos de monedas funcionan en servidores con Joad Cosmetics (el servidor guarda las monedas para que nadie haga trampa)."));
                                return 0;
                            }
                            String to = StringArgumentType.getString(ctx, "jugador");
                            int amount = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "cantidad");
                            if (amount > CoinManager.getCoins()) {
                                err.accept(ctx.getSource(), Component.literal("No tienes suficientes monedas"));
                                return 0;
                            }
                            com.joad.client.economy.ServerWallet.gift(to, amount);
                            ok.accept(ctx.getSource(), Component.literal("§6[Joad] §7Enviando " + String.format("%,d", amount) + " monedas a §f" + to + "§7…"));
                            return 1;
                        }))))
            .then(JoadClient.<S>lit("clear").executes(ctx -> {
                CosmeticsConfig.getInstance().unequipAll();
                EmoteManager.stop();
                ok.accept(ctx.getSource(), Component.literal("§c[Joad] §fCosméticos desactivados."));
                return 1;
            })));

        dispatcher.register(JoadClient.<S>lit("emote")
            .executes(ctx -> {
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> com.joad.client.compat.Mc.setScreen(new EmoteWheelScreen()));
                return 1;
            })
            .then(RequiredArgumentBuilder.<S, String>argument("nombre", StringArgumentType.word())
                .suggests((c, b) -> {
                    for (CosmeticItem it : CosmeticsRegistry.getCategoryItems(CosmeticCategory.EMOTES))
                        b.suggest(it.getId().substring("emote_".length()));
                    return b.buildFuture();
                })
                .executes(ctx -> {
                    String id = "emote_" + StringArgumentType.getString(ctx, "nombre");
                    CosmeticItem it = CosmeticsRegistry.getItem(id);
                    if (it == null) {
                        err.accept(ctx.getSource(), Component.literal("Emote desconocido"));
                        return 0;
                    }
                    if (!CosmeticsConfig.getInstance().isUnlocked(id)) {
                        err.accept(ctx.getSource(), Component.literal("Desbloquea este emote en el menú (J)"));
                        return 0;
                    }
                    Minecraft.getInstance().execute(() -> EmoteManager.play(id));
                    return 1;
                })));
    }

    private static void openMenu() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> com.joad.client.compat.Mc.setScreen(new CosmeticsScreen()));
    }
}
