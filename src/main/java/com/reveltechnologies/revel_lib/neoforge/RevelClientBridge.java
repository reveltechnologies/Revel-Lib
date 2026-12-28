package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

public final class RevelClientBridge {
    @FunctionalInterface
    public interface ScreenOpener {
        void open(ResourceId screenId, Level level, BlockPos pos);
    }

    private static ScreenOpener screenOpener = (id, level, pos) -> {};
    private static Supplier<HolderLookup.Provider> clientRegistryAccess = () -> null;

    private RevelClientBridge() {
    }

    public static void setScreenOpener(ScreenOpener opener) {
        screenOpener = opener;
    }

    public static void openScreen(ResourceId screenId, Level level, BlockPos pos) {
        screenOpener.open(screenId, level, pos);
    }

    public static void setClientRegistryAccess(Supplier<HolderLookup.Provider> supplier) {
        clientRegistryAccess = supplier != null ? supplier : () -> null;
    }

    public static HolderLookup.Provider getClientRegistryAccess() {
        return clientRegistryAccess.get();
    }
}
