package com.reveltechnologies.revel_lib.api.world;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.item.StatusEffectSpec;

import java.util.UUID;

public interface PlayerAccess {
    UUID uuid();

    String name();

    Vec3 position();

    Vec3 eyePosition();

    Vec3 lookVector();

    boolean isSneaking();

    boolean isCreative();

    boolean isSpectator();

    float health();

    float maxHealth();

    int foodLevel();

    int experienceLevel();

    ResourceId dimensionId();

    ItemStackData mainHand();

    ItemStackData offHand();

    ItemStackData equipment(EquipmentSlot slot);

    boolean giveItem(ItemStackData stack);

    void sendMessage(String text);

    void sendActionBar(String text);

    void addEffect(StatusEffectSpec effect);

    void removeEffect(ResourceId effectId);

    void teleport(ResourceId dimensionId, Vec3 target);

    boolean hasPermission(int level);

    default DataTag persistentData() {
        return new DataTag();
    }
}
