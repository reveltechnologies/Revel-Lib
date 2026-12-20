package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;
public final class BlockLootSpec {
    public enum Mode {
        DROP_SELF,
        DROP_ITEM,
        DROP_ORE,
        NONE,
        CUSTOM
    }

    private final Mode mode;
    private final ResourceId itemId;
    private final int minCount;
    private final int maxCount;
    private final boolean survivesExplosion;
    private final boolean fortune;
    private final ResourceId customLootTable;

    private BlockLootSpec(
            Mode mode,
            ResourceId itemId,
            int minCount,
            int maxCount,
            boolean survivesExplosion,
            boolean fortune,
            ResourceId customLootTable
    ) {
        this.mode = Objects.requireNonNull(mode, "mode");
        this.itemId = itemId;
        this.minCount = minCount;
        this.maxCount = maxCount;
        this.survivesExplosion = survivesExplosion;
        this.fortune = fortune;
        this.customLootTable = customLootTable;
    }

    public static BlockLootSpec dropSelf() {
        return new BlockLootSpec(Mode.DROP_SELF, null, 1, 1, true, false, null);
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
        return new BlockLootSpec(Mode.DROP_ITEM, itemId, minCount, maxCount, survivesExplosion, false, null);
    }

    public static BlockLootSpec dropOre(ResourceId itemId) {
        return dropOre(itemId, 1, 1, true);
    }

    public static BlockLootSpec dropOre(ResourceId itemId, int minCount, int maxCount, boolean fortune) {
        Objects.requireNonNull(itemId, "itemId");
        if (minCount < 0 || maxCount < minCount) {
            throw new IllegalArgumentException("Invalid drop count range: [" + minCount + ", " + maxCount + "]");
        }
        return new BlockLootSpec(Mode.DROP_ORE, itemId, minCount, maxCount, true, fortune, null);
    }

    public static BlockLootSpec none() {
        return new BlockLootSpec(Mode.NONE, null, 0, 0, true, false, null);
    }

    public static BlockLootSpec custom(ResourceId lootTableId) {
        return new BlockLootSpec(Mode.CUSTOM, null, 0, 0, true, false, Objects.requireNonNull(lootTableId, "lootTableId"));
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

    public boolean fortune() {
        return fortune;
    }

    public ResourceId customLootTable() {
        return customLootTable;
    }
}
