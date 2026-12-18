package com.kaze.lanmei.menu;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.blockentity.SmallBarrelBlockEntity;
import com.kaze.lanmei.registry.ModMenus;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 小桶 GUI 容器：0..5 输入，6 水，7 主产物，8 副产物；后面是玩家背包。
 * <p>槽位坐标必须和 small_barrel.png 里的槽框一致：
 * 槽框左上角 = (slot.x - 1, slot.y - 1)。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class SmallBarrelMenu extends AbstractContainerMenu {

    public static final int INPUT_START = 0;
    public static final int INPUT_END = 6;
    public static final int WATER_SLOT = 6;
    public static final int MAIN_OUTPUT_SLOT = 7;
    public static final int BYPRODUCT_OUTPUT_SLOT = 8;
    public static final int MACHINE_SLOTS = 9;

    private static final int INV_START = 9;
    private static final int INV_END = 45;
    private static final int HOTBAR_START = 36;

    private final Container container;
    private final ContainerData data;

    /** 客户端构造器（MenuType 的 MenuSupplier 使用）。 */
    public SmallBarrelMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, new SimpleContainer(MACHINE_SLOTS), new SimpleContainerData(2));
    }

    /** 服务端构造器（方块实体打开时使用）。 */
    public SmallBarrelMenu(int id, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.SMALL_BARREL.get(), id);
        checkContainerSize(container, MACHINE_SLOTS);
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;

        // 3 列 × 2 行输入
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                this.addSlot(new Slot(container, col + row * 3, 27 + col * 18, 19 + row * 18));
            }
        }

        this.addSlot(new WaterSlot(container, WATER_SLOT, 89, 52));
        this.addSlot(new ResultSlot(container, MAIN_OUTPUT_SLOT, 116, 35));
        this.addSlot(new ResultSlot(container, BYPRODUCT_OUTPUT_SLOT, 139, 35));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        this.addDataSlots(data);
    }

    public int getProgress() {
        return this.data.get(0);
    }

    public int getTotal() {
        return this.data.get(1);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return result;
        }

        ItemStack stack = slot.getItem();
        result = stack.copy();

        if (index == MAIN_OUTPUT_SLOT || index == BYPRODUCT_OUTPUT_SLOT) {
            if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, result);
        } else if (index < MACHINE_SLOTS) {
            if (!this.moveItemStackTo(stack, INV_START, INV_END, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean moved = false;
            if (SmallBarrelBlockEntity.isWater(stack)) {
                moved = this.moveItemStackTo(stack, WATER_SLOT, WATER_SLOT + 1, false);
            }
            if (!moved) {
                moved = this.moveItemStackTo(stack, INPUT_START, INPUT_END, false);
            }
            if (!moved) {
                if (index < HOTBAR_START) {
                    if (!this.moveItemStackTo(stack, HOTBAR_START, INV_END, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(stack, INV_START, HOTBAR_START, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stack);
        return result;
    }

    @MethodsReturnNonnullByDefault
    @ParametersAreNonnullByDefault
    private static class WaterSlot extends Slot {
        WaterSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return SmallBarrelBlockEntity.isWater(stack);
        }
    }

    @MethodsReturnNonnullByDefault
    @ParametersAreNonnullByDefault
    private static class ResultSlot extends Slot {
        ResultSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}
