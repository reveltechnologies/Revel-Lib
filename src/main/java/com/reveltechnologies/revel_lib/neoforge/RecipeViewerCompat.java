package com.reveltechnologies.revel_lib.neoforge;

import net.neoforged.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Zero-dependency reflective bridge for syncing container search bars with EMI and JEI.
 */
final class RecipeViewerCompat {
    private static final boolean EMI_LOADED = ModList.get().isLoaded("emi");
    private static final boolean JEI_LOADED = ModList.get().isLoaded("jei");

    private RecipeViewerCompat() {
    }

    static boolean isRecipeViewerLoaded() {
        return EMI_LOADED || JEI_LOADED;
    }

    static String getSearchText() {
        if (EMI_LOADED) {
            try {
                Class<?> emiApi = Class.forName("dev.emi.emi.api.EmiApi");
                Method getSearch = emiApi.getMethod("getSearchText");
                Object result = getSearch.invoke(null);
                if (result instanceof String s) {
                    return s;
                }
            } catch (Throwable ignored) {
            }
        }
        if (JEI_LOADED) {
            Object runtime = findJeiRuntime();
            if (runtime != null) {
                try {
                    Method getFilter = runtime.getClass().getMethod("getIngredientFilter");
                    Object filter = getFilter.invoke(runtime);
                    if (filter != null) {
                        Method getText = filter.getClass().getMethod("getFilterText");
                        Object result = getText.invoke(filter);
                        if (result instanceof String s) {
                            return s;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    static void setSearchText(String query) {
        String safe = query == null ? "" : query;
        if (EMI_LOADED) {
            try {
                Class<?> emiApi = Class.forName("dev.emi.emi.api.EmiApi");
                Method setSearch = emiApi.getMethod("setSearchText", String.class);
                setSearch.invoke(null, safe);
            } catch (Throwable ignored) {
            }
        }
        if (JEI_LOADED) {
            Object runtime = findJeiRuntime();
            if (runtime != null) {
                try {
                    Method getFilter = runtime.getClass().getMethod("getIngredientFilter");
                    Object filter = getFilter.invoke(runtime);
                    if (filter != null) {
                        Method setText = filter.getClass().getMethod("setFilterText", String.class);
                        setText.invoke(filter, safe);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static Object findJeiRuntime() {
        // Create exposes its active IJeiRuntime statically
        try {
            Class<?> createJei = Class.forName("com.simibubi.create.compat.jei.CreateJEI");
            Field runtimeField = createJei.getField("runtime");
            Object rt = runtimeField.get(null);
            if (rt != null) {
                return rt;
            }
        } catch (Throwable ignored) {
        }
        // Generic JEI fallback
        try {
            Class<?> internal = Class.forName("mezz.jei.common.Internal");
            Method getOpt = internal.getMethod("getOptionalJeiRuntime");
            Object opt = getOpt.invoke(null);
            if (opt instanceof Optional<?> o && o.isPresent()) {
                return o.get();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
