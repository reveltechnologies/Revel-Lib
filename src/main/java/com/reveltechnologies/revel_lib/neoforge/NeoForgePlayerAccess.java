package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.item.StatusEffectSpec;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.UUID;

public final class NeoForgePlayerAccess implements PlayerAccess {
    private final Player player;

    public NeoForgePlayerAccess(Player player) {
        this.player = player;
    }

    public Player player() {
        return player;
    }

    @Override
    public UUID uuid() {
        return player.getUUID();
    }

    @Override
    public String name() {
        return player.getGameProfile().getName();
    }

    @Override
    public Vec3 position() {
        return NeoForgeTypeConverters.fromVec3(player.position());
    }

    @Override
    public Vec3 eyePosition() {
        return NeoForgeTypeConverters.fromVec3(player.getEyePosition());
    }

    @Override
    public Vec3 lookVector() {
        return NeoForgeTypeConverters.fromVec3(player.getLookAngle());
    }

    @Override
    public boolean isSneaking() {
        return player.isShiftKeyDown();
    }

    @Override
    public boolean isCreative() {
        return player.isCreative();
    }

    @Override
    public boolean isSpectator() {
        return player.isSpectator();
    }

    @Override
    public float health() {
        return player.getHealth();
    }

    @Override
    public float maxHealth() {
        return player.getMaxHealth();
    }

    @Override
    public int foodLevel() {
        return player.getFoodData().getFoodLevel();
    }

    @Override
    public int experienceLevel() {
        return player.experienceLevel;
    }

    @Override
    public ResourceId dimensionId() {
        return NeoForgeTypeConverters.fromResourceLocation(player.level().dimension().location());
    }

    @Override
    public ItemStackData mainHand() {
        return NeoForgeTypeConverters.fromItemStack(player.getMainHandItem());
    }

    @Override
    public ItemStackData offHand() {
        return NeoForgeTypeConverters.fromItemStack(player.getOffhandItem());
    }

    @Override
    public ItemStackData equipment(EquipmentSlot slot) {
        return NeoForgeTypeConverters.fromItemStack(player.getItemBySlot(NeoForgeTypeConverters.toEquipmentSlot(slot)));
    }

    @Override
    public boolean giveItem(ItemStackData stack) {
        ItemStack mcStack = NeoForgeTypeConverters.toItemStack(stack);
        if (mcStack.isEmpty()) {
            return false;
        }
        return player.getInventory().add(mcStack);
    }

    @Override
    public void sendMessage(String text) {
        player.sendSystemMessage(Component.literal(text));
    }

    @Override
    public void sendActionBar(String text) {
        if (text == null || text.isEmpty()) {
            player.displayClientMessage(Component.empty(), true);
            return;
        }
        String remaining = text;
        net.minecraft.ChatFormatting color = null;
        if (remaining.startsWith("red:")) {
            color = net.minecraft.ChatFormatting.RED;
            remaining = remaining.substring(4);
        } else if (remaining.startsWith("green:")) {
            color = net.minecraft.ChatFormatting.GREEN;
            remaining = remaining.substring(6);
        } else if (remaining.startsWith("gold:")) {
            color = net.minecraft.ChatFormatting.GOLD;
            remaining = remaining.substring(5);
        } else if (remaining.startsWith("gray:")) {
            color = net.minecraft.ChatFormatting.GRAY;
            remaining = remaining.substring(5);
        } else if (remaining.startsWith("dark_gray:")) {
            color = net.minecraft.ChatFormatting.DARK_GRAY;
            remaining = remaining.substring(10);
        } else if (remaining.startsWith("white:")) {
            color = net.minecraft.ChatFormatting.WHITE;
            remaining = remaining.substring(6);
        }
        Component comp = remaining.startsWith("key:")
                ? Component.translatable(remaining.substring(4))
                : Component.literal(remaining);
        if (color != null) {
            comp = comp.copy().withStyle(color);
        }
        player.displayClientMessage(comp, true);
    }

    @Override
    public void addEffect(StatusEffectSpec effect) {
        MobEffect mobEffect = BuiltInRegistries.MOB_EFFECT.get(NeoForgeTypeConverters.toResourceLocation(effect.effectId()));
        if (mobEffect != null) {
            player.addEffect(new MobEffectInstance(
                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mobEffect),
                    effect.durationTicks(),
                    effect.amplifier(),
                    false,
                    effect.showParticles(),
                    effect.showIcon()
            ));
        }
    }

    @Override
    public void removeEffect(ResourceId effectId) {
        MobEffect mobEffect = BuiltInRegistries.MOB_EFFECT.get(NeoForgeTypeConverters.toResourceLocation(effectId));
        if (mobEffect != null) {
            player.removeEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mobEffect));
        }
    }

    @Override
    public void teleport(ResourceId dimensionId, Vec3 target) {
        if (player instanceof ServerPlayer sp) {
            MinecraftServer server = sp.getServer();
            if (server != null) {
                ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, NeoForgeTypeConverters.toResourceLocation(dimensionId));
                ServerLevel dest = server.getLevel(key);
                if (dest != null) {
                    sp.teleportTo(dest, target.x(), target.y(), target.z(), sp.getYRot(), sp.getXRot());
                    return;
                }
            }
        }
        player.teleportTo(target.x(), target.y(), target.z());
    }

    @Override
    public boolean hasPermission(int level) {
        return player.hasPermissions(level);
    }

    @Override
    public DataTag persistentData() {
        return NeoForgeTypeConverters.fromCompoundTag(player.getPersistentData());
    }

    @Override
    public java.util.Optional<ResourceId> respawnDimension() {
        if (player instanceof ServerPlayer sp) {
            return java.util.Optional.of(NeoForgeTypeConverters.fromResourceLocation(sp.getRespawnDimension().location()));
        }
        return java.util.Optional.empty();
    }

    @Override
    public java.util.Optional<Vec3> respawnPosition() {
        if (player instanceof ServerPlayer sp && sp.getRespawnPosition() != null) {
            var p = sp.getRespawnPosition();
            return java.util.Optional.of(new Vec3(p.getX(), p.getY(), p.getZ()));
        }
        return java.util.Optional.empty();
    }

    @Override
    public java.util.Optional<com.reveltechnologies.revel_lib.api.world.EntityAccess> getVehicle() {
        return player.getVehicle() != null
                ? java.util.Optional.of(new NeoForgeEntityAccess(player.getVehicle()))
                : java.util.Optional.empty();
    }

    @Override
    public com.reveltechnologies.revel_lib.api.world.EntityAccess asEntity() {
        return new NeoForgeEntityAccess(player);
    }

    @Override
    public void openScreen(ResourceId screenId, BlockPos pos) {
        if (player.level().isClientSide()) {
            RevelClientBridge.openScreen(screenId, player.level(), NeoForgeTypeConverters.toBlockPos(pos));
        } else if (player instanceof ServerPlayer sp) {
            NeoForgeRegistryService.openContainerScreen(sp, screenId, NeoForgeTypeConverters.toBlockPos(pos));
        }
    }

    @Override
    public void openEntityScreen(ResourceId screenId, com.reveltechnologies.revel_lib.api.world.EntityAccess entity) {
        if (player instanceof ServerPlayer sp && entity instanceof NeoForgeEntityAccess ea) {
            NeoForgeRegistryService.openEntityScreen(sp, screenId, ea.entity());
        }
    }

    @Override
    public void sendTranslatableMessage(String translationKey, Object... args) {
        player.sendSystemMessage(Component.translatable(translationKey, args));
    }

    @Override
    public void sendTranslatableActionBar(String translationKey, Object... args) {
        player.displayClientMessage(Component.translatable(translationKey, args), true);
    }
}
