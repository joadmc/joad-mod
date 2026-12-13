package com.joad;

import com.joad.net.CoinRewardPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JoadMod implements ModInitializer {
    public static final String MOD_ID = "joad";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceKey<Item> ALAS_KEY = ResourceKey.create(Registries.ITEM, id("alas"));
    public static final Item ALAS = Registry.register(
        BuiltInRegistries.ITEM,
        ALAS_KEY,
        new Item(new Item.Properties().setId(ALAS_KEY).stacksTo(1))
    );

    public static final ResourceKey<Item> AURICULARES_KEY = ResourceKey.create(Registries.ITEM, id("auriculares"));
    public static final Item AURICULARES = Registry.register(
        BuiltInRegistries.ITEM,
        AURICULARES_KEY,
        new Item(new Item.Properties().setId(AURICULARES_KEY).stacksTo(1))
    );

    // ===== Menas de monedas (con el símbolo ● de la moneda del mod) =====
    public static final Block COIN_ORE = ore("coin_ore", Blocks.GOLD_ORE);
    public static final Block DEEPSLATE_COIN_ORE = ore("deepslate_coin_ore", Blocks.DEEPSLATE_GOLD_ORE);
    public static final Item COIN_ORE_ITEM = blockItem("coin_ore", COIN_ORE);
    public static final Item DEEPSLATE_COIN_ORE_ITEM = blockItem("deepslate_coin_ore", DEEPSLATE_COIN_ORE);
    public static final net.minecraft.world.level.levelgen.feature.Feature<net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration> COIN_ORE_FEATURE =
        Registry.register(BuiltInRegistries.FEATURE, id("coin_ore_near_ores"),
            new CoinOreFeature(net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));
    public static final ResourceKey<PlacedFeature> COIN_ORE_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, id("coin_ore"));

    private static Block ore(String name, Block copy) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key,
            new DropExperienceBlock(UniformInt.of(2, 6), BlockBehaviour.Properties.ofFullCopy(copy).setId(key)));
    }

    private static Item blockItem(String name, Block block) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key,
            new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Joad Cosmetics Mod inicializado!");
        com.joad.net.JoadNetwork.init();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(ALAS);
            entries.accept(AURICULARES);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> {
            entries.accept(COIN_ORE_ITEM);
            entries.accept(DEEPSLATE_COIN_ORE_ITEM);
        });

        // Las menas de monedas solo aparecen pegadas a diamantes y otras menas (después de generar las menas normales)
        JoadSoundEvents.init();
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_DECORATION, COIN_ORE_PLACED);

        // Al minar una mena de monedas el servidor sortea el premio y se lo manda al jugador
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (!(player instanceof ServerPlayer sp)) return;
            if (!state.is(COIN_ORE) && !state.is(DEEPSLATE_COIN_ORE)) return;
            // sin monedas en creativo ni con Toque de seda: con seda la mena se suelta entera y se podría
            // colocar y volver a minar sin fin
            if (sp.isCreative() || hasSilkTouch(sp)) return;
            int amount = CoinOre.roll(level.getRandom());
            // en servidores la moneda la guarda el servidor; el cliente solo muestra el aviso
            com.joad.economy.ServerEconomy.rewardOre(sp, amount);
            if (ServerPlayNetworking.canSend(sp, CoinRewardPayload.TYPE)) ServerPlayNetworking.send(sp, new CoinRewardPayload(amount));
        });
    }

    private static boolean hasSilkTouch(ServerPlayer sp) {
        var silk = sp.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH);
        return net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(silk, sp.getMainHandItem()) > 0;
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
