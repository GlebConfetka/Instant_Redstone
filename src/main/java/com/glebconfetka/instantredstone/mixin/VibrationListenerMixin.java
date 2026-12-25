package com.glebconfetka.instantredstone.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.level.gameevent.vibrations.VibrationSystem$Listener")
public abstract class VibrationListenerMixin {
    @Inject(
            method = "scheduleVibration(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/gameevent/vibrations/VibrationSystem$Data;Lnet/minecraft/core/Holder;Lnet/minecraft/world/level/gameevent/GameEvent$Context;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)V",
            at = @At("RETURN")
    )
    private void instant_redstone$removeVibrationTravelDelay(
            Object level,
            Object data,
            Object event,
            Object context,
            Object sourcePosition,
            Object listenerPosition,
            CallbackInfo ci
    ) {
        ((VibrationDataAccessor) data).instant_redstone$setTravelTimeInTicks(0);
    }
}
