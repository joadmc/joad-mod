package com.joad.client.economy;

import com.joad.client.cosmetics.CosmeticsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class CoinManager {
    public static final int DAILY_REWARD_AMOUNT = 500;
    public static final long DAILY_COOLDOWN_MS = 24 * 60 * 60 * 1000L;
    public static final int PLAYTIME_INTERVAL_TICKS = 20 * 60 * 5; // Cada 5 minutos (6000 ticks)
    public static final int PLAYTIME_REWARD_AMOUNT = 50; // Aumentado a 50

    private static int playtimeTickCounter = 0;

    public static boolean isInfinite() {
        return CosmeticsConfig.getInstance().isInfiniteCoins();
    }

    public static void toggleInfinite() {
        CosmeticsConfig.getInstance().toggleInfiniteCoins();
    }

    public static int getCoins() {
        return CosmeticsConfig.getInstance().getCoins();
    }

    public static String getFormattedCoins() {
        if (isInfinite()) {
            return "§d⚡ §6🪙 §e§l∞ INFINITAS §d⚡";
        }
        return "§6🪙 §e§l" + String.format("%,d", getCoins()) + " §7Monedas";
    }

    public static void addCoins(int amount, String reason) {
        if (amount <= 0) return;
        CosmeticsConfig config = CosmeticsConfig.getInstance();
        config.setCoins(config.getCoins() + amount);
    }

    public static boolean spendCoins(int amount) {
        if (isInfinite()) return true;
        if (amount <= 0) return true;
        CosmeticsConfig config = CosmeticsConfig.getInstance();
        if (config.getCoins() >= amount) {
            config.setCoins(config.getCoins() - amount);
            return true;
        }
        return false;
    }

    public static boolean canClaimDailyReward() {
        if (isInfinite()) return true;
        long last = CosmeticsConfig.getInstance().getLastDailyRewardTimestamp();
        return System.currentTimeMillis() - last >= DAILY_COOLDOWN_MS;
    }

    public static long getDailyCooldownRemainingMs() {
        if (isInfinite()) return 0L;
        long last = CosmeticsConfig.getInstance().getLastDailyRewardTimestamp();
        long elapsed = System.currentTimeMillis() - last;
        long remaining = DAILY_COOLDOWN_MS - elapsed;
        return Math.max(0L, remaining);
    }

    public static String getDailyCooldownFormatted() {
        if (isInfinite()) return "¡Siempre Activo!";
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
                    Component.literal("§6§l[Joad] §e+" + PLAYTIME_REWARD_AMOUNT + " Monedas Gratis §7por tiempo jugado (" + getFormattedCoins() + ")"),
                    true
                );
            }
        }
    }
}
