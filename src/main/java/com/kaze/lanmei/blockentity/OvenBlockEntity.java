package com.kaze.lanmei.blockentity;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.menu.OvenMenu;
import com.kaze.lanmei.registry.ModBlockEntities;
import com.kaze.lanmei.registry.ModRecipes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 烤箱方块实体：直接复用小桶的槽位布局和加工逻辑（0..5 输入，7 主产物，8 副产物），
 * 只换配方类型；隐藏的水槽（6）不再接受任何物品。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class OvenBlockEntity extends SmallBarrelBlockEntity {

    public OvenBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OVEN.get(), pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.lanmei.oven");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new OvenMenu(id, inventory, this, this.dataAccess);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == WATER_SLOT) {
            return false;
        }
        return super.canPlaceItem(slot, stack);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OvenBlockEntity blockEntity) {
        processTick(level, pos, state, blockEntity, ModRecipes.OVEN_TYPE.get());
    }
}
