package com.dropswap.mixin;

import com.dropswap.DropSwapMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class BlockDropMixin {
    @Inject(
            method = "dropStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void dropswap$replaceDropStacks(
            BlockState state,
            World world,
            BlockPos pos,
            BlockEntity blockEntity,
            Entity entity,
            ItemStack tool,
            CallbackInfo ci
    ) {
        if (world.isClient() || !(world instanceof ServerWorld serverWorld)) {
            return;
        }

        if (!DropSwapMod.CONFIG.enabled || state.isAir()) {
            return;
        }

        if (!(entity instanceof PlayerEntity player) || player.isCreative() || player.isSpectator()) {
            return;
        }

        ItemStack randomDrop = DropSwapMod.RANDOM_DROP_SERVICE.createRandomDrop(serverWorld, player, pos, state);
        if (randomDrop.isEmpty()) {
            return;
        }

        Block.dropStack(world, pos, randomDrop);
        ci.cancel();
    }
}
