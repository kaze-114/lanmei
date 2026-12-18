package com.kaze.lanmei.recipe;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.registry.ModBlocks;
import com.kaze.lanmei.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * 烤箱配方：和小桶一样是六格无序配料，但不需要水，产物一般是批量（一次烤多份）。
 *
 * <pre>
 * {
 *   "type": "lanmei:oven",
 *   "ingredients": [
 *     { "item": "lanmei:lanmei", "count": 3 },
 *     { "tag": "c:crops/wheat", "count": 2 }
 *   ],
 *   "result": { "id": "lanmei:blueberry_pie", "count": 2 },
 *   "processing_time": 240
 * }
 * </pre>
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class OvenRecipe extends SmallBarrelRecipe {

    public OvenRecipe(List<IngredientStack> ingredients, ItemStack result, ItemStack byproduct, int processingTime) {
        super(ingredients, result, byproduct, processingTime, false);
    }

    public static final MapCodec<OvenRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            IngredientStack.CODEC.listOf().fieldOf("ingredients").forGetter(OvenRecipe::ingredients),
            ItemStack.CODEC.fieldOf("result").forGetter(OvenRecipe::result),
            ItemStack.OPTIONAL_CODEC.optionalFieldOf("byproduct", ItemStack.EMPTY)
                    .forGetter(OvenRecipe::byproduct),
            Codec.intRange(1, Short.MAX_VALUE).optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(OvenRecipe::processingTime)
    ).apply(instance, OvenRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, OvenRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    IngredientStack.LIST_STREAM_CODEC, OvenRecipe::ingredients,
                    ItemStack.STREAM_CODEC, OvenRecipe::result,
                    ItemStack.OPTIONAL_STREAM_CODEC, OvenRecipe::byproduct,
                    ByteBufCodecs.VAR_INT, OvenRecipe::processingTime,
                    OvenRecipe::new);

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.OVEN_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.OVEN_TYPE.get();
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.OVEN.get());
    }

    public static class Serializer implements RecipeSerializer<OvenRecipe> {
        @Override
        public MapCodec<OvenRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, OvenRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
