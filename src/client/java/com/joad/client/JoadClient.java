package com.joad.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JoadClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("joad-client");

    @Override
    public void onInitializeClient() {
        LOGGER.info("Joad Cosmetics cliente cargado correctamente!");
    }
}
