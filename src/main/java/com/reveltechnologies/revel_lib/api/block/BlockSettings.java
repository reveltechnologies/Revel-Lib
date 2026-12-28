package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.media.ParticleSpawnSpec;
import com.reveltechnologies.revel_lib.api.resource.BlockLootSpec;
import com.reveltechnologies.revel_lib.api.resource.BlockbenchModelSpec;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

public final class BlockSettings {
    private final float destroyTime;
    private final float explosionResistance;
    private final boolean requiresCorrectToolForDrops;
    private final MiningTool miningTool;
    private final MiningTier miningTier;
    private final int lightLevel;
    private final ToIntFunction<BlockStateSnapshot> lightLevelProvider;
    private final ToIntFunction<BlockStateSnapshot> tintProvider;
    private final BlockTintProvider blockTintProvider;
    private final BiPredicate<BlockStateSnapshot, Direction> redstoneConnectSides;
    private final RedstoneOutputProvider redstoneOutputProvider;
    private final float friction;
    private final float speedFactor;
    private final float jumpFactor;
    private final boolean noOcclusion;
    private final boolean noCollision;
    private final boolean replaceable;
    private final boolean ignitedByLava;
    private final boolean randomTicks;
    private final List<ResourceId> poiTags;
    private final boolean waterloggable;
    private final boolean connectableByNeighbors;
    private final boolean dynamicShape;
    private final int flammability;
    private final int fireSpread;
    private final float compostChance;
    private final ResourceId strippedBlock;
    private final ResourceId oxidizesTo;
    private final ResourceId waxedBlock;
    private final List<ResourceId> blockTags;
    private final Integer mapColorRgb;
    private final PushReaction pushReaction;
    private final BlockSoundGroup soundGroup;
    private final BlockRenderLayer renderLayer;
    private final BlockShape outlineShape;
    private final BlockShape collisionShape;
    private final BlockShape interactionShape;
    private final BlockModelSpec model;
    private final BlockLootSpec loot;
    private final ResourceId breakParticleTexture;
    private final List<ParticleSpawnSpec> ambientParticles;
    private final boolean registerBlockItem;
    private final ResourceId placedByItem;
    private final ItemSettings blockItemSettings;
    private final ResourceId creativeTab;
    private final BlockBehavior behavior;
    private final List<BlockStateProperty<?>> stateProperties;
    private final BlockShapeProvider shapeProvider;
    private final ResourceId blockEntityType;
    private final ResourceId screenId;
    private final BlockConnectionSpec connectionSpec;
    private final ComparatorOutputProvider comparatorOutputProvider;
    private final boolean fallingBlock;

    private BlockSettings(Builder builder) {
        this.destroyTime = builder.destroyTime;
        this.explosionResistance = builder.explosionResistance;
        this.requiresCorrectToolForDrops = builder.requiresCorrectToolForDrops;
        this.miningTool = builder.miningTool;
        this.miningTier = builder.miningTier;
        this.lightLevel = builder.lightLevel;
        this.lightLevelProvider = builder.lightLevelProvider;
        this.tintProvider = builder.tintProvider;
        this.blockTintProvider = builder.blockTintProvider;
        this.redstoneConnectSides = builder.redstoneConnectSides;
        this.redstoneOutputProvider = builder.redstoneOutputProvider;
        this.friction = builder.friction;
        this.speedFactor = builder.speedFactor;
        this.jumpFactor = builder.jumpFactor;
        this.noOcclusion = builder.noOcclusion;
        this.noCollision = builder.noCollision;
        this.replaceable = builder.replaceable;
        this.ignitedByLava = builder.ignitedByLava;
        this.randomTicks = builder.randomTicks;
        this.poiTags = List.copyOf(builder.poiTags);
        this.waterloggable = builder.waterloggable;
        this.connectableByNeighbors = builder.connectableByNeighbors;
        this.dynamicShape = builder.dynamicShape;
        this.flammability = builder.flammability;
        this.fireSpread = builder.fireSpread;
        this.compostChance = builder.compostChance;
        this.strippedBlock = builder.strippedBlock;
        this.oxidizesTo = builder.oxidizesTo;
        this.waxedBlock = builder.waxedBlock;
        this.blockTags = List.copyOf(builder.blockTags);
        this.mapColorRgb = builder.mapColorRgb;
        this.pushReaction = builder.pushReaction;
        this.soundGroup = builder.soundGroup;
        this.renderLayer = builder.renderLayer;
        this.outlineShape = builder.outlineShape;
        this.collisionShape = builder.collisionShape;
        this.interactionShape = builder.interactionShape;
        this.model = builder.model;
        this.loot = builder.loot;
        this.breakParticleTexture = builder.breakParticleTexture;
        this.ambientParticles = List.copyOf(builder.ambientParticles);
        this.registerBlockItem = builder.registerBlockItem;
        this.placedByItem = builder.placedByItem;
        this.blockItemSettings = builder.blockItemSettings;
        this.creativeTab = builder.creativeTab;
        this.behavior = builder.behavior;
        this.stateProperties = List.copyOf(builder.stateProperties);
        this.shapeProvider = builder.shapeProvider;
        this.blockEntityType = builder.blockEntityType;
        this.screenId = builder.screenId;
        this.connectionSpec = builder.connectionSpec;
        this.comparatorOutputProvider = builder.comparatorOutputProvider;
        this.fallingBlock = builder.fallingBlock;
    }

    public static BlockSettings defaults() {
        return builder().build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public float destroyTime() {
        return destroyTime;
    }

    public float explosionResistance() {
        return explosionResistance;
    }

    public boolean requiresCorrectToolForDrops() {
        return requiresCorrectToolForDrops;
    }

    public MiningTool miningTool() {
        return miningTool;
    }

    public MiningTier miningTier() {
        return miningTier;
    }

    public int lightLevel() {
        return lightLevel;
    }

    public ToIntFunction<BlockStateSnapshot> lightLevelProvider() {
        return lightLevelProvider;
    }

    public ToIntFunction<BlockStateSnapshot> tintProvider() {
        return tintProvider;
    }

    public BlockTintProvider blockTintProvider() {
        return blockTintProvider;
    }

    public BiPredicate<BlockStateSnapshot, Direction> redstoneConnectSides() {
        return redstoneConnectSides;
    }

    public RedstoneOutputProvider redstoneOutputProvider() {
        return redstoneOutputProvider;
    }

    public boolean hasRedstoneOutput() {
        return redstoneOutputProvider != null;
    }

    public float friction() {
        return friction;
    }

    public float speedFactor() {
        return speedFactor;
    }

    public float jumpFactor() {
        return jumpFactor;
    }

    public boolean noOcclusion() {
        return noOcclusion;
    }

    public boolean noCollision() {
        return noCollision;
    }

    public boolean replaceable() {
        return replaceable;
    }

    public boolean ignitedByLava() {
        return ignitedByLava;
    }

    public boolean randomTicks() {
        return randomTicks;
    }

    public boolean dynamicShape() {
        return dynamicShape;
    }

    public Integer mapColorRgb() {
        return mapColorRgb;
    }

    public PushReaction pushReaction() {
        return pushReaction;
    }

    public BlockSoundGroup soundGroup() {
        return soundGroup;
    }

    public BlockRenderLayer renderLayer() {
        return renderLayer;
    }

    public BlockShape outlineShape() {
        return outlineShape;
    }

    public BlockShape collisionShape() {
        return collisionShape;
    }

    public BlockShape interactionShape() {
        return interactionShape;
    }

    public BlockModelSpec model() {
        return model;
    }

    public BlockLootSpec loot() {
        return loot;
    }

    public ResourceId breakParticleTexture() {
        return breakParticleTexture;
    }

    public List<ParticleSpawnSpec> ambientParticles() {
        return ambientParticles;
    }

    public boolean registerBlockItem() {
        return registerBlockItem;
    }

    public ResourceId placedByItem() {
        return placedByItem;
    }

    public ItemSettings blockItemSettings() {
        return blockItemSettings;
    }

    public ResourceId creativeTab() {
        return creativeTab;
    }

    public BlockBehavior behavior() {
        return behavior;
    }

    public List<BlockStateProperty<?>> stateProperties() {
        return stateProperties;
    }

    public BlockShapeProvider shapeProvider() {
        return shapeProvider;
    }

    public ResourceId blockEntityType() {
        return blockEntityType;
    }

    public ResourceId screenId() {
        return screenId;
    }

    public BlockConnectionSpec connectionSpec() {
        return connectionSpec;
    }

    public ComparatorOutputProvider comparatorOutputProvider() {
        return comparatorOutputProvider;
    }

    public boolean hasComparatorOutput() {
        return comparatorOutputProvider != null;
    }

    public List<ResourceId> poiTags() {
        return poiTags;
    }

    public boolean waterloggable() {
        return waterloggable;
    }

    public boolean connectableByNeighbors() {
        return connectableByNeighbors;
    }

    public int flammability() {
        return flammability;
    }

    public int fireSpread() {
        return fireSpread;
    }

    public float compostChance() {
        return compostChance;
    }

    public ResourceId strippedBlock() {
        return strippedBlock;
    }

    public ResourceId oxidizesTo() {
        return oxidizesTo;
    }

    public ResourceId waxedBlock() {
        return waxedBlock;
    }

    public List<ResourceId> blockTags() {
        return blockTags;
    }

    public boolean fallingBlock() {
        return fallingBlock;
    }

    public static final class Builder {
        private float destroyTime = 1.5f;
        private float explosionResistance = 6.0f;
        private boolean requiresCorrectToolForDrops = false;
        private MiningTool miningTool = MiningTool.NONE;
        private MiningTier miningTier = MiningTier.NONE;
        private int lightLevel = 0;
        private ToIntFunction<BlockStateSnapshot> lightLevelProvider;
        private ToIntFunction<BlockStateSnapshot> tintProvider;
        private BlockTintProvider blockTintProvider;
        private BiPredicate<BlockStateSnapshot, Direction> redstoneConnectSides;
        private RedstoneOutputProvider redstoneOutputProvider;
        private float friction = 0.6f;
        private float speedFactor = 1.0f;
        private float jumpFactor = 1.0f;
        private boolean noOcclusion = false;
        private boolean noCollision = false;
        private boolean replaceable = false;
        private boolean ignitedByLava = false;
        private boolean randomTicks = false;
        private final List<ResourceId> poiTags = new ArrayList<>();
        private boolean waterloggable = false;
        private boolean connectableByNeighbors = true;
        private boolean dynamicShape = false;
        private int flammability = 0;
        private int fireSpread = 0;
        private float compostChance = 0.0f;
        private ResourceId strippedBlock;
        private ResourceId oxidizesTo;
        private ResourceId waxedBlock;
        private final List<ResourceId> blockTags = new ArrayList<>();
        private Integer mapColorRgb;
        private PushReaction pushReaction = PushReaction.NORMAL;
        private BlockSoundGroup soundGroup = BlockSoundGroup.STONE;
        private BlockRenderLayer renderLayer = BlockRenderLayer.SOLID;
        private BlockShape outlineShape = BlockShape.fullCube();
        private BlockShape collisionShape;
        private BlockShape interactionShape;
        private BlockModelSpec model;
        private BlockLootSpec loot;
        private ResourceId breakParticleTexture;
        private final List<ParticleSpawnSpec> ambientParticles = new ArrayList<>();
        private boolean registerBlockItem = true;
        private ResourceId placedByItem;
        private ItemSettings blockItemSettings = ItemSettings.defaults();
        private ResourceId creativeTab;
        private BlockBehavior behavior = BlockBehavior.NONE;
        private final List<BlockStateProperty<?>> stateProperties = new ArrayList<>();
        private BlockShapeProvider shapeProvider;
        private ResourceId blockEntityType;
        private ResourceId screenId;
        private BlockConnectionSpec connectionSpec;
        private ComparatorOutputProvider comparatorOutputProvider;
        private boolean fallingBlock = false;

        public Builder strength(float destroyTime, float explosionResistance) {
            this.destroyTime = destroyTime;
            this.explosionResistance = explosionResistance;
            return this;
        }

        public Builder strength(float strength) {
            return strength(strength, strength);
        }

        public Builder instabreak() {
            return strength(0.0f, 0.0f);
        }

        public Builder indestructible() {
            return strength(-1.0f, 3600000.0f);
        }

        public Builder requiresCorrectToolForDrops(boolean required) {
            this.requiresCorrectToolForDrops = required;
            return this;
        }

        public Builder requiresCorrectToolForDrops() {
            return requiresCorrectToolForDrops(true);
        }

        public Builder miningTool(MiningTool tool) {
            this.miningTool = Objects.requireNonNull(tool, "tool");
            return this;
        }

        public Builder miningTier(MiningTier tier) {
            this.miningTier = Objects.requireNonNull(tier, "tier");
            return this;
        }

        public Builder lightLevel(int lightLevel) {
            if (lightLevel < 0 || lightLevel > 15) {
                throw new IllegalArgumentException("lightLevel must be in [0, 15]");
            }
            this.lightLevel = lightLevel;
            return this;
        }

        public Builder lightLevelProvider(ToIntFunction<BlockStateSnapshot> lightLevelProvider) {
            this.lightLevelProvider = lightLevelProvider;
            return this;
        }

        public Builder tintProvider(ToIntFunction<BlockStateSnapshot> tintProvider) {
            this.tintProvider = tintProvider;
            this.blockTintProvider = tintProvider != null
                    ? (state, tintIndex) -> tintIndex == 0 ? tintProvider.applyAsInt(state) : 0xFFFFFF
                    : null;
            return this;
        }

        public Builder tintProvider(BlockTintProvider blockTintProvider) {
            this.blockTintProvider = blockTintProvider;
            this.tintProvider = blockTintProvider != null
                    ? state -> blockTintProvider.getTintRgb(state, 0)
                    : null;
            return this;
        }

        public Builder redstoneConnectSides(BiPredicate<BlockStateSnapshot, Direction> redstoneConnectSides) {
            this.redstoneConnectSides = redstoneConnectSides;
            return this;
        }

        public Builder redstoneOutput(RedstoneOutputProvider redstoneOutputProvider) {
            this.redstoneOutputProvider = redstoneOutputProvider;
            return this;
        }

        public Builder friction(float friction) {
            this.friction = friction;
            return this;
        }

        public Builder speedFactor(float speedFactor) {
            this.speedFactor = speedFactor;
            return this;
        }

        public Builder jumpFactor(float jumpFactor) {
            this.jumpFactor = jumpFactor;
            return this;
        }

        public Builder noOcclusion(boolean noOcclusion) {
            this.noOcclusion = noOcclusion;
            return this;
        }

        public Builder noOcclusion() {
            return noOcclusion(true);
        }

        public Builder noCollision(boolean noCollision) {
            this.noCollision = noCollision;
            return this;
        }

        public Builder noCollision() {
            return noCollision(true);
        }

        public Builder replaceable(boolean replaceable) {
            this.replaceable = replaceable;
            return this;
        }

        public Builder ignitedByLava(boolean ignitedByLava) {
            this.ignitedByLava = ignitedByLava;
            return this;
        }

        public Builder randomTicks(boolean randomTicks) {
            this.randomTicks = randomTicks;
            return this;
        }

        public Builder dynamicShape(boolean dynamicShape) {
            this.dynamicShape = dynamicShape;
            return this;
        }

        public Builder mapColorRgb(int rgb) {
            this.mapColorRgb = rgb & 0xFFFFFF;
            return this;
        }

        public Builder pushReaction(PushReaction pushReaction) {
            this.pushReaction = Objects.requireNonNull(pushReaction, "pushReaction");
            return this;
        }

        public Builder soundGroup(BlockSoundGroup soundGroup) {
            this.soundGroup = Objects.requireNonNull(soundGroup, "soundGroup");
            return this;
        }

        public Builder renderLayer(BlockRenderLayer renderLayer) {
            this.renderLayer = Objects.requireNonNull(renderLayer, "renderLayer");
            return this;
        }

        public Builder shape(BlockShape shape) {
            this.outlineShape = Objects.requireNonNull(shape, "shape");
            if (!shape.isFullCube()) {
                this.noOcclusion = true;
            }
            return this;
        }

        public Builder collisionShape(BlockShape collisionShape) {
            this.collisionShape = Objects.requireNonNull(collisionShape, "collisionShape");
            return this;
        }

        public Builder interactionShape(BlockShape interactionShape) {
            this.interactionShape = Objects.requireNonNull(interactionShape, "interactionShape");
            return this;
        }

        public Builder model(BlockModelSpec model) {
            this.model = model;
            return this;
        }

        public Builder cubeAll(ResourceId texture) {
            return model(BlockModelSpec.cubeAll(texture));
        }

        public Builder orientable(ResourceId front, ResourceId side, ResourceId top) {
            return model(BlockModelSpec.orientable(front, side, top));
        }

        public Builder slabModel(ResourceId texture) {
            return model(BlockModelSpec.slab(texture));
        }

        public Builder stairsModel(ResourceId texture) {
            return model(BlockModelSpec.stairs(texture));
        }

        public Builder wallModel(ResourceId texture) {
            return model(BlockModelSpec.wall(texture));
        }

        public Builder fenceModel(ResourceId texture) {
            return model(BlockModelSpec.fence(texture));
        }

        public Builder paneModel(ResourceId texture) {
            return model(BlockModelSpec.pane(texture));
        }

        public Builder paneModel(ResourceId paneTexture, ResourceId edgeTexture) {
            return model(BlockModelSpec.pane(paneTexture, edgeTexture));
        }

        public Builder carpetModel(ResourceId texture) {
            return model(BlockModelSpec.carpet(texture));
        }

        public Builder crossModel(ResourceId texture) {
            return model(BlockModelSpec.cross(texture));
        }

        public Builder surfaceWireModel() {
            return model(BlockModelSpec.surfaceWire());
        }

        public Builder blockbenchModel(BlockbenchModelSpec spec) {
            return model(BlockModelSpec.blockbench(spec));
        }

        public Builder loot(BlockLootSpec loot) {
            this.loot = Objects.requireNonNull(loot, "loot");
            return this;
        }

        public Builder dropsSelf() {
            return loot(BlockLootSpec.dropSelf());
        }

        public Builder dropsItem(ResourceId itemId) {
            return loot(BlockLootSpec.dropItem(itemId));
        }

        public Builder dropsNothing() {
            return loot(BlockLootSpec.none());
        }

        public Builder dropsOre(ResourceId itemId) {
            return loot(BlockLootSpec.dropOre(itemId));
        }

        public Builder dropsOre(ResourceId itemId, int minCount, int maxCount, boolean fortune) {
            return loot(BlockLootSpec.dropOre(itemId, minCount, maxCount, fortune));
        }

        public Builder breakParticleTexture(ResourceId texture) {
            this.breakParticleTexture = texture;
            return this;
        }

        public Builder addAmbientParticle(ParticleSpawnSpec particle) {
            this.ambientParticles.add(Objects.requireNonNull(particle, "particle"));
            return this;
        }

        public Builder ambientParticles(List<ParticleSpawnSpec> particles) {
            this.ambientParticles.clear();
            if (particles != null) {
                particles.forEach(this::addAmbientParticle);
            }
            return this;
        }

        public Builder registerBlockItem(boolean registerBlockItem) {
            this.registerBlockItem = registerBlockItem;
            return this;
        }

        public Builder placedByItem(ResourceId itemId) {
            this.placedByItem = Objects.requireNonNull(itemId, "itemId");
            this.registerBlockItem = false;
            return this;
        }

        public Builder blockItemSettings(ItemSettings settings) {
            this.blockItemSettings = Objects.requireNonNull(settings, "settings");
            return this;
        }

        public Builder creativeTab(ResourceId creativeTab) {
            this.creativeTab = creativeTab;
            return this;
        }

        public Builder behavior(BlockBehavior behavior) {
            this.behavior = Objects.requireNonNull(behavior, "behavior");
            return this;
        }

        public Builder addStateProperty(BlockStateProperty<?> property) {
            this.stateProperties.add(Objects.requireNonNull(property, "property"));
            return this;
        }

        public Builder shapeProvider(BlockShapeProvider shapeProvider) {
            this.shapeProvider = shapeProvider;
            if (shapeProvider != null) {
                this.dynamicShape = true;
                this.noOcclusion = true;
            }
            return this;
        }

        public Builder blockEntity(ResourceId blockEntityType) {
            this.blockEntityType = blockEntityType;
            return this;
        }

        public Builder screen(ResourceId screenId) {
            this.screenId = screenId;
            return this;
        }

        public Builder comparatorOutput(ComparatorOutputProvider comparatorOutputProvider) {
            this.comparatorOutputProvider = comparatorOutputProvider;
            return this;
        }

        public Builder addPoiTag(ResourceId poiTag) {
            this.poiTags.add(Objects.requireNonNull(poiTag, "poiTag"));
            return this;
        }

        public Builder poiTags(List<ResourceId> poiTags) {
            this.poiTags.clear();
            if (poiTags != null) {
                poiTags.forEach(this::addPoiTag);
            }
            return this;
        }

        public Builder waterloggable(boolean waterloggable) {
            this.waterloggable = waterloggable;
            return this;
        }

        public Builder waterloggable() {
            return waterloggable(true);
        }

        public Builder connectableByNeighbors(boolean connectableByNeighbors) {
            this.connectableByNeighbors = connectableByNeighbors;
            return this;
        }

        public Builder flammability(int flammability, int fireSpread) {
            if (flammability < 0 || fireSpread < 0) {
                throw new IllegalArgumentException("flammability and fireSpread must be >= 0");
            }
            this.flammability = flammability;
            this.fireSpread = fireSpread;
            return this;
        }

        public Builder compostChance(float compostChance) {
            if (compostChance < 0.0f || compostChance > 1.0f) {
                throw new IllegalArgumentException("compostChance must be in [0, 1]");
            }
            this.compostChance = compostChance;
            return this;
        }

        public Builder strippedBlock(ResourceId strippedBlock) {
            this.strippedBlock = strippedBlock;
            return this;
        }

        public Builder oxidizesTo(ResourceId oxidizesTo) {
            this.oxidizesTo = oxidizesTo;
            return this;
        }

        public Builder waxedBlock(ResourceId waxedBlock) {
            this.waxedBlock = waxedBlock;
            return this;
        }

        public Builder addTag(ResourceId tagId) {
            this.blockTags.add(Objects.requireNonNull(tagId, "tagId"));
            return this;
        }

        public Builder addTags(ResourceId... tagIds) {
            Objects.requireNonNull(tagIds, "tagIds");
            for (ResourceId tagId : tagIds) {
                addTag(tagId);
            }
            return this;
        }

        public Builder blockTags(List<ResourceId> tags) {
            this.blockTags.clear();
            if (tags != null) {
                tags.forEach(this::addTag);
            }
            return this;
        }

        public Builder connection(BlockConnectionSpec connectionSpec) {
            this.connectionSpec = connectionSpec;
            if (connectionSpec != null) {
                this.dynamicShape = true;
                this.noOcclusion = true;
            }
            return this;
        }

        public Builder fallingBlock(boolean fallingBlock) {
            this.fallingBlock = fallingBlock;
            return this;
        }

        public Builder fallingBlock() {
            return fallingBlock(true);
        }

        public BlockSettings build() {
            if (this.collisionShape == null) {
                this.collisionShape = this.noCollision ? BlockShape.empty() : this.outlineShape;
            }
            if (this.interactionShape == null) {
                this.interactionShape = this.outlineShape;
            }
            if (this.loot == null) {
                if (this.placedByItem != null) {
                    this.loot = BlockLootSpec.dropItem(this.placedByItem);
                } else if (this.registerBlockItem) {
                    this.loot = BlockLootSpec.dropSelf();
                } else {
                    this.loot = BlockLootSpec.none();
                }
            }
            return new BlockSettings(this);
        }
    }
}
