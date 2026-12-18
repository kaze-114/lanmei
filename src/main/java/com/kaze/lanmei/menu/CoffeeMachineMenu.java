package com.kaze.lanmei.menu;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.blockentity.CoffeeMachineBlockEntity;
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
 * 咖啡机 GUI 容器：0 左、1 中、2 右、3 水容器、4 牛奶，后面是玩家背包。
 * <p>坐标和 coffee_machine.png 里的槽框一一对应（槽框左上角 = slot - 1）：
 *   左 (35,22)  中 (71,22)  右 (107,22)  水 (71,44)  牛奶 (35,44)
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class CoffeeMachineMenu extends AbstractContainerMenu {

    public static final int LEFT_SLOT = 0;
    public static final int MIDDLE_SLOT = 1;
    public static final int RIGHT_SLOT = 2;
    public static final int WATER_SLOT = 3;
    public static final int MILK_SLOT = 4;
    public static final int MACHINE_SLOTS = 5;

    private static final int INV_START = 5;
    private static final int INV_END = 41;
    private static final int HOTBAR_START = 32;

    private final Container container;
    private final ContainerData data;

    /** 客户端构造器。 */
    public CoffeeMachineMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, new SimpleContainer(MACHINE_SLOTS), new SimpleContainerData(CoffeeMachineBlockEntity.DATA_COUNT));
    }

    /** 服务端构造器。 */
    public CoffeeMachineMenu(int id, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.COFFEE_MACHINE.get(), id);
        checkContainerSize(container, MACHINE_SLOTS);
        checkContainerDataCount(data, CoffeeMachineBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;

        this.addSlot(new Slot(container, LEFT_SLOT, 35, 22));
        this.addSlot(new Slot(container, MIDDLE_SLOT, 71, 22));
        this.addSlot(new ResultSlot(container, RIGHT_SLOT, 107, 22));
        this.addSlot(new WaterContainerSlot(container, WATER_SLOT, 71, 44));
        this.addSlot(new Slot(container, MILK_SLOT, 35, 44));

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

    public int getGrindProgress() {
        return this.data.get(CoffeeMachineBlockEntity.DATA_GRIND_PROGRESS);
    }

    public int getGrindTotal() {
        return this.data.get(CoffeeMachineBlockEntity.DATA_GRIND_TOTAL);
    }

    public int getBrewProgress() {
        return this.data.get(CoffeeMachineBlockEntity.DATA_BREW_PROGRESS);
    }

    public int getBrewTotal() {
        return this.data.get(CoffeeMachineBlockEntity.DATA_BREW_TOTAL);
    }

    public int getWater() {
        return this.data.get(CoffeeMachineBlockEntity.DATA_WATER);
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

        if (index == RIGHT_SLOT) {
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
            if (CoffeeMachineBlockEntity.isWaterContainer(stack)) {
                moved = this.moveItemStackTo(stack, WATER_SLOT, WATER_SLOT + 1, false);
            }
            if (!moved && CoffeeMachineBlockEntity.isMilk(stack)) {
                moved = this.moveItemStackTo(stack, MILK_SLOT, MILK_SLOT + 1, false);
            }
            if (!moved) {
                moved = this.moveItemStackTo(stack, LEFT_SLOT, LEFT_SLOT + 1, false);
            }
            if (!moved) {
                moved = this.moveItemStackTo(stack, MIDDLE_SLOT, MIDDLE_SLOT + 1, false);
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
    private static class WaterContainerSlot extends Slot {
        WaterContainerSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return CoffeeMachineBlockEntity.isWaterContainer(stack);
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
