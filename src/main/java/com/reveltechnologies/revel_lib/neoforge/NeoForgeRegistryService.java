package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.RegistryService;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;

public class NeoForgeRegistryService implements RegistryService {
    private static final Map<String, DeferredRegister.Items> ITEM_REGISTERS = new HashMap<>();

    @Override
    public void registerItem(String modId, String name, ItemSettings settings) {
        DeferredRegister.Items register = ITEM_REGISTERS.computeIfAbsent(
                modId, DeferredRegister::createItems
        );

        Item.Properties props = new Item.Properties().stacksTo(settings.maxStackSize());
        if (settings.fireResistant()) {
            props.fireResistant();
        }

        register.registerSimpleItem(name, props);
    }

    public static void attachAll(IEventBus modEventBus) {
        ITEM_REGISTERS.values().forEach(register -> register.register(modEventBus));
    }
}

