package com.joad.client.economy;

import com.joad.client.cosmetics.CosmeticsConfig;

/** Monedas del mod: se ganan con misiones y tienen un límite de 100,000. */
public class CoinManager {
    public static final int MAX_COINS = 100_000;

    public static int getCoins() {
        return CosmeticsConfig.getInstance().getCoins();
    }

    public static boolean isFull() {
        return getCoins() >= MAX_COINS;
    }

    public static String getFormattedCoins() {
        return "§6● §e§l" + String.format("%,d", getCoins()) + " §7/ " + String.format("%,d", MAX_COINS) + " monedas";
    }

    /** Suma monedas sin pasar del límite. Devuelve cuántas se sumaron de verdad. */
    public static int addCoins(int amount, String reason) {
        if (amount <= 0) return 0;
        CosmeticsConfig config = CosmeticsConfig.getInstance();
        int before = config.getCoins();
        int after = (int) Math.min((long) MAX_COINS, (long) before + amount);
        if (after != before) config.setCoins(after);
        return after - before;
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
