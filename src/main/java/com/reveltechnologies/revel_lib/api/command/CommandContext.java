package com.reveltechnologies.revel_lib.api.command;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public final class CommandContext {
    private final WorldAccess world;
    private final PlayerAccess sender;
    private final Map<String, Object> arguments;
    private final Consumer<String> feedbackConsumer;
    private final Consumer<String> errorConsumer;

    public CommandContext(
            WorldAccess world,
            PlayerAccess sender,
            Map<String, Object> arguments,
            Consumer<String> feedbackConsumer,
            Consumer<String> errorConsumer
    ) {
        this.world = world;
        this.sender = sender;
        this.arguments = arguments == null ? Map.of() : Map.copyOf(arguments);
        this.feedbackConsumer = feedbackConsumer != null ? feedbackConsumer : ignored -> {};
        this.errorConsumer = errorConsumer != null ? errorConsumer : ignored -> {};
    }

    public WorldAccess world() {
        return world;
    }

    public Optional<PlayerAccess> sender() {
        return Optional.ofNullable(sender);
    }

    public String getString(String name) {
        Object v = arguments.get(name);
        return v != null ? v.toString() : "";
    }

    public int getInt(String name) {
        Object v = arguments.get(name);
        return v instanceof Number n ? n.intValue() : 0;
    }

    public long getLong(String name) {
        Object v = arguments.get(name);
        return v instanceof Number n ? n.longValue() : 0L;
    }

    public double getDouble(String name) {
        Object v = arguments.get(name);
        return v instanceof Number n ? n.doubleValue() : 0.0;
    }

    public boolean getBoolean(String name) {
        Object v = arguments.get(name);
        return v instanceof Boolean b && b;
    }

    public PlayerAccess getPlayer(String name) {
        Object v = arguments.get(name);
        return v instanceof PlayerAccess p ? p : null;
    }

    public BlockPos getBlockPos(String name) {
        Object v = arguments.get(name);
        return v instanceof BlockPos pos ? pos : null;
    }

    public Vec3 getVec3(String name) {
        Object v = arguments.get(name);
        if (v instanceof Vec3 vec) {
            return vec;
        }
        if (v instanceof BlockPos pos) {
            return Vec3.blockCenter(pos);
        }
        return null;
    }

    public DataTag getDataTag(String name) {
        Object v = arguments.get(name);
        return v instanceof DataTag tag ? tag.copy() : new DataTag();
    }

    public boolean hasArgument(String name) {
        return arguments.containsKey(name);
    }

    public ResourceId getResourceId(String name) {
        Object v = arguments.get(name);
        if (v instanceof ResourceId id) {
            return id;
        }
        return v instanceof String s ? ResourceId.parse(s) : null;
    }

    public void sendSuccess(String message) {
        feedbackConsumer.accept(Objects.requireNonNull(message, "message"));
    }

    public void sendFailure(String message) {
        errorConsumer.accept(Objects.requireNonNull(message, "message"));
    }
}
