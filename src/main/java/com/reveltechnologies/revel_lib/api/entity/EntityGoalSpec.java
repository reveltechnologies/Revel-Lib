package com.reveltechnologies.revel_lib.api.entity;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record EntityGoalSpec(GoalType type, int priority, ResourceId targetEntityType, double speedMultiplier) {
    public enum GoalType {
        FLOAT,
        MELEE_ATTACK,
        RANGED_ATTACK,
        WANDER_RANDOMLY,
        LOOK_AT_PLAYER,
        LOOK_AROUND,
        FLEE_SUN,
        PANIC,
        TARGET_NEAREST
    }

    public EntityGoalSpec {
        Objects.requireNonNull(type, "type");
        if (priority < 0) {
            throw new IllegalArgumentException("priority must be >= 0");
        }
        if (speedMultiplier <= 0.0) {
            throw new IllegalArgumentException("speedMultiplier must be > 0");
        }
    }

    public static EntityGoalSpec of(GoalType type, int priority) {
        return new EntityGoalSpec(type, priority, null, 1.0);
    }

    public static EntityGoalSpec of(GoalType type, int priority, double speedMultiplier) {
        return new EntityGoalSpec(type, priority, null, speedMultiplier);
    }

    public static EntityGoalSpec target(int priority, ResourceId targetEntityType) {
        return new EntityGoalSpec(GoalType.TARGET_NEAREST, priority, Objects.requireNonNull(targetEntityType, "targetEntityType"), 1.0);
    }
}
