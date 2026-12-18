package com.kaze.lanmei.block;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.registry.ModItems;
import com.mojang.serialization.MapCodec;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SweetBerryBushBlock;

/** 咖啡灌木：采摘和破坏掉咖啡豆。 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class CoffeeBushBlock extends BerryBushBlock {
    public static final MapCodec<SweetBerryBushBlock> CODEC = simpleCodec(CoffeeBushBlock::new);

    public CoffeeBushBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<SweetBerryBushBlock> codec() {
        return CODEC;
    }

    @Override
    protected Item berry() {
        return ModItems.COFFEE_BEANS.get();
    }
}
