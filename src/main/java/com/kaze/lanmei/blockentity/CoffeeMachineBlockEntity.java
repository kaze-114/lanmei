package com.kaze.lanmei.blockentity;

import java.util.Optional;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.capability.MachineItemHandler;
import com.kaze.lanmei.menu.CoffeeMachineMenu;
import com.kaze.lanmei.recipe.CoffeeMachineRecipe;
import com.kaze.lanmei.recipe.CoffeeMachineRecipeInput;
import com.kaze.lanmei.registry.ModBlockEntities;
import com.kaze.lanmei.registry.ModRecipes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * 咖啡机方块实体。
 * <p>槽位：0 左（原料）、1 中（中间产物）、2 右（成品）、3 水容器。
 * 两个独立进度条：左→中（研磨，不耗水）、中→右（萃取，耗水）。
 * 水不是用“水桶当燃料”，而是抽进水箱存成 mB；水槽里放水桶/水瓶只是给水箱补水的入口。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class CoffeeMachineBlockEntity extends BaseContainerBlockEntity {

    public static final int LEFT_SLOT = 0;
    public static final int MIDDLE_SLOT = 1;
    public static final int RIGHT_SLOT = 2;
    public static final int WATER_CONTAINER_SLOT = 3;
    public static final int MILK_SLOT = 4;
    public static final int SLOT_COUNT = 5;

    public static final int TANK_CAPACITY = 4_000;
    public static final int BUCKET_WATER = 1_000;
    public static final int BOTTLE_WATER = 250;

    public static final int DATA_GRIND_PROGRESS = 0;
    public static final int DATA_GRIND_TOTAL = 1;
    public static final int DATA_BREW_PROGRESS = 2;
    public static final int DATA_BREW_TOTAL = 3;
    public static final int DATA_WATER = 4;
    public static final int DATA_COUNT = 5;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final MachineItemHandler itemHandler = new MachineItemHandler(this,
            new int[]{LEFT_SLOT, WATER_CONTAINER_SLOT, MILK_SLOT}, new int[]{RIGHT_SLOT});
    private int grindProgress;
    private int grindTotal;
    private int brewProgress;
    private int brewTotal;

    private final FluidTank tank = new FluidTank(TANK_CAPACITY, stack -> stack.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            CoffeeMachineBlockEntity.this.setChanged();
        }
    };

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_GRIND_PROGRESS -> CoffeeMachineBlockEntity.this.grindProgress;
                case DATA_GRIND_TOTAL -> CoffeeMachineBlockEntity.this.grindTotal;
                case DATA_BREW_PROGRESS -> CoffeeMachineBlockEntity.this.brewProgress;
                case DATA_BREW_TOTAL -> CoffeeMachineBlockEntity.this.brewTotal;
                case DATA_WATER -> CoffeeMachineBlockEntity.this.tank.getFluidAmount();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_GRIND_PROGRESS -> CoffeeMachineBlockEntity.this.grindProgress = value;
                case DATA_GRIND_TOTAL -> CoffeeMachineBlockEntity.this.grindTotal = value;
                case DATA_BREW_PROGRESS -> CoffeeMachineBlockEntity.this.brewProgress = value;
                case DATA_BREW_TOTAL -> CoffeeMachineBlockEntity.this.brewTotal = value;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public CoffeeMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COFFEE_MACHINE.get(), pos, state);
    }

    public FluidTank getTank() {
        return this.tank;
    }

    public MachineItemHandler getItemHandler() {
        return this.itemHandler;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.lanmei.coffee_machine");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new CoffeeMachineMenu(id, inventory, this, this.dataAccess);
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case WATER_CONTAINER_SLOT -> isWaterContainer(stack);
            case MILK_SLOT -> isMilk(stack);
            case RIGHT_SLOT -> false;
            default -> true;
        };
    }

    /** 牛奶槽只收牛奶桶。 */
    public static boolean isMilk(ItemStack stack) {
        return stack.is(Items.MILK_BUCKET);
    }

    /** 能往水箱里补水的东西：水桶或水瓶。 */
    public static boolean isWaterContainer(ItemStack stack) {
        return waterAmountOf(stack) > 0;
    }

    /** 一个容器能补多少 mB 水；不是水就返回 0。 */
    public static int waterAmountOf(ItemStack stack) {
        if (stack.is(Items.WATER_BUCKET)) {
            return BUCKET_WATER;
        }
        if (stack.is(Items.POTION)) {
            PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (contents.is(Potions.WATER)) {
                return BOTTLE_WATER;
            }
        }
        return 0;
    }

    /** 水倒空后剩下的容器。 */
    public static ItemStack emptyContainerOf(ItemStack stack) {
        if (stack.is(Items.WATER_BUCKET)) {
            return new ItemStack(Items.BUCKET);
        }
        if (stack.is(Items.POTION)) {
            return new ItemStack(Items.GLASS_BOTTLE);
        }
        return ItemStack.EMPTY;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CoffeeMachineBlockEntity blockEntity) {
        boolean changed = blockEntity.pullWaterFromSlot(level, pos);
        changed |= blockEntity.tickGrinding(level);
        changed |= blockEntity.tickBrewing(level);

        if (changed) {
            blockEntity.setChanged();
        }
    }

    /** 左格 → 中格，不耗水。 */
    private boolean tickGrinding(Level level) {
        ItemStack input = this.items.get(LEFT_SLOT);
        CoffeeMachineRecipe recipe = findRecipe(level, CoffeeMachineRecipe.Stage.GRIND, input);

        if (recipe == null || !canAcceptOutput(this.items.get(MIDDLE_SLOT), recipe.result())) {
            if (this.grindProgress != 0 || this.grindTotal != 0) {
                this.grindProgress = 0;
                this.grindTotal = 0;
                return true;
            }
            return false;
        }

        if (this.grindTotal != recipe.processingTime()) {
            this.grindTotal = recipe.processingTime();
            this.grindProgress = 0;
        }

        this.grindProgress++;
        if (this.grindProgress >= this.grindTotal) {
            input.shrink(recipe.ingredient().count());
            addToSlot(MIDDLE_SLOT, recipe.result());
            this.grindProgress = 0;
            this.grindTotal = 0;
        }
        return true;
    }

    /** 中格 + 水箱里的水 → 右格。中格既吃自动产物，也吃玩家手动塞进去的物品。 */
    private boolean tickBrewing(Level level) {
        ItemStack input = this.items.get(MIDDLE_SLOT);
        CoffeeMachineRecipe recipe = findRecipe(level, CoffeeMachineRecipe.Stage.BREW, input);

        boolean canBrew = recipe != null
                && this.tank.getFluidAmount() >= recipe.water()
                && (!recipe.requiresMilk() || isMilk(this.items.get(MILK_SLOT)))
                && canAcceptOutput(this.items.get(RIGHT_SLOT), recipe.result());

        if (!canBrew) {
            if (this.brewProgress != 0 || this.brewTotal != 0) {
                this.brewProgress = 0;
                this.brewTotal = 0;
                return true;
            }
            return false;
        }

        if (this.brewTotal != recipe.processingTime()) {
            this.brewTotal = recipe.processingTime();
            this.brewProgress = 0;
        }

        this.brewProgress++;
        if (level instanceof net.minecraft.server.level.ServerLevel server) {
            if (brewProgress % 8 == 1) server.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                worldPosition.getX()+.5,worldPosition.getY()+1.03,worldPosition.getZ()+.5,1,.08,.02,.08,.012);
            if (brewProgress==1 || brewProgress>=brewTotal)
                server.playSound(null,worldPosition,net.minecraft.sounds.SoundEvents.BREWING_STAND_BREW,
                    net.minecraft.sounds.SoundSource.BLOCKS,.35f,brewProgress==1?1.25f:1.7f);
        }
        if (this.brewProgress >= this.brewTotal) {
            input.shrink(recipe.ingredient().count());
            if (recipe.water() > 0) {
                this.tank.drain(new FluidStack(Fluids.WATER, recipe.water()), IFluidHandler.FluidAction.EXECUTE);
            }
            if (recipe.requiresMilk()) {
                consumeMilk();
            }
            addToSlot(RIGHT_SLOT, recipe.result());
            this.brewProgress = 0;
            this.brewTotal = 0;
        }
        return true;
    }

    @Nullable
    private static CoffeeMachineRecipe findRecipe(Level level, CoffeeMachineRecipe.Stage stage, ItemStack input) {
        if (input.isEmpty()) {
            return null;
        }
        Optional<RecipeHolder<CoffeeMachineRecipe>> holder = level.getRecipeManager()
                .getRecipeFor(ModRecipes.COFFEE_MACHINE_TYPE.get(), new CoffeeMachineRecipeInput(stage, input), level);
        return holder.map(RecipeHolder::value).orElse(null);
    }

    /** 把水槽里的水桶/水瓶灌进水箱，空容器留在原位。 */
    private boolean pullWaterFromSlot(Level level, BlockPos pos) {
        ItemStack stack = this.items.get(WATER_CONTAINER_SLOT);
        int amount = waterAmountOf(stack);
        if (amount <= 0) {
            return false;
        }
        if (this.tank.fill(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.SIMULATE) < amount) {
            return false;
        }

        this.tank.fill(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.EXECUTE);
        ItemStack remainder = emptyContainerOf(stack);
        stack.shrink(1);
        if (stack.isEmpty()) {
            this.items.set(WATER_CONTAINER_SLOT, remainder);
        } else if (!remainder.isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, remainder);
        }
        return true;
    }

    private static boolean canAcceptOutput(ItemStack existing, ItemStack result) {
        if (result.isEmpty() || existing.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(existing, result)) {
            return false;
        }
        return existing.getCount() + result.getCount() <= existing.getMaxStackSize();
    }

    /** 消耗一个牛奶桶，空桶留在牛奶槽。 */
    private void consumeMilk() {
        ItemStack stack = this.items.get(MILK_SLOT);
        stack.shrink(1);
        if (stack.isEmpty()) {
            this.items.set(MILK_SLOT, new ItemStack(Items.BUCKET));
        }
    }

    private void addToSlot(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStack existing = this.items.get(slot);
        if (existing.isEmpty()) {
            this.items.set(slot, stack.copy());
        } else {
            existing.grow(stack.getCount());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putInt("GrindProgress", this.grindProgress);
        tag.putInt("GrindTotal", this.grindTotal);
        tag.putInt("BrewProgress", this.brewProgress);
        tag.putInt("BrewTotal", this.brewTotal);
        this.tank.writeToNBT(registries, tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.grindProgress = tag.getInt("GrindProgress");
        this.grindTotal = tag.getInt("GrindTotal");
        this.brewProgress = tag.getInt("BrewProgress");
        this.brewTotal = tag.getInt("BrewTotal");
        this.tank.readFromNBT(registries, tag);
    }
}
