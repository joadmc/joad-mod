package com.joad.client.economy;

import com.joad.client.cosmetics.CosmeticsConfig;

/** Monedas del mod: se ganan con misiones y no tienen límite de saldo. */
public class CoinManager {
    /** Lo máximo que puede dar una sola misión. */
    public static final int MAX_MISSION_REWARD = 100_000;

    public static long getCoins() {
        return CosmeticsConfig.getInstance().getCoins();
    }

    public static String getFormattedCoins() {
        return "§6● §e§l" + String.format("%,d", getCoins()) + " §7monedas";
    }

    /** Suma monedas. Devuelve cuántas se sumaron. */
    public static int addCoins(int amount, String reason) {
        if (amount <= 0) return 0;
        CosmeticsConfig config = CosmeticsConfig.getInstance();
        long before = config.getCoins();
        long after = before > Long.MAX_VALUE - amount ? Long.MAX_VALUE : before + amount;
        if (after != before) config.setCoins(after);
        return (int) (after - before);
    }

    public static boolean spendCoins(int amount) {
        if (amount <= 0) return true;
        CosmeticsConfig config = CosmeticsConfig.getInstance();
        if (config.getCoins() >= amount) {
            config.setCoins(config.getCoins() - amount);
            return true;
        }
        return false;
    }
}
