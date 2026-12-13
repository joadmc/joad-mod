package com.joad;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Las menas de monedas solo aparecen pegadas a otras menas: diamante (más seguido),
 * esmeralda, oro, hierro, cobre, carbón, lapislázuli y redstone.
 */
public class CoinOreFeature extends Feature<NoneFeatureConfiguration> {
    private static final int RADIUS = 3;

    public CoinOreFeature(Codec<NoneFeatureConfiguration> codec) { super(codec); }

    /** Probabilidad (de 100) de que salgan monedas junto a esta mena; 0 si no es una mena. */
    static int chance(BlockState s) {
        if (s.is(BlockTags.DIAMOND_ORES)) return 100;
        if (s.is(BlockTags.EMERALD_ORES)) return 80;
        if (s.is(BlockTags.GOLD_ORES)) return 60;
        if (s.is(BlockTags.LAPIS_ORES) || s.is(BlockTags.REDSTONE_ORES)) return 45;
        if (s.is(BlockTags.IRON_ORES)) return 35;
        if (s.is(BlockTags.COPPER_ORES) || s.is(BlockTags.COAL_ORES)) return 25;
        return 0;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rnd = ctx.random();
        BlockPos origin = ctx.origin();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    p.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    int c = chance(level.getBlockState(p));
                    if (c == 0) continue;
                    if (rnd.nextInt(100) >= c) return false;
                    return grow(level, rnd, p.immutable());
                }
            }
        }
        return false;
    }

    /** Pone de 1 a 3 menas de monedas en la piedra que toca la mena encontrada. */
    private static boolean grow(WorldGenLevel level, RandomSource rnd, BlockPos ore) {
        int want = 1 + rnd.nextInt(3), placed = 0;
        Direction[] dirs = Direction.values();
        for (int i = 0; i < 12 && placed < want; i++) {
            BlockPos q = ore.relative(dirs[rnd.nextInt(dirs.length)]);
            BlockState s = level.getBlockState(q);
            if (s.is(BlockTags.STONE_ORE_REPLACEABLES)) {
                level.setBlock(q, JoadMod.COIN_ORE.defaultBlockState(), 2);
                placed++;
            } else if (s.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) {
                level.setBlock(q, JoadMod.DEEPSLATE_COIN_ORE.defaultBlockState(), 2);
                placed++;
            }
        }
        return placed > 0;
    }
}
