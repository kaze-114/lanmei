package com.kaze.lanmei.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * 蓝莓蛋糕方块：完全复用原版蛋糕的切片、碰撞箱和红石信号逻辑，
 * 只换一套贴图（模型和方块状态在 assets/lanmei 下手工维护）。
 */
public class BlueberryCakeBlock extends CakeBlock {
    public static final MapCodec<CakeBlock> CODEC = simpleCodec(BlueberryCakeBlock::new);

    public BlueberryCakeBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<CakeBlock> codec() {
        return CODEC;
    }
}
