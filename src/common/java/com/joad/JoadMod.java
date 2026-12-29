package com.joad;

import com.joad.net.CoinRewardPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
//? <26.3
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
//? end
//? >=1.18
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
//? end
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BiConsumer;

/**
 * Contenido común del mod. Los objetos (ítems, bloques, feature) se crean con las fábricas de abajo
 * y cada cargador los registra a su manera; al registrarlos se guardan en estos campos.
 */
public final class JoadMod {
    public static final String MOD_ID = "joad";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Item ALAS, AURICULARES;
    public static Block COIN_ORE, DEEPSLATE_COIN_ORE;
    public static Item COIN_ORE_ITEM, DEEPSLATE_COIN_ORE_ITEM;
    //? >=26.3
    public static com.mojang.serialization.MapCodec<CoinOreFeature> COIN_ORE_FEATURE;
    //? else
    public static Feature<NoneFeatureConfiguration> COIN_ORE_FEATURE;
    //? end
    //? >=1.18
    public static final ResourceKey<PlacedFeature> COIN_ORE_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, id("coin_ore"));
    //? end

    private JoadMod() {}

    /** Registro genérico: el cargador recibe (nombre, objeto) y lo mete en su registro. */
    public interface Registrar<T> extends BiConsumer<String, T> {}

    public static void registerBlocks(Registrar<Block> r) {
        COIN_ORE = ore("coin_ore", Blocks.GOLD_ORE);
        DEEPSLATE_COIN_ORE = ore("deepslate_coin_ore", Blocks.DEEPSLATE_GOLD_ORE);
        r.accept("coin_ore", COIN_ORE);
        r.accept("deepslate_coin_ore", DEEPSLATE_COIN_ORE);
    }

    public static void registerItems(Registrar<Item> r) {
        ALAS = simpleItem("alas");
        AURICULARES = simpleItem("auriculares");
        COIN_ORE_ITEM = blockItem("coin_ore", COIN_ORE);
        DEEPSLATE_COIN_ORE_ITEM = blockItem("deepslate_coin_ore", DEEPSLATE_COIN_ORE);
        r.accept("alas", ALAS);
        r.accept("auriculares", AURICULARES);
        r.accept("coin_ore", COIN_ORE_ITEM);
        r.accept("deepslate_coin_ore", DEEPSLATE_COIN_ORE_ITEM);
    }

    public static void registerSounds(Registrar<net.minecraft.sounds.SoundEvent> r) {
        JoadSoundEvents.register(r);
    }

    //? >=26.3
    /** Desde 26.3 se registra el tipo de feature (su codec), no un objeto Feature. */
    public static void registerFeatures(Registrar<com.mojang.serialization.MapCodec<? extends Feature>> r) {
        COIN_ORE_FEATURE = CoinOreFeature.CODEC;
    //? else
    public static void registerFeatures(Registrar<Feature<?>> r) {
        COIN_ORE_FEATURE = new CoinOreFeature(NoneFeatureConfiguration.CODEC);
    //? end
        r.accept("coin_ore_near_ores", COIN_ORE_FEATURE);
    }

    private static Block ore(String name, Block copy) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.ofFullCopy(copy);
        //? >=1.21.2
        props = props.setId(ResourceKey.create(Registries.BLOCK, id(name)));
        //? end
        //? >=1.20.3
        return new DropExperienceBlock(UniformInt.of(2, 6), props);
        //? else
        return new DropExperienceBlock(props, UniformInt.of(2, 6));
        //? end
    }

    private static Item simpleItem(String name) {
        Item.Properties props = new Item.Properties().stacksTo(1);
        //? <1.19.3
        props = props.tab(net.minecraft.world.item.CreativeModeTab.TAB_COMBAT);
        //? end
        //? >=1.21.2
        props = props.setId(ResourceKey.create(Registries.ITEM, id(name)));
        //? end
        return new Item(props);
    }

    private static Item blockItem(String name, Block block) {
        Item.Properties props = new Item.Properties();
        //? <1.19.3
        props = props.tab(net.minecraft.world.item.CreativeModeTab.TAB_BUILDING_BLOCKS);
        //? end
        //? >=1.21.2
        props = props.setId(ResourceKey.create(Registries.ITEM, id(name))).useBlockDescriptionPrefix();
        //? end
        return new BlockItem(block, props);
    }

    public static void init() {
        LOGGER.info("Joad Cosmetics Mod inicializado!");
    }

    /** Al minar una mena de monedas el servidor sortea el premio y se lo manda al jugador. */
    public static void onBlockBroken(Level level, ServerPlayer player, BlockPos pos, BlockState state) {
        if (!state.is(COIN_ORE) && !state.is(DEEPSLATE_COIN_ORE)) return;
        // sin monedas en creativo ni con Toque de seda: con seda la mena se suelta entera y se podría
        // colocar y volver a minar sin fin
        if (player.isCreative() || hasSilkTouch(player)) return;
        int amount = CoinOre.roll(level.getRandom());
        // en servidores la moneda la guarda el servidor; el cliente solo muestra el aviso
        com.joad.economy.ServerEconomy.rewardOre(player, amount);
        Platform pf = Platform.get();
        if (pf.hasMod(player)) pf.sendToPlayer(player, new CoinRewardPayload(amount));
    }

    private static boolean hasSilkTouch(ServerPlayer sp) {
        //? >=1.21
        var silk = sp.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH);
        //? else
        var silk = net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH;
        //? end
        return net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(silk, sp.getMainHandItem()) > 0;
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
