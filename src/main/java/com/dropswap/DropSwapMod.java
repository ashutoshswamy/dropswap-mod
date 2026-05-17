package com.dropswap;

import com.dropswap.config.DropSwapConfig;
import com.dropswap.event.DropSwapEvents;
import com.dropswap.util.RandomDropService;
import com.dropswap.util.RegistryItemPool;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DropSwapMod implements ModInitializer {
    public static final String MOD_ID = "dropswap";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static DropSwapConfig CONFIG;
    public static final RegistryItemPool ITEM_POOL = new RegistryItemPool();
    public static final RandomDropService RANDOM_DROP_SERVICE = new RandomDropService(ITEM_POOL);

    @Override
    public void onInitialize() {
        CONFIG = DropSwapConfig.load();
        ITEM_POOL.rebuild(CONFIG);
        DropSwapEvents.register();

        LOGGER.info("DropSwap initialized. Pool size: {}", ITEM_POOL.size());
    }
}
