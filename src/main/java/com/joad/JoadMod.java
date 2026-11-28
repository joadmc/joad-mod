package com.joad;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JoadMod implements ModInitializer {
    public static final String MOD_ID = "joad";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item ALAS = Registry.register(
        BuiltInRegistries.ITEM,
        id("alas"),
        new Item(new Item.Properties().stacksTo(1))
    );

    public static final Item AURICULARES = Registry.register(
        BuiltInRegistries.ITEM,
        id("auriculares"),
        new Item(new Item.Properties().stacksTo(1))
    );

    @Override
    public void onInitialize() {
        LOGGER.info("Joad Cosmetics Mod inicializado!");

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(ALAS);
            entries.accept(AURICULARES);
        });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
