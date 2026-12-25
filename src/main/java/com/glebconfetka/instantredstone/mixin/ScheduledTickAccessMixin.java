package com.glebconfetka.instantredstone.mixin;

import com.glebconfetka.instantredstone.InstantRedstoneScheduler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ticks.TickPriority;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScheduledTickAccess.class)
public interface ScheduledTickAccessMixin {
    @Inject(
            method = "scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V",
            at = @At("HEAD"),
            cancellable = true
    )
    default void instant_redstone$runDiodesImmediately(
            BlockPos pos,
            Block block,
            int delay,
            CallbackInfo ci
    ) {
        InstantRedstoneScheduler.intercept((ScheduledTickAccess) (Object) this, pos, block, ci);
    }

    @Inject(
            method = "scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;ILnet/minecraft/world/ticks/TickPriority;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    default void instant_redstone$runPriorityDiodesImmediately(
            BlockPos pos,
            Block block,
            int delay,
            TickPriority priority,
            CallbackInfo ci
    ) {
        InstantRedstoneScheduler.intercept((ScheduledTickAccess) (Object) this, pos, block, ci);
    }
}
