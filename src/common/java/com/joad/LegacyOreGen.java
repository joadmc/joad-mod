package com.joad;

/**
 * Generación de la mena de monedas para versiones sin placed_feature en datos (Fabric &lt;1.18)
 * o sin biome_modifier (Forge &lt;1.19). Mismas reglas que data/joad/worldgen/placed_feature/coin_ore.json:
 * 48 intentos por chunk, repartidos, altura del fondo hasta y=160, solo en biomas del overworld.
 */
public final class LegacyOreGen {
    private LegacyOreGen() {}

    //? <1.19
    private static Object cached;

    /** 1.18.2: Holder&lt;PlacedFeature&gt;; 1.18–1.18.1: PlacedFeature; 1.17.x: ConfiguredFeature decorada. */
    @SuppressWarnings("unchecked")
    public static <T> T feature() {
        if (cached == null) {
            var cf = net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE;
            //? >=1.18.2
            cached = net.minecraft.core.Holder.direct(new net.minecraft.world.level.levelgen.placement.PlacedFeature(
                net.minecraft.core.Holder.direct(new net.minecraft.world.level.levelgen.feature.ConfiguredFeature<>(JoadMod.COIN_ORE_FEATURE, cf)),
                java.util.List.of(
                    net.minecraft.world.level.levelgen.placement.CountPlacement.of(48),
                    net.minecraft.world.level.levelgen.placement.InSquarePlacement.spread(),
                    net.minecraft.world.level.levelgen.placement.HeightRangePlacement.uniform(
                        net.minecraft.world.level.levelgen.VerticalAnchor.bottom(), net.minecraft.world.level.levelgen.VerticalAnchor.absolute(160)),
                    net.minecraft.world.level.levelgen.placement.BiomeFilter.biome())));
            //? elif >=1.18
            cached = JoadMod.COIN_ORE_FEATURE.configured(cf).placed(
                net.minecraft.world.level.levelgen.placement.CountPlacement.of(48),
                net.minecraft.world.level.levelgen.placement.InSquarePlacement.spread(),
                net.minecraft.world.level.levelgen.placement.HeightRangePlacement.uniform(
                    net.minecraft.world.level.levelgen.VerticalAnchor.bottom(), net.minecraft.world.level.levelgen.VerticalAnchor.absolute(160)),
                net.minecraft.world.level.levelgen.placement.BiomeFilter.biome());
            //? else
            cached = JoadMod.COIN_ORE_FEATURE.configured(cf)
                .rangeUniform(net.minecraft.world.level.levelgen.VerticalAnchor.bottom(), net.minecraft.world.level.levelgen.VerticalAnchor.absolute(160))
                .squared().count(48);
            //? end
        }
        return (T) cached;
    }
    //? end
}
