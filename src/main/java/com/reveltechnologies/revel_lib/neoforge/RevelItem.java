package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.item.ItemResourceSpec;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.item.ItemTickContext;
import com.reveltechnologies.revel_lib.api.item.ItemTooltipLine;
import com.reveltechnologies.revel_lib.api.item.ItemUseContext;
import com.reveltechnologies.revel_lib.api.item.UseAnimation;
import com.reveltechnologies.revel_lib.api.media.ParticleSpawnSpec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;

public class RevelItem extends Item implements Equipable {
    private final ResourceId itemId;
    private final ItemSettings settings;

    public RevelItem(ResourceId itemId, ItemSettings settings) {
        super(buildProperties(settings));
        this.itemId = itemId;
        this.settings = settings;
    }

    public ResourceId itemId() {
        return itemId;
    }

    public ItemSettings settings() {
        return settings;
    }

    public static Properties buildProperties(ItemSettings settings) {
        Properties props = new Properties();
        if (settings.maxDamage() > 0) {
            props.durability(settings.maxDamage());
        } else {
            props.stacksTo(settings.maxStackSize());
        }
        if (settings.fireResistant()) {
            props.fireResistant();
        }
        props.rarity(NeoForgeTypeConverters.toRarity(settings.rarity()));
        if (settings.food() != null) {
            props.food(NeoForgeTypeConverters.toFoodProperties(settings.food()));
        }
        return props;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        if (settings.wearable() != null) {
            return NeoForgeTypeConverters.toEquipmentSlot(settings.wearable().slot());
        }
        return EquipmentSlot.MAINHAND;
    }

    @Override
    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        return settings.burnTimeTicks() > 0 ? settings.burnTimeTicks() : super.getBurnTime(itemStack, recipeType);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        if (settings.resource() != null && settings.resource().craftCost() > 0L) {
            ItemStackData data = NeoForgeTypeConverters.fromItemStack(stack);
            long stored = data.data().getLong(settings.resource().dataKey(), settings.resource().maxCapacity());
            if (stored >= settings.resource().craftCost()) {
                return true;
            }
        }
        return settings.craftRemainder() != null || super.hasCraftingRemainingItem(stack);
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack itemStack) {
        if (settings.resource() != null && settings.resource().craftCost() > 0L) {
            ItemResourceSpec res = settings.resource();
            ItemStackData data = NeoForgeTypeConverters.fromItemStack(itemStack);
            long stored = data.data().getLong(res.dataKey(), res.maxCapacity());
            if (stored >= res.craftCost()) {
                DataTag next = data.data().copy();
                next.putLong(res.dataKey(), stored - res.craftCost());
                return NeoForgeTypeConverters.toItemStack(data.withData(next));
            }
        }
        if (settings.craftRemainder() != null) {
            Item remainder = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(settings.craftRemainder()));
            if (remainder != null) {
                return new ItemStack(remainder);
            }
        }
        return super.getCraftingRemainingItem(itemStack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (!slotChanged && (settings.suppressReequipAnimation() || settings.resource() != null)
                && ItemStack.isSameItem(oldStack, newStack)) {
            return false;
        }
        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
    }

    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        if (ItemStack.isSameItem(oldStack, newStack)) {
            return false;
        }
        return super.shouldCauseBlockBreakReset(oldStack, newStack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        ItemResourceSpec res = settings.resource();
        if (res != null && res.maxCapacity() > 0L) {
            ItemStackData data = NeoForgeTypeConverters.fromItemStack(stack);
            long stored = data.data().getLong(res.dataKey(), res.maxCapacity());
            return stored < res.maxCapacity();
        }
        return super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        ItemResourceSpec res = settings.resource();
        if (res != null && res.maxCapacity() > 0L) {
            ItemStackData data = NeoForgeTypeConverters.fromItemStack(stack);
            long stored = Math.max(0L, Math.min(res.maxCapacity(), data.data().getLong(res.dataKey(), res.maxCapacity())));
            return Math.round(13.0f * (float) stored / (float) res.maxCapacity());
        }
        return super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        ItemResourceSpec res = settings.resource();
        if (res != null) {
            return res.barColorRgb();
        }
        return super.getBarColor(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        if (settings.useDurationTicks() > 0) {
            return settings.useDurationTicks();
        }
        return super.getUseDuration(stack, entity);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        if (settings.useAnimation() != UseAnimation.NONE) {
            return NeoForgeTypeConverters.toUseAnim(settings.useAnimation());
        }
        return super.getUseAnimation(stack);
    }

    @Override
    public int getEnchantmentValue() {
        return settings.enchantmentValue() > 0 ? settings.enchantmentValue() : super.getEnchantmentValue();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        if (settings.glintOverride() != null) {
            return settings.glintOverride();
        }
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom != null && custom.copyTag().getBoolean("revel_glint")) {
            return true;
        }
        return super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        for (String key : settings.tooltipKeys()) {
            tooltipComponents.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }
        if (settings.tooltipProvider() != null) {
            List<ItemTooltipLine> lines = settings.tooltipProvider().getTooltipLines(NeoForgeTypeConverters.fromItemStack(stack));
            for (ItemTooltipLine line : lines) {
                MutableComponent comp = Component.empty();
                for (ItemTooltipLine.Segment seg : line.segments()) {
                    Component segComp = seg.text().startsWith("key:")
                            ? Component.translatable(seg.text().substring(4))
                            : Component.literal(seg.text());
                    comp.append(segComp.copy().withStyle(style -> style.withColor(TextColor.fromRgb(seg.colorRgb()))));
                }
                tooltipComponents.add(comp);
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        ItemStackData stackData = NeoForgeTypeConverters.fromItemStack(stack);
        ItemUseContext ctx = new ItemUseContext(
                itemId,
                NeoForgeTypeConverters.fromBlockPos(player.blockPosition()),
                null,
                level.isClientSide(),
                player.isShiftKeyDown(),
                new NeoForgeWorldAccess(level),
                stackData,
                updated -> player.setItemInHand(usedHand, NeoForgeTypeConverters.toItemStack(updated))
        );
        com.reveltechnologies.revel_lib.api.InteractionResult res = settings.behavior().onUse(ctx);
        if (res.consumesAction()) {
            playUseEffects(level, player);
            return new InteractionResultHolder<>(NeoForgeTypeConverters.toInteractionResult(res), player.getItemInHand(usedHand));
        }
        return super.use(level, player, usedHand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        InteractionHand hand = context.getHand();
        ItemStackData heldData = NeoForgeTypeConverters.fromItemStack(context.getItemInHand());
        ItemUseContext ctx = new ItemUseContext(
                itemId,
                NeoForgeTypeConverters.fromBlockPos(context.getClickedPos()),
                NeoForgeTypeConverters.fromDirection(context.getClickedFace()),
                level.isClientSide(),
                player != null && player.isShiftKeyDown(),
                new NeoForgeWorldAccess(level),
                heldData,
                updated -> {
                    if (player != null) {
                        player.setItemInHand(hand, NeoForgeTypeConverters.toItemStack(updated));
                    }
                }
        );
        com.reveltechnologies.revel_lib.api.InteractionResult res = settings.behavior().onUseOnBlock(ctx);
        if (res.consumesAction()) {
            if (player != null) {
                playUseEffects(level, player);
            }
            return NeoForgeTypeConverters.toInteractionResult(res);
        }
        return super.useOn(context);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        ItemUseContext ctx = new ItemUseContext(
                itemId,
                NeoForgeTypeConverters.fromBlockPos(livingEntity.blockPosition()),
                null,
                level.isClientSide(),
                livingEntity.isShiftKeyDown(),
                new NeoForgeWorldAccess(level),
                NeoForgeTypeConverters.fromItemStack(stack),
                updated -> {
                    if (livingEntity instanceof Player p) {
                        p.setItemInHand(p.getUsedItemHand(), NeoForgeTypeConverters.toItemStack(updated));
                    }
                }
        );
        settings.behavior().onFinishUsing(ctx);
        return super.finishUsingItem(stack, level, livingEntity);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        ItemUseContext ctx = new ItemUseContext(
                itemId,
                NeoForgeTypeConverters.fromBlockPos(livingEntity.blockPosition()),
                null,
                level.isClientSide(),
                livingEntity.isShiftKeyDown(),
                new NeoForgeWorldAccess(level),
                NeoForgeTypeConverters.fromItemStack(stack),
                updated -> {}
        );
        settings.behavior().onReleaseUsing(ctx, timeCharged);
        super.releaseUsing(stack, level, livingEntity, timeCharged);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!(entity instanceof Player player)) {
            return;
        }
        boolean inOffHand = player.getOffhandItem() == stack;
        boolean held = isSelected || inOffHand;
        ItemTickContext ctx = new ItemTickContext(
                new NeoForgeWorldAccess(level),
                NeoForgeTypeConverters.fromItemStack(stack),
                updated -> {
                    ItemStack next = NeoForgeTypeConverters.toItemStack(updated);
                    if (inOffHand) {
                        player.setItemInHand(InteractionHand.OFF_HAND, next);
                    } else {
                        player.getInventory().setItem(slotId, next);
                    }
                },
                level.isClientSide(),
                held
        );
        settings.behavior().onInventoryTick(ctx);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        ItemUseContext ctx = new ItemUseContext(
                itemId,
                NeoForgeTypeConverters.fromBlockPos(target.blockPosition()),
                null,
                attacker.level().isClientSide(),
                attacker.isShiftKeyDown(),
                new NeoForgeWorldAccess(attacker.level()),
                NeoForgeTypeConverters.fromItemStack(stack),
                updated -> {}
        );
        settings.behavior().onAttackEntity(ctx, new com.reveltechnologies.revel_lib.api.entity.EntityContext(
                target.getId(),
                new NeoForgeWorldAccess(target.level()),
                NeoForgeTypeConverters.fromVec3(target.position()),
                new DataTag(),
                attacker instanceof Player p ? new NeoForgePlayerAccess(p) : null
        ));
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        ItemUseContext ctx = new ItemUseContext(
                itemId,
                NeoForgeTypeConverters.fromBlockPos(pos),
                null,
                level.isClientSide(),
                miningEntity.isShiftKeyDown(),
                new NeoForgeWorldAccess(level),
                NeoForgeTypeConverters.fromItemStack(stack),
                updated -> {}
        );
        settings.behavior().onMineBlock(ctx, NeoForgeTypeConverters.fromBlockPos(pos));
        return super.mineBlock(stack, level, state, pos, miningEntity);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        ItemUseContext ctx = new ItemUseContext(
                itemId,
                NeoForgeTypeConverters.fromBlockPos(target.blockPosition()),
                null,
                player.level().isClientSide(),
                player.isShiftKeyDown(),
                new NeoForgeWorldAccess(player.level()),
                NeoForgeTypeConverters.fromItemStack(stack),
                updated -> player.setItemInHand(hand, NeoForgeTypeConverters.toItemStack(updated))
        );
        com.reveltechnologies.revel_lib.api.InteractionResult res = settings.behavior().onInteractEntity(
                ctx,
                new com.reveltechnologies.revel_lib.api.entity.EntityContext(
                        target.getId(),
                        new NeoForgeWorldAccess(target.level()),
                        NeoForgeTypeConverters.fromVec3(target.position()),
                        new DataTag(),
                        new NeoForgePlayerAccess(player)
                )
        );
        if (res.consumesAction()) {
            return NeoForgeTypeConverters.toInteractionResult(res);
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }

    private void playUseEffects(Level level, Player player) {
        if (settings.useSound() != null) {
            level.playSound(
                    player,
                    player.blockPosition(),
                    NeoForgeTypeConverters.lookupSound(settings.useSound()),
                    SoundSource.PLAYERS,
                    1.0f,
                    1.0f
            );
        }
        if (level.isClientSide()) {
            for (ParticleSpawnSpec spec : settings.useParticles()) {
                if (level.random.nextFloat() <= spec.chance()) {
                    ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.get(NeoForgeTypeConverters.toResourceLocation(spec.particleId()));
                    if (type instanceof ParticleOptions options) {
                        for (int i = 0; i < spec.count(); i++) {
                            level.addParticle(
                                    options,
                                    player.getX() + spec.offsetX(),
                                    player.getY() + spec.offsetY(),
                                    player.getZ() + spec.offsetZ(),
                                    spec.velocityX(),
                                    spec.velocityY(),
                                    spec.velocityZ()
                            );
                        }
                    }
                }
            }
        }
    }
}
