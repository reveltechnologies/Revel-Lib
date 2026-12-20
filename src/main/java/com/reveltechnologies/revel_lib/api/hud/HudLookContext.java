package com.reveltechnologies.revel_lib.api.hud;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Map;
import java.util.Objects;

public record HudLookContext(
        WorldAccess world,
        BlockPos lookedPos,
        Direction lookedFace,
        ItemStackData mainHand,
        ItemStackData offHand,
        Map<EquipmentSlot, ItemStackData> equipment
) {
    public HudLookContext {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(lookedPos, "lookedPos");
        mainHand = mainHand == null ? ItemStackData.EMPTY : mainHand;
        offHand = offHand == null ? ItemStackData.EMPTY : offHand;
        equipment = equipment == null ? Map.of() : Map.copyOf(equipment);
    }

    public ItemStackData equipment(EquipmentSlot slot) {
        return equipment.getOrDefault(Objects.requireNonNull(slot, "slot"), ItemStackData.EMPTY);
    }
}
