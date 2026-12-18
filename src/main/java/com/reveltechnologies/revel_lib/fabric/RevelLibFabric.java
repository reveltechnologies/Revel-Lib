package com.reveltechnologies.revel_lib.fabric;

import com.reveltechnologies.revel_lib.api.RevelLibMod;
import net.fabricmc.api.ModInitializer;

import java.util.ServiceLoader;

public class RevelLibFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FabricNetworkService.initServer();

        for (RevelLibMod mod : ServiceLoader.load(RevelLibMod.class)) {
            mod.onInitialize();
        }
    }
}
