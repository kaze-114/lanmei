package com.kaze.lanmei.recipe;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 小桶配方的一个材料项：Ingredient + 数量。
 * <p>JSON 和普通 Ingredient 写在同一层：
 *   { "item": "lanmei:lanmei", "count": 2 }
 *   { "tag": "minecraft:logs", "count": 1 }
 * count 省略时默认为 1。
 */
public record IngredientStack(Ingredient ingredient, int count) {

    /** 六个输入格，每格最多 64 个，所以单个材料项最多 384 个。 */
    public static final int MAX_COUNT = 64 * 6;

    public static final MapCodec<IngredientStack> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.MAP_CODEC_NONEMPTY.forGetter(IngredientStack::ingredient),
            Codec.intRange(1, MAX_COUNT).optionalFieldOf("count", 1).forGetter(IngredientStack::count)
    ).apply(instance, IngredientStack::new));

    public static final Codec<IngredientStack> CODEC = MAP_CODEC.codec();

    public static final StreamCodec<RegistryFriendlyByteBuf, IngredientStack> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, IngredientStack::ingredient,
            ByteBufCodecs.VAR_INT, IngredientStack::count,
            IngredientStack::new
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<IngredientStack>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());

    public IngredientStack {
        if (count < 1) {
            throw new IllegalArgumentException("Ingredient count must be at least 1");
        }
    }
}
