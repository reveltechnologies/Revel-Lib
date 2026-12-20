package com.reveltechnologies.revel_lib.api.trade;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record VillagerProfessionSpec(
        ResourceId id,
        ResourceId workstationBlockId,
        ResourceId workSoundId,
        int maxTickets
) {
    public VillagerProfessionSpec {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(workstationBlockId, "workstationBlockId");
        if (maxTickets < 1) {
            throw new IllegalArgumentException("maxTickets must be >= 1");
        }
    }

    public static VillagerProfessionSpec of(ResourceId id, ResourceId workstationBlockId, ResourceId workSoundId) {
        return new VillagerProfessionSpec(id, workstationBlockId, workSoundId, 1);
    }
}
