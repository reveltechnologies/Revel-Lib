package com.reveltechnologies.revel_lib.forge;

import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.RegistryService;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

public class ForgeRegistryService implements RegistryService {
    private static final Map<String, DeferredRegister<Item>> ITEM_REGISTERS = new HashMap<>();

    @Override
    public void registerItem(String modId, String name, ItemSettings settings) {
        DeferredRegister<Item> register = ITEM_REGISTERS.computeIfAbsent(
                modId, id -> DeferredRegister.create(ForgeRegistries.ITEMS, id)
        );

        register.register(name, () -> {
            Item.Properties props = new Item.Properties().stacksTo(settings.maxStackSize());
            if (settings.fireResistant()) {
                props.fireResistant();
            }
            return new Item(props);
        });
    }

    public static void attachAll(IEventBus modEventBus) {
        ITEM_REGISTERS.values().forEach(register -> register.register(modEventBus));
    }
}
