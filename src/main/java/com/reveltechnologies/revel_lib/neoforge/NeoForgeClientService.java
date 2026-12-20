package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.client.ClientService;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class NeoForgeClientService implements ClientService {
    private static Predicate<ResourceId> keyDownHandler = id -> false;
    private static Supplier<Boolean> screenOpenHandler = () -> false;
    private static Consumer<String> overlayMessageHandler = msg -> {};
    private static Supplier<Optional<PlayerAccess>> localPlayerHandler = Optional::empty;

    static void installClientHandlers(
            Predicate<ResourceId> keyDown,
            Supplier<Boolean> screenOpen,
            Consumer<String> overlayMessage,
            Supplier<Optional<PlayerAccess>> localPlayer
    ) {
        keyDownHandler = keyDown;
        screenOpenHandler = screenOpen;
        overlayMessageHandler = overlayMessage;
        localPlayerHandler = localPlayer;
    }

    @Override
    public boolean isKeyDown(ResourceId keyMappingId) {
        return FMLEnvironment.dist == Dist.CLIENT && keyDownHandler.test(keyMappingId);
    }

    @Override
    public boolean isScreenOpen() {
        return FMLEnvironment.dist == Dist.CLIENT && screenOpenHandler.get();
    }

    @Override
    public void displayOverlayMessage(String text) {
        if (FMLEnvironment.dist == Dist.CLIENT && text != null) {
            overlayMessageHandler.accept(text);
        }
    }

    @Override
    public Optional<PlayerAccess> localPlayer() {
        return FMLEnvironment.dist == Dist.CLIENT ? localPlayerHandler.get() : Optional.empty();
    }
}
