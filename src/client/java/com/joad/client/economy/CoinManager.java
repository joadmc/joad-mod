package com.joad.client.economy;

import com.joad.client.cosmetics.CosmeticsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class CoinManager {
    public static final int DAILY_REWARD_AMOUNT = 500;
    public static final long DAILY_COOLDOWN_MS = 24 * 60 * 60 * 1000L;
    public static final int PLAYTIME_INTERVAL_TICKS = 20 * 60 * 5; // Cada 5 minutos (6000 ticks)
    public static final int PLAYTIME_REWARD_AMOUNT = 25;

    private static int playtimeTickCounter = 0;

    public static int getCoins() {
        return CosmeticsConfig.getInstance().getCoins();
    }

    public static void addCoins(int amount, String reason) {
        if (amount <= 0) return;
        CosmeticsConfig config = CosmeticsConfig.getInstance();
        config.setCoins(config.getCoins() + amount);
        config.save();
    }

    public static boolean spendCoins(int amount) {
        if (amount <= 0) return true;
        CosmeticsConfig config = CosmeticsConfig.getInstance();
        if (config.getCoins() >= amount) {
            config.setCoins(config.getCoins() - amount);
            config.save();
            return true;
        }
        return false;
    }

    public static boolean canClaimDailyReward() {
        long last = CosmeticsConfig.getInstance().getLastDailyRewardTimestamp();
        return System.currentTimeMillis() - last >= DAILY_COOLDOWN_MS;
    }

    public static long getDailyCooldownRemainingMs() {
        long last = CosmeticsConfig.getInstance().getLastDailyRewardTimestamp();
        long elapsed = System.currentTimeMillis() - last;
        long remaining = DAILY_COOLDOWN_MS - elapsed;
        return Math.max(0L, remaining);
    }

    public static String getDailyCooldownFormatted() {
        long ms = getDailyCooldownRemainingMs();
        if (ms <= 0) return "¡Disponible!";
        long hours = ms / (1000 * 60 * 60);
        long minutes = (ms / (1000 * 60)) % 60;
        return hours + "h " + minutes + "m";
    }

    public static boolean claimDailyReward() {
        if (!canClaimDailyReward()) return false;
        CosmeticsConfig config = CosmeticsConfig.getInstance();
        config.setLastDailyRewardTimestamp(System.currentTimeMillis());
        config.setCoins(config.getCoins() + DAILY_REWARD_AMOUNT);
        config.save();
        return true;
    }

    public static void onClientTick(Minecraft client) {
        if (client.player == null || client.level == null || client.isPaused()) {
            return;
        }

        playtimeTickCounter++;
        if (playtimeTickCounter >= PLAYTIME_INTERVAL_TICKS) {
            playtimeTickCounter = 0;
            addCoins(PLAYTIME_REWARD_AMOUNT, "playtime");
            if (client.player != null) {
                client.player.displayClientMessage(
                    Component.literal("§6§l[Joad] §e+25 Monedas Gratis §7por tiempo de juego (Saldo: " + getCoins() + ")"),
                    true
                );
            }
        }
    }
}
