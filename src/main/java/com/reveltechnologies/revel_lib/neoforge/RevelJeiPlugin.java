package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.compat.RecipeViewerInfoSpec;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.resource.DynamicRecipeHandler;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@JeiPlugin
public final class RevelJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_UID = ResourceLocation.fromNamespaceAndPath("revel_lib", "jei_plugin");
    private final Map<ResourceId, CategoryBundle> categories = new LinkedHashMap<>();

    private record CategoryBundle(
            RecipeViewerInfoSpec spec,
            RecipeType<GroupedDisplayRecipe> recipeType,
            List<GroupedDisplayRecipe> recipes
    ) {
    }

    public record GroupedDisplayRecipe(ItemStack inputItem, List<ItemStack> outputs, String labelKey) {
    }

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    private List<RecipeViewerInfoSpec> currentSpecs() {
        return NeoForgeRegistryService.getAllRecipeViewerInfos();
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        categories.clear();
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        for (RecipeViewerInfoSpec spec : currentSpecs()) {
            if (spec.examples().isEmpty()) {
                continue;
            }
            RecipeType<GroupedDisplayRecipe> rt = RecipeType.create(
                    spec.id().namespace(),
                    spec.id().path(),
                    GroupedDisplayRecipe.class
            );
            List<GroupedDisplayRecipe> grouped = groupExamples(spec.examples());
            if (!grouped.isEmpty()) {
                categories.put(spec.id(), new CategoryBundle(spec, rt, grouped));
                registration.addRecipeCategories(new DynamicGridCategory(spec, rt, guiHelper));
            }
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (RecipeViewerInfoSpec spec : currentSpecs()) {
            if (spec.examples().isEmpty() && !spec.descriptionKeys().isEmpty() && !spec.targetItems().isEmpty()) {
                List<ItemStack> targets = new ArrayList<>();
                for (ResourceId itemId : spec.targetItems()) {
                    Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(itemId));
                    if (item != Items.AIR) {
                        targets.add(new ItemStack(item));
                    }
                }
                if (!targets.isEmpty()) {
                    List<Component> lines = new ArrayList<>();
                    for (String key : spec.descriptionKeys()) {
                        lines.add(Component.translatable(key));
                    }
                    registration.addIngredientInfo(targets, VanillaTypes.ITEM_STACK, lines.toArray(new Component[0]));
                }
            }
        }
        for (CategoryBundle bundle : categories.values()) {
            registration.addRecipes(bundle.recipeType(), bundle.recipes());
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (CategoryBundle bundle : categories.values()) {
            for (ResourceId itemId : bundle.spec().targetItems()) {
                Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(itemId));
                if (item != Items.AIR) {
                    registration.addRecipeCatalyst(new ItemStack(item), bundle.recipeType());
                }
            }
            if (bundle.spec().workstation() != null) {
                Item ws = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(bundle.spec().workstation()));
                if (ws != Items.AIR) {
                    registration.addRecipeCatalyst(new ItemStack(ws), bundle.recipeType());
                }
            }
        }
    }

    private static List<GroupedDisplayRecipe> groupExamples(List<DynamicRecipeHandler.DisplayExample> examples) {
        Map<String, List<DynamicRecipeHandler.DisplayExample>> byInput = new LinkedHashMap<>();
        for (DynamicRecipeHandler.DisplayExample ex : examples) {
            String key = ex.inputs().isEmpty() ? "none" : ex.inputs().get(0).itemId().toString();
            byInput.computeIfAbsent(key, ignored -> new ArrayList<>()).add(ex);
        }
        List<GroupedDisplayRecipe> result = new ArrayList<>();
        for (List<DynamicRecipeHandler.DisplayExample> list : byInput.values()) {
            ItemStackData firstIn = list.get(0).inputs().isEmpty() ? ItemStackData.EMPTY : list.get(0).inputs().get(0);
            ItemStack inputMc = NeoForgeTypeConverters.toItemStack(firstIn);
            List<ItemStack> outputs = new ArrayList<>();
            for (DynamicRecipeHandler.DisplayExample ex : list) {
                ItemStack outMc = NeoForgeTypeConverters.toItemStack(ex.output());
                if (!outMc.isEmpty()) {
                    outputs.add(outMc);
                }
            }
            String label = list.get(0).indicatorKey();
            for (int start = 0; start < Math.max(1, outputs.size()); start += 18) {
                int end = Math.min(outputs.size(), start + 18);
                result.add(new GroupedDisplayRecipe(inputMc, outputs.subList(start, end), label));
                if (outputs.isEmpty()) {
                    break;
                }
            }
        }
        return result;
    }

    private static final class DynamicGridCategory implements IRecipeCategory<GroupedDisplayRecipe> {
        private static final int WIDTH = 160;
        private static final int HEIGHT = 72;
        private final RecipeViewerInfoSpec spec;
        private final RecipeType<GroupedDisplayRecipe> recipeType;
        private final IDrawable background;
        private final IDrawable icon;
        private final Component title;

        DynamicGridCategory(RecipeViewerInfoSpec spec, RecipeType<GroupedDisplayRecipe> recipeType, IGuiHelper guiHelper) {
            this.spec = spec;
            this.recipeType = recipeType;
            this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
            ItemStack iconStack = ItemStack.EMPTY;
            if (spec.workstation() != null) {
                iconStack = new ItemStack(BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(spec.workstation())));
            } else if (!spec.targetItems().isEmpty()) {
                iconStack = new ItemStack(BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(spec.targetItems().get(0))));
            }
            this.icon = guiHelper.createDrawableItemStack(iconStack.isEmpty() ? new ItemStack(Items.BOOK) : iconStack);
            this.title = spec.titleKey() != null && !spec.titleKey().isBlank()
                    ? Component.translatable(spec.titleKey())
                    : Component.literal(spec.id().path());
        }

        @Override
        public RecipeType<GroupedDisplayRecipe> getRecipeType() {
            return recipeType;
        }

        @Override
        public Component getTitle() {
            return title;
        }

        @Override
        @SuppressWarnings("removal")
        public IDrawable getBackground() {
            return background;
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        @Override
        public int getWidth() {
            return WIDTH;
        }

        @Override
        public int getHeight() {
            return HEIGHT;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, GroupedDisplayRecipe recipe, IFocusGroup focuses) {
            if (!recipe.inputItem().isEmpty()) {
                builder.addSlot(RecipeIngredientRole.INPUT, 10, 27).addItemStack(recipe.inputItem());
            }
            List<ItemStack> outs = recipe.outputs();
            for (int i = 0; i < outs.size() && i < 18; i++) {
                int col = i % 6;
                int row = i / 6;
                builder.addSlot(RecipeIngredientRole.OUTPUT, 48 + col * 18, 9 + row * 18)
                        .addItemStack(outs.get(i));
            }
        }

        @Override
        public void draw(GroupedDisplayRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
            // Draw crisp slot backgrounds for input and 3x6 output grid
            drawSlotRect(graphics, 9, 26);
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 6; col++) {
                    drawSlotRect(graphics, 47 + col * 18, 8 + row * 18);
                }
            }
            graphics.drawString(Minecraft.getInstance().font, "->", 31, 31, 0xFF404040, false);
            if (recipe.labelKey() != null && !recipe.labelKey().isBlank()) {
                Component line = Component.translatable(recipe.labelKey());
                graphics.drawString(Minecraft.getInstance().font, line, 4, 63, 0xFF555555, false);
            }
        }

        private static void drawSlotRect(GuiGraphics graphics, int x, int y) {
            graphics.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
            graphics.fill(x, y, x + 17, y + 1, 0xFF373737);
            graphics.fill(x, y, x + 1, y + 17, 0xFF373737);
            graphics.fill(x + 17, y + 1, x + 18, y + 18, 0xFFFFFFFF);
            graphics.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF);
        }
    }
}
