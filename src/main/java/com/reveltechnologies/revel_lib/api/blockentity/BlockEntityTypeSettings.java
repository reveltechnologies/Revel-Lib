package com.reveltechnologies.revel_lib.api.blockentity;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.render.BlockEntityRenderer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class BlockEntityTypeSettings {
    private final Supplier<BlockEntityInstance> factory;
    private final List<ResourceId> validBlocks;
    private final boolean tickServer;
    private final boolean tickClient;
    private final BlockEntityRenderer renderer;

    private BlockEntityTypeSettings(Builder builder) {
        this.factory = builder.factory;
        this.validBlocks = List.copyOf(builder.validBlocks);
        this.tickServer = builder.tickServer;
        this.tickClient = builder.tickClient;
        this.renderer = builder.renderer;
    }

    public static Builder builder(Supplier<BlockEntityInstance> factory) {
        return new Builder(factory);
    }

    public Supplier<BlockEntityInstance> factory() {
        return factory;
    }

    public List<ResourceId> validBlocks() {
        return validBlocks;
    }

    public boolean tickServer() {
        return tickServer;
    }

    public boolean tickClient() {
        return tickClient;
    }

    public BlockEntityRenderer renderer() {
        return renderer;
    }

    public static final class Builder {
        private final Supplier<BlockEntityInstance> factory;
        private final List<ResourceId> validBlocks = new ArrayList<>();
        private boolean tickServer = true;
        private boolean tickClient = false;
        private BlockEntityRenderer renderer;

        public Builder(Supplier<BlockEntityInstance> factory) {
            this.factory = Objects.requireNonNull(factory, "factory");
        }

        public Builder addBlock(ResourceId blockId) {
            this.validBlocks.add(Objects.requireNonNull(blockId, "blockId"));
            return this;
        }

        public Builder validBlocks(ResourceId... blockIds) {
            Objects.requireNonNull(blockIds, "blockIds");
            for (ResourceId id : blockIds) {
                addBlock(id);
            }
            return this;
        }

        public Builder tickServer(boolean tickServer) {
            this.tickServer = tickServer;
            return this;
        }

        public Builder tickClient(boolean tickClient) {
            this.tickClient = tickClient;
            return this;
        }

        public Builder renderer(BlockEntityRenderer renderer) {
            this.renderer = renderer;
            return this;
        }

        public BlockEntityTypeSettings build() {
            return new BlockEntityTypeSettings(this);
        }
    }
}
