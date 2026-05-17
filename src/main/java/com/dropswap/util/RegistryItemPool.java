package com.dropswap.util;

import com.dropswap.DropSwapMod;
import com.dropswap.config.DropSwapConfig;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.OperatorOnlyBlockItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RegistryItemPool {
    private volatile List<Item> candidateItems = List.of();
    private volatile Map<DropTier, List<Item>> candidateItemsByTier = Map.of(
            DropTier.COMMON, List.of(),
            DropTier.UNCOMMON, List.of(),
            DropTier.RARE, List.of(),
            DropTier.EPIC, List.of()
    );
    private static final Set<Identifier> NEVER_SURVIVAL_ATTAINABLE = Set.of(
            Identifier.of("minecraft", "air"),
            Identifier.of("minecraft", "barrier"),
            Identifier.of("minecraft", "bedrock"),
            Identifier.of("minecraft", "command_block"),
            Identifier.of("minecraft", "chain_command_block"),
            Identifier.of("minecraft", "repeating_command_block"),
            Identifier.of("minecraft", "command_block_minecart"),
            Identifier.of("minecraft", "structure_block"),
            Identifier.of("minecraft", "structure_void"),
            Identifier.of("minecraft", "jigsaw"),
            Identifier.of("minecraft", "light"),
            Identifier.of("minecraft", "debug_stick"),
            Identifier.of("minecraft", "knowledge_book"),
            Identifier.of("minecraft", "spawner"),
            Identifier.of("minecraft", "end_portal_frame"),
            Identifier.of("minecraft", "reinforced_deepslate"),
            Identifier.of("minecraft", "petrified_oak_slab")
    );

    public void rebuild(DropSwapConfig config) {
        Set<Identifier> blacklistIds = parseIdentifierSet(config.blacklist, "blacklist");
        Set<Identifier> whitelistIds = parseIdentifierSet(config.whitelist, "whitelist");

        List<Item> items = new ArrayList<>();
        EnumMap<DropTier, List<Item>> byTier = new EnumMap<>(DropTier.class);
        for (DropTier tier : DropTier.values()) {
            byTier.put(tier, new ArrayList<>());
        }

        for (Item item : Registries.ITEM) {
            Identifier id = Registries.ITEM.getId(item);
            if (id == null) {
                continue;
            }

            if (!isSurvivalAttainable(item, id)) {
                continue;
            }

            if (blacklistIds.contains(id)) {
                continue;
            }

            if (config.useWhitelist && !whitelistIds.contains(id)) {
                continue;
            }

            int weight = resolveWeight(config.weightedRarity, item);
            DropTier itemTier = DropTierResolver.resolveItemTier(item, id);
            for (int i = 0; i < weight; i++) {
                items.add(item);
                byTier.get(itemTier).add(item);
            }
        }

        if (items.isEmpty()) {
            DropSwapMod.LOGGER.warn("DropSwap item pool became empty. Falling back to DIRT.");
            items = List.of(Items.DIRT);
            byTier.get(DropTier.COMMON).clear();
            byTier.get(DropTier.COMMON).add(Items.DIRT);
        }

        candidateItems = List.copyOf(items);
        candidateItemsByTier = Map.of(
                DropTier.COMMON, List.copyOf(byTier.get(DropTier.COMMON)),
                DropTier.UNCOMMON, List.copyOf(byTier.get(DropTier.UNCOMMON)),
                DropTier.RARE, List.copyOf(byTier.get(DropTier.RARE)),
                DropTier.EPIC, List.copyOf(byTier.get(DropTier.EPIC))
        );
    }

    public List<Item> getCandidateItems() {
        return candidateItems;
    }

    public int size() {
        return candidateItems.size();
    }

    public List<Item> getCandidateItemsForTier(DropTier tier) {
        List<Item> tierItems = candidateItemsByTier.getOrDefault(tier, List.of());
        if (!tierItems.isEmpty()) {
            return tierItems;
        }

        return switch (tier) {
            case EPIC -> fallbackTierOrder(DropTier.RARE, DropTier.UNCOMMON, DropTier.COMMON);
            case RARE -> fallbackTierOrder(DropTier.UNCOMMON, DropTier.COMMON);
            case UNCOMMON -> fallbackTierOrder(DropTier.COMMON);
            case COMMON -> candidateItems;
        };
    }

    public List<Item> resolveRareOpDrops(DropSwapConfig config) {
        List<Item> rareItems = new ArrayList<>();
        for (String rawId : config.rareOpDrops) {
            Identifier id = Identifier.tryParse(rawId);
            if (id == null) {
                DropSwapMod.LOGGER.warn("Invalid rareOpDrops item id in config: {}", rawId);
                continue;
            }

            Item item = Registries.ITEM.get(id);
            if (item == Items.AIR) {
                continue;
            }
            if (!isSurvivalAttainable(item, id)) {
                continue;
            }
            rareItems.add(item);
        }
        return rareItems;
    }

    private List<Item> fallbackTierOrder(DropTier... tiers) {
        for (DropTier fallbackTier : tiers) {
            List<Item> items = candidateItemsByTier.getOrDefault(fallbackTier, List.of());
            if (!items.isEmpty()) {
                return items;
            }
        }
        return candidateItems;
    }

    private static int resolveWeight(boolean weightedRarity, Item item) {
        if (!weightedRarity) {
            return 1;
        }

        ItemStack sample = item.getDefaultStack();
        Rarity rarity = sample.getRarity();
        return switch (rarity) {
            case COMMON -> 6;
            case UNCOMMON -> 3;
            case RARE -> 2;
            case EPIC -> 1;
        };
    }

    private static Set<Identifier> parseIdentifierSet(List<String> values, String listName) {
        Set<Identifier> result = new HashSet<>();
        for (String rawValue : values) {
            Identifier id = Identifier.tryParse(rawValue);
            if (id == null) {
                DropSwapMod.LOGGER.warn("Invalid {} entry in config: {}", listName, rawValue);
                continue;
            }
            result.add(id);
        }
        return result;
    }

    private static boolean isSurvivalAttainable(Item item, Identifier id) {
        if (item == Items.AIR) {
            return false;
        }

        if (item instanceof OperatorOnlyBlockItem || item instanceof SpawnEggItem) {
            return false;
        }

        if (id.getPath().endsWith("_spawn_egg")) {
            return false;
        }

        return !NEVER_SURVIVAL_ATTAINABLE.contains(id);
    }
}
