package com.joad.client.economy;

import com.joad.client.cosmetics.CosmeticsConfig;

/** Monedas del mod: se ganan con misiones y no tienen límite de saldo. */
public class CoinManager {
    /** Lo máximo que puede dar una sola misión. */
    public static final int MAX_MISSION_REWARD = com.joad.economy.Missions.MAX_MISSION_REWARD;

    public static long getCoins() {
        if (ServerWallet.isActive()) return ServerWallet.getCoins();
        return CosmeticsConfig.getInstance().getCoins();
    }

    public static String getFormattedCoins() {
        return "§6● §e§l" + String.format("%,d", getCoins()) + " §7" + com.joad.cosmetics.Tr.of("gui.joad.coins_word", "monedas");
    }

    /** Suma monedas. Devuelve cuántas se sumaron. */
    public static int addCoins(int amount, String reason) {
        if (amount <= 0) return 0;
        if (ServerWallet.isActive()) return amount; // el servidor ya lo sumó; aquí solo se muestra
        CosmeticsConfig config = CosmeticsConfig.getInstance();
        long before = config.getCoins();
        long after = before > Long.MAX_VALUE - amount ? Long.MAX_VALUE : before + amount;
        if (after != before) config.setCoins(after);
        int got = (int) (after - before);
        com.joad.client.cloud.CloudSync.earn(got, reason);
        return got;
    }

    public static boolean spendCoins(int amount) { return spendCoins(amount, "other"); }

    /** what: "item:&lt;id&gt;" para una compra, "crate:&lt;tipo&gt;" para una caja (así la nube sabe qué fue). */
    public static boolean spendCoins(int amount, String what) {
        if (amount <= 0) return true;
        if (ServerWallet.isActive()) return false; // en servidores se compra con ServerWallet
        CosmeticsConfig config = CosmeticsConfig.getInstance();
        if (config.getCoins() >= amount) {
            config.setCoins(config.getCoins() - amount);
            com.joad.client.cloud.CloudSync.spend(amount, what);
            return true;
        }
        return false;
    }
}
