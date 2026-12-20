package com.reveltechnologies.revel_lib.api.trade;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;

import java.util.Objects;

public record VillagerTradeSpec(
        ResourceId professionId,
        int level,
        ItemStackData costA,
        ItemStackData costB,
        ItemStackData result,
        int maxUses,
        int villagerXp,
        float priceMultiplier
) {
    public VillagerTradeSpec {
        Objects.requireNonNull(professionId, "professionId");
        Objects.requireNonNull(costA, "costA");
        Objects.requireNonNull(result, "result");
        costB = costB == null ? ItemStackData.EMPTY : costB;
        if (level < 1 || level > 5) {
            throw new IllegalArgumentException("level must be in [1, 5]");
        }
        if (maxUses < 1) {
            throw new IllegalArgumentException("maxUses must be >= 1");
        }
        if (villagerXp < 0) {
            throw new IllegalArgumentException("villagerXp must be >= 0");
        }
    }

    public static VillagerTradeSpec of(
            ResourceId professionId,
            int level,
            ItemStackData costA,
            ItemStackData result,
            int maxUses,
            int villagerXp
    ) {
        return new VillagerTradeSpec(professionId, level, costA, ItemStackData.EMPTY, result, maxUses, villagerXp, 0.05f);
    }
}
