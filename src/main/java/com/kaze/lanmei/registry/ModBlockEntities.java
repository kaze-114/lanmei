package com.kaze.lanmei.registry;

import com.kaze.lanmei.blockentity.CoffeeMachineBlockEntity;
import com.kaze.lanmei.blockentity.OvenBlockEntity;
import com.kaze.lanmei.blockentity.SmallBarrelBlockEntity;
import com.kaze.lanmei.lanmei;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 方块实体类型注册。 */
public final class ModBlockEntities {

    private ModBlockEntities() {
    }

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, lanmei.MODID);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmallBarrelBlockEntity>> SMALL_BARREL =
            BLOCK_ENTITY_TYPES.register("small_barrel",
                    () -> BlockEntityType.Builder.of(SmallBarrelBlockEntity::new, ModBlocks.SMALL_BARREL.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoffeeMachineBlockEntity>> COFFEE_MACHINE =
            BLOCK_ENTITY_TYPES.register("coffee_machine",
                    () -> BlockEntityType.Builder.of(CoffeeMachineBlockEntity::new, ModBlocks.COFFEE_MACHINE.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OvenBlockEntity>> OVEN =
            BLOCK_ENTITY_TYPES.register("oven",
                    () -> BlockEntityType.Builder.of(OvenBlockEntity::new, ModBlocks.OVEN.get()).build(null));

    public static void register(IEventBus modBus) {
        BLOCK_ENTITY_TYPES.register(modBus);
    }
}
