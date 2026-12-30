package com.joad.client.economy;

import com.joad.cosmetics.CosmeticItem;
import com.joad.cosmetics.CosmeticsRegistry;
import com.joad.net.ShopActionPayload;
import com.joad.net.WalletPayload;
import com.joad.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Saldo, cosméticos y misiones que manda el servidor cuando juegas en un servidor con Joad.
 * Mientras está activo, el cliente no cambia nada por su cuenta: pide y espera la respuesta.
 * En tu propia partida sigue mandando el archivo local de siempre.
 */
public final class ServerWallet {
    private ServerWallet() {}

    private static volatile boolean active;
    private static long coins;
    private static Set<String> owned = new HashSet<>();
    private static Map<String, Long> progress = new HashMap<>();
    private static Map<String, Integer> completions = new HashMap<>();

    /** Saldo nuevo del servidor. Llamar en el hilo del cliente. */
    public static void onWallet(WalletPayload p) {
        Minecraft mc = Minecraft.getInstance();
        coins = p.coins();
        owned = new HashSet<>(p.owned());
        progress = new HashMap<>(p.progress());
        completions = new HashMap<>(p.completions());
        active = true;
        if (!p.message().isEmpty() && mc.player != null) {
            String text = com.joad.cosmetics.Tr.unwire(p.message(), a -> {
                if (a.startsWith("@item:")) {
                    com.joad.cosmetics.CosmeticItem it = com.joad.cosmetics.CosmeticsRegistry.getItem(a.substring(6));
                    return it != null ? it.getName() : a.substring(6);
                }
                if (a.startsWith("@mission:")) {
                    com.joad.economy.Missions.Mission m = com.joad.economy.Missions.byId(a.substring(9));
                    return m != null ? m.title() : a.substring(9);
                }
                return null;
            });
            com.joad.client.compat.Mc.message(mc.player, Component.literal(text), true);
            if (text.startsWith("§a")) com.joad.client.fx.JoadSounds.unlock();
        }
    }

    public static void reset() {
        active = false;
        coins = 0;
        owned = new HashSet<>();
        progress = new HashMap<>();
        completions = new HashMap<>();
    }

    /** ¿Manda el servidor? (solo después de recibir el primer saldo de un servidor que no es tu propia partida). */
    public static boolean isActive() {
        if (!active) return false;
        Minecraft mc = Minecraft.getInstance();
        return mc.getConnection() != null && !mc.isLocalServer();
    }

    public static long getCoins() { return coins; }

    public static boolean owns(String id) {
        CosmeticItem it = CosmeticsRegistry.getItem(id);
        if (it != null && it.isFree()) return true;
        return owned.contains(id);
    }

    public static long getProgress(String missionId) { return progress.getOrDefault(missionId, 0L); }

    public static int getCompletions(String missionId) { return completions.getOrDefault(missionId, 0); }

    public static void buy(String itemId) { send(ShopActionPayload.BUY, itemId); }

    public static void openCrate(String crate) { send(ShopActionPayload.OPEN_CRATE, crate); }

    public static void claimMission(String missionId) { send(ShopActionPayload.CLAIM_MISSION, missionId); }

    public static void gift(String player, long amount) { send(ShopActionPayload.GIFT, player + " " + amount); }

    private static void send(int action, String target) {
        if (Platform.get().serverHasMod()) Platform.get().sendToServer(new ShopActionPayload(action, target));
    }
}
