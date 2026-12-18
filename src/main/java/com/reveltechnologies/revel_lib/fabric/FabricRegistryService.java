package com.reveltechnologies.revel_lib.fabric;

import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.RegistryService;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class FabricRegistryService implements RegistryService {
    @Override
    public void registerItem(String modId, String name, ItemSettings settings) {
        Item.Properties props = new Item.Properties().stacksTo(settings.maxStackSize());
        if (settings.fireResistant()) {
            props.fireResistant();
        }

        Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(modId, name),
                new Item(props)
        );
    }
}
