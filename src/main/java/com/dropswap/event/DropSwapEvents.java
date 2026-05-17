package com.dropswap.event;

import com.dropswap.DropSwapMod;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class DropSwapEvents {
    private DropSwapEvents() {
    }

    public static void register() {
        DropSwapCommand.register();

        ServerLifecycleEvents.SERVER_STARTING.register(server -> DropSwapMod.ITEM_POOL.rebuild(DropSwapMod.CONFIG));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) ->
                DropSwapMod.ITEM_POOL.rebuild(DropSwapMod.CONFIG)
        );
    }
}
