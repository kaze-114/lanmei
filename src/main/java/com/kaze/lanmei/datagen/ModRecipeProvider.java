package com.kaze.lanmei.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import javax.annotation.Nonnull;

import com.kaze.lanmei.lanmei;
import com.kaze.lanmei.recipe.CoffeeMachineRecipe;
import com.kaze.lanmei.recipe.IngredientStack;
import com.kaze.lanmei.recipe.OvenRecipe;
import com.kaze.lanmei.recipe.SmallBarrelRecipe;
import com.kaze.lanmei.registry.ModItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 合成配方。runData 会生成：
 *   data/lanmei/recipe/blueberry_scone.json          （配方本体）
 *   data/lanmei/advancement/recipes/food/blueberry_scone.json（配方解锁条件）
 * 无序合成用 ShapelessRecipeBuilder；有固定摆放形状的用 ShapedRecipeBuilder。
 * 材料尽量写标签（#c:...）而不是具体物品：标签里的任何物品都能顶替，
 * 别的 mod 只要把同类物品也加进同一个标签，合成时就能互相替换。
 */
public class ModRecipeProvider extends RecipeProvider {

    // NeoForge 通用标签，清单在 neoforge jar 的 data/c/tags/item/ 里
    private static final TagKey<Item> WHEAT = commonTag("crops/wheat");
    private static final TagKey<Item> EGG = commonTag("eggs");
    private static final TagKey<Item> BREAD = commonTag("foods/bread");
    private static final TagKey<Item> COCOA_BEANS = commonTag("crops/cocoa_bean");
    private static final TagKey<Item> MILK_BUCKET = commonTag("buckets/milk");
    private static final TagKey<Item> HONEY_BOTTLE = commonTag("drinks/honey");
    // NeoForge 没自带奶酪标签，这里用 c:foods/cheese。
    // 别的 mod 的奶酪也被加进这个标签时（对方自己定义同名标签，或用数据包/KubeJS 补一条）就能替代。
    private static final TagKey<Item> CHEESE = commonTag("foods/cheese");

    private static TagKey<Item> commonTag(String path) {
        return TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("c", path));
    }

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(@Nonnull RecipeOutput recipeOutput) {
        // 无序合成：蓝莓 ×1 + 小麦 ×2 + 糖 ×1 → 蓝莓司康 ×1
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_SCONE.get())
                .requires(ModItems.LANMEI_ITEM.get())
                .requires(Ingredient.of(WHEAT), 2)
                .requires(Items.EGG)
                .requires(Items.SUGAR)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        // 无序合成（和原版曲奇一样的配方结构，可可豆换成蓝莓）：
        // 蓝莓 ×1 + 小麦 ×2  → 蓝莓曲奇 ×8
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_COOKIE.get(), 8)
                .requires(ModItems.LANMEI_ITEM.get())
                .requires(Ingredient.of(WHEAT), 2)
                .requires(Items.SUGAR)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);
        // 无序合成：蓝莓 ×1 + 玻璃瓶 ×1 + 糖 ×1 → 蓝莓果酱 ×1
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_JAM.get())
                .requires(ModItems.LANMEI_ITEM.get())
                .requires(Items.GLASS_BOTTLE)
                .requires(Items.SUGAR)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        // 有序合成（和原版蛋糕一样的摆法，最下面一排小麦换成蓝莓）：
        // 牛奶桶 ×3
        // 糖 ×1 + 鸡蛋 ×1 + 糖 ×1
        // 蓝莓 ×3
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.BLUEBERRY_CAKE_ITEM.get())
                .pattern("MMM")
                .pattern("SES")
                .pattern("BBB")
                .define('M', MILK_BUCKET)
                .define('S', Items.SUGAR)
                .define('E', EGG)
                .define('B', ModItems.LANMEI_ITEM.get())
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_ICE.get())
                .requires(ModItems.LANMEI_ITEM.get())
                .requires(Items.GLASS_BOTTLE)
                .requires(Items.ICE)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        // 有序合成：蓝莓放中间，上下左右各一个面包 → 蓝莓披萨 ×1
        // 注意：图案里的空格代表空位，不能用一个没 define 的字母占位，
        // 否则配方加载会报 "Pattern references symbol 'E' but it's not defined in the key"
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.BLUEBERRY_PIZZA.get())
                .pattern(" M ")
                .pattern("MBM")
                .pattern(" M ")
                .define('M', BREAD)
                .define('B', ModItems.LANMEI_ITEM.get())
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        // 无序合成：蓝莓 ×1 + 牛奶桶 ×1 + 糖 ×1 → 蓝莓拿铁 ×1
        // 牛奶桶和原版蛋糕一样，合成后会返还空桶
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_LATTE.get())
                .requires(ModItems.LANMEI_ITEM.get())
                .requires(MILK_BUCKET)
                .requires(Items.SUGAR)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CHEESE.get())
                .requires(MILK_BUCKET)
                .requires(Items.SUGAR)
                .requires(HONEY_BOTTLE)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        // 无序合成：牛奶桶 ×1 + 糖 ×1 + 奶酪 ×1 + 面包 ×1 + 鸡蛋 ×1 + 可可豆 ×1 → 提拉米苏 ×1
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.TIRAMISU.get())
                .requires(MILK_BUCKET)
                .requires(Items.SUGAR)
                .requires(CHEESE)
                .requires(BREAD)
                .requires(EGG)
                .requires(COCOA_BEANS)
                .unlockedBy("has_cheese", has(ModItems.CHEESE.get()))
                .save(recipeOutput);

        // 无序合成（照原版南瓜派的思路，把南瓜换成蓝莓，再补两张小麦当挞皮）：
        // 蓝莓 ×1 + 鸡蛋 ×1 + 糖 ×1 + 小麦 ×2 → 蓝莓蛋挞 ×1
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_EGG_TART.get())
                .requires(ModItems.LANMEI_ITEM.get())
                .requires(EGG)
                .requires(Items.SUGAR)
                .requires(Ingredient.of(WHEAT), 2)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        // 无序合成：面糊（小麦 ×2 + 牛奶桶 + 鸡蛋）+ 蓝莓 + 糖 → 蓝莓煎饼 ×2
        // 牛奶桶和原版蛋糕一样，合成后会返还空桶
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_PANCAKE.get(), 2)
                .requires(Ingredient.of(WHEAT), 2)
                .requires(MILK_BUCKET)
                .requires(EGG)
                .requires(ModItems.LANMEI_ITEM.get())
                .requires(Items.SUGAR)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        // 无序合成：牛奶桶 ×1 + 蓝莓 ×1 + 玻璃瓶 ×1 + 糖 ×1 → 蓝莓牛奶 ×1
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_MILK.get())
                .requires(MILK_BUCKET)
                .requires(ModItems.LANMEI_ITEM.get())
                .requires(Items.GLASS_BOTTLE)
                .requires(Items.SUGAR)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        // 无序合成：蓝莓牛奶 ×1 + 冰 ×1 + 糖 ×1 → 蓝莓奶昔 ×1
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_MILKSHAKE.get())
                .requires(ModItems.BLUEBERRY_MILK.get())
                .requires(Items.ICE)
                .requires(Items.SUGAR)
                .unlockedBy("has_blueberry_milk", has(ModItems.BLUEBERRY_MILK.get()))
                .save(recipeOutput);

        // 无序合成：蓝莓牛奶 ×1 + 雪球 ×1 + 糖 ×1 → 蓝莓冰激凌 ×1
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_ICE_CREAM.get())
                .requires(ModItems.BLUEBERRY_MILK.get())
                .requires(Items.SNOWBALL)
                .requires(Items.SUGAR)
                .unlockedBy("has_blueberry_milk", has(ModItems.BLUEBERRY_MILK.get()))
                .save(recipeOutput);

        // 无序合成：小麦 ×2 + 牛奶桶 + 鸡蛋 + 蓝莓 + 糖 → 蓝莓松饼 ×2
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_WAFFLE.get(), 2)
                .requires(Ingredient.of(WHEAT), 2)
                .requires(MILK_BUCKET)
                .requires(EGG)
                .requires(ModItems.LANMEI_ITEM.get())
                .requires(Items.HONEY_BOTTLE)
                .requires(Items.SUGAR)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        // 无序合成：奶酪 ×1 + 蓝莓 ×2 + 糖 + 鸡蛋 + 小麦 → 蓝莓芝士蛋糕 ×1
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_CHEESECAKE.get())
                .requires(CHEESE)
                .requires(ModItems.LANMEI_ITEM.get(), 2)
                .requires(Items.SUGAR)
                .requires(EGG)
                .requires(WHEAT)
                .unlockedBy("has_cheese", has(ModItems.CHEESE.get()))
                .save(recipeOutput);

        // 无序合成：蓝莓 ×3 + 小麦 ×2 + 糖 + 鸡蛋 → 蓝莓派 ×1
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLUEBERRY_PIE.get())
                .requires(ModItems.LANMEI_ITEM.get(), 3)
                .requires(Ingredient.of(WHEAT), 2)
                .requires(Items.SUGAR)
                .requires(EGG)
                .unlockedBy("has_lanmei", has(ModItems.LANMEI_ITEM.get()))
                .save(recipeOutput);

        // 咖啡杯：两块玻璃 + 一块玻璃当杯底 → 2 个
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.COFFEE_CUP_ITEM.get(), 2)
                .pattern("G G")
                .pattern("GGG")
                .define('G', Items.GLASS)
                .unlockedBy("has_glass", has(Items.GLASS))
                .save(recipeOutput);

        // 酒杯：高脚杯造型，四块玻璃
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.WINE_GLASS_ITEM.get())
                .pattern(" G ")
                .pattern("G G")
                .pattern(" G ")
                .define('G', Items.GLASS)
                .unlockedBy("has_glass", has(Items.GLASS))
                .save(recipeOutput);

        // 烤箱：八块石砖围住一个熔炉
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.OVEN_ITEM.get())
                .pattern("BBB")
                .pattern("BFB")
                .pattern("BBB")
                .define('B', Items.STONE_BRICKS)
                .define('F', Items.FURNACE)
                .unlockedBy("has_furnace", has(Items.FURNACE))
                .save(recipeOutput);

        // 有序合成：外圈 8 块任意木板（#minecraft:planks），中间一个蜜脾 → 小桶 ×1
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SMALL_BARREL_ITEM.get())
                .pattern("PPP")
                .pattern("PHP")
                .pattern("PPP")
                .define('P', ItemTags.PLANKS)
                .define('H', Items.HONEYCOMB)
                .unlockedBy("has_honeycomb", has(Items.HONEYCOMB))
                .save(recipeOutput);

        // 咖啡机：八块铁锭围一圈，中间一块玻璃
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COFFEE_MACHINE_ITEM.get())
                .pattern("III")
                .pattern("IGI")
                .pattern("III")
                .define('I', commonTag("ingots/iron"))
                .define('G', Items.GLASS)
                .unlockedBy("has_iron", has(commonTag("ingots/iron")))
                .save(recipeOutput);

        // 咖啡机示例配方（JSON 格式见 CoffeeMachineRecipe 的注释）：
        // 咖啡豆 --研磨--> 咖啡粉；咖啡粉 + 250mB 水 --萃取--> 咖啡
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "coffee_grinding"),
                new CoffeeMachineRecipe(
                        CoffeeMachineRecipe.Stage.GRIND,
                        new IngredientStack(Ingredient.of(ModItems.COFFEE_BEANS.get()), 1),
                        new ItemStack(ModItems.GROUND_COFFEE.get()),
                        0, 120),
                null);

        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "coffee_brewing"),
                new CoffeeMachineRecipe(
                        CoffeeMachineRecipe.Stage.BREW,
                        new IngredientStack(Ingredient.of(ModItems.GROUND_COFFEE.get()), 1),
                        new ItemStack(ModItems.COFFEE.get()),
                        250, 200),
                null);

        // 拿铁：同样的萃取工序，但牛奶槽里要有一桶牛奶
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "latte_brewing"),
                new CoffeeMachineRecipe(
                        CoffeeMachineRecipe.Stage.BREW,
                        new IngredientStack(Ingredient.of(ModItems.GROUND_COFFEE.get()), 1),
                        new ItemStack(ModItems.LATTE.get()),
                        250, 240, true),
                null);

        // ---- 小桶加工配方（六格无序 + 可选水）----

        // 可可豆 ×2 + 水 → 咖啡豆 ×2（咖啡链的起点）
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "coffee_bean_ferment"),
                new SmallBarrelRecipe(
                        List.of(new IngredientStack(Ingredient.of(COCOA_BEANS), 2)),
                        new ItemStack(ModItems.COFFEE_BEANS.get(), 2),
                        ItemStack.EMPTY,
                        200, true),
                null);

        // 奶酪 + 蓝莓 ×3 + 糖 + 鸡蛋 → 蓝莓芝士蛋糕 ×1
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "blueberry_cheesecake_barrel"),
                new SmallBarrelRecipe(
                        List.of(
                                new IngredientStack(Ingredient.of(CHEESE), 1),
                                new IngredientStack(Ingredient.of(ModItems.LANMEI_ITEM.get()), 3),
                                new IngredientStack(Ingredient.of(Items.SUGAR), 1),
                                new IngredientStack(Ingredient.of(EGG), 1)),
                        new ItemStack(ModItems.BLUEBERRY_CHEESECAKE.get()),
                        ItemStack.EMPTY,
                        240, false),
                null);

        // 小麦 ×3 + 鸡蛋 + 蓝莓 ×2 + 糖 + 水 → 蓝莓松饼 ×3
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "blueberry_waffle_barrel"),
                new SmallBarrelRecipe(
                        List.of(
                                new IngredientStack(Ingredient.of(WHEAT), 3),
                                new IngredientStack(Ingredient.of(EGG), 1),
                                new IngredientStack(Ingredient.of(ModItems.LANMEI_ITEM.get()), 2),
                                new IngredientStack(Ingredient.of(Items.SUGAR), 1)),
                        new ItemStack(ModItems.BLUEBERRY_WAFFLE.get(), 3),
                        ItemStack.EMPTY,
                        200, true),
                null);

        // 蓝莓 ×2 + 雪球 ×2 + 糖 → 蓝莓冰激凌 ×2
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "blueberry_ice_cream_barrel"),
                new SmallBarrelRecipe(
                        List.of(
                                new IngredientStack(Ingredient.of(ModItems.LANMEI_ITEM.get()), 2),
                                new IngredientStack(Ingredient.of(Items.SNOWBALL), 2),
                                new IngredientStack(Ingredient.of(Items.SUGAR), 1)),
                        new ItemStack(ModItems.BLUEBERRY_ICE_CREAM.get(), 2),
                        ItemStack.EMPTY,
                        160, false),
                null);

        // 蓝莓 ×3 + 糖 ×2 + 玻璃瓶 + 水 → 蓝莓果酒 ×1
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "blueberry_wine_barrel"),
                new SmallBarrelRecipe(
                        List.of(
                                new IngredientStack(Ingredient.of(ModItems.LANMEI_ITEM.get()), 3),
                                new IngredientStack(Ingredient.of(Items.SUGAR), 2),
                                new IngredientStack(Ingredient.of(Items.GLASS_BOTTLE), 1)),
                        new ItemStack(ModItems.BLUEBERRY_WINE.get()),
                        ItemStack.EMPTY,
                        240, true),
                null);

        // ---- 烤箱配方（同样的材料批量出产，用来做烘焙品）----

        // 蓝莓派 ×2
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "blueberry_pie_oven"),
                new OvenRecipe(
                        List.of(
                                new IngredientStack(Ingredient.of(ModItems.LANMEI_ITEM.get()), 3),
                                new IngredientStack(Ingredient.of(WHEAT), 2),
                                new IngredientStack(Ingredient.of(Items.SUGAR), 1),
                                new IngredientStack(Ingredient.of(EGG), 1)),
                        new ItemStack(ModItems.BLUEBERRY_PIE.get(), 2),
                        ItemStack.EMPTY, 240),
                null);

        // 蓝莓曲奇 ×16
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "blueberry_cookie_oven"),
                new OvenRecipe(
                        List.of(
                                new IngredientStack(Ingredient.of(ModItems.LANMEI_ITEM.get()), 1),
                                new IngredientStack(Ingredient.of(WHEAT), 2),
                                new IngredientStack(Ingredient.of(Items.SUGAR), 1)),
                        new ItemStack(ModItems.BLUEBERRY_COOKIE.get(), 16),
                        ItemStack.EMPTY, 200),
                null);

        // 蓝莓芝士蛋糕 ×1
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "blueberry_cheesecake_oven"),
                new OvenRecipe(
                        List.of(
                                new IngredientStack(Ingredient.of(CHEESE), 1),
                                new IngredientStack(Ingredient.of(ModItems.LANMEI_ITEM.get()), 2),
                                new IngredientStack(Ingredient.of(Items.SUGAR), 1),
                                new IngredientStack(Ingredient.of(EGG), 1),
                                new IngredientStack(Ingredient.of(WHEAT), 1)),
                        new ItemStack(ModItems.BLUEBERRY_CHEESECAKE.get()),
                        ItemStack.EMPTY, 280),
                null);

        // 蓝莓披萨 ×2
        recipeOutput.accept(ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "blueberry_pizza_oven"),
                new OvenRecipe(
                        List.of(
                                new IngredientStack(Ingredient.of(BREAD), 4),
                                new IngredientStack(Ingredient.of(ModItems.LANMEI_ITEM.get()), 1)),
                        new ItemStack(ModItems.BLUEBERRY_PIZZA.get(), 2),
                        ItemStack.EMPTY, 240),
                null);
    }
}
