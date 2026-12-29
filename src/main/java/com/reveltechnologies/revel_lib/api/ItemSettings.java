package com.reveltechnologies.revel_lib.api;

import com.reveltechnologies.revel_lib.api.effect.AttributeModifierSpec;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;
import com.reveltechnologies.revel_lib.api.item.FoodProperties;
import com.reveltechnologies.revel_lib.api.item.HeldBeamSpec;
import com.reveltechnologies.revel_lib.api.item.ItemAttributeModifier;
import com.reveltechnologies.revel_lib.api.item.ItemBehavior;
import com.reveltechnologies.revel_lib.api.item.ItemModelSpec;
import com.reveltechnologies.revel_lib.api.item.ItemRarity;
import com.reveltechnologies.revel_lib.api.item.ItemResourceSpec;
import com.reveltechnologies.revel_lib.api.item.ItemTooltipProvider;
import com.reveltechnologies.revel_lib.api.item.ToolSettings;
import com.reveltechnologies.revel_lib.api.item.UseAnimation;
import com.reveltechnologies.revel_lib.api.item.WearableSettings;
import com.reveltechnologies.revel_lib.api.media.ParticleSpawnSpec;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ItemSettings {
    private final int maxStackSize;
    private final int maxDamage;
    private final boolean fireResistant;
    private final ItemRarity rarity;
    private final FoodProperties food;
    private final ResourceId craftRemainder;
    private final int burnTimeTicks;
    private final int useDurationTicks;
    private final UseAnimation useAnimation;
    private final int enchantmentValue;
    private final ItemResourceSpec resource;
    private final ToolSettings tool;
    private final List<ItemAttributeModifier> attributeModifiers;
    private final WearableSettings wearable;
    private final HeldBeamSpec heldBeam;
    private final Boolean glintOverride;
    private final List<String> tooltipKeys;
    private final ItemTooltipProvider tooltipProvider;
    private final List<ResourceId> itemTags;
    private final ResourceId creativeTab;
    private final ItemModelSpec model;
    private final ResourceId useSound;
    private final ResourceId equipSound;
    private final ResourceId eatSound;
    private final ResourceId breakSound;
    private final List<ParticleSpawnSpec> useParticles;
    private final List<ParticleSpawnSpec> swingParticles;
    private final ItemBehavior behavior;
    private final boolean suppressReequipAnimation;

    public ItemSettings(int maxStackSize, boolean fireResistant) {
        this(builder().maxStackSize(maxStackSize).fireResistant(fireResistant));
    }

    private ItemSettings(Builder builder) {
        this.maxStackSize = builder.maxStackSize;
        this.maxDamage = builder.maxDamage;
        this.fireResistant = builder.fireResistant;
        this.rarity = builder.rarity;
        this.food = builder.food;
        this.craftRemainder = builder.craftRemainder;
        this.burnTimeTicks = builder.burnTimeTicks;
        this.useDurationTicks = builder.useDurationTicks;
        this.useAnimation = builder.useAnimation;
        this.enchantmentValue = builder.enchantmentValue;
        this.resource = builder.resource;
        this.tool = builder.tool;
        this.attributeModifiers = List.copyOf(builder.attributeModifiers);
        this.wearable = builder.wearable;
        this.heldBeam = builder.heldBeam;
        this.glintOverride = builder.glintOverride;
        this.tooltipKeys = List.copyOf(builder.tooltipKeys);
        this.tooltipProvider = builder.tooltipProvider;
        this.itemTags = List.copyOf(builder.itemTags);
        this.creativeTab = builder.creativeTab;
        this.model = builder.model;
        this.useSound = builder.useSound;
        this.equipSound = builder.equipSound;
        this.eatSound = builder.eatSound;
        this.breakSound = builder.breakSound;
        this.useParticles = List.copyOf(builder.useParticles);
        this.swingParticles = List.copyOf(builder.swingParticles);
        this.behavior = builder.behavior;
        this.suppressReequipAnimation = builder.suppressReequipAnimation;
    }

    public static ItemSettings defaults() {
        return builder().build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public int maxStackSize() {
        return maxStackSize;
    }

    public int maxDamage() {
        return maxDamage;
    }

    public boolean fireResistant() {
        return fireResistant;
    }

    public ItemRarity rarity() {
        return rarity;
    }

    public FoodProperties food() {
        return food;
    }

    public ResourceId craftRemainder() {
        return craftRemainder;
    }

    public int burnTimeTicks() {
        return burnTimeTicks;
    }

    public int useDurationTicks() {
        return useDurationTicks;
    }

    public UseAnimation useAnimation() {
        return useAnimation;
    }

    public int enchantmentValue() {
        return enchantmentValue;
    }

    public ItemResourceSpec resource() {
        return resource;
    }

    public ToolSettings tool() {
        return tool;
    }

    public List<ItemAttributeModifier> attributeModifiers() {
        return attributeModifiers;
    }

    public WearableSettings wearable() {
        return wearable;
    }

    public HeldBeamSpec heldBeam() {
        return heldBeam;
    }

    public Boolean glintOverride() {
        return glintOverride;
    }

    public List<String> tooltipKeys() {
        return tooltipKeys;
    }

    public ItemTooltipProvider tooltipProvider() {
        return tooltipProvider;
    }

    public List<ResourceId> itemTags() {
        return itemTags;
    }

    public ResourceId creativeTab() {
        return creativeTab;
    }

    public ItemModelSpec model() {
        return model;
    }

    public ResourceId useSound() {
        return useSound;
    }

    public ResourceId equipSound() {
        return equipSound;
    }

    public ResourceId eatSound() {
        return eatSound;
    }

    public ResourceId breakSound() {
        return breakSound;
    }

    public List<ParticleSpawnSpec> useParticles() {
        return useParticles;
    }

    public List<ParticleSpawnSpec> swingParticles() {
        return swingParticles;
    }

    public ItemBehavior behavior() {
        return behavior;
    }

    /**
     * When {@code true}, suppresses the vanilla first-person re-equip bobbing
     * animation when only the item's NBT/components change. Defaults to {@code false}.
     */
    public boolean suppressReequipAnimation() {
        return suppressReequipAnimation;
    }

    public static final class Builder {
        private int maxStackSize = 64;
        private int maxDamage = 0;
        private boolean fireResistant = false;
        private ItemRarity rarity = ItemRarity.COMMON;
        private FoodProperties food;
        private ResourceId craftRemainder;
        private int burnTimeTicks = 0;
        private int useDurationTicks = 0;
        private UseAnimation useAnimation = UseAnimation.NONE;
        private int enchantmentValue = 0;
        private ItemResourceSpec resource;
        private ToolSettings tool;
        private final List<ItemAttributeModifier> attributeModifiers = new ArrayList<>();
        private WearableSettings wearable;
        private HeldBeamSpec heldBeam;
        private Boolean glintOverride;
        private final List<String> tooltipKeys = new ArrayList<>();
        private ItemTooltipProvider tooltipProvider;
        private final List<ResourceId> itemTags = new ArrayList<>();
        private ResourceId creativeTab;
        private ItemModelSpec model;
        private ResourceId useSound;
        private ResourceId equipSound;
        private ResourceId eatSound;
        private ResourceId breakSound;
        private final List<ParticleSpawnSpec> useParticles = new ArrayList<>();
        private final List<ParticleSpawnSpec> swingParticles = new ArrayList<>();
        private ItemBehavior behavior = ItemBehavior.NONE;
        private boolean suppressReequipAnimation = false;

        public Builder maxStackSize(int maxStackSize) {
            if (maxStackSize < 1 || maxStackSize > 99) {
                throw new IllegalArgumentException("maxStackSize must be in [1, 99]");
            }
            this.maxStackSize = maxStackSize;
            return this;
        }

        public Builder maxDamage(int maxDamage) {
            if (maxDamage < 0) {
                throw new IllegalArgumentException("maxDamage must be >= 0");
            }
            this.maxDamage = maxDamage;
            if (maxDamage > 0) {
                this.maxStackSize = 1;
            }
            return this;
        }

        public Builder fireResistant(boolean fireResistant) {
            this.fireResistant = fireResistant;
            return this;
        }

        public Builder fireResistant() {
            return fireResistant(true);
        }

        public Builder rarity(ItemRarity rarity) {
            this.rarity = Objects.requireNonNull(rarity, "rarity");
            return this;
        }

        public Builder food(FoodProperties food) {
            this.food = food;
            return this;
        }

        public Builder craftRemainder(ResourceId craftRemainder) {
            this.craftRemainder = craftRemainder;
            return this;
        }

        public Builder burnTimeTicks(int burnTimeTicks) {
            if (burnTimeTicks < 0) {
                throw new IllegalArgumentException("burnTimeTicks must be >= 0");
            }
            this.burnTimeTicks = burnTimeTicks;
            return this;
        }

        public Builder useDurationTicks(int useDurationTicks) {
            if (useDurationTicks < 0) {
                throw new IllegalArgumentException("useDurationTicks must be >= 0");
            }
            this.useDurationTicks = useDurationTicks;
            return this;
        }

        public Builder useAnimation(UseAnimation useAnimation) {
            this.useAnimation = Objects.requireNonNull(useAnimation, "useAnimation");
            return this;
        }

        public Builder enchantmentValue(int enchantmentValue) {
            if (enchantmentValue < 0) {
                throw new IllegalArgumentException("enchantmentValue must be >= 0");
            }
            this.enchantmentValue = enchantmentValue;
            return this;
        }

        public Builder resource(ItemResourceSpec resource) {
            this.resource = resource;
            return this;
        }

        public Builder tool(ToolSettings tool) {
            this.tool = tool;
            if (tool != null) {
                this.maxStackSize = 1;
                if (this.maxDamage == 0) {
                    this.maxDamage = tool.tier().uses();
                }
            }
            return this;
        }

        public Builder addAttributeModifier(EquipmentSlot slot, AttributeModifierSpec modifier) {
            this.attributeModifiers.add(new ItemAttributeModifier(slot, modifier));
            return this;
        }

        public Builder wearable(WearableSettings wearable) {
            this.wearable = wearable;
            if (wearable != null) {
                this.maxStackSize = 1;
            }
            return this;
        }

        public Builder heldBeam(HeldBeamSpec heldBeam) {
            this.heldBeam = heldBeam;
            return this;
        }

        public Builder glintOverride(boolean glint) {
            this.glintOverride = glint;
            return this;
        }

        public Builder addTooltipKey(String translationKey) {
            this.tooltipKeys.add(Objects.requireNonNull(translationKey, "translationKey"));
            return this;
        }

        public Builder tooltipKeys(List<String> keys) {
            this.tooltipKeys.clear();
            if (keys != null) {
                keys.forEach(this::addTooltipKey);
            }
            return this;
        }

        public Builder tooltipProvider(ItemTooltipProvider tooltipProvider) {
            this.tooltipProvider = tooltipProvider;
            return this;
        }

        public Builder addTag(ResourceId tagId) {
            this.itemTags.add(Objects.requireNonNull(tagId, "tagId"));
            return this;
        }

        public Builder addTags(ResourceId... tagIds) {
            Objects.requireNonNull(tagIds, "tagIds");
            for (ResourceId tagId : tagIds) {
                addTag(tagId);
            }
            return this;
        }

        public Builder itemTags(List<ResourceId> tags) {
            this.itemTags.clear();
            if (tags != null) {
                tags.forEach(this::addTag);
            }
            return this;
        }

        public Builder creativeTab(ResourceId creativeTab) {
            this.creativeTab = creativeTab;
            return this;
        }

        public Builder model(ItemModelSpec model) {
            this.model = model;
            return this;
        }

        public Builder flatIcon(ResourceId itemId) {
            return model(ItemModelSpec.unifiedGenerated(itemId));
        }

        public Builder handheldIcon(ResourceId itemId) {
            return model(ItemModelSpec.unifiedHandheld(itemId));
        }

        public Builder useSound(ResourceId useSound) {
            this.useSound = useSound;
            return this;
        }

        public Builder equipSound(ResourceId equipSound) {
            this.equipSound = equipSound;
            return this;
        }

        public Builder eatSound(ResourceId eatSound) {
            this.eatSound = eatSound;
            return this;
        }

        public Builder breakSound(ResourceId breakSound) {
            this.breakSound = breakSound;
            return this;
        }

        public Builder addUseParticle(ParticleSpawnSpec particle) {
            this.useParticles.add(Objects.requireNonNull(particle, "particle"));
            return this;
        }

        public Builder useParticles(List<ParticleSpawnSpec> particles) {
            this.useParticles.clear();
            if (particles != null) {
                particles.forEach(this::addUseParticle);
            }
            return this;
        }

        public Builder addSwingParticle(ParticleSpawnSpec particle) {
            this.swingParticles.add(Objects.requireNonNull(particle, "particle"));
            return this;
        }

        public Builder swingParticles(List<ParticleSpawnSpec> particles) {
            this.swingParticles.clear();
            if (particles != null) {
                particles.forEach(this::addSwingParticle);
            }
            return this;
        }

        public Builder behavior(ItemBehavior behavior) {
            this.behavior = Objects.requireNonNull(behavior, "behavior");
            return this;
        }

        public Builder suppressReequipAnimation(boolean suppressReequipAnimation) {
            this.suppressReequipAnimation = suppressReequipAnimation;
            return this;
        }

        public ItemSettings build() {
            return new ItemSettings(this);
        }
    }
}
