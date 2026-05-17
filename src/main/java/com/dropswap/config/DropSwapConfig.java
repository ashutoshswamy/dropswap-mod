package com.dropswap.config;

import com.dropswap.DropSwapMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class DropSwapConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("dropswap.json");

    public boolean enabled = true;
    public boolean chaosMode = false;
    public boolean weightedRarity = false;
    public boolean perPlayerRandomization = false;
    public boolean useWhitelist = false;
    public double rareOpDropChance = 0.01D;

    public List<String> whitelist = new ArrayList<>();
    public List<String> blacklist = new ArrayList<>(List.of("minecraft:air"));
    public List<String> rareOpDrops = new ArrayList<>(List.of(
            "minecraft:nether_star",
            "minecraft:diamond_block",
            "minecraft:enchanted_golden_apple",
            "minecraft:totem_of_undying",
            "minecraft:elytra"
    ));

    public static DropSwapConfig load() {
        if (Files.notExists(CONFIG_PATH)) {
            DropSwapConfig config = new DropSwapConfig();
            config.save();
            return config;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            DropSwapConfig config = GSON.fromJson(reader, DropSwapConfig.class);
            if (config == null) {
                DropSwapMod.LOGGER.warn("DropSwap config file was empty. Restoring defaults.");
                config = new DropSwapConfig();
                config.save();
            }
            return config;
        } catch (JsonParseException exception) {
            DropSwapMod.LOGGER.error("Invalid JSON in dropswap config: {}", CONFIG_PATH, exception);
            DropSwapMod.LOGGER.error("Continuing with in-memory defaults. Fix config and run /dropswap reload.");
            return new DropSwapConfig();
        } catch (IOException exception) {
            DropSwapMod.LOGGER.error("Failed to read DropSwap config: {}", CONFIG_PATH, exception);
            return new DropSwapConfig();
        }
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
        } catch (IOException exception) {
            DropSwapMod.LOGGER.error("Failed to create config directory for DropSwap", exception);
            return;
        }

        try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
            GSON.toJson(this, writer);
        } catch (IOException exception) {
            DropSwapMod.LOGGER.error("Failed to write DropSwap config: {}", CONFIG_PATH, exception);
        }
    }
}
