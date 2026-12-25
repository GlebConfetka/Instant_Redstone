package com.glebconfetka.instantredstone.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.level.gameevent.vibrations.VibrationSystem$Data")
public interface VibrationDataAccessor {
    @Accessor("travelTimeInTicks")
    void instant_redstone$setTravelTimeInTicks(int ticks);
}
