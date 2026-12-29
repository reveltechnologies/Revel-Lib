package com.reveltechnologies.revel_lib.neoforge.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Slot.class)
public interface RevelSlotAccessor {
    @Accessor("x")
    @Mutable
    void revel$setX(int x);

    @Accessor("y")
    @Mutable
    void revel$setY(int y);
}
