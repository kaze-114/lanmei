package com.kaze.lanmei.block;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.registry.ModItems;
import com.mojang.serialization.MapCodec;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SweetBerryBushBlock;

/** 蓝莓灌木：采摘和破坏掉蓝莓果实。 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class BlueberryBushBlock extends BerryBushBlock {
    public static final MapCodec<SweetBerryBushBlock> CODEC = simpleCodec(BlueberryBushBlock::new);

    public BlueberryBushBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<SweetBerryBushBlock> codec() {
        return CODEC;
    }

    @Override
    protected Item berry() {
        return ModItems.LANMEI_ITEM.get();
    }
}
