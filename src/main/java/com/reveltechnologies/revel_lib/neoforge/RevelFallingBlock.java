package com.reveltechnologies.revel_lib.neoforge;

import com.mojang.serialization.MapCodec;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockEventContext;
import com.reveltechnologies.revel_lib.api.block.BlockSettings;
import com.reveltechnologies.revel_lib.api.block.BlockUseContext;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class RevelFallingBlock extends FallingBlock implements EntityBlock, SimpleWaterloggedBlock {
    private static final MapCodec<RevelFallingBlock> CODEC = BlockBehaviour.simpleCodec(
            props -> new RevelFallingBlock(ResourceId.of("revel_lib", "falling_block"), BlockSettings.defaults(), props)
    );

    private final ResourceId blockId;
    private final BlockSettings settings;
    private final VoxelShape outlineShape;
    private final VoxelShape collisionShape;
    private final VoxelShape interactionShape;

    public RevelFallingBlock(ResourceId blockId, BlockSettings settings) {
        this(blockId, settings, RevelBlock.buildProperties(settings));
    }

    private RevelFallingBlock(ResourceId blockId, BlockSettings settings, BlockBehaviour.Properties props) {
        super(props);
        this.blockId = blockId;
        this.settings = settings;
        this.outlineShape = NeoForgeTypeConverters.toVoxelShape(settings.outlineShape());
        this.collisionShape = NeoForgeTypeConverters.toVoxelShape(settings.collisionShape());
        this.interactionShape = NeoForgeTypeConverters.toVoxelShape(settings.interactionShape());
        if (settings.waterloggable()) {
            this.registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.WATERLOGGED, false));
        }
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return CODEC;
    }

    public ResourceId blockId() {
        return blockId;
    }

    public BlockSettings settings() {
        return settings;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        if (RevelBlock.peekPendingSettings() != null && RevelBlock.peekPendingSettings().waterloggable()) {
            builder.add(BlockStateProperties.WATERLOGGED);
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        if (settings.waterloggable()) {
            FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
            state = state.setValue(BlockStateProperties.WATERLOGGED, fluid.getType() == Fluids.WATER);
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (settings.waterloggable() && state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, dir, neighborState, level, pos, neighborPos);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        if (settings.waterloggable() && state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED)) {
            return Fluids.WATER.getSource(false);
        }
        return super.getFluidState(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return outlineShape;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return collisionShape;
    }

    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return interactionShape;
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        settings.behavior().onAttack(new BlockEventContext(
                new NeoForgeWorldAccess(level),
                blockId,
                NeoForgeTypeConverters.fromBlockPos(pos),
                level.isClientSide
        ));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack[] ref = new ItemStack[]{stack};
        com.reveltechnologies.revel_lib.api.InteractionResult res = settings.behavior().onUse(new BlockUseContext(
                new NeoForgeWorldAccess(level),
                blockId,
                NeoForgeTypeConverters.fromBlockPos(pos),
                NeoForgeTypeConverters.fromDirection(hit.getDirection()),
                level.isClientSide,
                player.isShiftKeyDown(),
                NeoForgeTypeConverters.fromItemStack(stack),
                updated -> {
                    ref[0] = NeoForgeTypeConverters.toItemStack(updated);
                    player.setItemInHand(hand, ref[0]);
                }
        ));
        return switch (res) {
            case SUCCESS -> ItemInteractionResult.SUCCESS;
            case CONSUME -> ItemInteractionResult.CONSUME;
            case FAIL -> ItemInteractionResult.FAIL;
            case PASS -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        com.reveltechnologies.revel_lib.api.InteractionResult res = settings.behavior().onUse(new BlockUseContext(
                new NeoForgeWorldAccess(level),
                blockId,
                NeoForgeTypeConverters.fromBlockPos(pos),
                NeoForgeTypeConverters.fromDirection(hit.getDirection()),
                level.isClientSide,
                player.isShiftKeyDown(),
                ItemStackData.EMPTY,
                ignored -> {}
        ));
        return NeoForgeTypeConverters.toInteractionResult(res);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        settings.behavior().onPlace(new BlockEventContext(
                new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide
        ));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            settings.behavior().onBreak(new BlockEventContext(
                    new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide
            ));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        settings.behavior().onNeighborChanged(new BlockEventContext(
                new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide
        ));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        settings.behavior().onStepOn(new BlockEventContext(
                new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide
        ));
        super.stepOn(level, pos, state, entity);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        settings.behavior().onRandomTick(new BlockEventContext(
                new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), false
        ));
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        settings.behavior().onProjectileHit(new BlockEventContext(
                new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(hit.getBlockPos()), level.isClientSide
        ));
        super.onProjectileHit(level, state, hit, projectile);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        settings.behavior().onExploded(new BlockEventContext(
                new NeoForgeWorldAccess(level), blockId, NeoForgeTypeConverters.fromBlockPos(pos), level.isClientSide
        ));
        super.wasExploded(level, pos, explosion);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (settings.blockEntityType() == null) {
            return null;
        }
        var blockEntityType = NeoForgeRegistryService.getBlockEntityType(settings.blockEntityType());
        var beSettings = NeoForgeRegistryService.getBlockEntitySettings(settings.blockEntityType());
        if (blockEntityType == null || beSettings == null) {
            return null;
        }
        return new RevelBlockEntity(blockEntityType, pos, state, beSettings.factory().get());
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (settings.blockEntityType() == null) {
            return null;
        }
        BlockEntityTypeSettings beSettings = NeoForgeRegistryService.getBlockEntitySettings(settings.blockEntityType());
        if (beSettings == null) {
            return null;
        }
        if (level.isClientSide && beSettings.tickClient()) {
            return (lvl, p, st, be) -> {
                if (be instanceof RevelBlockEntity rbe) {
                    rbe.getInstance().tickClient(new NeoForgeWorldAccess(lvl), NeoForgeTypeConverters.fromBlockPos(p));
                }
            };
        }
        if (!level.isClientSide && beSettings.tickServer()) {
            return (lvl, p, st, be) -> {
                if (be instanceof RevelBlockEntity rbe) {
                    rbe.getInstance().tickServer(new NeoForgeWorldAccess(lvl), NeoForgeTypeConverters.fromBlockPos(p));
                }
            };
        }
        return null;
    }
}
