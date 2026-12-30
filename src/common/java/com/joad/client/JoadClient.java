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
        // Language directo (no I18n.get): I18n.get formatea sin argumentos y rompe los textos con %s.
        com.joad.cosmetics.Tr.setLookup(k -> net.minecraft.locale.Language.getInstance().has(k) ? net.minecraft.locale.Language.getInstance().getOrDefault(k) : null);
        CosmeticsConfig.getInstance();
        com.joad.client.net.RemoteCosmetics.init();
        LOGGER.info("Joad Cosmetics listo: [J] menú, [B] emotes, /joad cajas|crates, /joad misiones|quests");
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
        try { com.joad.client.cloud.CloudSync.onClientTick(client); } catch (Throwable t) { LOGGER.debug("Joad nube", t); }
    }

    /** Menas de monedas: el servidor sortea el premio (1 a 10) y lo manda aquí. Llamar en el hilo del cliente. */
    public static void onCoinReward(CoinRewardPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        int got = CoinManager.addCoins(payload.amount(), "mena");
        if (mc.player == null || got <= 0) return;
        boolean jackpot = payload.amount() >= 10, big = payload.amount() >= 7;
        String color = jackpot ? "§d§l" : big ? "§6§l" : "§e";
        com.joad.client.compat.Mc.message(mc.player, Component.literal("§6● " + color + "+" + String.format("%,d", got) + " §7" + com.joad.cosmetics.Tr.of("gui.joad.coins_word", "monedas") + (jackpot ? " §d§l" + com.joad.cosmetics.Tr.of("gui.joad.jackpot", "¡PREMIO MAYOR!") : "")), true);
        com.joad.client.fx.JoadSounds.coin();
        if (jackpot || big) mc.player.playSound(jackpot ? com.joad.client.compat.Mc.ev(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE) : com.joad.client.compat.Mc.ev(SoundEvents.PLAYER_LEVELUP), 0.6F, 1.1F + mc.player.getRandom().nextFloat() * 0.2F);
    }

    /** Regalos únicos de monedas por nick (sin distinguir mayúsculas). Para añadir uno: new Gift("nick", monedas, "clave_unica"). */
    private record Gift(String nick, int coins, String key) {}
    private static final java.util.List<Gift> GIFTS = java.util.List.of(
        new Gift("Joad_Pro", 10_000_000, "joad_pro_10m"), // la clave original: no se vuelve a entregar a quien ya lo tuvo
        new Gift("xd6767", 6_000_000, "gift_xd6767_6m"),
        new Gift("david", 6_000_000, "gift_david_6m")
    );

    /** Al entrar a un mundo o servidor. */
    public static void onJoin(Minecraft client) {
        com.joad.client.net.RemoteCosmetics.onJoin();
        com.joad.client.economy.ServerWallet.reset();
        // Regalos únicos de monedas: solo en partidas locales (en servidores las monedas las controla el servidor)
        if (!client.isLocalServer()) return;
        String name = client.getUser().getName();
        for (Gift g : GIFTS) {
            if (!g.nick().equalsIgnoreCase(name)) continue;
            if (!CosmeticsConfig.getInstance().claimGrant(g.key())) continue;
            CoinManager.addCoins(g.coins(), "regalo " + g.nick());
            String amount = com.joad.cosmetics.Tr.n(g.coins());
            client.execute(() -> {
                if (client.player != null) com.joad.client.compat.Mc.message(client.player, Component.literal(com.joad.cosmetics.Tr.f("msg.joad.gift_received", "§6[Joad] §e§l¡Regalo! §f+%s §6● §7monedas para §b%s", amount, name)), false);
            });
        }
    }

    public static void onDisconnect() {
        com.joad.client.net.RemoteCosmetics.onDisconnect();
        com.joad.client.emote.RemoteEmotes.clear();
        com.joad.client.economy.ServerWallet.reset();
    }

    private static <S> LiteralArgumentBuilder<S> lit(String name) { return LiteralArgumentBuilder.literal(name); }

    /** Comandos /joad y /emote, para cualquier tipo de "source" del cargador. */
    // ------------------------------------------------------------ nube (v3.8.0, beta, apagada por defecto)
    private static Component cloudMsg(String text) { return Component.literal("§b☁ §f" + text); }

    private static <S> com.mojang.brigadier.builder.LiteralArgumentBuilder<S> cloudCmd(String name, String on, String off, BiConsumer<S, Component> ok) {
        return JoadClient.<S>lit(name)
            .executes(ctx -> { ok.accept(ctx.getSource(), cloudMsg(com.joad.client.cloud.CloudSync.statusLine())); return 1; })
            .then(JoadClient.<S>lit(on).executes(ctx -> {
                com.joad.client.cloud.CloudSync.setEnabled(true);
                ok.accept(ctx.getSource(), cloudMsg(com.joad.cosmetics.Tr.of("msg.joad.cloud_on", "Nube encendida (beta). Si eres premium se vincula sola; si no, usa §e/joad vincular§f.")));
                return 1;
            }))
            .then(JoadClient.<S>lit(off).executes(ctx -> {
                com.joad.client.cloud.CloudSync.setEnabled(false);
                ok.accept(ctx.getSource(), cloudMsg(com.joad.cosmetics.Tr.of("msg.joad.cloud_off", "Nube apagada. Se juega solo en local (la cuenta sigue vinculada en este dispositivo).")));
                return 1;
            }));
    }

    private static <S> com.mojang.brigadier.builder.LiteralArgumentBuilder<S> linkCmd(String name, String yes, String no, BiConsumer<S, Component> ok, BiConsumer<S, Component> err) {
        return JoadClient.<S>lit(name)
            .executes(ctx -> {
                com.joad.client.cloud.CloudState st = com.joad.client.cloud.CloudSync.state();
                if (!st.enabled) { err.accept(ctx.getSource(), cloudMsg(com.joad.cosmetics.Tr.of("msg.joad.cloud_need_on", "Primero enciende la nube con §e/joad nube activar§f."))); return 0; }
                if (st.linked()) { ok.accept(ctx.getSource(), cloudMsg(com.joad.client.cloud.CloudSync.statusLine())); return 1; }
                if (!com.joad.client.cloud.CloudSync.startLink()) { err.accept(ctx.getSource(), cloudMsg(com.joad.cosmetics.Tr.of("msg.joad.cloud_busy", "Espera un momento y vuelve a probar."))); return 0; }
                ok.accept(ctx.getSource(), cloudMsg(com.joad.cosmetics.Tr.of("msg.joad.cloud_asking", "Pidiendo un código…")));
                return 1;
            })
            .then(JoadClient.<S>lit(yes).executes(ctx -> confirmCmd(ctx.getSource(), true, err)))
            .then(JoadClient.<S>lit(no).executes(ctx -> confirmCmd(ctx.getSource(), false, err)));
    }

    private static <S> int confirmCmd(S src, boolean accept, BiConsumer<S, Component> err) {
        if (!com.joad.client.cloud.CloudSync.waitingConfirm()) {
            err.accept(src, cloudMsg(com.joad.cosmetics.Tr.of("msg.joad.cloud_nothing", "No hay ninguna vinculación esperando. Escribe el código en la web primero.")));
            return 0;
        }
        com.joad.client.cloud.CloudSync.confirm(accept);
        return 1;
    }

    private static <S> void signOut(S src, BiConsumer<S, Component> ok) {
        com.joad.client.cloud.CloudSync.signOutDevice();
        ok.accept(src, cloudMsg(com.joad.cosmetics.Tr.f("msg.joad.cloud_signed_out", "Sesión cerrada en este dispositivo. Tus datos siguen en tu cuenta. Para cambiar o quitar el jugador de la cuenta entra en %s (pide tu login y tarda 24 h).", com.joad.client.cloud.CloudSync.linkPage().replace("/vincular", "/mis-dispositivos"))));
    }

    private static <S> void syncCmd(S src, BiConsumer<S, Component> ok, BiConsumer<S, Component> err) {
        if (com.joad.client.economy.ServerWallet.isActive()) { err.accept(src, cloudMsg(com.joad.cosmetics.Tr.of("msg.joad.cloud_server", "En este servidor manda el servidor: la nube espera a que salgas."))); return; }
        if (com.joad.client.cloud.CloudSync.syncNow()) ok.accept(src, cloudMsg(com.joad.cosmetics.Tr.of("msg.joad.cloud_syncing", "Sincronizando…")));
        else err.accept(src, cloudMsg(com.joad.client.cloud.CloudSync.statusLine()));
    }

    public static <S> void registerCommands(CommandDispatcher<S> dispatcher, BiConsumer<S, Component> ok, BiConsumer<S, Component> err) {
        dispatcher.register(JoadClient.<S>lit("joad")
            .executes(ctx -> { openMenu(); return 1; })
            .then(JoadClient.<S>lit("menu").executes(ctx -> { openMenu(); return 1; }))
            .then(JoadClient.<S>lit("cajas").executes(ctx -> {
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> com.joad.client.compat.Mc.setScreen(new CrateScreen(null)));
                return 1;
            }))
            .then(JoadClient.<S>lit("crates").executes(ctx -> {
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> com.joad.client.compat.Mc.setScreen(new CrateScreen(null)));
                return 1;
            }))
            .then(JoadClient.<S>lit("efectos").executes(ctx -> {
                CosmeticsConfig.getInstance().toggleEffects();
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §e" + com.joad.cosmetics.Tr.f("gui.joad.effects", "Efectos: %s", (CosmeticsConfig.getInstance().isEffectsEnabled() ? "§aON" : "§cOFF"))));
                return 1;
            }))
            .then(JoadClient.<S>lit("effects").executes(ctx -> {
                CosmeticsConfig.getInstance().toggleEffects();
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §e" + com.joad.cosmetics.Tr.f("gui.joad.effects", "Efectos: %s", (CosmeticsConfig.getInstance().isEffectsEnabled() ? "§aON" : "§cOFF"))));
                return 1;
            }))
            .then(JoadClient.<S>lit("otros").executes(ctx -> {
                CosmeticsConfig.getInstance().toggleShowOthers();
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §e" + com.joad.cosmetics.Tr.f("msg.joad.others_toggle", "Cosméticos de los demás: %s", (CosmeticsConfig.getInstance().isShowOthers() ? com.joad.cosmetics.Tr.of("gui.joad.on", "§aSÍ") : com.joad.cosmetics.Tr.of("gui.joad.off", "§cNO")))));
                return 1;
            }))
            .then(JoadClient.<S>lit("others").executes(ctx -> {
                CosmeticsConfig.getInstance().toggleShowOthers();
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §e" + com.joad.cosmetics.Tr.f("msg.joad.others_toggle", "Cosméticos de los demás: %s", (CosmeticsConfig.getInstance().isShowOthers() ? com.joad.cosmetics.Tr.of("gui.joad.on", "§aSÍ") : com.joad.cosmetics.Tr.of("gui.joad.off", "§cNO")))));
                return 1;
            }))
            .then(JoadClient.<S>lit("outfit")
                .executes(ctx -> {
                    java.util.List<String> names = CosmeticsConfig.getInstance().getOutfitNames();
                    ok.accept(ctx.getSource(), Component.literal(names.isEmpty()
                        ? com.joad.cosmetics.Tr.of("msg.joad.no_outfits_hint", "§6[Joad] §7No tienes conjuntos. Usa §e/joad outfit guardar <nombre>")
                        : com.joad.cosmetics.Tr.f("msg.joad.outfit_list", "§6[Joad] §eConjuntos (%s/%s): §f%s", names.size(), CosmeticsConfig.MAX_OUTFITS, String.join(", ", names))));
                    return 1;
                })
                .then(JoadClient.<S>lit("menu").executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> com.joad.client.compat.Mc.setScreen(new OutfitsScreen(null)));
                    return 1;
                }))
                .then(JoadClient.<S>lit("siguiente").executes(ctx -> {
                    String n = CosmeticsConfig.getInstance().nextOutfit();
                    if (n == null) {
                        err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.no_outfits", "No tienes conjuntos. Guarda uno con /joad outfit guardar <nombre>")));
                        return 0;
                    }
                    ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_now", "§6[Joad] §aConjunto: §f%s", n)));
                    return 1;
                }))
                .then(JoadClient.<S>lit("next").executes(ctx -> {
                    String n = CosmeticsConfig.getInstance().nextOutfit();
                    if (n == null) {
                        err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.no_outfits", "No tienes conjuntos. Guarda uno con /joad outfit guardar <nombre>")));
                        return 0;
                    }
                    ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_now", "§6[Joad] §aConjunto: §f%s", n)));
                    return 1;
                }))
                .then(JoadClient.<S>lit("guardar").then(RequiredArgumentBuilder.<S, String>argument("nombre", StringArgumentType.word())
                    .executes(ctx -> {
                        String name = StringArgumentType.getString(ctx, "nombre");
                        if (!CosmeticsConfig.getInstance().saveOutfit(name)) {
                            err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_max", "Máximo %s conjuntos. Borra uno con /joad outfit borrar <nombre>", CosmeticsConfig.MAX_OUTFITS)));
                            return 0;
                        }
                        ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_saved", "§6[Joad] §aConjunto guardado: §f%s", name)));
                        return 1;
                    })))
                .then(JoadClient.<S>lit("save").then(RequiredArgumentBuilder.<S, String>argument("nombre", StringArgumentType.word())
                    .executes(ctx -> {
                        String name = StringArgumentType.getString(ctx, "nombre");
                        if (!CosmeticsConfig.getInstance().saveOutfit(name)) {
                            err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_max", "Máximo %s conjuntos. Borra uno con /joad outfit borrar <nombre>", CosmeticsConfig.MAX_OUTFITS)));
                            return 0;
                        }
                        ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_saved", "§6[Joad] §aConjunto guardado: §f%s", name)));
                        return 1;
                    })))
                .then(JoadClient.<S>lit("poner").then(RequiredArgumentBuilder.<S, String>argument("nombre", StringArgumentType.word())
                    .suggests((c, b) -> {
                        for (String n : CosmeticsConfig.getInstance().getOutfitNames()) b.suggest(n);
                        return b.buildFuture();
                    })
                    .executes(ctx -> {
                        String name = StringArgumentType.getString(ctx, "nombre");
                        int skipped = CosmeticsConfig.getInstance().applyOutfit(name);
                        if (skipped < 0) {
                            err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_missing", "No existe el conjunto %s", name)));
                            return 0;
                        }
                        ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_worn", "§6[Joad] §aTe pusiste el conjunto §f%s", name) + (skipped > 0 ? com.joad.cosmetics.Tr.f("msg.joad.outfit_skipped", " §7(%s sin desbloquear)", skipped) : "")));
                        return 1;
                    })))
                .then(JoadClient.<S>lit("wear").then(RequiredArgumentBuilder.<S, String>argument("nombre", StringArgumentType.word())
                    .suggests((c, b) -> {
                        for (String n : CosmeticsConfig.getInstance().getOutfitNames()) b.suggest(n);
                        return b.buildFuture();
                    })
                    .executes(ctx -> {
                        String name = StringArgumentType.getString(ctx, "nombre");
                        int skipped = CosmeticsConfig.getInstance().applyOutfit(name);
                        if (skipped < 0) {
                            err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_missing", "No existe el conjunto %s", name)));
                            return 0;
                        }
                        ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_worn", "§6[Joad] §aTe pusiste el conjunto §f%s", name) + (skipped > 0 ? com.joad.cosmetics.Tr.f("msg.joad.outfit_skipped", " §7(%s sin desbloquear)", skipped) : "")));
                        return 1;
                    })))
                .then(JoadClient.<S>lit("borrar").then(RequiredArgumentBuilder.<S, String>argument("nombre", StringArgumentType.word())
                    .suggests((c, b) -> {
                        for (String n : CosmeticsConfig.getInstance().getOutfitNames()) b.suggest(n);
                        return b.buildFuture();
                    })
                    .executes(ctx -> {
                        String name = StringArgumentType.getString(ctx, "nombre");
                        if (!CosmeticsConfig.getInstance().deleteOutfit(name)) {
                            err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_missing", "No existe el conjunto %s", name)));
                            return 0;
                        }
                        ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_deleted", "§6[Joad] §eConjunto borrado: §f%s", name)));
                        return 1;
                    })))
                .then(JoadClient.<S>lit("delete").then(RequiredArgumentBuilder.<S, String>argument("nombre", StringArgumentType.word())
                    .suggests((c, b) -> {
                        for (String n : CosmeticsConfig.getInstance().getOutfitNames()) b.suggest(n);
                        return b.buildFuture();
                    })
                    .executes(ctx -> {
                        String name = StringArgumentType.getString(ctx, "nombre");
                        if (!CosmeticsConfig.getInstance().deleteOutfit(name)) {
                            err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_missing", "No existe el conjunto %s", name)));
                            return 0;
                        }
                        ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.outfit_deleted", "§6[Joad] §eConjunto borrado: §f%s", name)));
                        return 1;
                    }))))
            .then(JoadClient.<S>lit("armadura").executes(ctx -> {
                CosmeticsConfig.getInstance().toggleArmorHidesCosmetics();
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §e" + com.joad.cosmetics.Tr.f("msg.joad.armor_toggle", "La armadura tapa los cosméticos: %s", (CosmeticsConfig.getInstance().isArmorHidesCosmetics() ? com.joad.cosmetics.Tr.of("gui.joad.on", "§aSÍ") : com.joad.cosmetics.Tr.of("gui.joad.off", "§cNO")))));
                return 1;
            }))
            .then(JoadClient.<S>lit("armor").executes(ctx -> {
                CosmeticsConfig.getInstance().toggleArmorHidesCosmetics();
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §e" + com.joad.cosmetics.Tr.f("msg.joad.armor_toggle", "La armadura tapa los cosméticos: %s", (CosmeticsConfig.getInstance().isArmorHidesCosmetics() ? com.joad.cosmetics.Tr.of("gui.joad.on", "§aSÍ") : com.joad.cosmetics.Tr.of("gui.joad.off", "§cNO")))));
                return 1;
            }))
            .then(JoadClient.<S>lit("codigo").then(RequiredArgumentBuilder.<S, String>argument("codigo", StringArgumentType.word())
                .executes(ctx -> {
                    String code = StringArgumentType.getString(ctx, "codigo");
                    switch (com.joad.client.economy.CommunityCodes.redeem(code)) {
                        case OK -> {
                            com.joad.cosmetics.CosmeticItem it = com.joad.cosmetics.CosmeticsRegistry.getItem(com.joad.client.economy.CommunityCodes.itemFor(code));
                            ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.code_ok", "§6[Joad] §a¡Código canjeado! §fTienes §d❖ %s", (it == null ? com.joad.cosmetics.Tr.of("msg.joad.a_cosmetic", "un cosmético") : it.getName()))));
                            return 1;
                        }
                        case ALREADY -> { err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.code_already", "Ya canjeaste ese código"))); return 0; }
                        case SERVER -> { err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.code_server", "Canjea los códigos en un mundo de un jugador (en servidores el servidor controla los cosméticos)"))); return 0; }
                        default -> { err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.code_invalid", "Ese código no existe"))); return 0; }
                    }
                })))
            .then(JoadClient.<S>lit("code").then(RequiredArgumentBuilder.<S, String>argument("codigo", StringArgumentType.word())
                .executes(ctx -> {
                    String code = StringArgumentType.getString(ctx, "codigo");
                    switch (com.joad.client.economy.CommunityCodes.redeem(code)) {
                        case OK -> {
                            com.joad.cosmetics.CosmeticItem it = com.joad.cosmetics.CosmeticsRegistry.getItem(com.joad.client.economy.CommunityCodes.itemFor(code));
                            ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.code_ok", "§6[Joad] §a¡Código canjeado! §fTienes §d❖ %s", (it == null ? com.joad.cosmetics.Tr.of("msg.joad.a_cosmetic", "un cosmético") : it.getName()))));
                            return 1;
                        }
                        case ALREADY -> { err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.code_already", "Ya canjeaste ese código"))); return 0; }
                        case SERVER -> { err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.code_server", "Canjea los códigos en un mundo de un jugador (en servidores el servidor controla los cosméticos)"))); return 0; }
                        default -> { err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.code_invalid", "Ese código no existe"))); return 0; }
                    }
                })))
            .then(JoadClient.<S>cloudCmd("nube", "activar", "desactivar", ok))
            .then(JoadClient.<S>cloudCmd("cloud", "on", "off", ok))
            .then(JoadClient.<S>linkCmd("vincular", "si", "no", ok, err))
            .then(JoadClient.<S>linkCmd("link", "yes", "no", ok, err))
            .then(JoadClient.<S>lit("desvincular").executes(ctx -> { signOut(ctx.getSource(), ok); return 1; }))
            .then(JoadClient.<S>lit("unlink").executes(ctx -> { signOut(ctx.getSource(), ok); return 1; }))
            .then(JoadClient.<S>lit("sincronizar").executes(ctx -> { syncCmd(ctx.getSource(), ok, err); return 1; }))
            .then(JoadClient.<S>lit("sync").executes(ctx -> { syncCmd(ctx.getSource(), ok, err); return 1; }))
            .then(JoadClient.<S>lit("coins").executes(ctx -> {
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §e" + com.joad.cosmetics.Tr.f("msg.joad.balance", "Saldo: %s", CoinManager.getFormattedCoins())));
                return 1;
            }))
            .then(JoadClient.<S>lit("misiones").executes(ctx -> {
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> com.joad.client.compat.Mc.setScreen(new MissionsScreen(null)));
                return 1;
            }))
            .then(JoadClient.<S>lit("quests").executes(ctx -> {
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
                                err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.gift_server_only", "Los regalos de monedas funcionan en servidores con Joad Cosmetics (el servidor guarda las monedas para que nadie haga trampa).")));
                                return 0;
                            }
                            String to = StringArgumentType.getString(ctx, "jugador");
                            int amount = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "cantidad");
                            if (amount > CoinManager.getCoins()) {
                                err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.not_enough_coins", "No tienes suficientes monedas")));
                                return 0;
                            }
                            com.joad.client.economy.ServerWallet.gift(to, amount);
                            ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.gift_sending", "§6[Joad] §7Enviando %s monedas a §f%s§7…", com.joad.cosmetics.Tr.n(amount), to)));
                            return 1;
                        }))))
            .then(JoadClient.<S>lit("gift")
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
                                err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.gift_server_only", "Los regalos de monedas funcionan en servidores con Joad Cosmetics (el servidor guarda las monedas para que nadie haga trampa).")));
                                return 0;
                            }
                            String to = StringArgumentType.getString(ctx, "jugador");
                            int amount = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "cantidad");
                            if (amount > CoinManager.getCoins()) {
                                err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.not_enough_coins", "No tienes suficientes monedas")));
                                return 0;
                            }
                            com.joad.client.economy.ServerWallet.gift(to, amount);
                            ok.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.f("msg.joad.gift_sending", "§6[Joad] §7Enviando %s monedas a §f%s§7…", com.joad.cosmetics.Tr.n(amount), to)));
                            return 1;
                        }))))
            .then(JoadClient.<S>lit("clear").executes(ctx -> {
                CosmeticsConfig.getInstance().unequipAll();
                EmoteManager.stop();
                ok.accept(ctx.getSource(), Component.literal("§c[Joad] §f" + com.joad.cosmetics.Tr.of("msg.joad.cleared", "Cosméticos desactivados.")));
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
                        err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.unknown_emote", "Emote desconocido")));
                        return 0;
                    }
                    if (!CosmeticsConfig.getInstance().isUnlocked(id)) {
                        err.accept(ctx.getSource(), Component.literal(com.joad.cosmetics.Tr.of("msg.joad.locked_emote", "Desbloquea este emote en el menú (J)")));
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
