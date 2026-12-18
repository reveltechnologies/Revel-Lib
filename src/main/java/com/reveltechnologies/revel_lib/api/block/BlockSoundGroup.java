package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

/**
 * Sound group for blocks: either a built-in vanilla preset or a fully custom set of sound events.
 */
public final class BlockSoundGroup {
    public enum Preset {
        STONE,
        WOOD,
        METAL,
        GLASS,
        GRASS,
        GRAVEL,
        SAND,
        WOOL,
        SNOW,
        SLIME,
        HONEY,
        COPPER,
        DEEPSLATE,
        AMETHYST,
        BAMBOO,
        NETHERRACK,
        SOUL_SAND,
        ANVIL,
        LADDER,
        SCAFFOLDING,
        CUSTOM
    }

    public static final BlockSoundGroup STONE = preset(Preset.STONE);
    public static final BlockSoundGroup WOOD = preset(Preset.WOOD);
    public static final BlockSoundGroup METAL = preset(Preset.METAL);
    public static final BlockSoundGroup GLASS = preset(Preset.GLASS);
    public static final BlockSoundGroup GRASS = preset(Preset.GRASS);
    public static final BlockSoundGroup GRAVEL = preset(Preset.GRAVEL);
    public static final BlockSoundGroup SAND = preset(Preset.SAND);
    public static final BlockSoundGroup WOOL = preset(Preset.WOOL);
    public static final BlockSoundGroup SNOW = preset(Preset.SNOW);
    public static final BlockSoundGroup SLIME = preset(Preset.SLIME);
    public static final BlockSoundGroup HONEY = preset(Preset.HONEY);
    public static final BlockSoundGroup COPPER = preset(Preset.COPPER);
    public static final BlockSoundGroup DEEPSLATE = preset(Preset.DEEPSLATE);
    public static final BlockSoundGroup AMETHYST = preset(Preset.AMETHYST);
    public static final BlockSoundGroup BAMBOO = preset(Preset.BAMBOO);
    public static final BlockSoundGroup NETHERRACK = preset(Preset.NETHERRACK);
    public static final BlockSoundGroup SOUL_SAND = preset(Preset.SOUL_SAND);
    public static final BlockSoundGroup ANVIL = preset(Preset.ANVIL);
    public static final BlockSoundGroup LADDER = preset(Preset.LADDER);
    public static final BlockSoundGroup SCAFFOLDING = preset(Preset.SCAFFOLDING);

    private final Preset preset;
    private final float volume;
    private final float pitch;
    private final ResourceId breakSound;
    private final ResourceId stepSound;
    private final ResourceId placeSound;
    private final ResourceId hitSound;
    private final ResourceId fallSound;

    private BlockSoundGroup(
            Preset preset,
            float volume,
            float pitch,
            ResourceId breakSound,
            ResourceId stepSound,
            ResourceId placeSound,
            ResourceId hitSound,
            ResourceId fallSound
    ) {
        this.preset = preset;
        this.volume = volume;
        this.pitch = pitch;
        this.breakSound = breakSound;
        this.stepSound = stepSound;
        this.placeSound = placeSound;
        this.hitSound = hitSound;
        this.fallSound = fallSound;
    }

    public static BlockSoundGroup preset(Preset preset) {
        Objects.requireNonNull(preset, "preset");
        if (preset == Preset.CUSTOM) {
            throw new IllegalArgumentException("Use BlockSoundGroup.custom(...) for custom sound groups");
        }
        return new BlockSoundGroup(preset, 1.0f, 1.0f, null, null, null, null, null);
    }

    public static BlockSoundGroup custom(
            float volume,
            float pitch,
            ResourceId breakSound,
            ResourceId stepSound,
            ResourceId placeSound,
            ResourceId hitSound,
            ResourceId fallSound
    ) {
        return new BlockSoundGroup(
                Preset.CUSTOM,
                volume,
                pitch,
                Objects.requireNonNull(breakSound, "breakSound"),
                Objects.requireNonNull(stepSound, "stepSound"),
                Objects.requireNonNull(placeSound, "placeSound"),
                Objects.requireNonNull(hitSound, "hitSound"),
                Objects.requireNonNull(fallSound, "fallSound")
        );
    }

    public Preset preset() {
        return preset;
    }

    public boolean isCustom() {
        return preset == Preset.CUSTOM;
    }

    public float volume() {
        return volume;
    }

    public float pitch() {
        return pitch;
    }

    public ResourceId breakSound() {
        return breakSound;
    }

    public ResourceId stepSound() {
        return stepSound;
    }

    public ResourceId placeSound() {
        return placeSound;
    }

    public ResourceId hitSound() {
        return hitSound;
    }

    public ResourceId fallSound() {
        return fallSound;
    }
}
