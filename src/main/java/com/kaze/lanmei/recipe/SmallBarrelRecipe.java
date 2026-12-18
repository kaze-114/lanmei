package com.kaze.lanmei.recipe;

import java.util.List;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.registry.ModBlocks;
import com.kaze.lanmei.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * 小桶配方：六格无序配料 + 主产物 + 可选副产物 + 可选水需求。
 *
 * <pre>
 * {
 *   "type": "lanmei:small_barrel",
 *   "ingredients": [
 *     { "item": "lanmei:lanmei", "count": 2 },
 *     { "item": "minecraft:sugar" }
 *   ],
 *   "result": { "id": "lanmei:blueberry_jam", "count": 1 },
 *   "byproduct": { "id": "minecraft:glass_bottle", "count": 1 },
 *   "processing_time": 200,
 *   "requires_water": true
 * }
 * </pre>
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class SmallBarrelRecipe implements Recipe<SmallBarrelRecipeInput> {

    public static final int DEFAULT_PROCESSING_TIME = 200;

    private final List<IngredientStack> ingredients;
    private final ItemStack result;
    private final ItemStack byproduct;
    private final int processingTime;
    private final boolean requiresWater;

    public SmallBarrelRecipe(List<IngredientStack> ingredients, ItemStack result, ItemStack byproduct,
                             int processingTime, boolean requiresWater) {
        this.ingredients = List.copyOf(ingredients);
        this.result = result.copy();
        this.byproduct = byproduct.copy();
        this.processingTime = Math.clamp(processingTime, 1, Short.MAX_VALUE);
        this.requiresWater = requiresWater;
    }

    public static final MapCodec<SmallBarrelRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            IngredientStack.CODEC.listOf()
                    .validate(list -> list.isEmpty()
                            ? DataResult.error(() -> "small_barrel recipe needs at least one ingredient")
                            : DataResult.success(list))
                    .fieldOf("ingredients")
                    .forGetter(SmallBarrelRecipe::ingredients),
            ItemStack.CODEC.fieldOf("result").forGetter(SmallBarrelRecipe::result),
            ItemStack.OPTIONAL_CODEC.optionalFieldOf("byproduct", ItemStack.EMPTY)
                    .forGetter(SmallBarrelRecipe::byproduct),
            Codec.intRange(1, Short.MAX_VALUE)
                    .optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(SmallBarrelRecipe::processingTime),
            Codec.BOOL.optionalFieldOf("requires_water", true)
                    .forGetter(SmallBarrelRecipe::requiresWater)
    ).apply(instance, SmallBarrelRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SmallBarrelRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    IngredientStack.LIST_STREAM_CODEC, SmallBarrelRecipe::ingredients,
                    ItemStack.STREAM_CODEC, SmallBarrelRecipe::result,
                    ItemStack.OPTIONAL_STREAM_CODEC, SmallBarrelRecipe::byproduct,
                    ByteBufCodecs.VAR_INT, SmallBarrelRecipe::processingTime,
                    ByteBufCodecs.BOOL, SmallBarrelRecipe::requiresWater,
                    SmallBarrelRecipe::new);

    public List<IngredientStack> ingredients() {
        return this.ingredients;
    }

    public ItemStack result() {
        return this.result;
    }

    public ItemStack byproduct() {
        return this.byproduct;
    }

    public int processingTime() {
        return this.processingTime;
    }

    public boolean requiresWater() {
        return this.requiresWater;
    }

    /**
     * 计算六个输入格分别要扣多少个物品；不匹配时返回 null。
     * <p>规则：任意格都可以放材料；每个 IngredientStack 按数量从匹配的格子里扣。
     * 配方外物品会阻止匹配；配方材料的额外堆叠允许保留。
     */
    @Nullable
    public int[] findConsumption(SmallBarrelRecipeInput input) {
        int size = input.size();
        int[] consumed = new int[size];
        int[] available = new int[size];

        for (int i = 0; i < size; i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (!this.matchesAnyIngredient(stack)) {
                return null;
            }
            available[i] = stack.getCount();
        }

        for (IngredientStack required : this.ingredients) {
            int needed = required.count();
            for (int i = 0; i < size && needed > 0; i++) {
                if (consumed[i] >= available[i]) {
                    continue;
                }
                if (required.ingredient().test(input.getItem(i))) {
                    int take = Math.min(needed, available[i] - consumed[i]);
                    consumed[i] += take;
                    needed -= take;
                }
            }
            if (needed > 0) {
                return null;
            }
        }

        return consumed;
    }

    private boolean matchesAnyIngredient(ItemStack stack) {
        for (IngredientStack ingredient : this.ingredients) {
            if (ingredient.ingredient().test(stack)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean matches(SmallBarrelRecipeInput input, Level level) {
        return this.findConsumption(input) != null;
    }

    @Override
    public ItemStack assemble(SmallBarrelRecipeInput input, HolderLookup.Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        for (IngredientStack ingredient : this.ingredients) {
            list.add(ingredient.ingredient());
        }
        return list;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.SMALL_BARREL.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SMALL_BARREL_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.SMALL_BARREL_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<SmallBarrelRecipe> {
        @Override
        public MapCodec<SmallBarrelRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SmallBarrelRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
