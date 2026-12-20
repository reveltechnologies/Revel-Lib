package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.ItemResourceSpec;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.item.ItemTickContext;
import com.reveltechnologies.revel_lib.api.item.ItemTooltipLine;
import com.reveltechnologies.revel_lib.api.item.WearableSettings;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class RevelArmorItem extends ArmorItem {
    private final ResourceId itemId;
    private final ItemSettings settings;

    public RevelArmorItem(ResourceId itemId, ItemSettings settings) {
        super(
                createMaterial(settings.wearable()),
                toArmorType(settings.wearable().slot()),
                RevelItem.buildProperties(settings)
        );
        this.itemId = itemId;
        this.settings = settings;
    }

    public ResourceId itemId() {
        return itemId;
    }

    public ItemSettings settings() {
        return settings;
    }

    private static Holder<ArmorMaterial> createMaterial(WearableSettings wearable) {
        Map<ArmorItem.Type, Integer> defenseMap = new EnumMap<>(ArmorItem.Type.class);
        ArmorItem.Type type = toArmorType(wearable.slot());
        defenseMap.put(type, wearable.defense());
        ResourceId baseTex = wearable.armorLayerTexture();
        ResourceLocation layerLoc = ResourceLocation.fromNamespaceAndPath(baseTex.namespace(), baseTex.path());
        ArmorMaterial mat = new ArmorMaterial(
                defenseMap,
                0,
                SoundEvents.ARMOR_EQUIP_GENERIC,
                () -> Ingredient.EMPTY,
                List.of(new ArmorMaterial.Layer(layerLoc)),
                wearable.toughness(),
                0.0f
        );
        return Holder.direct(mat);
    }

    private static ArmorItem.Type toArmorType(com.reveltechnologies.revel_lib.api.item.EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> ArmorItem.Type.HELMET;
            case CHEST -> ArmorItem.Type.CHESTPLATE;
            case LEGS -> ArmorItem.Type.LEGGINGS;
            case FEET -> ArmorItem.Type.BOOTS;
            default -> ArmorItem.Type.HELMET;
        };
    }

    @Nullable
    @Override
    public ResourceLocation getArmorTexture(
            ItemStack stack,
            Entity entity,
            EquipmentSlot slot,
            ArmorMaterial.Layer layer,
            boolean innerModel
    ) {
        WearableSettings wearable = settings.wearable();
        if (wearable == null) {
            return super.getArmorTexture(stack, entity, slot, layer, innerModel);
        }
        ResourceId tex = wearable.armorLayerTexture();
        boolean usingEmpty = false;
        ItemResourceSpec res = settings.resource();
        if (res != null && res.maxCapacity() > 0L) {
            ItemStackData data = NeoForgeTypeConverters.fromItemStack(stack);
            long stored = data.data().getLong(res.dataKey(), res.maxCapacity());
            if (stored <= 0L) {
                ResourceId emptyTex = wearable.stateTextures().get("empty");
                if (emptyTex != null) {
                    tex = emptyTex;
                    usingEmpty = true;
                }
            }
        }
        if (!usingEmpty && wearable.isAnimated() && wearable.animationFrames() > 1) {
            long gameTime = (entity != null && entity.level() != null) ? entity.level().getGameTime() : 0L;
            int frameTime = Math.max(1, wearable.animationFrameTimeTicks());
            int frame = (int) Math.floorMod(gameTime / frameTime, wearable.animationFrames());
            return ResourceLocation.fromNamespaceAndPath(tex.namespace(), "textures/" + tex.path() + "_frame_" + frame + ".png");
        }
        return ResourceLocation.fromNamespaceAndPath(tex.namespace(), "textures/" + tex.path() + ".png");
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        WearableSettings wearable = settings.wearable();
        if (wearable != null && wearable.defense() <= 0 && wearable.toughness() <= 0.0f) {
            return ItemAttributeModifiers.EMPTY;
        }
        return super.getDefaultAttributeModifiers();
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (!slotChanged && ItemStack.isSameItem(oldStack, newStack)) {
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
        if (settings.tooltipProvider() != null) {
            List<ItemTooltipLine> lines = settings.tooltipProvider().getTooltipLines(NeoForgeTypeConverters.fromItemStack(stack));
            for (ItemTooltipLine line : lines) {
                MutableComponent comp = Component.empty();
                for (ItemTooltipLine.Segment seg : line.segments()) {
                    comp.append(Component.literal(seg.text()).withStyle(style -> style.withColor(TextColor.fromRgb(seg.colorRgb()))));
                }
                tooltipComponents.add(comp);
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!(entity instanceof Player player)) {
            return;
        }
        boolean worn = player.getItemBySlot(this.getEquipmentSlot()) == stack;
        boolean inOffHand = player.getOffhandItem() == stack;
        ItemTickContext ctx = new ItemTickContext(
                new NeoForgeWorldAccess(level),
                NeoForgeTypeConverters.fromItemStack(stack),
                updated -> {
                    ItemStack next = NeoForgeTypeConverters.toItemStack(updated);
                    if (worn) {
                        player.setItemSlot(this.getEquipmentSlot(), next);
                    } else if (inOffHand) {
                        player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, next);
                    } else {
                        player.getInventory().setItem(slotId, next);
                    }
                },
                level.isClientSide(),
                worn
        );
        settings.behavior().onInventoryTick(ctx);
    }
}
