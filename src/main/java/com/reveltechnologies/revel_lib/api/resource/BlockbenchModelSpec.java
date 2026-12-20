package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
public final class BlockbenchModelSpec {
    public record PartGroup(String partName, String groupName, boolean stripRotations) {
        public PartGroup {
            Objects.requireNonNull(partName, "partName");
            Objects.requireNonNull(groupName, "groupName");
            if (partName.isBlank()) {
                throw new IllegalArgumentException("partName must not be blank");
            }
            if (groupName.isBlank()) {
                throw new IllegalArgumentException("groupName must not be blank");
            }
        }
    }

    private final ResourceId assetId;
    private final ResourceId textureId;
    private final String baseGroup;
    private final List<PartGroup> partGroups;
    private final String stateTextureProperty;
    private final Map<String, ResourceId> stateTextures;
    private final boolean autoBlockState;
    private final boolean autoItemModel;

    private BlockbenchModelSpec(Builder builder) {
        this.assetId = builder.assetId;
        this.textureId = builder.textureId != null ? builder.textureId : builder.assetId;
        this.baseGroup = builder.baseGroup;
        this.partGroups = List.copyOf(builder.partGroups);
        this.stateTextureProperty = builder.stateTextureProperty;
        this.stateTextures = Map.copyOf(builder.stateTextures);
        this.autoBlockState = builder.autoBlockState;
        this.autoItemModel = builder.autoItemModel;
    }
    public static Builder builder(ResourceId assetId) {
        return new Builder(assetId);
    }
    public static BlockbenchModelSpec simple(String namespace, String name) {
        return builder(ResourceId.of(namespace, "blocks/" + name)).build();
    }
    public static Builder forBlock(ResourceId blockId) {
        Objects.requireNonNull(blockId, "blockId");
        return builder(ResourceId.of(blockId.namespace(), "blocks/" + blockId.path()));
    }
    public static ResourceId partModelId(ResourceId blockId, String partName) {
        Objects.requireNonNull(blockId, "blockId");
        Objects.requireNonNull(partName, "partName");
        return ResourceId.of(blockId.namespace(), "block/" + blockId.path() + "_" + partName);
    }
    public static ResourceId partModelId(ResourceId blockId, String partName, String stateValue) {
        Objects.requireNonNull(blockId, "blockId");
        Objects.requireNonNull(partName, "partName");
        Objects.requireNonNull(stateValue, "stateValue");
        return ResourceId.of(blockId.namespace(), "block/" + blockId.path() + "_" + partName + "_" + stateValue);
    }

    public ResourceId assetId() {
        return assetId;
    }

    public ResourceId textureId() {
        return textureId;
    }
    public String modelResourcePath() {
        return assetId.path().endsWith(".json") ? assetId.path() : assetId.path() + ".json";
    }
    public String textureResourcePath() {
        return textureId.path().endsWith(".png") ? textureId.path() : textureId.path() + ".png";
    }

    public String baseGroup() {
        return baseGroup;
    }

    public List<PartGroup> partGroups() {
        return partGroups;
    }

    public String stateTextureProperty() {
        return stateTextureProperty;
    }

    public Map<String, ResourceId> stateTextures() {
        return stateTextures;
    }

    public boolean autoBlockState() {
        return autoBlockState;
    }

    public boolean autoItemModel() {
        return autoItemModel;
    }

    public static final class Builder {
        private final ResourceId assetId;
        private ResourceId textureId;
        private String baseGroup;
        private final List<PartGroup> partGroups = new ArrayList<>();
        private String stateTextureProperty;
        private final Map<String, ResourceId> stateTextures = new LinkedHashMap<>();
        private boolean autoBlockState = true;
        private boolean autoItemModel = true;

        public Builder(ResourceId assetId) {
            this.assetId = Objects.requireNonNull(assetId, "assetId");
        }

        public Builder texture(ResourceId textureId) {
            this.textureId = Objects.requireNonNull(textureId, "textureId");
            return this;
        }

        public Builder baseGroup(String groupName) {
            this.baseGroup = Objects.requireNonNull(groupName, "groupName");
            return this;
        }

        public Builder partGroup(String partName, String groupName) {
            return partGroup(partName, groupName, true);
        }

        public Builder partGroup(String partName, String groupName, boolean stripRotations) {
            this.partGroups.add(new PartGroup(partName, groupName, stripRotations));
            return this;
        }
        public Builder stateTexture(String propertyName, String propertyValue, ResourceId textureId) {
            Objects.requireNonNull(propertyName, "propertyName");
            Objects.requireNonNull(propertyValue, "propertyValue");
            Objects.requireNonNull(textureId, "textureId");
            if (this.stateTextureProperty != null && !this.stateTextureProperty.equals(propertyName)) {
                throw new IllegalArgumentException("Only one stateTextureProperty is supported per BlockbenchModelSpec");
            }
            this.stateTextureProperty = propertyName;
            this.stateTextures.put(propertyValue, textureId);
            return this;
        }

        public Builder autoBlockState(boolean autoBlockState) {
            this.autoBlockState = autoBlockState;
            return this;
        }

        public Builder autoItemModel(boolean autoItemModel) {
            this.autoItemModel = autoItemModel;
            return this;
        }

        public BlockbenchModelSpec build() {
            return new BlockbenchModelSpec(this);
        }
    }
}
