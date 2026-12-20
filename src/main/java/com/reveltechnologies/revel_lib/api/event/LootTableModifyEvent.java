package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class LootTableModifyEvent {
    public record LootDropEntry(ResourceId itemId, int minCount, int maxCount, float chance) {
        public LootDropEntry {
            Objects.requireNonNull(itemId, "itemId");
            if (minCount < 0 || maxCount < minCount) {
                throw new IllegalArgumentException("Invalid count range: [" + minCount + ", " + maxCount + "]");
            }
            if (chance < 0.0f || chance > 1.0f) {
                throw new IllegalArgumentException("chance must be in [0, 1]");
            }
        }
    }

    private final ResourceId lootTableId;
    private final List<LootDropEntry> addedDrops = new ArrayList<>();

    public LootTableModifyEvent(ResourceId lootTableId) {
        this.lootTableId = Objects.requireNonNull(lootTableId, "lootTableId");
    }

    public ResourceId lootTableId() {
        return lootTableId;
    }

    public void addDrop(ResourceId itemId, int minCount, int maxCount, float chance) {
        addedDrops.add(new LootDropEntry(itemId, minCount, maxCount, chance));
    }

    public void addDrop(ResourceId itemId, int count, float chance) {
        addDrop(itemId, count, count, chance);
    }

    public List<LootDropEntry> addedDrops() {
        return Collections.unmodifiableList(addedDrops);
    }
}
