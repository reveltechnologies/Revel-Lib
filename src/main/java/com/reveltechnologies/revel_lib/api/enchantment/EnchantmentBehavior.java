package com.reveltechnologies.revel_lib.api.enchantment;

import com.reveltechnologies.revel_lib.api.entity.EntityContext;

public interface EnchantmentBehavior {
    EnchantmentBehavior NONE = new EnchantmentBehavior() {};

    default void onPostAttack(EntityContext attacker, EntityContext target, int level) {
    }

    default void onPostHurt(EntityContext target, EntityContext attacker, int level) {
    }

    default float getDamageBonus(int level, String entityCategory) {
        return 0.0f;
    }
}
