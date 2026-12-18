package com.kaze.lanmei.compat.jei;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.recipe.CoffeeMachineRecipe;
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
import net.minecraft.world.item.Items;

/**
 * 咖啡机在 JEI 里的配方页。一台机器两段工序，所以研磨/萃取各注册一个分类，
 * 但都用同一个 lanmei:coffee_machine 配方类型，按 stage 过滤。
 * <p>布局（92x44）：输入槽 (5,14) → 箭头 → 输出槽 (69,14)；
 * 萃取分类额外在下方显示耗水量（mB）。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class CoffeeMachineRecipeCategory implements IRecipeCategory<CoffeeMachineRecipe> {

    private static final int WIDTH = 92;
    private static final int HEIGHT = 44;
    private static final int ARROW_COLOR = 0xFF8B8B8B;

    private final RecipeType<CoffeeMachineRecipe> recipeType;
    private final CoffeeMachineRecipe.Stage stage;
    private final IDrawable icon;
    private final Component title;

    public CoffeeMachineRecipeCategory(RecipeType<CoffeeMachineRecipe> recipeType,
                                       CoffeeMachineRecipe.Stage stage,
                                       IGuiHelper guiHelper,
                                       String titleKey) {
        this.recipeType = recipeType;
        this.stage = stage;
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.COFFEE_MACHINE.get()));
        this.title = Component.translatable(titleKey);
    }

    @Override
    public RecipeType<CoffeeMachineRecipe> getRecipeType() {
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
    public void setRecipe(IRecipeLayoutBuilder builder, CoffeeMachineRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 5, 14)
                .setStandardSlotBackground()
                .addIngredients(recipe.ingredient().ingredient());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 69, 14)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    /** draw 在 JEI 画完槽位之前调用，所以这里画箭头和水量文字不会压住物品。 */
    @Override
    public void draw(CoffeeMachineRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        // 箭头杆 (28..40, 21..24) + 箭头尖（右侧逐渐变细）
        guiGraphics.fill(28, 21, 40, 24, ARROW_COLOR);
        for (int i = 0; i < 7; i++) {
            guiGraphics.fill(40 + i, 22 - i, 41 + i, 23 + i, ARROW_COLOR);
        }

        if (this.stage == CoffeeMachineRecipe.Stage.BREW && recipe.water() > 0) {
            Component water = Component.translatable("jei.lanmei.coffee_machine.water", recipe.water());
            int textWidth = Minecraft.getInstance().font.width(water);
            guiGraphics.drawString(Minecraft.getInstance().font, water,
                    (WIDTH - textWidth) / 2, HEIGHT - 11, 0xFF404040, false);
        }
        // 需要牛奶时在左下角画一个牛奶桶图标
        if (recipe.requiresMilk()) {
            guiGraphics.renderItem(new ItemStack(Items.MILK_BUCKET), 4, 28);
        }
    }
}
