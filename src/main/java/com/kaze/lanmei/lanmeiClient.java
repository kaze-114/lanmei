package com.kaze.lanmei;

import com.kaze.lanmei.client.CoffeeMachineScreen;
import com.kaze.lanmei.client.OvenScreen;
import com.kaze.lanmei.client.SmallBarrelScreen;
import com.kaze.lanmei.registry.ModMenus;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = lanmei.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = lanmei.MODID, value = Dist.CLIENT)
@SuppressWarnings("unused")
public class lanmeiClient {
    public lanmeiClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        lanmei.LOGGER.info("HELLO FROM CLIENT SETUP");
        lanmei.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    /** 把小桶的菜单类型绑定到它的 GUI。 */
    @SubscribeEvent
    static void registerShelves(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(com.kaze.lanmei.block.Orchard.SHELF.get(), com.kaze.lanmei.client.ShelfRenderer::new);
    }

    @SubscribeEvent
    static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.CAFE.get(), com.kaze.lanmei.client.CafeScreen::new);
        event.register(ModMenus.SMALL_BARREL.get(), SmallBarrelScreen::new);
        event.register(ModMenus.COFFEE_MACHINE.get(), CoffeeMachineScreen::new);
        event.register(ModMenus.OVEN.get(), OvenScreen::new);
    }
}
