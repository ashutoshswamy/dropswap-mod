package com.dropswap.event;

import com.dropswap.DropSwapMod;
import com.dropswap.config.DropSwapConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class DropSwapCommand {
    private DropSwapCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
    }

    private static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("dropswap")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("reload")
                        .executes(DropSwapCommand::reloadConfig)));
    }

    private static int reloadConfig(CommandContext<ServerCommandSource> context) {
        DropSwapMod.CONFIG = DropSwapConfig.load();
        DropSwapMod.ITEM_POOL.rebuild(DropSwapMod.CONFIG);

        context.getSource().sendFeedback(
                () -> Text.literal("DropSwap config reloaded. Item pool size: " + DropSwapMod.ITEM_POOL.size()),
                true
        );
        return 1;
    }
}
