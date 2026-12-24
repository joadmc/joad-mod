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
            String amount = String.format("%,d", g.coins());
            client.execute(() -> {
                if (client.player != null) com.joad.client.compat.Mc.message(client.player, Component.literal("§6[Joad] §e§l¡Regalo! §f+" + amount + " §6● §7monedas para §b" + name), false);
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
            .then(JoadClient.<S>lit("otros").executes(ctx -> {
                CosmeticsConfig.getInstance().toggleShowOthers();
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §eCosméticos de los demás: " + (CosmeticsConfig.getInstance().isShowOthers() ? "§aON" : "§cOFF")));
                return 1;
            }))
            .then(JoadClient.<S>lit("outfit")
                .executes(ctx -> {
                    java.util.List<String> names = CosmeticsConfig.getInstance().getOutfitNames();
                    ok.accept(ctx.getSource(), Component.literal(names.isEmpty()
                        ? "§6[Joad] §7No tienes conjuntos. Usa §e/joad outfit guardar <nombre>"
                        : "§6[Joad] §eConjuntos (" + names.size() + "/" + CosmeticsConfig.MAX_OUTFITS + "): §f" + String.join(", ", names)));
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
                        err.accept(ctx.getSource(), Component.literal("No tienes conjuntos. Guarda uno con /joad outfit guardar <nombre>"));
                        return 0;
                    }
                    ok.accept(ctx.getSource(), Component.literal("§6[Joad] §aConjunto: §f" + n));
                    return 1;
                }))
                .then(JoadClient.<S>lit("guardar").then(RequiredArgumentBuilder.<S, String>argument("nombre", StringArgumentType.word())
                    .executes(ctx -> {
                        String name = StringArgumentType.getString(ctx, "nombre");
                        if (!CosmeticsConfig.getInstance().saveOutfit(name)) {
                            err.accept(ctx.getSource(), Component.literal("Máximo " + CosmeticsConfig.MAX_OUTFITS + " conjuntos. Borra uno con /joad outfit borrar <nombre>"));
                            return 0;
                        }
                        ok.accept(ctx.getSource(), Component.literal("§6[Joad] §aConjunto guardado: §f" + name));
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
                            err.accept(ctx.getSource(), Component.literal("No existe el conjunto " + name));
                            return 0;
                        }
                        ok.accept(ctx.getSource(), Component.literal("§6[Joad] §aTe pusiste el conjunto §f" + name + (skipped > 0 ? " §7(" + skipped + " sin desbloquear)" : "")));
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
                            err.accept(ctx.getSource(), Component.literal("No existe el conjunto " + name));
                            return 0;
                        }
                        ok.accept(ctx.getSource(), Component.literal("§6[Joad] §eConjunto borrado: §f" + name));
                        return 1;
                    }))))
            .then(JoadClient.<S>lit("armadura").executes(ctx -> {
                CosmeticsConfig.getInstance().toggleArmorHidesCosmetics();
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §eLa armadura tapa los cosméticos: " + (CosmeticsConfig.getInstance().isArmorHidesCosmetics() ? "§aON" : "§cOFF")));
                return 1;
            }))
            .then(JoadClient.<S>lit("codigo").then(RequiredArgumentBuilder.<S, String>argument("codigo", StringArgumentType.word())
                .executes(ctx -> {
                    String code = StringArgumentType.getString(ctx, "codigo");
                    switch (com.joad.client.economy.CommunityCodes.redeem(code)) {
                        case OK -> {
                            com.joad.cosmetics.CosmeticItem it = com.joad.cosmetics.CosmeticsRegistry.getItem(com.joad.client.economy.CommunityCodes.itemFor(code));
                            ok.accept(ctx.getSource(), Component.literal("§6[Joad] §a¡Código canjeado! §fTienes §d❖ " + (it == null ? "un cosmético" : it.getName())));
                            return 1;
                        }
                        case ALREADY -> { err.accept(ctx.getSource(), Component.literal("Ya canjeaste ese código")); return 0; }
                        case SERVER -> { err.accept(ctx.getSource(), Component.literal("Canjea los códigos en un mundo de un jugador (en servidores el servidor controla los cosméticos)")); return 0; }
                        default -> { err.accept(ctx.getSource(), Component.literal("Ese código no existe")); return 0; }
                    }
                })))
            .then(JoadClient.<S>lit("coins").executes(ctx -> {
                ok.accept(ctx.getSource(), Component.literal("§6[Joad] §eSaldo: " + CoinManager.getFormattedCoins()));
                return 1;
            }))
            .then(JoadClient.<S>lit("misiones").executes(ctx -> {
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> com.joad.client.compat.Mc.setScreen(new MissionsScreen(null)));
                return 1;
            }))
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
