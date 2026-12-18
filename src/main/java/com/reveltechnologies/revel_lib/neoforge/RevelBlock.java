package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockEventContext;
import com.reveltechnologies.revel_lib.api.block.BlockSettings;
import com.reveltechnologies.revel_lib.api.block.BlockUseContext;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.media.ParticleSpawnSpec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class RevelBlock extends Block implements EntityBlock {
    private final ResourceId blockId;
    private final BlockSettings settings;
    private final VoxelShape outlineShape;
    private final VoxelShape collisionShape;
    private final VoxelShape interactionShape;

    public RevelBlock(ResourceId blockId, BlockSettings settings) {
        super(buildProperties(settings));
        this.blockId = blockId;
        this.settings = settings;
        this.outlineShape = NeoForgeTypeConverters.toVoxelShape(settings.outlineShape());
        this.collisionShape = NeoForgeTypeConverters.toVoxelShape(settings.collisionShape());
        this.interactionShape = NeoForgeTypeConverters.toVoxelShape(settings.interactionShape());
    }

    private static BlockBehaviour.Properties buildProperties(BlockSettings settings) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .strength(settings.destroyTime(), settings.explosionResistance())
                .lightLevel(state -> settings.lightLevel())
                .friction(settings.friction())
                .speedFactor(settings.speedFactor())
                .jumpFactor(settings.jumpFactor())
                .sound(NeoForgeTypeConverters.toSoundType(settings.soundGroup()))
                .pushReaction(NeoForgeTypeConverters.toPushReaction(settings.pushReaction()));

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

    public BlockSettings settings() {
        return settings;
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (settings.screenId() != null) {
            if (level.isClientSide()) {
                RevelClientBridge.openScreen(settings.screenId(), level, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        BlockUseContext ctx = new BlockUseContext(
                new NeoForgeWorldAccess(level),
                blockId,
                NeoForgeTypeConverters.fromBlockPos(pos),
                NeoForgeTypeConverters.fromDirection(hit.getDirection()),
                level.isClientSide(),
                player.isShiftKeyDown()
        );
        com.reveltechnologies.revel_lib.api.InteractionResult res = settings.behavior().onUse(ctx);
        if (res.consumesAction()) {
            return NeoForgeTypeConverters.toInteractionResult(res);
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
