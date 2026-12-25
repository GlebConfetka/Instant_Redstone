package com.glebconfetka.instantredstone.mixin;

import com.glebconfetka.instantredstone.InstantRedstone;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.TickPriority;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

@Mixin(ScheduledTickAccess.class)
public interface ScheduledTickAccessMixin {
    int MAX_SYNCHRONOUS_UPDATES_PER_DRAIN = 1_000_000;

    ThreadLocal<UpdateQueue> INSTANT_REDSTONE$QUEUE =
            ThreadLocal.withInitial(UpdateQueue::new);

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
        instant_redstone$intercept(pos, block, ci);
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
        instant_redstone$intercept(pos, block, ci);
    }

    default void instant_redstone$intercept(BlockPos pos, Block block, CallbackInfo ci) {
        if (!((Object) this instanceof ServerLevel level)) {
            return;
        }

        boolean instantDiode = block instanceof DiodeBlock;
        boolean instantObserverActivation = block instanceof ObserverBlock
                && !level.getBlockState(pos).getValue(ObserverBlock.POWERED);
        if (!instantDiode && !instantObserverActivation) {
            return;
        }

        ci.cancel();
        UpdateQueue queue = INSTANT_REDSTONE$QUEUE.get();
        Update update = new Update(level, pos.immutable(), block);

        if (!queue.pending.add(update)) {
            return;
        }

        queue.updates.addLast(update);
        if (queue.draining) {
            return;
        }

        queue.draining = true;
        int processed = 0;
        try {
            while (!queue.updates.isEmpty()) {
                Update next = queue.updates.removeFirst();
                queue.pending.remove(next);

                BlockState state = next.level.getBlockState(next.pos);
                if (!state.is(next.block)) {
                    continue;
                }

                if (++processed > MAX_SYNCHRONOUS_UPDATES_PER_DRAIN) {
                    queue.updates.clear();
                    queue.pending.clear();
                    InstantRedstone.LOGGER.error(
                            "Stopped an instant-redstone update chain after {} updates to protect the game from an infinite circuit.",
                            MAX_SYNCHRONOUS_UPDATES_PER_DRAIN
                    );
                    break;
                }

                state.tick(next.level, next.pos, RandomSource.create());
            }
        } finally {
            queue.draining = false;
            if (queue.updates.isEmpty()) {
                queue.pending.clear();
            }
        }
    }

    final class UpdateQueue {
        private final ArrayDeque<Update> updates = new ArrayDeque<>();
        private final Set<Update> pending = new HashSet<>();
        private boolean draining;
    }

    record Update(ServerLevel level, BlockPos pos, Block block) {
    }
}
