package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockConnectionSpec;
import com.reveltechnologies.revel_lib.api.block.BlockEventContext;
import com.reveltechnologies.revel_lib.api.block.BlockModelSpec;
import com.reveltechnologies.revel_lib.api.block.BlockSettings;
import com.reveltechnologies.revel_lib.api.block.BlockStateProperty;
import com.reveltechnologies.revel_lib.api.block.BlockStateSnapshot;
import com.reveltechnologies.revel_lib.api.block.BlockUseContext;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.media.ParticleSpawnSpec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class RevelBlock extends Block implements EntityBlock, SimpleWaterloggedBlock {
    private static final ThreadLocal<BlockSettings> PENDING_SETTINGS = new ThreadLocal<>();
    private static final VoxelShape[] PANE_SHAPES = buildHorizontalShapes(7.0, 9.0);
    private static final VoxelShape[] FENCE_SHAPES = buildHorizontalShapes(6.0, 10.0);

    private static VoxelShape[] buildHorizontalShapes(double min, double max) {
        VoxelShape center = Block.box(min, 0.0, min, max, 16.0, max);
        VoxelShape north = Block.box(min, 0.0, 0.0, max, 16.0, max);
        VoxelShape east = Block.box(min, 0.0, min, 16.0, 16.0, max);
        VoxelShape south = Block.box(min, 0.0, min, max, 16.0, 16.0);
        VoxelShape west = Block.box(0.0, 0.0, min, max, 16.0, max);
        VoxelShape[] shapes = new VoxelShape[16];
        for (int mask = 0; mask < 16; mask++) {
            VoxelShape shape = center;
            if ((mask & 1) != 0) shape = Shapes.or(shape, north);
            if ((mask & 2) != 0) shape = Shapes.or(shape, east);
            if ((mask & 4) != 0) shape = Shapes.or(shape, south);
            if ((mask & 8) != 0) shape = Shapes.or(shape, west);
            shapes[mask] = shape;
        }
        return shapes;
    }

    private VoxelShape computePaneLikeShape(BlockState state) {
        int mask = 0;
        if (state.hasProperty(BlockStateProperties.NORTH) && state.getValue(BlockStateProperties.NORTH)) mask |= 1;
        if (state.hasProperty(BlockStateProperties.EAST) && state.getValue(BlockStateProperties.EAST)) mask |= 2;
        if (state.hasProperty(BlockStateProperties.SOUTH) && state.getValue(BlockStateProperties.SOUTH)) mask |= 4;
        if (state.hasProperty(BlockStateProperties.WEST) && state.getValue(BlockStateProperties.WEST)) mask |= 8;
        boolean isFence = settings.model() != null && settings.model().template() == BlockModelSpec.Template.FENCE;
        return isFence ? FENCE_SHAPES[mask] : PANE_SHAPES[mask];
    }

    private final ResourceId blockId;
    private final BlockSettings settings;
    private final VoxelShape outlineShape;
    private final VoxelShape collisionShape;
    private final VoxelShape interactionShape;
    private final Map<String, Property<?>> propertyMap;
    private final Map<String, BlockStateProperty<?>> apiPropertyMap;

    public RevelBlock(ResourceId blockId, BlockSettings settings) {
        super(prepareProperties(settings));
        this.blockId = blockId;
        this.settings = settings;
        this.outlineShape = NeoForgeTypeConverters.toVoxelShape(settings.outlineShape());
        this.collisionShape = NeoForgeTypeConverters.toVoxelShape(settings.collisionShape());
        this.interactionShape = NeoForgeTypeConverters.toVoxelShape(settings.interactionShape());
        this.propertyMap = new LinkedHashMap<>();
        this.apiPropertyMap = new LinkedHashMap<>();
        for (BlockStateProperty<?> apiProp : settings.stateProperties()) {
            this.apiPropertyMap.put(apiProp.name(), apiProp);
            Property<?> mcProp = this.getStateDefinition().getProperty(apiProp.name());
            if (mcProp != null) {
                this.propertyMap.put(apiProp.name(), mcProp);
            }
        }

        BlockState defaultState = this.stateDefinition.any();
        for (BlockStateProperty<?> apiProp : settings.stateProperties()) {
            Property<?> mcProp = this.propertyMap.get(apiProp.name());
            if (mcProp != null) {
                defaultState = applyRawProperty(defaultState, mcProp, apiProp, apiProp.defaultValue());
            }
        }
        if (settings.waterloggable() && defaultState.hasProperty(BlockStateProperties.WATERLOGGED)) {
            defaultState = defaultState.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        if (isSurfaceWire(settings)) {
            if (defaultState.hasProperty(BlockStateProperties.NORTH_REDSTONE)) {
                defaultState = defaultState.setValue(BlockStateProperties.NORTH_REDSTONE, RedstoneSide.NONE);
                defaultState = defaultState.setValue(BlockStateProperties.EAST_REDSTONE, RedstoneSide.NONE);
                defaultState = defaultState.setValue(BlockStateProperties.SOUTH_REDSTONE, RedstoneSide.NONE);
                defaultState = defaultState.setValue(BlockStateProperties.WEST_REDSTONE, RedstoneSide.NONE);
            }
        } else if (isPaneLike(settings)) {
            if (defaultState.hasProperty(BlockStateProperties.NORTH)) {
                defaultState = defaultState.setValue(BlockStateProperties.NORTH, false);
                defaultState = defaultState.setValue(BlockStateProperties.EAST, false);
                defaultState = defaultState.setValue(BlockStateProperties.SOUTH, false);
                defaultState = defaultState.setValue(BlockStateProperties.WEST, false);
            }
        }
        this.registerDefaultState(defaultState);
        PENDING_SETTINGS.remove();
    }

    private static BlockBehaviour.Properties prepareProperties(BlockSettings settings) {
        PENDING_SETTINGS.set(settings);
        return buildProperties(settings);
    }

    public static BlockBehaviour.Properties buildProperties(BlockSettings settings) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .strength(settings.destroyTime(), settings.explosionResistance())
                .friction(settings.friction())
                .speedFactor(settings.speedFactor())
                .jumpFactor(settings.jumpFactor())
                .sound(NeoForgeTypeConverters.toSoundType(settings.soundGroup()))
                .pushReaction(NeoForgeTypeConverters.toPushReaction(settings.pushReaction()));

        if (settings.lightLevelProvider() != null) {
            props.lightLevel(state -> {
                Block block = state.getBlock();
                if (block instanceof RevelBlock rb) {
                    return Math.max(0, Math.min(15, settings.lightLevelProvider().applyAsInt(rb.toSnapshot(state))));
                }
                return settings.lightLevel();
            });
        } else {
            props.lightLevel(state -> settings.lightLevel());
        }
        if (settings.requiresCorrectToolForDrops()) {
            props.requiresCorrectToolForDrops();
        }
        if (settings.noOcclusion()) {
            props.noOcclusion();
        }
        if (settings.noCollision()) {
            props.noCollission();
        }
        if (settings.replaceable()) {
            props.replaceable();
        }
        if (settings.ignitedByLava()) {
            props.ignitedByLava();
        }
        if (settings.randomTicks()) {
            props.randomTicks();
        }
        if (settings.dynamicShape()) {
            props.dynamicShape();
        }
        return props;
    }

    public static BlockSettings peekPendingSettings() {
        return PENDING_SETTINGS.get();
    }

    public static boolean isSurfaceWire(BlockSettings s) {
        if (s == null) {
            return false;
        }
        if (s.model() != null && s.model().template() == BlockModelSpec.Template.SURFACE_WIRE) {
            return true;
        }
        return s.connectionSpec() != null && s.connectionSpec().form() == BlockConnectionSpec.Form.SURFACE_WIRE;
    }

    public static boolean isPaneLike(BlockSettings s) {
        if (s == null || s.model() == null) {
            return false;
        }
        BlockModelSpec.Template t = s.model().template();
        return t == BlockModelSpec.Template.PANE || t == BlockModelSpec.Template.FENCE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        BlockSettings pending = PENDING_SETTINGS.get();
        if (pending == null) {
            return;
        }
        for (BlockStateProperty<?> apiProp : pending.stateProperties()) {
            builder.add(createMcProperty(apiProp));
        }
        if (pending.waterloggable()) {
            builder.add(BlockStateProperties.WATERLOGGED);
        }
        if (isSurfaceWire(pending)) {
            builder.add(
                    BlockStateProperties.NORTH_REDSTONE,
                    BlockStateProperties.EAST_REDSTONE,
                    BlockStateProperties.SOUTH_REDSTONE,
                    BlockStateProperties.WEST_REDSTONE
            );
        } else if (isPaneLike(pending)) {
            builder.add(
                    BlockStateProperties.NORTH,
                    BlockStateProperties.EAST,
                    BlockStateProperties.SOUTH,
                    BlockStateProperties.WEST
            );
        }
    }

    @SuppressWarnings("unchecked")
    private static Property<?> createMcProperty(BlockStateProperty<?> apiProp) {
        return switch (apiProp.kind()) {
            case BOOLEAN -> BooleanProperty.create(apiProp.name());
            case INTEGER -> {
                int min = apiProp.allowedValues().stream().mapToInt(v -> ((Number) v).intValue()).min().orElse(0);
                int max = apiProp.allowedValues().stream().mapToInt(v -> ((Number) v).intValue()).max().orElse(0);
                yield IntegerProperty.create(apiProp.name(), min, max);
            }
            case DIRECTION -> DirectionProperty.create(
                    apiProp.name(),
                    apiProp.allowedValues().stream()
                            .map(v -> NeoForgeTypeConverters.toDirection((com.reveltechnologies.revel_lib.api.Direction) v))
                            .toList()
            );
            case ENUM -> {
                Object first = apiProp.defaultValue();
                Class<?> enumClass = first.getClass();
                if (enumClass.isAnonymousClass() && enumClass.getSuperclass() != null && enumClass.getSuperclass().isEnum()) {
                    enumClass = enumClass.getSuperclass();
                }
                if (StringRepresentable.class.isAssignableFrom(enumClass)) {
                    yield net.minecraft.world.level.block.state.properties.EnumProperty.create(
                            apiProp.name(),
                            (Class) enumClass
                    );
                }
                yield new ApiEnumProperty(apiProp.name(), (Class) enumClass, (Collection) apiProp.allowedValues());
            }
        };
    }

    private static final class ApiEnumProperty<E extends Enum<E>> extends Property<E> {
        private final List<E> values;
        private final Map<String, E> names;

        private ApiEnumProperty(String name, Class<E> valueClass, Collection<E> allowedValues) {
            super(name, valueClass);
            this.values = List.copyOf(allowedValues);
            this.names = new LinkedHashMap<>();
            for (E val : this.values) {
                String serialized = val.name().toLowerCase(Locale.ROOT);
                if (this.names.containsKey(serialized)) {
                    throw new IllegalArgumentException("Multiple values have the same name '" + serialized + "'");
                }
                this.names.put(serialized, val);
            }
        }

        @Override
        public Collection<E> getPossibleValues() {
            return this.values;
        }

        @Override
        public Optional<E> getValue(String name) {
            return Optional.ofNullable(this.names.get(name));
        }

        @Override
        public String getName(E value) {
            return value.name().toLowerCase(Locale.ROOT);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (other instanceof ApiEnumProperty<?> prop && super.equals(other)) {
                return this.values.equals(prop.values) && this.names.equals(prop.names);
            }
            return false;
        }

        @Override
        public int generateHashCode() {
            int i = super.generateHashCode();
            i = 31 * i + this.values.hashCode();
            i = 31 * i + this.names.hashCode();
            return i;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static BlockState applyRawProperty(BlockState state, Property<?> mcProp, BlockStateProperty<?> apiProp, Object value) {
        if (mcProp instanceof BooleanProperty bp && value instanceof Boolean b) {
            return state.setValue(bp, b);
        }
        if (mcProp instanceof IntegerProperty ip && value instanceof Integer i) {
            int min = apiProp.allowedValues().stream().mapToInt(v -> ((Number) v).intValue()).min().orElse(i);
            int max = apiProp.allowedValues().stream().mapToInt(v -> ((Number) v).intValue()).max().orElse(i);
            int clamped = Math.max(min, Math.min(max, i));
            return state.setValue(ip, clamped);
        }
        if (mcProp instanceof DirectionProperty dp && value instanceof com.reveltechnologies.revel_lib.api.Direction d) {
            Direction mcDir = NeoForgeTypeConverters.toDirection(d);
            if (dp.getPossibleValues().contains(mcDir)) {
                return state.setValue(dp, mcDir);
            }
        }
        if ((mcProp instanceof net.minecraft.world.level.block.state.properties.EnumProperty || mcProp instanceof ApiEnumProperty) && value instanceof Enum<?> e) {
            if (mcProp.getPossibleValues().contains(e)) {
                return state.setValue((Property) mcProp, (Comparable) e);
            }
        }
        return state;
    }

    public <T> BlockState applyProperty(BlockState state, BlockStateProperty<T> apiProp, T value) {
        Property<?> mcProp = propertyMap.get(apiProp.name());
        if (mcProp == null) {
            mcProp = state.getBlock().getStateDefinition().getProperty(apiProp.name());
        }
        if (mcProp == null) {
            return state;
        }
        return applyRawProperty(state, mcProp, apiProp, value);
    }

    public BlockStateSnapshot toSnapshot(BlockState state) {
        Map<String, Object> values = new LinkedHashMap<>();
        if (apiPropertyMap != null && propertyMap != null) {
            for (Map.Entry<String, BlockStateProperty<?>> entry : apiPropertyMap.entrySet()) {
                Property<?> mcProp = propertyMap.get(entry.getKey());
                if (mcProp == null || !state.hasProperty(mcProp)) {
                    continue;
                }
                Object raw = state.getValue(mcProp);
                if (raw instanceof Direction d) {
                    values.put(entry.getKey(), NeoForgeTypeConverters.fromDirection(d));
                } else {
                    values.put(entry.getKey(), raw);
                }
            }
        } else {
            BlockSettings activeSettings = this.settings != null ? this.settings : PENDING_SETTINGS.get();
            if (activeSettings != null) {
                for (BlockStateProperty<?> apiProp : activeSettings.stateProperties()) {
                    Property<?> mcProp = state.getProperties().stream()
                            .filter(p -> p.getName().equals(apiProp.name()))
                            .findFirst()
                            .orElse(null);
                    if (mcProp == null) {
                        continue;
                    }
                    Object raw = state.getValue(mcProp);
                    if (raw instanceof Direction d) {
                        values.put(apiProp.name(), NeoForgeTypeConverters.fromDirection(d));
                    } else {
                        values.put(apiProp.name(), raw);
                    }
                }
            } else {
                for (Property<?> mcProp : state.getProperties()) {
                    Object raw = state.getValue(mcProp);
                    if (raw instanceof Direction d) {
                        values.put(mcProp.getName(), NeoForgeTypeConverters.fromDirection(d));
                    } else {
                        values.put(mcProp.getName(), raw);
                    }
                }
            }
        }
        return new BlockStateSnapshot(values);
    }

    public ResourceId blockId() {
        return blockId;
    }

    public BlockSettings settings() {
        return settings;
    }

    public BlockState computeConnectionState(BlockState state, LevelAccessor level, BlockPos pos) {
        if (isSurfaceWire(settings)) {
            BlockConnectionSpec conn = settings.connectionSpec();
            boolean climb = conn != null && conn.climbBlocks();
            BlockPos abovePos = pos.above();
            boolean aboveBlocked = level.getBlockState(abovePos).isRedstoneConductor(level, abovePos);
            state = setRedstoneSide(state, BlockStateProperties.NORTH_REDSTONE, computeWireSide(level, pos, Direction.NORTH, climb, aboveBlocked, conn));
            state = setRedstoneSide(state, BlockStateProperties.EAST_REDSTONE, computeWireSide(level, pos, Direction.EAST, climb, aboveBlocked, conn));
            state = setRedstoneSide(state, BlockStateProperties.SOUTH_REDSTONE, computeWireSide(level, pos, Direction.SOUTH, climb, aboveBlocked, conn));
            state = setRedstoneSide(state, BlockStateProperties.WEST_REDSTONE, computeWireSide(level, pos, Direction.WEST, climb, aboveBlocked, conn));
        } else if (isPaneLike(settings)) {
            state = setBoolProp(state, BlockStateProperties.NORTH, canPaneConnect(level, pos, Direction.NORTH));
            state = setBoolProp(state, BlockStateProperties.EAST, canPaneConnect(level, pos, Direction.EAST));
            state = setBoolProp(state, BlockStateProperties.SOUTH, canPaneConnect(level, pos, Direction.SOUTH));
            state = setBoolProp(state, BlockStateProperties.WEST, canPaneConnect(level, pos, Direction.WEST));
        }
        return state;
    }

    private static BlockState setRedstoneSide(BlockState state, EnumProperty<RedstoneSide> prop, RedstoneSide value) {
        return state.hasProperty(prop) ? state.setValue(prop, value) : state;
    }

    private static BlockState setBoolProp(BlockState state, BooleanProperty prop, boolean value) {
        return state.hasProperty(prop) ? state.setValue(prop, value) : state;
    }

    private boolean canPaneConnect(LevelAccessor level, BlockPos pos, Direction dir) {
        BlockPos neighborPos = pos.relative(dir);
        BlockState neighborState = level.getBlockState(neighborPos);
        return neighborState.getBlock() == this || neighborState.isFaceSturdy(level, neighborPos, dir.getOpposite());
    }

    private RedstoneSide computeWireSide(
            LevelAccessor level,
            BlockPos pos,
            Direction dir,
            boolean climb,
            boolean aboveBlocked,
            @Nullable BlockConnectionSpec conn
    ) {
        BlockPos sidePos = pos.relative(dir);
        BlockState sideState = level.getBlockState(sidePos);
        if (matchesWireNeighbor(sideState, dir.getOpposite(), conn)) {
            return RedstoneSide.SIDE;
        }
        boolean sideSolid = sideState.isRedstoneConductor(level, sidePos);
        if (climb && sideSolid && !aboveBlocked) {
            BlockPos upSidePos = sidePos.above();
            if (matchesWireNeighbor(level.getBlockState(upSidePos), dir.getOpposite(), conn)) {
                return RedstoneSide.UP;
            }
        }
        if (!sideSolid) {
            BlockPos downSidePos = sidePos.below();
            if (matchesWireNeighbor(level.getBlockState(downSidePos), dir.getOpposite(), conn)) {
                return RedstoneSide.SIDE;
            }
        }
        return RedstoneSide.NONE;
    }

    private static boolean matchesWireNeighbor(BlockState neighborState, Direction sideOnNeighbor, @Nullable BlockConnectionSpec conn) {
        if (neighborState.isAir()) {
            return false;
        }
        ResourceId neighborId = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.BLOCK.getKey(neighborState.getBlock()));
        if (conn == null) {
            return neighborState.getBlock() instanceof RevelBlock rb && isSurfaceWire(rb.settings());
        }
        if (conn.sidedNeighborFilter() != null) {
            BlockStateSnapshot snap = neighborState.getBlock() instanceof RevelBlock rb
                    ? rb.toSnapshot(neighborState)
                    : new BlockStateSnapshot(Map.of());
            return conn.sidedNeighborFilter().canConnect(neighborId, snap, NeoForgeTypeConverters.fromDirection(sideOnNeighbor));
        }
        if (conn.neighborFilter() != null) {
            return conn.neighborFilter().test(neighborId);
        }
        return neighborState.getBlock() instanceof RevelBlock rb && isSurfaceWire(rb.settings());
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        if (settings.waterloggable() && state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
            state = state.setValue(BlockStateProperties.WATERLOGGED, fluid.getType() == Fluids.WATER);
        }
        for (BlockStateProperty<?> apiProp : settings.stateProperties()) {
            if (apiProp.kind() == BlockStateProperty.Kind.DIRECTION) {
                Property<?> mcProp = propertyMap.get(apiProp.name());
                if (mcProp instanceof DirectionProperty dp) {
                    Direction horiz = context.getHorizontalDirection().getOpposite();
                    if (dp.getPossibleValues().contains(horiz)) {
                        state = state.setValue(dp, horiz);
                    }
                }
            }
        }
        return computeConnectionState(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        if (settings.waterloggable() && state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED)) {
            return Fluids.WATER.getSource(false);
        }
        return super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos
    ) {
        if (settings.waterloggable() && state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        BlockState updated = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        return computeConnectionState(updated, level, pos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (settings.shapeProvider() != null) {
            return NeoForgeTypeConverters.toVoxelShape(settings.shapeProvider().getShape(toSnapshot(state)));
        }
        if (isPaneLike(settings)) {
            return computePaneLikeShape(state);
        }
        return outlineShape;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!settings.noCollision() && settings.shapeProvider() == null && isPaneLike(settings)) {
            return computePaneLikeShape(state);
        }
        return collisionShape;
    }

    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        if (settings.shapeProvider() == null && isPaneLike(settings)) {
            return computePaneLikeShape(state);
        }
        return interactionShape;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return settings.flammability() > 0 ? settings.flammability() : super.getFlammability(state, level, pos, direction);
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return settings.fireSpread() > 0 ? settings.fireSpread() : super.getFireSpreadSpeed(state, level, pos, direction);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return settings.hasComparatorOutput() || super.hasAnalogOutputSignal(state);
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (settings.hasComparatorOutput()) {
            return Math.max(0, Math.min(15, settings.comparatorOutputProvider().getSignal(
                    new NeoForgeWorldAccess(level),
                    NeoForgeTypeConverters.fromBlockPos(pos),
                    toSnapshot(state)
            )));
        }
        return super.getAnalogOutputSignal(state, level, pos);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return settings.hasRedstoneOutput() || super.isSignalSource(state);
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (settings.hasRedstoneOutput() && level instanceof Level lvl) {
            return Math.max(0, Math.min(15, settings.redstoneOutputProvider().getRedstoneSignal(
                    new NeoForgeWorldAccess(lvl),
                    NeoForgeTypeConverters.fromBlockPos(pos),
                    toSnapshot(state),
                    NeoForgeTypeConverters.fromDirection(direction.getOpposite())
            )));
        }
        return super.getSignal(state, level, pos, direction);
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
        if (settings.redstoneConnectSides() != null && direction != null) {
            return settings.redstoneConnectSides().test(toSnapshot(state), NeoForgeTypeConverters.fromDirection(direction));
        }
        return super.canConnectRedstone(state, level, pos, direction);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (ParticleSpawnSpec spec : settings.ambientParticles()) {
            if (random.nextFloat() <= spec.chance()) {
                ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.get(NeoForgeTypeConverters.toResourceLocation(spec.particleId()));
                if (type instanceof ParticleOptions options) {
                    for (int i = 0; i < spec.count(); i++) {
                        level.addParticle(
                                options,
                                pos.getX() + spec.offsetX(),
                                pos.getY() + spec.offsetY(),
                                pos.getZ() + spec.offsetZ(),
                                spec.velocityX(),
                                spec.velocityY(),
                                spec.velocityZ()
                        );
                    }
                }
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        ItemStackData heldData = NeoForgeTypeConverters.fromItemStack(stack);
        BlockUseContext ctx = new BlockUseContext(
                new NeoForgeWorldAccess(level),
                blockId,
                NeoForgeTypeConverters.fromBlockPos(pos),
                NeoForgeTypeConverters.fromDirection(hit.getDirection()),
                level.isClientSide(),
                player.isShiftKeyDown(),
                heldData,
                updated -> player.setItemInHand(hand, NeoForgeTypeConverters.toItemStack(updated))
        );
        com.reveltechnologies.revel_lib.api.InteractionResult res = settings.behavior().onUse(ctx);
        if (res.consumesAction()) {
            return res == com.reveltechnologies.revel_lib.api.InteractionResult.CONSUME
                    ? ItemInteractionResult.CONSUME
                    : ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        settings.behavior().onAttack(new BlockEventContext(
                new NeoForgeWorldAccess(level),
                blockId,
                NeoForgeTypeConverters.fromBlockPos(pos),
                level.isClientSide()
        ));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (settings.screenId() != null) {
            if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer sp) {
                NeoForgeRegistryService.openContainerScreen(sp, settings.screenId(), pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        settings.behavior().onPlace(new BlockEventContext(new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide()));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            settings.behavior().onBreak(new BlockEventContext(new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide()));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        settings.behavior().onStepOn(new BlockEventContext(new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide()));
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        settings.behavior().onEntityInside(new BlockEventContext(new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        settings.behavior().onNeighborChanged(new BlockEventContext(new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide()));
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        super.wasExploded(level, pos, explosion);
        settings.behavior().onExploded(new BlockEventContext(new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide()));
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        super.onProjectileHit(level, state, hit, projectile);
        settings.behavior().onProjectileHit(new BlockEventContext(new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(hit.getBlockPos()), level.isClientSide()));
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        settings.behavior().onRandomTick(new BlockEventContext(new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), false));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (settings.blockEntityType() == null) {
            return null;
        }
        BlockEntityType<RevelBlockEntity> type = NeoForgeRegistryService.getBlockEntityType(settings.blockEntityType());
        BlockEntityTypeSettings beSettings = NeoForgeRegistryService.getBlockEntitySettings(settings.blockEntityType());
        if (type == null || beSettings == null) {
            return null;
        }
        return new RevelBlockEntity(type, pos, state, beSettings.factory().get());
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (settings.blockEntityType() == null) {
            return null;
        }
        BlockEntityTypeSettings beSettings = NeoForgeRegistryService.getBlockEntitySettings(settings.blockEntityType());
        if (beSettings == null) {
            return null;
        }
        if (level.isClientSide() && beSettings.tickClient()) {
            return (lvl, pos, st, be) -> {
                if (be instanceof RevelBlockEntity rbe) {
                    rbe.getInstance().tickClient(new NeoForgeWorldAccess(lvl), NeoForgeTypeConverters.fromBlockPos(pos));
                }
            };
        }
        if (!level.isClientSide() && beSettings.tickServer()) {
            return (lvl, pos, st, be) -> {
                if (be instanceof RevelBlockEntity rbe) {
                    rbe.getInstance().tickServer(new NeoForgeWorldAccess(lvl), NeoForgeTypeConverters.fromBlockPos(pos));
                }
            };
        }
        return null;
    }
}
