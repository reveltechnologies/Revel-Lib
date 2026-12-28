package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.RevelLibMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.ServiceLoader;

@Mod("revel_lib")
public class RevelLibNeoForge {
    public RevelLibNeoForge(IEventBus modEventBus) {
        NeoForgeEventBus.ensureHooked();
        RevelEntityManager.registerPackets();
        RevelMountController.registerPackets();
        modEventBus.addListener(NeoForgeNetworkService::registerPayloads);

        for (RevelLibMod mod : ServiceLoader.load(RevelLibMod.class)) {
            mod.onInitialize();
        }

        NeoForgeRegistryService.attachAll(modEventBus);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            RevelNeoForgeClient.register(modEventBus);
        }
    }
}
