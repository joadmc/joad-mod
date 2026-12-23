package com.joad;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** Etiquetas de menas creadas a mano: en 26.2 Mojang las movió de BlockTags a BlockItemTags. */
public final class OreTags {
    private OreTags() {}

    public static final TagKey<Block> DIAMOND_ORES = tag("diamond_ores"), EMERALD_ORES = tag("emerald_ores"),
        GOLD_ORES = tag("gold_ores"), LAPIS_ORES = tag("lapis_ores"), REDSTONE_ORES = tag("redstone_ores"),
        IRON_ORES = tag("iron_ores"), COPPER_ORES = tag("copper_ores"), COAL_ORES = tag("coal_ores");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(name));
    }
}
