package com.joad;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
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

    @Override
    public void onInitialize() {
        LOGGER.info("Joad Cosmetics Mod inicializado!");
        com.joad.net.JoadNetwork.init();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(ALAS);
            entries.accept(AURICULARES);
        });
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
