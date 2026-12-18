package com.reveltechnologies.revel_lib.forge;

import com.reveltechnologies.revel_lib.api.RevelLibMod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.ServiceLoader;

@Mod("revel_lib")
public class RevelLibForge {
    public RevelLibForge(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        for (RevelLibMod mod : ServiceLoader.load(RevelLibMod.class)) {
            mod.onInitialize();
        }

        ForgeRegistryService.attachAll(modEventBus);
    }
}
