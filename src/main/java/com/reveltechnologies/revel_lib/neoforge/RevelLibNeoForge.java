package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.RevelLibMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

import java.util.ServiceLoader;

@Mod("revel_lib")
public class RevelLibNeoForge {
    public RevelLibNeoForge(IEventBus modEventBus) {
        for (RevelLibMod mod : ServiceLoader.load(RevelLibMod.class)) {
            mod.onInitialize();
        }

        NeoForgeRegistryService.attachAll(modEventBus);
    }
}
