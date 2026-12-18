package com.kaze.lanmei.registry;

import com.kaze.lanmei.lanmei;
import com.kaze.lanmei.menu.CoffeeMachineMenu;
import com.kaze.lanmei.menu.OvenMenu;
import com.kaze.lanmei.menu.SmallBarrelMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 容器菜单类型注册。 */
public final class ModMenus {

    private ModMenus() {
    }

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, lanmei.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<SmallBarrelMenu>> SMALL_BARREL =
            MENUS.register("small_barrel", () -> new MenuType<>(SmallBarrelMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<CoffeeMachineMenu>> COFFEE_MACHINE =
            MENUS.register("coffee_machine", () -> new MenuType<>(CoffeeMachineMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<OvenMenu>> OVEN =
            MENUS.register("oven", () -> new MenuType<>(OvenMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<com.kaze.lanmei.block.Orchard.CafeMenu>> CAFE =
            MENUS.register("cafe", () -> new MenuType<>(com.kaze.lanmei.block.Orchard.CafeMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }
}
