package com.kaze.lanmei.registry;

import com.kaze.lanmei.lanmei;
import com.kaze.lanmei.recipe.CoffeeMachineRecipe;
import com.kaze.lanmei.recipe.OvenRecipe;
import com.kaze.lanmei.recipe.SmallBarrelRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 小桶的 RecipeType + RecipeSerializer 注册。 */
public final class ModRecipes {

    private ModRecipes() {
    }

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, lanmei.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, lanmei.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<SmallBarrelRecipe>> SMALL_BARREL_TYPE =
            RECIPE_TYPES.register("small_barrel", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return lanmei.MODID + ":small_barrel";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SmallBarrelRecipe>> SMALL_BARREL_SERIALIZER =
            RECIPE_SERIALIZERS.register("small_barrel", SmallBarrelRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CoffeeMachineRecipe>> COFFEE_MACHINE_TYPE =
            RECIPE_TYPES.register("coffee_machine", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return lanmei.MODID + ":coffee_machine";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CoffeeMachineRecipe>> COFFEE_MACHINE_SERIALIZER =
            RECIPE_SERIALIZERS.register("coffee_machine", CoffeeMachineRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<OvenRecipe>> OVEN_TYPE =
            RECIPE_TYPES.register("oven", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return lanmei.MODID + ":oven";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<OvenRecipe>> OVEN_SERIALIZER =
            RECIPE_SERIALIZERS.register("oven", OvenRecipe.Serializer::new);

    public static void register(IEventBus modBus) {
        RECIPE_TYPES.register(modBus);
        RECIPE_SERIALIZERS.register(modBus);
    }
}
