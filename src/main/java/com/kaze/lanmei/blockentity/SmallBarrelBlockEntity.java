package com.kaze.lanmei.blockentity;

import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.capability.MachineItemHandler;
import com.kaze.lanmei.menu.SmallBarrelMenu;
import com.kaze.lanmei.recipe.SmallBarrelRecipe;
import com.kaze.lanmei.recipe.SmallBarrelRecipeInput;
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

/**
 * 小桶方块实体：0..5 输入，6 水，7 主产物，8 副产物。
 * <p>加工状态只同步 progress/total 两个整数，屏幕据此绘制气泡。
 * 水量按“每次配方消耗 1 个水桶或水瓶”处理，空容器返还到水槽。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class SmallBarrelBlockEntity extends BaseContainerBlockEntity {

    public static final int INPUT_SLOTS = 6;
    public static final int WATER_SLOT = 6;
    public static final int MAIN_OUTPUT_SLOT = 7;
    public static final int BYPRODUCT_OUTPUT_SLOT = 8;
    public static final int SLOT_COUNT = 9;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_TOTAL = 1;
    public static final int DATA_COUNT = 2;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final MachineItemHandler itemHandler = new MachineItemHandler(this,
            new int[]{0, 1, 2, 3, 4, 5, WATER_SLOT}, new int[]{MAIN_OUTPUT_SLOT, BYPRODUCT_OUTPUT_SLOT});
    private int processingProgress;
    private int processingTotalTime;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> SmallBarrelBlockEntity.this.processingProgress;
                case DATA_TOTAL -> SmallBarrelBlockEntity.this.processingTotalTime;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_PROGRESS -> SmallBarrelBlockEntity.this.processingProgress = value;
                case DATA_TOTAL -> SmallBarrelBlockEntity.this.processingTotalTime = value;
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public SmallBarrelBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.SMALL_BARREL.get(), pos, state);
    }

    /** 供子类（烤箱）复用的构造器。 */
    protected SmallBarrelBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type,
                                     BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public MachineItemHandler getItemHandler() {
        return this.itemHandler;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.lanmei.small_barrel");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new SmallBarrelMenu(id, inventory, this, this.dataAccess);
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
        if (slot >= MAIN_OUTPUT_SLOT) {
            return false;
        }
        if (slot == WATER_SLOT) {
            return isWater(stack);
        }
        return true;
    }

    /** 水桶，或带“水”药水内容物的普通药水瓶。 */
    public static boolean isWater(ItemStack stack) {
        if (stack.is(Items.WATER_BUCKET)) {
            return true;
        }
        if (!stack.is(Items.POTION)) {
            return false;
        }
        PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        return contents.is(Potions.WATER);
    }

    /** 水被消耗后留在水槽里的空容器。 */
    public static ItemStack waterRemainder(ItemStack stack) {
        if (stack.is(Items.WATER_BUCKET)) {
            return new ItemStack(Items.BUCKET);
        }
        if (stack.is(Items.POTION) && isWater(stack)) {
            return new ItemStack(Items.GLASS_BOTTLE);
        }
        return ItemStack.EMPTY;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SmallBarrelBlockEntity blockEntity) {
        processTick(level, pos, state, blockEntity, ModRecipes.SMALL_BARREL_TYPE.get());
    }

    /** 加工主循环，配方类型由调用方决定（小桶 / 烤箱共用）。 */
    public static <T extends SmallBarrelRecipe> void processTick(Level level, BlockPos pos, BlockState state,
                                                                 SmallBarrelBlockEntity blockEntity,
                                                                 net.minecraft.world.item.crafting.RecipeType<T> recipeType) {
        SmallBarrelRecipeInput input = new SmallBarrelRecipeInput(blockEntity.items);
        Optional<RecipeHolder<T>> recipeHolder =
                level.getRecipeManager().getRecipeFor(recipeType, input, level);
        SmallBarrelRecipe recipe = recipeHolder.map(RecipeHolder::value).orElse(null);

        boolean canProcess = recipe != null
                && !recipe.result().isEmpty()
                && (!recipe.requiresWater() || isWater(blockEntity.items.get(WATER_SLOT)))
                && canAcceptOutput(blockEntity.items.get(MAIN_OUTPUT_SLOT), recipe.result())
                && canAcceptOutput(blockEntity.items.get(BYPRODUCT_OUTPUT_SLOT), recipe.byproduct());

        boolean changed = false;

        if (canProcess) {
            if (blockEntity.processingTotalTime != recipe.processingTime()) {
                blockEntity.processingTotalTime = recipe.processingTime();
                blockEntity.processingProgress = 0;
            }

            blockEntity.processingProgress++;

            if (blockEntity.processingProgress >= blockEntity.processingTotalTime) {
                int[] consumption = recipe.findConsumption(input);
                if (consumption != null) {
                    blockEntity.consumeInputs(consumption);
                    if (blockEntity instanceof OvenBlockEntity)
                        level.playSound(null,pos,net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BELL.value(),net.minecraft.sounds.SoundSource.BLOCKS,.65f,1.5f);
                    if (recipe.requiresWater()) {
                        blockEntity.consumeWater(level, pos);
                    }
                    blockEntity.addToSlot(MAIN_OUTPUT_SLOT, recipe.result());
                    blockEntity.addToSlot(BYPRODUCT_OUTPUT_SLOT, recipe.byproduct());
                    blockEntity.processingProgress = 0;
                    blockEntity.processingTotalTime = 0;
                }
            }
            changed = true;
        } else if (blockEntity.processingProgress != 0 || blockEntity.processingTotalTime != 0) {
            blockEntity.processingProgress = 0;
            blockEntity.processingTotalTime = 0;
            changed = true;
        }

        if (blockEntity instanceof OvenBlockEntity && state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)!=canProcess) {
            level.setBlock(pos,state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT,canProcess),3);
        }
        if (changed) {
            blockEntity.setChanged();
        }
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

    private void consumeInputs(int[] consumption) {
        for (int i = 0; i < INPUT_SLOTS; i++) {
            int count = consumption[i];
            if (count > 0) {
                this.items.get(i).shrink(count);
            }
        }
    }

    private void consumeWater(Level level, BlockPos pos) {
        ItemStack water = this.items.get(WATER_SLOT);
        ItemStack remainder = waterRemainder(water);
        water.shrink(1);
        if (water.isEmpty()) {
            this.items.set(WATER_SLOT, remainder);
        } else if (!remainder.isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, remainder);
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
        tag.putInt("Progress", this.processingProgress);
        tag.putInt("Total", this.processingTotalTime);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.processingProgress = tag.getInt("Progress");
        this.processingTotalTime = tag.getInt("Total");
    }
}
