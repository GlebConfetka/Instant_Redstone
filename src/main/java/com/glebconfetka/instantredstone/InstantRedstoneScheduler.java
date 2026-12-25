package com.glebconfetka.instantredstone;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Executes selected redstone scheduled updates synchronously on the server
 * thread. The queue is a trampoline: chained updates are drained iteratively
 * rather than recursively.
 */
public final class InstantRedstoneScheduler {
    private static final int MAX_SYNCHRONOUS_UPDATES_PER_DRAIN = 1_000_000;

    private static final ThreadLocal<UpdateQueue> QUEUE =
            ThreadLocal.withInitial(UpdateQueue::new);
    private static final ThreadLocal<Boolean> BYPASS_COMPARATOR_INTERCEPT =
            ThreadLocal.withInitial(() -> false);

    private InstantRedstoneScheduler() {
    }

    public static void intercept(
            ScheduledTickAccess access,
            BlockPos pos,
            Block block,
            CallbackInfo ci
    ) {
        if (BYPASS_COMPARATOR_INTERCEPT.get()) {
            return;
        }
        if (!(access instanceof ServerLevel level)) {
            return;
        }

        if (block instanceof ComparatorBlock) {
            // Comparators need their input state to settle before recalculation.
            // Keep a one-game-tick delay, but do not inherit the vanilla longer delay.
            ci.cancel();
            BYPASS_COMPARATOR_INTERCEPT.set(true);
            try {
                access.scheduleTick(pos, block, 1);
            } finally {
                BYPASS_COMPARATOR_INTERCEPT.set(false);
            }
            return;
        }

        boolean instantDiode = block instanceof DiodeBlock;
        boolean instantObserverActivation = block instanceof ObserverBlock
                && !level.getBlockState(pos).getValue(ObserverBlock.POWERED);
        if (!instantDiode && !instantObserverActivation) {
            return;
        }

        ci.cancel();
        UpdateQueue queue = QUEUE.get();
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

    private static final class UpdateQueue {
        private final ArrayDeque<Update> updates = new ArrayDeque<>();
        private final Set<Update> pending = new HashSet<>();
        private boolean draining;
    }

    private record Update(ServerLevel level, BlockPos pos, Block block) {
    }
}
