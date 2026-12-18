package com.kaze.lanmei.block;

import javax.annotation.ParametersAreNonnullByDefault;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 桌面小摆件（咖啡杯 / 酒杯）：只能放在实心方块上面，下面方块没了就掉落，
 * 碰撞箱和外形都用构造时传入的小方块。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class DrinkCupBlock extends Block {

    private final VoxelShape shape;
    @Override public void animateTick(BlockState state,net.minecraft.world.level.Level level,BlockPos pos,net.minecraft.util.RandomSource random) {
        if (this==com.kaze.lanmei.registry.ModBlocks.COFFEE_CUP.get() && random.nextInt(3)==0)
            level.addParticle(net.minecraft.core.particles.ParticleTypes.CLOUD,pos.getX()+.5,pos.getY()+.46,pos.getZ()+.5,0,.01,0);
    }

    public DrinkCupBlock(Properties properties, VoxelShape shape) {
        super(properties);
        this.shape = shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shape;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return this.canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }
}
