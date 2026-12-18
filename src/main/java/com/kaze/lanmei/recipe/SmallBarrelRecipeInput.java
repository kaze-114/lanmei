package com.kaze.lanmei.recipe;

import javax.annotation.ParametersAreNonnullByDefault;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** 只暴露六个输入格给配方匹配，水槽/产物槽不参与配料。 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class SmallBarrelRecipeInput implements RecipeInput {

    public static final int INPUT_SLOTS = 6;

    private final NonNullList<ItemStack> items;

    public SmallBarrelRecipeInput(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public ItemStack getItem(int index) {
        return index >= 0 && index < INPUT_SLOTS ? this.items.get(index) : ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return INPUT_SLOTS;
    }
}
