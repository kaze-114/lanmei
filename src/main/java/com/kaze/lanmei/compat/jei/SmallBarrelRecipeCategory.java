package com.kaze.lanmei.compat.jei;

import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.recipe.IngredientStack;
import com.kaze.lanmei.recipe.SmallBarrelRecipe;
import com.kaze.lanmei.registry.ModBlocks;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * 小桶在 JEI 里的配方页：六格输入（3×2）+ 主产物 + 可选副产物，
 * 需要水的配方在底部显示一行提示。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class SmallBarrelRecipeCategory<T extends SmallBarrelRecipe> implements IRecipeCategory<T> {

    private static final int WIDTH = 104;
    private static final int HEIGHT = 54;
    private static final int ARROW_COLOR = 0xFF8B8B8B;

    private final RecipeType<T> recipeType;
    private final IDrawable icon;
    private final Component title;

    public SmallBarrelRecipeCategory(RecipeType<T> recipeType, IGuiHelper guiHelper, String titleKey) {
        this(recipeType, guiHelper, titleKey, new ItemStack(ModBlocks.SMALL_BARREL.get()));
    }

    public SmallBarrelRecipeCategory(RecipeType<T> recipeType, IGuiHelper guiHelper, String titleKey,
                                     ItemStack iconStack) {
        this.recipeType = recipeType;
        this.icon = guiHelper.createDrawableItemStack(iconStack);
        this.title = Component.translatable(titleKey);
    }

    @Override
    public RecipeType<T> getRecipeType() {
        return this.recipeType;
    }

    @Override
    public Component getTitle() {
        return this.title;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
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
    public void setRecipe(IRecipeLayoutBuilder builder, T recipe, IFocusGroup focuses) {
        List<IngredientStack> ingredients = recipe.ingredients();
        for (int i = 0; i < ingredients.size() && i < 6; i++) {
            IngredientStack ingredient = ingredients.get(i);
            // 给每个候选物品带上数量，JEI 会自己在槽位角上画数量
            List<ItemStack> stacks = Arrays.stream(ingredient.ingredient().getItems())
                    .map(stack -> {
                        ItemStack copy = stack.copy();
                        copy.setCount(ingredient.count());
                        return copy;
                    })
                    .toList();
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + (i % 3) * 18, 4 + (i / 3) * 18)
                    .setStandardSlotBackground()
                    .addItemStacks(stacks);
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, 82, 4)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());

        if (!recipe.byproduct().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 82, 24)
                    .setOutputSlotBackground()
                    .addItemStack(recipe.byproduct());
        }
    }

    @Override
    public void draw(T recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        guiGraphics.fill(60, 12, 72, 15, ARROW_COLOR);
        for (int i = 0; i < 5; i++) {
            guiGraphics.fill(72 + i, 13 - i, 73 + i, 14 + i, ARROW_COLOR);
        }

        if (recipe.requiresWater()) {
            Component water = Component.translatable("jei.lanmei.small_barrel.water");
            guiGraphics.drawString(Minecraft.getInstance().font, water, 4, HEIGHT - 11, 0xFF404040, false);
        }
    }
}
