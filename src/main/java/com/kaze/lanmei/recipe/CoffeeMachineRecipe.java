package com.kaze.lanmei.recipe;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.registry.ModBlocks;
import com.kaze.lanmei.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * 咖啡机配方。一台机器两段工序，共用同一个配方类型，靠 stage 区分：
 *
 * <pre>
 * 研磨（左格 → 中格，不需要水）：
 * {
 *   "type": "lanmei:coffee_machine",
 *   "stage": "grind",
 *   "ingredient": { "item": "lanmei:coffee_beans" },
 *   "result": { "id": "lanmei:ground_coffee", "count": 1 },
 *   "processing_time": 120
 * }
 *
 * 萃取（中格 + 水 → 右格）：
 * {
 *   "type": "lanmei:coffee_machine",
 *   "stage": "brew",
 *   "ingredient": { "item": "lanmei:ground_coffee", "count": 1 },
 *   "result": { "id": "lanmei:coffee", "count": 1 },
 *   "water": 250,
 *   "requires_milk": true,
 *   "processing_time": 200
 * }
 * </pre>
 *
 * ingredient 的 count 省略时为 1；water 单位是 mB，省略时为 0（不需要水）；
 * requires_milk 为 true 时，牛奶槽里必须有牛奶桶，每次加工消耗一个并留下空桶。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class CoffeeMachineRecipe implements Recipe<CoffeeMachineRecipeInput> {

    public static final int DEFAULT_PROCESSING_TIME = 200;
    public static final int DEFAULT_WATER = 0;

    /** 工序：研磨不耗水，萃取耗水。 */
    public enum Stage implements StringRepresentable {
        GRIND("grind"),
        BREW("brew");

        public static final Codec<Stage> CODEC = StringRepresentable.fromEnum(Stage::values);

        private final String name;

        Stage(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    private final Stage stage;
    private final IngredientStack ingredient;
    private final ItemStack result;
    private final int water;
    private final int processingTime;
    private final boolean requiresMilk;

    public CoffeeMachineRecipe(Stage stage, IngredientStack ingredient, ItemStack result,
                               int water, int processingTime) {
        this(stage, ingredient, result, water, processingTime, false);
    }

    public CoffeeMachineRecipe(Stage stage, IngredientStack ingredient, ItemStack result,
                               int water, int processingTime, boolean requiresMilk) {
        this.stage = stage;
        this.ingredient = ingredient;
        this.result = result.copy();
        this.water = Math.max(0, water);
        this.processingTime = Math.clamp(processingTime, 1, Short.MAX_VALUE);
        this.requiresMilk = requiresMilk;
    }

    public static final MapCodec<CoffeeMachineRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Stage.CODEC.fieldOf("stage").forGetter(CoffeeMachineRecipe::stage),
            IngredientStack.CODEC.fieldOf("ingredient").forGetter(CoffeeMachineRecipe::ingredient),
            ItemStack.CODEC.fieldOf("result").forGetter(CoffeeMachineRecipe::result),
            Codec.intRange(0, 64_000).optionalFieldOf("water", DEFAULT_WATER)
                    .forGetter(CoffeeMachineRecipe::water),
            Codec.intRange(1, Short.MAX_VALUE).optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(CoffeeMachineRecipe::processingTime),
            Codec.BOOL.optionalFieldOf("requires_milk", false)
                    .forGetter(CoffeeMachineRecipe::requiresMilk)
    ).apply(instance, CoffeeMachineRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CoffeeMachineRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT.map(i -> Stage.values()[i], Stage::ordinal),
                    CoffeeMachineRecipe::stage,
                    IngredientStack.STREAM_CODEC, CoffeeMachineRecipe::ingredient,
                    ItemStack.STREAM_CODEC, CoffeeMachineRecipe::result,
                    ByteBufCodecs.VAR_INT, CoffeeMachineRecipe::water,
                    ByteBufCodecs.VAR_INT, CoffeeMachineRecipe::processingTime,
                    ByteBufCodecs.BOOL, CoffeeMachineRecipe::requiresMilk,
                    CoffeeMachineRecipe::new);

    public Stage stage() {
        return this.stage;
    }

    public IngredientStack ingredient() {
        return this.ingredient;
    }

    public ItemStack result() {
        return this.result;
    }

    public int water() {
        return this.water;
    }

    public int processingTime() {
        return this.processingTime;
    }

    public boolean requiresMilk() {
        return this.requiresMilk;
    }

    @Override
    public boolean matches(CoffeeMachineRecipeInput input, Level level) {
        if (input.stage() != this.stage) {
            return false;
        }
        ItemStack stack = input.getItem(0);
        return !stack.isEmpty()
                && stack.getCount() >= this.ingredient.count()
                && this.ingredient.ingredient().test(stack);
    }

    @Override
    public ItemStack assemble(CoffeeMachineRecipeInput input, HolderLookup.Provider registries) {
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
        list.add(this.ingredient.ingredient());
        return list;
    }

    @Override
    public boolean isSpecial() {
        // 机器配方不属于原版配方书，返回 true 可避免客户端把它塞进配方书并刷“Unknown recipe category”
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.COFFEE_MACHINE.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.COFFEE_MACHINE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.COFFEE_MACHINE_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<CoffeeMachineRecipe> {
        @Override
        public MapCodec<CoffeeMachineRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CoffeeMachineRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
