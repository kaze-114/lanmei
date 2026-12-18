package com.kaze.lanmei.registry;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * 方块实体对外暴露的能力。
 * <p>两台机器都挂物品能力（限制槽位），漏斗/管道可以自动输入原料、抽出产物；
 * 咖啡机额外挂流体能力：管道或其他模组可以从任意一面往水箱里灌水。
 */
public final class ModCapabilities {

    private ModCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.SMALL_BARREL.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.COFFEE_MACHINE.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.OVEN.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.COFFEE_MACHINE.get(),
                (blockEntity, side) -> blockEntity.getTank());
    }
}
