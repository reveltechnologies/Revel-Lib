package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.InteractionResult;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.block.BlockShape;
import com.reveltechnologies.revel_lib.api.block.BlockSoundGroup;
import com.reveltechnologies.revel_lib.api.block.PushReaction;
import com.reveltechnologies.revel_lib.api.block.VoxelBox;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.effect.AttributeModifierSpec;
import com.reveltechnologies.revel_lib.api.effect.EffectCategory;
import com.reveltechnologies.revel_lib.api.entity.EntityCategory;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;
import com.reveltechnologies.revel_lib.api.item.FoodProperties;
import com.reveltechnologies.revel_lib.api.item.ItemRarity;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.item.StatusEffectSpec;
import com.reveltechnologies.revel_lib.api.item.UseAnimation;
import com.mojang.serialization.DataResult;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class NeoForgeTypeConverters {
    public static final String COMPONENTS_SNBT_KEY = "__revel_components_snbt";

    private NeoForgeTypeConverters() {
    }

    public static ResourceLocation toResourceLocation(ResourceId id) {
        return ResourceLocation.fromNamespaceAndPath(id.namespace(), id.path());
    }

    public static ResourceId fromResourceLocation(ResourceLocation rl) {
        if (rl == null) {
            return ResourceId.minecraft("air");
        }
        return ResourceId.of(rl.getNamespace(), rl.getPath());
    }

    public static net.minecraft.core.BlockPos toBlockPos(BlockPos pos) {
        return new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
    }

    public static BlockPos fromBlockPos(net.minecraft.core.BlockPos pos) {
        return new BlockPos(pos.getX(), pos.getY(), pos.getZ());
    }

    public static net.minecraft.world.phys.Vec3 toVec3(Vec3 vec) {
        return new net.minecraft.world.phys.Vec3(vec.x(), vec.y(), vec.z());
    }

    public static Vec3 fromVec3(net.minecraft.world.phys.Vec3 vec) {
        return new Vec3(vec.x, vec.y, vec.z);
    }

    public static net.minecraft.core.Direction toDirection(Direction dir) {
        return switch (dir) {
            case DOWN -> net.minecraft.core.Direction.DOWN;
            case UP -> net.minecraft.core.Direction.UP;
            case NORTH -> net.minecraft.core.Direction.NORTH;
            case SOUTH -> net.minecraft.core.Direction.SOUTH;
            case WEST -> net.minecraft.core.Direction.WEST;
            case EAST -> net.minecraft.core.Direction.EAST;
        };
    }

    public static Direction fromDirection(net.minecraft.core.Direction dir) {
        return switch (dir) {
            case DOWN -> Direction.DOWN;
            case UP -> Direction.UP;
            case NORTH -> Direction.NORTH;
            case SOUTH -> Direction.SOUTH;
            case WEST -> Direction.WEST;
            case EAST -> Direction.EAST;
        };
    }

    public static net.minecraft.world.InteractionResult toInteractionResult(InteractionResult result) {
        return switch (result) {
            case SUCCESS -> net.minecraft.world.InteractionResult.SUCCESS;
            case CONSUME -> net.minecraft.world.InteractionResult.CONSUME;
            case PASS -> net.minecraft.world.InteractionResult.PASS;
            case FAIL -> net.minecraft.world.InteractionResult.FAIL;
        };
    }

    public static VoxelShape toVoxelShape(BlockShape shape) {
        if (shape == null || shape.isEmpty()) {
            return Shapes.empty();
        }
        if (shape.isFullCube()) {
            return Shapes.block();
        }
        VoxelShape combined = Shapes.empty();
        for (VoxelBox box : shape.boxes()) {
            combined = Shapes.or(combined, Shapes.box(
                    box.minX(), box.minY(), box.minZ(),
                    box.maxX(), box.maxY(), box.maxZ()
            ));
        }
        return combined;
    }

    public static SoundEvent lookupSound(ResourceId id) {
        if (id == null) {
            return SoundEvents.EMPTY;
        }
        SoundEvent event = BuiltInRegistries.SOUND_EVENT.get(toResourceLocation(id));
        return event != null ? event : SoundEvents.EMPTY;
    }

    public static SoundType toSoundType(BlockSoundGroup group) {
        if (group == null) {
            return SoundType.STONE;
        }
        if (group.isCustom()) {
            return new DeferredSoundType(
                    group.volume(),
                    group.pitch(),
                    () -> lookupSound(group.breakSound()),
                    () -> lookupSound(group.stepSound()),
                    () -> lookupSound(group.placeSound()),
                    () -> lookupSound(group.hitSound()),
                    () -> lookupSound(group.fallSound())
            );
        }
        return switch (group.preset()) {
            case STONE -> SoundType.STONE;
            case WOOD -> SoundType.WOOD;
            case METAL -> SoundType.METAL;
            case GLASS -> SoundType.GLASS;
            case GRASS -> SoundType.GRASS;
            case GRAVEL -> SoundType.GRAVEL;
            case SAND -> SoundType.SAND;
            case WOOL -> SoundType.WOOL;
            case SNOW -> SoundType.SNOW;
            case SLIME -> SoundType.SLIME_BLOCK;
            case HONEY -> SoundType.HONEY_BLOCK;
            case COPPER -> SoundType.COPPER;
            case DEEPSLATE -> SoundType.DEEPSLATE;
            case AMETHYST -> SoundType.AMETHYST;
            case BAMBOO -> SoundType.BAMBOO;
            case NETHERRACK -> SoundType.NETHERRACK;
            case SOUL_SAND -> SoundType.SOUL_SAND;
            case ANVIL -> SoundType.ANVIL;
            case LADDER -> SoundType.LADDER;
            case SCAFFOLDING -> SoundType.SCAFFOLDING;
            case CUSTOM -> SoundType.STONE;
        };
    }

    public static net.minecraft.world.level.material.PushReaction toPushReaction(PushReaction reaction) {
        return switch (reaction) {
            case NORMAL -> net.minecraft.world.level.material.PushReaction.NORMAL;
            case DESTROY -> net.minecraft.world.level.material.PushReaction.DESTROY;
            case BLOCK -> net.minecraft.world.level.material.PushReaction.BLOCK;
            case IGNORE -> net.minecraft.world.level.material.PushReaction.IGNORE;
            case PUSH_ONLY -> net.minecraft.world.level.material.PushReaction.PUSH_ONLY;
        };
    }

    public static Rarity toRarity(ItemRarity rarity) {
        return switch (rarity) {
            case COMMON -> Rarity.COMMON;
            case UNCOMMON -> Rarity.UNCOMMON;
            case RARE -> Rarity.RARE;
            case EPIC -> Rarity.EPIC;
        };
    }

    public static UseAnim toUseAnim(UseAnimation anim) {
        return switch (anim) {
            case NONE -> UseAnim.NONE;
            case EAT -> UseAnim.EAT;
            case DRINK -> UseAnim.DRINK;
            case BLOCK -> UseAnim.BLOCK;
            case BOW -> UseAnim.BOW;
            case SPEAR -> UseAnim.SPEAR;
            case CROSSBOW -> UseAnim.CROSSBOW;
            case SPYGLASS -> UseAnim.SPYGLASS;
            case TOOT_HORN -> UseAnim.TOOT_HORN;
            case BRUSH -> UseAnim.BRUSH;
        };
    }

    public static net.minecraft.world.food.FoodProperties toFoodProperties(FoodProperties food) {
        net.minecraft.world.food.FoodProperties.Builder builder = new net.minecraft.world.food.FoodProperties.Builder()
                .nutrition(food.nutrition())
                .saturationModifier(food.saturationModifier());
        if (food.alwaysEdible()) {
            builder.alwaysEdible();
        }
        if (food.fastFood()) {
            builder.fast();
        }
        for (StatusEffectSpec spec : food.effects()) {
            MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(toResourceLocation(spec.effectId()));
            if (effect != null) {
                builder.effect(
                        () -> new MobEffectInstance(
                                BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect),
                                spec.durationTicks(),
                                spec.amplifier(),
                                false,
                                spec.showParticles(),
                                spec.showIcon()
                        ),
                        spec.probability()
                );
            }
        }
        return builder.build();
    }

    public static CompoundTag toCompoundTag(DataTag data) {
        CompoundTag tag = new CompoundTag();
        if (data == null) {
            return tag;
        }
        for (Map.Entry<String, Object> entry : data.asMap().entrySet()) {
            putDataTagEntry(tag, entry.getKey(), entry.getValue());
        }
        return tag;
    }

    private static void putDataTagEntry(CompoundTag tag, String key, Object val) {
        if (val instanceof Integer i) {
            tag.putInt(key, i);
        } else if (val instanceof Long l) {
            tag.putLong(key, l);
        } else if (val instanceof Float f) {
            tag.putFloat(key, f);
        } else if (val instanceof Double d) {
            tag.putDouble(key, d);
        } else if (val instanceof Boolean b) {
            tag.putBoolean(key, b);
        } else if (val instanceof String s) {
            tag.putString(key, s);
        } else if (val instanceof DataTag nested) {
            tag.put(key, toCompoundTag(nested));
        } else if (val instanceof List<?> list) {
            ListTag listTag = new ListTag();
            for (Object elem : list) {
                if (elem instanceof String s) {
                    listTag.add(StringTag.valueOf(s));
                } else if (elem instanceof DataTag dt) {
                    listTag.add(toCompoundTag(dt));
                }
            }
            tag.put(key, listTag);
        }
    }

    public static DataTag fromCompoundTag(CompoundTag tag) {
        DataTag data = new DataTag();
        if (tag == null) {
            return data;
        }
        for (String key : tag.getAllKeys()) {
            byte type = tag.getTagType(key);
            switch (type) {
                case Tag.TAG_BYTE -> data.putBoolean(key, tag.getBoolean(key));
                case Tag.TAG_INT, Tag.TAG_SHORT -> data.putInt(key, tag.getInt(key));
                case Tag.TAG_LONG -> data.putLong(key, tag.getLong(key));
                case Tag.TAG_FLOAT -> data.putFloat(key, tag.getFloat(key));
                case Tag.TAG_DOUBLE -> data.putDouble(key, tag.getDouble(key));
                case Tag.TAG_STRING -> data.putString(key, tag.getString(key));
                case Tag.TAG_COMPOUND -> data.putTag(key, fromCompoundTag(tag.getCompound(key)));
                case Tag.TAG_LIST -> {
                    ListTag list = tag.getList(key, Tag.TAG_STRING);
                    if (!list.isEmpty()) {
                        List<String> strings = new ArrayList<>(list.size());
                        for (int i = 0; i < list.size(); i++) {
                            strings.add(list.getString(i));
                        }
                        data.putStringList(key, strings);
                    } else {
                        ListTag tagList = tag.getList(key, Tag.TAG_COMPOUND);
                        List<DataTag> tags = new ArrayList<>(tagList.size());
                        for (int i = 0; i < tagList.size(); i++) {
                            tags.add(fromCompoundTag(tagList.getCompound(i)));
                        }
                        data.putTagList(key, tags);
                    }
                }
                default -> {
                }
            }
        }
        return data;
    }

    public static HolderLookup.Provider resolveRegistryAccess() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.registryAccess();
        }
        HolderLookup.Provider clientAccess = RevelClientBridge.getClientRegistryAccess();
        if (clientAccess != null) {
            return clientAccess;
        }
        return RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }

    private static String toCanonicalSnbt(Tag tag) {
        if (tag == null) {
            return "";
        }
        if (tag instanceof CompoundTag ct) {
            List<String> keys = new ArrayList<>(ct.getAllKeys());
            Collections.sort(keys);
            StringBuilder sb = new StringBuilder("{");
            for (int i = 0; i < keys.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                String k = keys.get(i);
                sb.append(StringTag.quoteAndEscape(k)).append(':').append(toCanonicalSnbt(ct.get(k)));
            }
            sb.append('}');
            return sb.toString();
        }
        if (tag instanceof ListTag lt) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < lt.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(toCanonicalSnbt(lt.get(i)));
            }
            sb.append(']');
            return sb.toString();
        }
        if (tag instanceof StringTag st) {
            return StringTag.quoteAndEscape(st.getAsString());
        }
        return tag.toString();
    }

    public static ItemStackData fromItemStack(ItemStack stack) {
        return fromItemStack(stack, resolveRegistryAccess());
    }

    public static ItemStackData fromItemStack(ItemStack stack, HolderLookup.Provider registries) {
        if (stack == null || stack.isEmpty()) {
            return ItemStackData.EMPTY;
        }
        ResourceId id = fromResourceLocation(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        DataTag data = customData != null ? fromCompoundTag(customData.copyTag()) : new DataTag();
        data.remove(COMPONENTS_SNBT_KEY);

        DataComponentPatch patch = stack.getComponentsPatch();
        if (!patch.isEmpty()) {
            HolderLookup.Provider lookup = registries != null ? registries : resolveRegistryAccess();
            DataResult<Tag> encoded = DataComponentPatch.CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE, lookup), patch);
            encoded.result().ifPresent(tag -> {
                if (tag instanceof CompoundTag ct && !ct.isEmpty()) {
                    data.putString(COMPONENTS_SNBT_KEY, toCanonicalSnbt(ct));
                }
            });
        }
        return new ItemStackData(id, stack.getCount(), data);
    }

    public static ItemStack toItemStack(ItemStackData data) {
        return toItemStack(data, resolveRegistryAccess());
    }

    public static ItemStack toItemStack(ItemStackData data, HolderLookup.Provider registries) {
        if (data == null || data.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(toResourceLocation(data.itemId()));
        if (item == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(item, data.count());
        DataTag topLevel = (data.data() != null && !data.data().isEmpty()) ? data.data().copy() : new DataTag();
        String snbt = topLevel.contains(COMPONENTS_SNBT_KEY) ? topLevel.getString(COMPONENTS_SNBT_KEY, "") : "";
        topLevel.remove(COMPONENTS_SNBT_KEY);

        boolean patchApplied = false;
        if (!snbt.isEmpty()) {
            try {
                CompoundTag parsed = TagParser.parseTag(snbt);
                HolderLookup.Provider lookup = registries != null ? registries : resolveRegistryAccess();
                var decoded = DataComponentPatch.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, lookup), parsed).result();
                if (decoded.isPresent()) {
                    stack.applyComponents(decoded.get());
                    patchApplied = true;
                }
            } catch (Exception ignored) {
            }
        }

        if (!patchApplied) {
            if (!topLevel.isEmpty()) {
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(toCompoundTag(topLevel)));
            }
        } else {
            CustomData existingCd = stack.get(DataComponents.CUSTOM_DATA);
            DataTag existingTop = existingCd != null ? fromCompoundTag(existingCd.copyTag()) : new DataTag();
            existingTop.remove(COMPONENTS_SNBT_KEY);
            if (!Objects.equals(existingTop, topLevel)) {
                if (topLevel.isEmpty()) {
                    stack.remove(DataComponents.CUSTOM_DATA);
                } else {
                    CompoundTag merged = existingCd != null ? existingCd.copyTag() : new CompoundTag();
                    for (String oldKey : existingTop.keys()) {
                        if (!topLevel.contains(oldKey)) {
                            merged.remove(oldKey);
                        }
                    }
                    Map<String, Object> existingMap = existingTop.asMap();
                    for (Map.Entry<String, Object> entry : topLevel.asMap().entrySet()) {
                        String key = entry.getKey();
                        if (!Objects.equals(existingMap.get(key), entry.getValue())) {
                            putDataTagEntry(merged, key, entry.getValue());
                        }
                    }
                    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(merged));
                }
            }
        }
        return stack;
    }

    public static net.minecraft.world.entity.EquipmentSlot toEquipmentSlot(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> net.minecraft.world.entity.EquipmentSlot.HEAD;
            case CHEST -> net.minecraft.world.entity.EquipmentSlot.CHEST;
            case LEGS -> net.minecraft.world.entity.EquipmentSlot.LEGS;
            case FEET -> net.minecraft.world.entity.EquipmentSlot.FEET;
            case MAINHAND -> net.minecraft.world.entity.EquipmentSlot.MAINHAND;
            case OFFHAND -> net.minecraft.world.entity.EquipmentSlot.OFFHAND;
            case BODY -> net.minecraft.world.entity.EquipmentSlot.BODY;
        };
    }

    public static EquipmentSlot fromEquipmentSlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> EquipmentSlot.HEAD;
            case CHEST -> EquipmentSlot.CHEST;
            case LEGS -> EquipmentSlot.LEGS;
            case FEET -> EquipmentSlot.FEET;
            case MAINHAND -> EquipmentSlot.MAINHAND;
            case OFFHAND -> EquipmentSlot.OFFHAND;
            case BODY -> EquipmentSlot.BODY;
            default -> EquipmentSlot.MAINHAND;
        };
    }

    public static AttributeModifier.Operation toAttributeOperation(AttributeModifierSpec.Operation op) {
        return switch (op) {
            case ADD_VALUE -> AttributeModifier.Operation.ADD_VALUE;
            case ADD_MULTIPLIED_BASE -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            case ADD_MULTIPLIED_TOTAL -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        };
    }

    public static MobEffectCategory toMobEffectCategory(EffectCategory category) {
        return switch (category) {
            case BENEFICIAL -> MobEffectCategory.BENEFICIAL;
            case HARMFUL -> MobEffectCategory.HARMFUL;
            case NEUTRAL -> MobEffectCategory.NEUTRAL;
        };
    }

    public static MobCategory toMobCategory(EntityCategory category) {
        return switch (category) {
            case CREATURE -> MobCategory.CREATURE;
            case MONSTER -> MobCategory.MONSTER;
            case AMBIENT -> MobCategory.AMBIENT;
            case WATER_CREATURE -> MobCategory.WATER_CREATURE;
            case WATER_AMBIENT -> MobCategory.WATER_AMBIENT;
            case MISC, PROJECTILE -> MobCategory.MISC;
        };
    }
}
