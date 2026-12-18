package com.kaze.lanmei.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.lanmei;
import com.kaze.lanmei.recipe.CoffeeMachineRecipe;
import com.kaze.lanmei.recipe.OvenRecipe;
import com.kaze.lanmei.recipe.SmallBarrelRecipe;
import com.kaze.lanmei.registry.ModItems;
import com.kaze.lanmei.registry.ModRecipes;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

/**
 * JEI 插件：咖啡机配方按 stage 拆成两个分类，小桶配方单独一个分类，
 * 并把两台机器注册成各自分类的催化剂。
 */
@JeiPlugin
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
@SuppressWarnings("unused")
public class CoffeeMachineJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "coffee_machine");

    public static final RecipeType<CoffeeMachineRecipe> GRINDING =
            RecipeType.create(lanmei.MODID, "coffee_grinding", CoffeeMachineRecipe.class);
    public static final RecipeType<CoffeeMachineRecipe> BREWING =
            RecipeType.create(lanmei.MODID, "coffee_brewing", CoffeeMachineRecipe.class);
    public static final RecipeType<SmallBarrelRecipe> SMALL_BARREL =
            RecipeType.create(lanmei.MODID, "small_barrel", SmallBarrelRecipe.class);
    public static final RecipeType<OvenRecipe> OVEN =
            RecipeType.create(lanmei.MODID, "oven", OvenRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new CoffeeMachineRecipeCategory(GRINDING, CoffeeMachineRecipe.Stage.GRIND,
                        guiHelper, "jei.lanmei.coffee_grinding"),
                new CoffeeMachineRecipeCategory(BREWING, CoffeeMachineRecipe.Stage.BREW,
                        guiHelper, "jei.lanmei.coffee_brewing"),
                new SmallBarrelRecipeCategory<>(SMALL_BARREL, guiHelper, "jei.lanmei.small_barrel"),
                new SmallBarrelRecipeCategory<>(OVEN, guiHelper, "jei.lanmei.oven",
                        new ItemStack(ModItems.OVEN_ITEM.get())));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        List<CoffeeMachineRecipe> recipes = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.COFFEE_MACHINE_TYPE.get())
                .stream()
                .map(RecipeHolder::value)
                .toList();

        registration.addRecipes(GRINDING, recipes.stream()
                .filter(recipe -> recipe.stage() == CoffeeMachineRecipe.Stage.GRIND)
                .toList());
        registration.addRecipes(BREWING, recipes.stream()
                .filter(recipe -> recipe.stage() == CoffeeMachineRecipe.Stage.BREW)
                .toList());

        List<SmallBarrelRecipe> barrelRecipes = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.SMALL_BARREL_TYPE.get())
                .stream()
                .map(RecipeHolder::value)
                .toList();
        registration.addRecipes(SMALL_BARREL, barrelRecipes);

        List<OvenRecipe> ovenRecipes = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.OVEN_TYPE.get())
                .stream()
                .map(RecipeHolder::value)
                .toList();
        registration.addRecipes(OVEN, ovenRecipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.COFFEE_MACHINE_ITEM.get()), GRINDING, BREWING);
        registration.addRecipeCatalyst(new ItemStack(ModItems.SMALL_BARREL_ITEM.get()), SMALL_BARREL);
        registration.addRecipeCatalyst(new ItemStack(ModItems.OVEN_ITEM.get()), OVEN);
    }
}
