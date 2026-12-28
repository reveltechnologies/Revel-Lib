package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.client.ClientService;
import com.reveltechnologies.revel_lib.api.entity.EntityTypeSummary;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.lwjgl.glfw.GLFW;

import java.util.List;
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

    @Override
    public boolean isShiftDown() {
        return FMLEnvironment.dist == Dist.CLIENT && Screen.hasShiftDown();
    }

    @Override
    public boolean isControlDown() {
        return FMLEnvironment.dist == Dist.CLIENT && Screen.hasControlDown();
    }

    @Override
    public boolean isAltDown() {
        return FMLEnvironment.dist == Dist.CLIENT && Screen.hasAltDown();
    }

    @Override
    public boolean isKeyCodeDown(int keyCode) {
        if (FMLEnvironment.dist != Dist.CLIENT || keyCode < 0) {
            return false;
        }
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), keyCode);
    }

    @Override
    public boolean isMouseButtonDown(int button) {
        if (FMLEnvironment.dist != Dist.CLIENT || button < 0) {
            return false;
        }
        return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), button) == GLFW.GLFW_PRESS;
    }

    @Override
    public void playLocalSound(ResourceId soundId, float volume, float pitch) {
        if (FMLEnvironment.dist != Dist.CLIENT) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.playSound(NeoForgeTypeConverters.lookupSound(soundId), volume, pitch);
        }
    }

    @Override
    public List<EntityTypeSummary> listEntityTypes() {
        return RevelEntityManager.listEntityTypes();
    }

    @Override
    public boolean isEntityInTag(ResourceId entityType, ResourceId tagId) {
        return RevelEntityManager.isEntityInTag(entityType, tagId);
    }

    @Override
    public String translateKey(String key) {
        return FMLEnvironment.dist == Dist.CLIENT ? I18n.get(key) : key;
    }
}
