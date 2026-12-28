package com.reveltechnologies.revel_lib.neoforge.mixin;

import com.reveltechnologies.revel_lib.neoforge.NeoForgeRegistryService;
import com.reveltechnologies.revel_lib.neoforge.NeoForgeTypeConverters;
import com.reveltechnologies.revel_lib.neoforge.RevelEntityManager;
import com.reveltechnologies.revel_lib.neoforge.RevelEntityStateHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class RevelEntityMixin implements RevelEntityStateHolder {

    @Unique
    private boolean revel$stateChecked;

    @Unique
    private RevelEntityManager.EntityState revel$state;

    @Override
    public boolean revel$isStateChecked() {
        return revel$stateChecked;
    }

    @Override
    public void revel$setStateChecked(boolean checked) {
        this.revel$stateChecked = checked;
    }

    @Override
    public RevelEntityManager.EntityState revel$getState() {
        return revel$state;
    }

    @Override
    public void revel$setState(RevelEntityManager.EntityState state) {
        this.revel$state = state;
    }

    @Inject(method = "isAlliedTo(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void revel$isAlliedTo(Entity other, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (RevelEntityManager.areEntitiesAllied(self, other)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isDiscrete", at = @At("HEAD"), cancellable = true)
    private void revel$isDiscrete(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(self);
        if (state != null && state.visualProfile.active() && state.visualProfile.forceSittingPose()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "getPassengerAttachmentPoint(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/EntityDimensions;F)Lnet/minecraft/world/phys/Vec3;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void revel$getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale, CallbackInfoReturnable<Vec3> cir) {
        Entity self = (Entity) (Object) this;
        if (self instanceof EnderDragon dragon) {
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(dragon);
            if (state != null && state.mountProfile.enabled()) {
                cir.setReturnValue(new Vec3(0.0, 1.85, 0.0));
            }
        }
    }

    @Inject(
            method = "spawnAtLocation(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void revel$preserveFallingBlockEntityData(ItemLike itemLike, CallbackInfoReturnable<ItemEntity> cir) {
        Entity self = (Entity) (Object) this;
        if (self instanceof FallingBlockEntity falling && falling.blockData != null && !falling.blockData.isEmpty()) {
            Block block = falling.getBlockState().getBlock();
            if (NeoForgeRegistryService.isRevelBlock(block)) {
                ItemStack stack = new ItemStack(itemLike);
                if (falling.blockData.contains("revel_data")) {
                    CompoundTag custom = falling.blockData.getCompound("revel_data").copy();
                    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(custom));
                }
                cir.setReturnValue(self.spawnAtLocation(stack, 0.0f));
            }
        }
    }
}
