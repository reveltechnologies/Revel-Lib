package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

/**
 * Declarative block drop specification so mods do not need to duplicate
 * {@code data/<modid>/loot_tables/blocks/...} (1.20.1) and {@code data/<modid>/loot_table/blocks/...} (1.21.1)
 * JSON files across Minecraft versions.
 */
public final class BlockLootSpec {
    public enum Mode {
        DROP_SELF,
        DROP_ITEM,
        NONE,
        CUSTOM
    }

    private final Mode mode;
    private final ResourceId itemId;
    private final int minCount;
    private final int maxCount;
    private final boolean survivesExplosion;
    private final ResourceId customLootTable;

    private BlockLootSpec(
            Mode mode,
            ResourceId itemId,
            int minCount,
            int maxCount,
            boolean survivesExplosion,
            ResourceId customLootTable
    ) {
        this.mode = Objects.requireNonNull(mode, "mode");
        this.itemId = itemId;
        this.minCount = minCount;
        this.maxCount = maxCount;
        this.survivesExplosion = survivesExplosion;
        this.customLootTable = customLootTable;
    }

    public static BlockLootSpec dropSelf() {
        return new BlockLootSpec(Mode.DROP_SELF, null, 1, 1, true, null);
    }

    public static BlockLootSpec dropItem(ResourceId itemId) {
        return dropItem(itemId, 1, 1, true);
    }

    public static BlockLootSpec dropItem(ResourceId itemId, int minCount, int maxCount) {
        return dropItem(itemId, minCount, maxCount, true);
    }

    public static BlockLootSpec dropItem(ResourceId itemId, int minCount, int maxCount, boolean survivesExplosion) {
        Objects.requireNonNull(itemId, "itemId");
        if (minCount < 0 || maxCount < minCount) {
            throw new IllegalArgumentException("Invalid drop count range: [" + minCount + ", " + maxCount + "]");
        }
        return new BlockLootSpec(Mode.DROP_ITEM, itemId, minCount, maxCount, survivesExplosion, null);
    }

    public static BlockLootSpec none() {
        return new BlockLootSpec(Mode.NONE, null, 0, 0, true, null);
    }

    public static BlockLootSpec custom(ResourceId lootTableId) {
        return new BlockLootSpec(Mode.CUSTOM, null, 0, 0, true, Objects.requireNonNull(lootTableId, "lootTableId"));
    }

    public Mode mode() {
        return mode;
    }

    public ResourceId itemId() {
        return itemId;
    }

    public int minCount() {
        return minCount;
    }

    public int maxCount() {
        return maxCount;
    }

    public boolean survivesExplosion() {
        return survivesExplosion;
    }

    public ResourceId customLootTable() {
        return customLootTable;
    }
}
