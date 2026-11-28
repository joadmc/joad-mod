package com.joad.client;

import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.client.economy.CoinManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JoadClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("joad-client");
    public static KeyMapping OPEN_MENU_KEY;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Inicializando Joad Cosmetics Client v1.3.0 (Essentials Edition)...");

        // Cargar configuracion y monedas
        CosmeticsConfig.getInstance();

        // Registrar tecla (Default: J)
        OPEN_MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.joad.cosmetics_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_J,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("joad", "cosmetics"))
        ));

        // Tick del cliente para tecla y render de cosméticos/monedas
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_MENU_KEY.consumeClick()) {
                client.setScreen(new CosmeticsScreen());
            }

            AuraManager.onClientTick(client);
        });

        // Registrar comandos (/joad, /joad menu, /joad clear, /joad coins, /joad infinite, /aura)
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("joad")
                .executes(context -> {
                    Minecraft client = Minecraft.getInstance();
                    client.execute(() -> client.setScreen(new CosmeticsScreen()));
                    return 1;
                })
                .then(ClientCommandManager.literal("menu").executes(context -> {
                    Minecraft client = Minecraft.getInstance();
                    client.execute(() -> client.setScreen(new CosmeticsScreen()));
                    return 1;
                }))
                .then(ClientCommandManager.literal("coins").executes(context -> {
                    String formatted = CoinManager.getFormattedCoins();
                    String daily = CoinManager.canClaimDailyReward() ? "§a¡Disponible ahora!" : ("§7En " + CoinManager.getDailyCooldownFormatted());
                    context.getSource().sendFeedback(Component.literal("§6§l[Joad] §eSaldo: " + formatted + " §7| Regalo diario: " + daily));
                    return 1;
                }))
                .then(ClientCommandManager.literal("infinite").executes(context -> {
                    CoinManager.toggleInfinite();
                    boolean inf = CoinManager.isInfinite();
                    context.getSource().sendFeedback(Component.literal("§6§l[Joad] §eModo Monedas Infinitas: " + (inf ? "§a§lACTIVADO (Todo es gratis)" : "§cDESACTIVADO")));
                    return 1;
                }))
                .then(ClientCommandManager.literal("clear").executes(context -> {
                    CosmeticsConfig.getInstance().unequipAll();
                    AuraManager.setActiveAura(AuraType.NONE);
                    AuraManager.setActiveTrail(TrailType.NONE);
                    context.getSource().sendFeedback(Component.literal("§c[Joad] §fTodos los cosméticos desactivados."));
                    return 1;
                }))
            );

            dispatcher.register(ClientCommandManager.literal("aura")
                .executes(context -> {
                    Minecraft client = Minecraft.getInstance();
                    client.execute(() -> client.setScreen(new CosmeticsScreen()));
                    return 1;
                })
            );
        });

        LOGGER.info("Joad Cosmetics listo: pulsa [J] o escribe /joad");
    }
}
