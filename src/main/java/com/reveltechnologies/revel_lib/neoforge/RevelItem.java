package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.ItemUseContext;
import com.reveltechnologies.revel_lib.api.item.UseAnimation;
import com.reveltechnologies.revel_lib.api.media.ParticleSpawnSpec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class RevelItem extends Item {
    private final ResourceId itemId;
    private final ItemSettings settings;

    public RevelItem(ResourceId itemId, ItemSettings settings) {
        super(buildProperties(settings));
        this.itemId = itemId;
        this.settings = settings;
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
    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        return settings.burnTimeTicks() > 0 ? settings.burnTimeTicks() : super.getBurnTime(itemStack, recipeType);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return settings.craftRemainder() != null || super.hasCraftingRemainingItem(stack);
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack itemStack) {
        if (settings.craftRemainder() != null) {
            Item remainder = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(settings.craftRemainder()));
            if (remainder != null) {
                return new ItemStack(remainder);
            }
        }
        return super.getCraftingRemainingItem(itemStack);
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
        return super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        for (String key : settings.tooltipKeys()) {
            tooltipComponents.add(Component.translatable(key));
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        ItemUseContext ctx = new ItemUseContext(itemId, null, null, level.isClientSide(), player.isShiftKeyDown());
        com.reveltechnologies.revel_lib.api.InteractionResult res = settings.behavior().onUse(ctx);
        if (res.consumesAction()) {
            playUseEffects(level, player);
            return new InteractionResultHolder<>(NeoForgeTypeConverters.toInteractionResult(res), stack);
        }
        return super.use(level, player, usedHand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemUseContext ctx = new ItemUseContext(
                itemId,
                NeoForgeTypeConverters.fromBlockPos(context.getClickedPos()),
                NeoForgeTypeConverters.fromDirection(context.getClickedFace()),
                level.isClientSide(),
                player != null && player.isShiftKeyDown()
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
        ItemUseContext ctx = new ItemUseContext(itemId, null, null, level.isClientSide(), livingEntity.isShiftKeyDown());
        settings.behavior().onFinishUsing(ctx);
        return super.finishUsingItem(stack, level, livingEntity);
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
