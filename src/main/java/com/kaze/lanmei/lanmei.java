package com.kaze.lanmei;

import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

import com.kaze.lanmei.registry.ModBlockEntities;
import com.kaze.lanmei.registry.ModBlocks;
import com.kaze.lanmei.registry.ModCapabilities;
import com.kaze.lanmei.registry.ModItems;
import com.kaze.lanmei.registry.ModMenus;
import com.kaze.lanmei.registry.ModRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(lanmei.MODID)
public class lanmei {
    public static final String MODID = "lanmei";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // 方块在 registry/ModBlocks.java，物品在 registry/ModItems.java

    // ---- 创造模式物品栏页签 ----
    @SuppressWarnings("unused")
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LANMEI_TAB =
            TABS.register("lanmei_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.lanmei"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> ModItems.LANMEI_ITEM.get().getDefaultInstance())
                    // 自动收录 ModItems 里注册的所有物品（包括方块物品），加新物品不用改这里
                    .displayItems((params, output) -> java.util.stream.Stream.concat(
                            com.kaze.lanmei.block.Orchard.ITEMS.getEntries().stream(), ModItems.ITEMS.getEntries().stream())
                            .forEach(holder -> output.accept(holder.get())))
                    .build());

    public lanmei(IEventBus modBus, ModContainer container) {
        ModBlocks.register(modBus);
        com.kaze.lanmei.block.Orchard.register(modBus);
        ModItems.register(modBus);
        ModBlockEntities.register(modBus);
        ModMenus.register(modBus);
        ModRecipes.register(modBus);
        TABS.register(modBus);

        // 咖啡机的流体能力
        modBus.addListener(ModCapabilities::register);

        // 配置文件：src/main/resources/default.lanmei-common.toml 不存在时会自动生成
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
