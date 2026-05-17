package com.dropswap.util;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;

import java.util.Set;

public final class DropTierResolver {
    private static final Set<Identifier> EPIC_ITEM_IDS = Set.of(
            Identifier.of("minecraft", "nether_star"),
            Identifier.of("minecraft", "elytra"),
            Identifier.of("minecraft", "dragon_head"),
            Identifier.of("minecraft", "beacon")
    );

    private static final Set<Identifier> RARE_ITEM_IDS = Set.of(
            Identifier.of("minecraft", "diamond"),
            Identifier.of("minecraft", "diamond_block"),
            Identifier.of("minecraft", "emerald"),
            Identifier.of("minecraft", "emerald_block"),
            Identifier.of("minecraft", "netherite_scrap"),
            Identifier.of("minecraft", "netherite_ingot"),
            Identifier.of("minecraft", "netherite_block"),
            Identifier.of("minecraft", "totem_of_undying"),
            Identifier.of("minecraft", "enchanted_golden_apple")
    );

    private static final Set<Identifier> UNCOMMON_ITEM_IDS = Set.of(
            Identifier.of("minecraft", "iron_ingot"),
            Identifier.of("minecraft", "iron_block"),
            Identifier.of("minecraft", "gold_ingot"),
            Identifier.of("minecraft", "gold_block"),
            Identifier.of("minecraft", "redstone"),
            Identifier.of("minecraft", "redstone_block"),
            Identifier.of("minecraft", "lapis_lazuli"),
            Identifier.of("minecraft", "lapis_block"),
            Identifier.of("minecraft", "quartz"),
            Identifier.of("minecraft", "quartz_block")
    );

    private DropTierResolver() {
    }

    public static DropTier resolveBrokenBlockTier(BlockState state) {
        if (state.isIn(BlockTags.DIAMOND_ORES)
                || state.isIn(BlockTags.EMERALD_ORES)
                || state.isOf(Blocks.ANCIENT_DEBRIS)
                || state.isOf(Blocks.NETHERITE_BLOCK)) {
            return DropTier.EPIC;
        }

        if (state.isIn(BlockTags.GOLD_ORES)
                || state.isIn(BlockTags.REDSTONE_ORES)
                || state.isIn(BlockTags.LAPIS_ORES)
                || state.isIn(BlockTags.NEEDS_DIAMOND_TOOL)) {
            return DropTier.RARE;
        }

        if (state.isIn(BlockTags.IRON_ORES)
                || state.isIn(BlockTags.COPPER_ORES)
                || state.isIn(BlockTags.COAL_ORES)
                || state.isIn(BlockTags.NEEDS_IRON_TOOL)
                || state.isIn(BlockTags.NEEDS_STONE_TOOL)) {
            return DropTier.UNCOMMON;
        }

        return DropTier.COMMON;
    }

    public static DropTier resolveItemTier(Item item, Identifier itemId) {
        if (EPIC_ITEM_IDS.contains(itemId)) {
            return DropTier.EPIC;
        }
        if (RARE_ITEM_IDS.contains(itemId)) {
            return DropTier.RARE;
        }
        if (UNCOMMON_ITEM_IDS.contains(itemId)) {
            return DropTier.UNCOMMON;
        }

        if (item instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            return resolveBrokenBlockTier(block.getDefaultState());
        }

        return DropTier.COMMON;
    }
}
