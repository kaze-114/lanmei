package com.kaze.lanmei.recipe;

import javax.annotation.ParametersAreNonnullByDefault;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * 咖啡机配方输入：一格物品 + 当前敲的是哪一段工序。
 * <p>同一台机器要同时查“研磨”和“萃取”两张表，所以用 stage 区分，
 * 否则同一物品在两段里的配方会互相抢匹配结果。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class CoffeeMachineRecipeInput implements RecipeInput {

    private final CoffeeMachineRecipe.Stage stage;
    private final ItemStack item;

    public CoffeeMachineRecipeInput(CoffeeMachineRecipe.Stage stage, ItemStack item) {
        this.stage = stage;
        this.item = item;
    }

    public CoffeeMachineRecipe.Stage stage() {
        return this.stage;
    }

    @Override
    public ItemStack getItem(int index) {
        return index == 0 ? this.item : ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return 1;
    }
}
