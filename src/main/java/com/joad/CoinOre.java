package com.joad;

import net.minecraft.util.RandomSource;

/** Menas de monedas: cuántas monedas da cada mena al minarla (1 a 10, por probabilidades). */
public final class CoinOre {
    private CoinOre() {}

    /** {probabilidad en %, monedas}. Suma 100: las cantidades bajas salen más seguido. */
    public static final int[][] TIERS = {
        {20, 1}, {17, 2}, {15, 3}, {12, 4}, {10, 5},
        {8, 6}, {6, 7}, {5, 8}, {4, 9}, {3, 10},
    };

    public static int roll(RandomSource rnd) {
        int x = rnd.nextInt(100);
        for (int[] t : TIERS) {
            x -= t[0];
            if (x < 0) return t[1];
        }
        return 1;
    }
}
