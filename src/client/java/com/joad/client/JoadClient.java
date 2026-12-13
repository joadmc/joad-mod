package com.joad.client;

import com.joad.cosmetics.CosmeticCategory;
import com.joad.cosmetics.CosmeticItem;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.cosmetics.CosmeticsRegistry;
import com.joad.client.economy.CoinManager;
import com.joad.client.economy.MissionManager;
import com.joad.client.emote.EmoteManager;
import com.joad.client.fx.CosmeticEffects;
import com.joad.client.render.JoadCosmeticsLayer;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.sounds.SoundEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JoadClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("joad-client");
    public static KeyMapping OPEN_MENU_KEY;
    public static KeyMapping EMOTE_WHEEL_KEY;

    @Override
    public void onInitializeClient() {
        com.joad.cosmetics.Tr.setLookup(k -> net.minecraft.client.resources.language.I18n.exists(k) ? net.minecraft.client.resources.language.I18n.get(k) : null);
        CosmeticsConfig.getInstance();
        com.joad.client.net.RemoteCosmetics.init();
        com.joad.client.economy.ServerWallet.init();
        ClientPlayNetworking.registerGlobalReceiver(com.joad.net.CrateResultPayload.TYPE, (payload, context) -> CrateScreen.onServerResult(payload));

        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("joad", "cosmetics"));
        OPEN_MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.joad.cosmetics_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, cat));
        EMOTE_WHEEL_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.joad.emote_wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, cat));

        // Capa 3D de cosméticos sobre el jugador
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer instanceof AvatarRenderer<?> avatar) {
                helper.register(new JoadCosmeticsLayer(avatar));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_MENU_KEY.consumeClick()) client.setScreen(new CosmeticsScreen());
            while (EMOTE_WHEEL_KEY.consumeClick()) client.setScreen(new EmoteWheelScreen());
            EmoteManager.onClientTick(client);
            try { com.joad.client.net.RemoteCosmetics.onClientTick(client); } catch (Throwable t) { LOGGER.debug("Joad sync", t); }
            try { CosmeticEffects.onClientTick(client); } catch (Throwable ignored) { }
            try { MissionManager.onClientTick(client); } catch (Throwable t) { LOGGER.debug("Joad misiones", t); }
        });

        // Menas de monedas: el servidor sortea el premio (1 a 10) y lo manda aquí
        ClientPlayNetworking.registerGlobalReceiver(com.joad.net.CoinRewardPayload.TYPE, (payload, context) -> {
            Minecraft mc = context.client();
            int got = CoinManager.addCoins(payload.amount(), "mena");
            if (mc.player == null || got <= 0) return;
            boolean jackpot = payload.amount() >= 10, big = payload.amount() >= 7;
            String color = jackpot ? "§d§l" : big ? "§6§l" : "§e";
            mc.player.displayClientMessage(Component.literal("§6● " + color + "+" + String.format("%,d", got) + " §7monedas" + (jackpot ? " §d§l¡PREMIO MAYOR!" : "")), true);
            com.joad.client.fx.JoadSounds.coin();
            if (jackpot || big) mc.player.playSound(jackpot ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.PLAYER_LEVELUP, 0.6F, 1.1F + mc.player.getRandom().nextFloat() * 0.2F);
        });

        // Regalo único: 10,000,000 de monedas para Joad_Pro
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (!"Joad_Pro".equalsIgnoreCase(client.getUser().getName())) return;
            if (!client.isLocalServer()) return; // el regalo es solo para tus partidas locales
            if (!CosmeticsConfig.getInstance().claimGrant("joad_pro_10m")) return;
            CoinManager.addCoins(10_000_000, "regalo Joad_Pro");
            client.execute(() -> {
                if (client.player != null) client.player.displayClientMessage(Component.literal("§6[Joad] §e§l¡Regalo! §f+10,000,000 §6● §7monedas para §bJoad_Pro"), false);
            });
        });

        // Misiones: bloques rotos y criaturas golpeadas por el jugador local
        ClientPlayerBlockBreakEvents.AFTER.register((world, player, pos, state) -> MissionManager.onBlockBroken(state));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof LocalPlayer && entity instanceof LivingEntity le) MissionManager.onAttack(le);
            return InteractionResult.PASS;
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("joad")
                .executes(ctx -> { openMenu(); return 1; })
                .then(ClientCommandManager.literal("menu").executes(ctx -> { openMenu(); return 1; }))
                .then(ClientCommandManager.literal("cajas").executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> mc.setScreen(new CrateScreen(null)));
                    return 1;
                }))
                .then(ClientCommandManager.literal("efectos").executes(ctx -> {
                    CosmeticsConfig.getInstance().toggleEffects();
                    ctx.getSource().sendFeedback(Component.literal("§6[Joad] §eEfectos: " + (CosmeticsConfig.getInstance().isEffectsEnabled() ? "§aON" : "§cOFF")));
                    return 1;
                }))
                .then(ClientCommandManager.literal("coins").executes(ctx -> {
                    ctx.getSource().sendFeedback(Component.literal("§6[Joad] §eSaldo: " + CoinManager.getFormattedCoins()));
                    return 1;
                }))
                .then(ClientCommandManager.literal("misiones").executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> mc.setScreen(new MissionsScreen(null)));
                    return 1;
                }))
                .then(ClientCommandManager.literal("clear").executes(ctx -> {
                    CosmeticsConfig.getInstance().unequipAll();
                    EmoteManager.stop();
                    ctx.getSource().sendFeedback(Component.literal("§c[Joad] §fCosméticos desactivados."));
                    return 1;
                })));

            dispatcher.register(ClientCommandManager.literal("emote")
                .executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> mc.setScreen(new EmoteWheelScreen()));
                    return 1;
                })
                .then(ClientCommandManager.argument("nombre", StringArgumentType.word())
                    .suggests((c, b) -> {
                        for (CosmeticItem it : CosmeticsRegistry.getCategoryItems(CosmeticCategory.EMOTES))
                            b.suggest(it.getId().substring("emote_".length()));
                        return b.buildFuture();
                    })
                    .executes(ctx -> {
                        String id = "emote_" + StringArgumentType.getString(ctx, "nombre");
                        CosmeticItem it = CosmeticsRegistry.getItem(id);
                        if (it == null) {
                            ctx.getSource().sendError(Component.literal("Emote desconocido"));
                            return 0;
                        }
                        if (!CosmeticsConfig.getInstance().isUnlocked(id)) {
                            ctx.getSource().sendError(Component.literal("Desbloquea este emote en el menú (J)"));
                            return 0;
                        }
                        Minecraft.getInstance().execute(() -> EmoteManager.play(id));
                        return 1;
                    })));
        });

        LOGGER.info("Joad Cosmetics listo: [J] menú, [B] emotes, /joad cajas, /joad misiones");
    }

    private static void openMenu() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.setScreen(new CosmeticsScreen()));
    }
}
