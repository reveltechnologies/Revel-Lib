package com.reveltechnologies.revel_lib.neoforge;

import com.mojang.serialization.MapCodec;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.resource.DynamicRecipeHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public final class RevelDynamicRecipe extends CustomRecipe {
    private final DynamicRecipeHandler handler;
    private final RecipeSerializer<?> serializer;

    public RevelDynamicRecipe(CraftingBookCategory category, DynamicRecipeHandler handler, RecipeSerializer<?> serializer) {
        super(category);
        this.handler = handler;
        this.serializer = serializer;
    }

    private static List<ItemStackData> toGrid(CraftingInput input) {
        List<ItemStackData> grid = new ArrayList<>(input.size());
        for (int i = 0; i < input.size(); i++) {
            grid.add(NeoForgeTypeConverters.fromItemStack(input.getItem(i)));
        }
        return grid;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return handler.assemble(toGrid(input)).isPresent();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return handler.assemble(toGrid(input))
                .map(NeoForgeTypeConverters::toItemStack)
                .orElse(ItemStack.EMPTY);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        List<ItemStackData> grid = toGrid(input);
        List<ItemStackData> remaining = handler.getRemainingItems(grid);
        NonNullList<ItemStack> out = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < Math.min(out.size(), remaining.size()); i++) {
            out.set(i, NeoForgeTypeConverters.toItemStack(remaining.get(i)));
        }
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return serializer;
    }

    public static final class Serializer implements RecipeSerializer<RevelDynamicRecipe> {
        private final DynamicRecipeHandler handler;
        private final MapCodec<RevelDynamicRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, RevelDynamicRecipe> streamCodec;

        public Serializer(DynamicRecipeHandler handler) {
            this.handler = handler;
            this.codec = CraftingBookCategory.CODEC.fieldOf("category")
                    .orElse(CraftingBookCategory.MISC)
                    .xmap(cat -> new RevelDynamicRecipe(cat, this.handler, this), CustomRecipe::category);
            this.streamCodec = CraftingBookCategory.STREAM_CODEC
                    .map(cat -> new RevelDynamicRecipe(cat, this.handler, this), CustomRecipe::category)
                    .cast();
        }

        @Override
        public MapCodec<RevelDynamicRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, RevelDynamicRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
