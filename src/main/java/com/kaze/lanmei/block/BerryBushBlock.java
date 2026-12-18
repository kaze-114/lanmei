package com.kaze.lanmei.block;

import javax.annotation.ParametersAreNonnullByDefault;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 浆果灌木基类：复用原版甜浆果灌木的生长、骨粉催熟和减速逻辑，
 * 但不造成踩踏伤害，只把产出的物品交给子类决定。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public abstract class BerryBushBlock extends SweetBerryBushBlock {

    protected BerryBushBlock(Properties properties) {
        super(properties);
    }

    /** 采摘和破坏时掉落的物品。 */
    protected abstract Item berry();

    /** 保留甜浆果灌木的减速效果，但不再造成踩踏伤害。 */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof LivingEntity && entity.getType() != EntityType.FOX && entity.getType() != EntityType.BEE) {
            entity.makeStuckInBlock(state, new Vec3(0.8F, 0.75, 0.8F));
        }
    }

    /** 创造模式中键选取方块时给果实（和原版甜浆果灌木一致）。 */
    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(berry());
    }

    /** 右键采摘：age 2 给 1-2 个，age 3 给 2-3 个，然后回到 age 1。 */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        int age = state.getValue(AGE);
        boolean mature = age == 3;
        if (age > 1) {
            int count = 1 + level.random.nextInt(2);
            popResource(level, pos, new ItemStack(berry(), count + (mature ? 1 : 0)));
            if (!level.isClientSide && this instanceof BlueberryBushBlock) {
                var tags=player.getPersistentData();
                tags.putInt("cafeBerries",tags.getInt("cafeBerries")+count+(mature?1:0));
                Rewards.check(player);
                if (mature && level.random.nextInt(60)==0)
                    popResource(level,pos,new ItemStack(Orchard.item("lanmei:giant_blueberry")));
            }
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F,
                    0.8F + level.random.nextFloat() * 0.4F);
            BlockState newState = state.setValue(AGE, 1);
            level.setBlock(pos, newState, 2);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }
}
