package com.glebconfetka.instantredstone;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class InstantRedstone implements ModInitializer {
    public static final String MOD_ID = "instant_redstone";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Instant Redstone 2.0 initialized. Repeater and comparator delays are set to 1 game tick.");
    }
}
