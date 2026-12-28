package com.reveltechnologies.revel_lib.api.entity;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record EntityAllianceSpec(
        boolean active,
        UUID ownerUuid,
        Set<UUID> alliedPlayers,
        boolean protectOwner,
        boolean protectAlliesFromFriendlyFire,
        boolean preventOwnerFriendlyFire,
        boolean disableHostileTargeting,
        boolean suppressIdleHostileActions,
        boolean preventSleepBlocking
) {
    public static final EntityAllianceSpec INACTIVE = new EntityAllianceSpec(
            false, null, Set.of(), false, false, false, false, false, false
    );

    public EntityAllianceSpec {
        alliedPlayers = alliedPlayers == null ? Set.of() : Set.copyOf(alliedPlayers);
    }

    public boolean isAlliedPlayer(UUID playerUuid) {
        if (playerUuid == null) {
            return false;
        }
        return playerUuid.equals(ownerUuid) || alliedPlayers.contains(playerUuid);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private boolean active = true;
        private UUID ownerUuid;
        private final Set<UUID> alliedPlayers = new LinkedHashSet<>();
        private boolean protectOwner = true;
        private boolean protectAlliesFromFriendlyFire = true;
        private boolean preventOwnerFriendlyFire = false;
        private boolean disableHostileTargeting = true;
        private boolean suppressIdleHostileActions = true;
        private boolean preventSleepBlocking = true;

        public Builder active(boolean active) {
            this.active = active;
            return this;
        }

        public Builder ownerUuid(UUID ownerUuid) {
            this.ownerUuid = ownerUuid;
            return this;
        }

        public Builder addAlliedPlayer(UUID playerUuid) {
            this.alliedPlayers.add(Objects.requireNonNull(playerUuid, "playerUuid"));
            return this;
        }

        public Builder alliedPlayers(Set<UUID> alliedPlayers) {
            this.alliedPlayers.clear();
            if (alliedPlayers != null) {
                this.alliedPlayers.addAll(alliedPlayers);
            }
            return this;
        }

        public Builder protectOwner(boolean protectOwner) {
            this.protectOwner = protectOwner;
            return this;
        }

        public Builder protectAlliesFromFriendlyFire(boolean protectAlliesFromFriendlyFire) {
            this.protectAlliesFromFriendlyFire = protectAlliesFromFriendlyFire;
            return this;
        }

        public Builder preventOwnerFriendlyFire(boolean preventOwnerFriendlyFire) {
            this.preventOwnerFriendlyFire = preventOwnerFriendlyFire;
            return this;
        }

        public Builder disableHostileTargeting(boolean disableHostileTargeting) {
            this.disableHostileTargeting = disableHostileTargeting;
            return this;
        }

        public Builder suppressIdleHostileActions(boolean suppressIdleHostileActions) {
            this.suppressIdleHostileActions = suppressIdleHostileActions;
            return this;
        }

        public Builder preventSleepBlocking(boolean preventSleepBlocking) {
            this.preventSleepBlocking = preventSleepBlocking;
            return this;
        }

        public EntityAllianceSpec build() {
            return new EntityAllianceSpec(
                    active,
                    ownerUuid,
                    alliedPlayers,
                    protectOwner,
                    protectAlliesFromFriendlyFire,
                    preventOwnerFriendlyFire,
                    disableHostileTargeting,
                    suppressIdleHostileActions,
                    preventSleepBlocking
            );
        }
    }
}
