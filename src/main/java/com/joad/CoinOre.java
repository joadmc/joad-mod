package com.joad;

import net.minecraft.util.RandomSource;

/** Menas de monedas: cuántas monedas da cada mena al minarla (1 a 10,000, por probabilidades). */
public final class CoinOre {
    private CoinOre() {}

    /** {probabilidad en milésimas, mínimo, máximo}. Suma 1000. */
    public static final int[][] TIERS = {
        {550, 1, 100},          // 55%   1–100
        {250, 101, 500},        // 25%   101–500
        {120, 501, 2_000},      // 12%   501–2,000
        {60, 2_001, 6_000},     // 6%    2,001–6,000
        {18, 6_001, 9_999},     // 1.8%  6,001–9,999
        {2, 10_000, 10_000},    // 0.2%  ¡10,000! (premio mayor)
    };

    public static int roll(RandomSource rnd) {
        int x = rnd.nextInt(1000);
        for (int[] t : TIERS) {
            x -= t[0];
            if (x < 0) return t[1] + rnd.nextInt(t[2] - t[1] + 1);
        }
        return 1;
    }
}
