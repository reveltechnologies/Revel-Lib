package com.reveltechnologies.revel_lib.api;

import java.util.Objects;

/**
 * Loader-agnostic identifier in {@code namespace:path} format (equivalent to Minecraft's ResourceLocation / Identifier).
 */
public record ResourceId(String namespace, String path) {
    public ResourceId {
        Objects.requireNonNull(namespace, "namespace");
        Objects.requireNonNull(path, "path");
        if (namespace.isEmpty() || !namespace.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Invalid namespace: '" + namespace + "'");
        }
        if (path.isEmpty() || !path.matches("[a-z0-9/._-]+")) {
            throw new IllegalArgumentException("Invalid path: '" + path + "'");
        }
    }

    public static ResourceId of(String namespace, String path) {
        return new ResourceId(namespace, path);
    }

    public static ResourceId minecraft(String path) {
        return new ResourceId("minecraft", path);
    }

    public static ResourceId parse(String id) {
        Objects.requireNonNull(id, "id");
        int colon = id.indexOf(':');
        if (colon < 0) {
            return minecraft(id);
        }
        return new ResourceId(id.substring(0, colon), id.substring(colon + 1));
    }

    @Override
    public String toString() {
        return namespace + ":" + path;
    }
}
