package com.kaze.lanmei.capability;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/**
 * 只允许在指定槽位插入/抽出的物品能力，用于漏斗和管道。
 * <p>不限制的话，漏斗会把输入格里的原料抽走、把物品塞进产物格。
 */
public class MachineItemHandler extends InvWrapper {

    private final boolean[] insertable;
    private final boolean[] extractable;

    public MachineItemHandler(Container container, int[] insertSlots, int[] extractSlots) {
        super(container);
        int size = container.getContainerSize();
        this.insertable = new boolean[size];
        this.extractable = new boolean[size];
        for (int slot : insertSlots) {
            this.insertable[slot] = true;
        }
        for (int slot : extractSlots) {
            this.extractable[slot] = true;
        }
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot >= 0 && slot < this.insertable.length && this.insertable[slot]
                && super.isItemValid(slot, stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (slot < 0 || slot >= this.insertable.length || !this.insertable[slot]) {
            return stack;
        }
        return super.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot < 0 || slot >= this.extractable.length || !this.extractable[slot]) {
            return ItemStack.EMPTY;
        }
        return super.extractItem(slot, amount, simulate);
    }
}
