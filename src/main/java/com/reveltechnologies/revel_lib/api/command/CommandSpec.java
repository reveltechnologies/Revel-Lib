package com.reveltechnologies.revel_lib.api.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;

public final class CommandSpec {
    private final String name;
    private final CommandArgType argType;
    private final int permissionLevel;
    private final ToIntFunction<CommandContext> executor;
    private final List<CommandSpec> children;

    private CommandSpec(Builder builder) {
        this.name = builder.name;
        this.argType = builder.argType;
        this.permissionLevel = builder.permissionLevel;
        this.executor = builder.executor;
        this.children = List.copyOf(builder.children);
    }

    public static Builder literal(String name) {
        return new Builder(name, null);
    }

    public static Builder argument(String name, CommandArgType argType) {
        return new Builder(name, Objects.requireNonNull(argType, "argType"));
    }

    public String name() {
        return name;
    }

    public boolean isArgument() {
        return argType != null;
    }

    public CommandArgType argType() {
        return argType;
    }

    public int permissionLevel() {
        return permissionLevel;
    }

    public ToIntFunction<CommandContext> executor() {
        return executor;
    }

    public List<CommandSpec> children() {
        return children;
    }

    public static final class Builder {
        private final String name;
        private final CommandArgType argType;
        private int permissionLevel = 0;
        private ToIntFunction<CommandContext> executor;
        private final List<CommandSpec> children = new ArrayList<>();

        private Builder(String name, CommandArgType argType) {
            this.name = Objects.requireNonNull(name, "name");
            if (name.isBlank()) {
                throw new IllegalArgumentException("name must not be blank");
            }
            this.argType = argType;
        }

        public Builder requiresPermission(int level) {
            if (level < 0 || level > 4) {
                throw new IllegalArgumentException("permissionLevel must be in [0, 4]");
            }
            this.permissionLevel = level;
            return this;
        }

        public Builder then(CommandSpec child) {
            this.children.add(Objects.requireNonNull(child, "child"));
            return this;
        }

        public Builder then(Builder childBuilder) {
            return then(Objects.requireNonNull(childBuilder, "childBuilder").build());
        }

        public Builder executes(ToIntFunction<CommandContext> executor) {
            this.executor = Objects.requireNonNull(executor, "executor");
            return this;
        }

        public CommandSpec build() {
            return new CommandSpec(this);
        }
    }
}
