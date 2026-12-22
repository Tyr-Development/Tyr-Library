package io.github.heatwaveqc.tyr.library.client;

import io.github.heatwaveqc.tyr.library.discovery.*;
import java.util.List;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import mezz.jei.api.*;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;

@JeiPlugin
public final class TyrJeiPlugin implements IModPlugin {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("tyr_library", "discovery");
    private static final RecipeType<CraftingDisplay> TYPE = RecipeType.create("tyr_library", "special_crafting", CraftingDisplay.class);
    // EMI owns the page when both are present, including JEI-to-EMI bridge.
    private static boolean enabled() { return !ModList.get().isLoaded("emi"); }
    @Override public ResourceLocation getPluginUid() { return ID; }
    private List<MachineCategory> machines = List.of();

    @Override public void registerCategories(IRecipeCategoryRegistration registration) {
        if (!enabled()) return;
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new Category(gui.createDrawableIngredient(VanillaTypes.ITEM_STACK,
            new ItemStack(Items.CRAFTING_TABLE))));
        machines = ViewerContext.machines().stream().map(pages -> {
            var station = new ItemStack(BuiltInRegistries.ITEM.get(pages.station()));
            return new MachineCategory(pages, station, new RecipeType<>(pages.category(), MachineDisplay.class),
                gui.createDrawableIngredient(VanillaTypes.ITEM_STACK, station), gui.getRecipeArrow());
        }).toList();
        machines.forEach(category -> registration.addRecipeCategories(category));
    }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        machines.forEach(category -> registration.addRecipeCatalyst(category.station(), category.type()));
    }
    @Override public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (!enabled() || level == null) return;
        registration.addRecipes(TYPE, ViewerContext.collect(level.getRecipeManager()));
        machines.forEach(category -> registration.addRecipes(category.type(), category.pages().rows()));
    }

    /** Each workstation owns one category. The server source ID is distinct from the viewer ID. */
    private record MachineCategory(MachinePages pages, ItemStack station, RecipeType<MachineDisplay> type,
            IDrawable icon, IDrawable arrow) implements IRecipeCategory<MachineDisplay> {
        @Override public RecipeType<MachineDisplay> getRecipeType() { return type; }
        @Override public Component getTitle() { return station.getHoverName(); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return MachineLayout.WIDTH; }
        @Override public int getHeight() { return MachineLayout.HEIGHT; }
        @Override public ResourceLocation getRegistryName(MachineDisplay row) { return pages.displayId(row); }
        @Override public List<ResourceLocation> getSourceRecipeIds(MachineDisplay row) { return List.of(row.source()); }
        @Override public void draw(MachineDisplay row, IRecipeSlotsView slots, GuiGraphics graphics, double x, double y) {
            arrow.draw(graphics, MachineLayout.ARROW_X, MachineLayout.ARROW_Y);
        }
        @Override public void setRecipe(IRecipeLayoutBuilder builder, MachineDisplay row, IFocusGroup focuses) {
            MachineLayout.place(row, (cell, role, x, y) -> {
                var slot = builder.addSlot(switch (role) {
                    case RETAINED -> RecipeIngredientRole.CATALYST;
                    case CONSUMED -> RecipeIngredientRole.INPUT;
                    case OUTPUT -> RecipeIngredientRole.OUTPUT;
                }, x + 1, y + 1).setStandardSlotBackground();
                var fluid = cell.fluid();
                if (fluid.isEmpty()) slot.addItemStack(cell.item());
                else slot.setFluidRenderer(fluid.getAmount(), false, 16, 16)
                    .addFluidStack(fluid.getFluid(), fluid.getAmount(), fluid.getComponentsPatch());
                slot.addTooltipCallback((view, notes) -> notes.addAll(cell.notes()));
            });
        }
    }
    private record Category(IDrawable icon) implements IRecipeCategory<CraftingDisplay> {
        @Override public RecipeType<CraftingDisplay> getRecipeType() { return TYPE; }
        @Override public Component getTitle() { return Component.translatable("tyr_library.recipe.special_crafting"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 118; }
        @Override public int getHeight() { return 116; }
        @Override public ResourceLocation getRegistryName(CraftingDisplay row) { return row.id(); }
        @Override public void setRecipe(IRecipeLayoutBuilder builder, CraftingDisplay row, IFocusGroup focuses) {
            var inputs = row.inputs();
            var returns = row.remainders();
            for (int i = 0; i < 9; i++) {
                builder.addSlot(RecipeIngredientRole.INPUT, 2 + i % 3 * 18, 2 + i / 3 * 18)
                    .setStandardSlotBackground().addItemStack(inputs.get(i));
                if (!returns.get(i).isEmpty())
                    builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 2 + i % 3 * 18, 62 + i / 3 * 18)
                        .setStandardSlotBackground().addItemStack(returns.get(i))
                        .addTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("tyr_library.recipe.remainders")));
            }
            builder.addSlot(RecipeIngredientRole.OUTPUT, 93, 20).setOutputSlotBackground().addItemStack(row.output());
        }
    }
}
