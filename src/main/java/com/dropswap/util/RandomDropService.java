package com.dropswap.util;

import net.minecraft.block.BlockState;
import com.dropswap.DropSwapMod;
import com.dropswap.config.DropSwapConfig;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class RandomDropService {
    private final RegistryItemPool itemPool;

    public RandomDropService(RegistryItemPool itemPool) {
        this.itemPool = itemPool;
    }

    public ItemStack createRandomDrop(ServerWorld world, @Nullable PlayerEntity player, BlockPos pos, BlockState brokenState) {
        DropSwapConfig config = DropSwapMod.CONFIG;
        DropTier sourceTier = DropTierResolver.resolveBrokenBlockTier(brokenState);
        List<Item> candidates = itemPool.getCandidateItemsForTier(sourceTier);
        if (candidates.isEmpty()) {
            return new ItemStack(Items.DIRT);
        }

        Random random = selectRandomSource(config, world, player, pos);
        Item chosenItem = maybeSelectRareItem(config, random, sourceTier);
        if (chosenItem == null) {
            chosenItem = candidates.get(random.nextInt(candidates.size()));
        }

        int maxCount = Math.max(1, chosenItem.getMaxCount());
        int count = config.chaosMode ? 1 + random.nextInt(Math.min(maxCount, 8)) : 1;
        return new ItemStack(chosenItem, count);
    }

    private Item maybeSelectRareItem(DropSwapConfig config, Random random, DropTier sourceTier) {
        if (sourceTier == DropTier.COMMON) {
            return null;
        }

        if (config.rareOpDropChance <= 0 || random.nextDouble() > config.rareOpDropChance) {
            return null;
        }

        List<Item> rareItems = itemPool.resolveRareOpDrops(config);
        if (rareItems.isEmpty()) {
            return null;
        }

        List<Item> tierMatchedRareItems = rareItems.stream()
                .filter(item -> {
                    DropTier itemTier = DropTierResolver.resolveItemTier(item, net.minecraft.registry.Registries.ITEM.getId(item));
                    return itemTier.ordinal() <= sourceTier.ordinal();
                })
                .toList();
        if (tierMatchedRareItems.isEmpty()) {
            return null;
        }
        return tierMatchedRareItems.get(random.nextInt(tierMatchedRareItems.size()));
    }

    private static Random selectRandomSource(
            DropSwapConfig config,
            ServerWorld world,
            @Nullable PlayerEntity player,
            BlockPos pos
    ) {
        if (!config.perPlayerRandomization || player == null) {
            return world.getRandom();
        }

        long seed = world.getSeed()
                ^ world.getTime()
                ^ pos.asLong()
                ^ player.getUuid().getMostSignificantBits()
                ^ player.getUuid().getLeastSignificantBits();
        return Random.create(seed);
    }
}
