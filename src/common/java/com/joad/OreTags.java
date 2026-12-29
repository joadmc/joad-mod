package com.joad;

//? >=1.18.2
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
//? else
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.Tag;
//? end
import net.minecraft.world.level.block.Block;

/** Etiquetas de menas creadas a mano: en 26.2 Mojang las movió de BlockTags a BlockItemTags. */
public final class OreTags {
    private OreTags() {}

    //? >=1.18.2
    public static final TagKey<Block> DIAMOND_ORES = tag("diamond_ores"), EMERALD_ORES = tag("emerald_ores"),
        GOLD_ORES = tag("gold_ores"), LAPIS_ORES = tag("lapis_ores"), REDSTONE_ORES = tag("redstone_ores"),
        IRON_ORES = tag("iron_ores"), COPPER_ORES = tag("copper_ores"), COAL_ORES = tag("coal_ores");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(name));
    }
    //? else
    /** Antes de 1.18.2 las etiquetas eran objetos Tag de BlockTags. */
    public static final Tag<Block> DIAMOND_ORES = BlockTags.DIAMOND_ORES, EMERALD_ORES = BlockTags.EMERALD_ORES,
        GOLD_ORES = BlockTags.GOLD_ORES, LAPIS_ORES = BlockTags.LAPIS_ORES, REDSTONE_ORES = BlockTags.REDSTONE_ORES,
        IRON_ORES = BlockTags.IRON_ORES, COPPER_ORES = BlockTags.COPPER_ORES, COAL_ORES = BlockTags.COAL_ORES;
    //? end
}
