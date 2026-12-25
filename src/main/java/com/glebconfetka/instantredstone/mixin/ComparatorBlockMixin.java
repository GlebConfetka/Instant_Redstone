package com.glebconfetka.instantredstone.mixin;

import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ComparatorBlock.class)
abstract class ComparatorBlockMixin {
    @Inject(method = "getDelay", at = @At("HEAD"), cancellable = true)
    private void instant_redstone$useMinimumDelay(
            BlockState state,
            CallbackInfoReturnable<Integer> cir
    ) {
        cir.setReturnValue(1);
    }
}
