package com.kaze.lanmei.registry;

import com.kaze.lanmei.lanmei;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 所有物品的注册入口。加新物品只需要改这个文件：
 * 1. 在下面照抄一行，改 id 和属性
 * 2. 放贴图：src/main/resources/assets/lanmei/textures/item/<id>.png
 * 3. 加翻译：zh_cn.json / en_us.json 里的 "item.lanmei.<id>"
 * 模型由 ModItemModelProvider 自动生成，创造栏也会自动收录，都不用再改。
 */
public final class ModItems {
    private ModItems() {
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(lanmei.MODID);

    // ---- 蓝莓果实 ----
    // ItemNameBlockItem：既能吃，也能右键种在草方块/泥土上变成蓝莓灌木（和原版甜浆果一样）
    // nutrition：回复的饥饿值；saturationModifier：饱和度系数（实际饱和度 = nutrition × 系数 × 2）
    // alwaysEdible()：饱食时也能吃；fast()：0.8 秒吃完（普通食物 1.6 秒）
    public static final DeferredItem<ItemNameBlockItem> LANMEI_ITEM =
            ITEMS.register("lanmei", () -> new ItemNameBlockItem(ModBlocks.BLUEBERRY_BUSH.get(),
                    new Item.Properties()
                            .food(new FoodProperties.Builder()
                                    .nutrition(1)
                                    .saturationModifier(0.3F)
                                    .alwaysEdible()
                                    .fast()
                                    .build())));

    // ---- 蓝莓方块的物品形态 ----
    @SuppressWarnings("unused")
    public static final DeferredItem<BlockItem> LANMEI_BLOCK_ITEM =
            ITEMS.registerSimpleBlockItem("lanmei_block", ModBlocks.LANMEI_BLOCK);

    // ---- 小桶方块的物品形态 ----
    public static final DeferredItem<BlockItem> SMALL_BARREL_ITEM =
            ITEMS.registerSimpleBlockItem("small_barrel", ModBlocks.SMALL_BARREL);

    // ---- 咖啡机方块的物品形态 ----
    public static final DeferredItem<BlockItem> COFFEE_MACHINE_ITEM =
            ITEMS.registerSimpleBlockItem("coffee_machine", ModBlocks.COFFEE_MACHINE);

    // ---- 烤箱方块的物品形态 ----
    public static final DeferredItem<BlockItem> OVEN_ITEM =
            ITEMS.registerSimpleBlockItem("oven", ModBlocks.OVEN);

    // ---- 蓝莓司康 ----
    // nutrition：回复 6 点饥饿值；saturationModifier：0.6
    public static final DeferredItem<Item> BLUEBERRY_SCONE =
            ITEMS.registerSimpleItem("blueberry_scone", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationModifier(0.6F)
                            .alwaysEdible()
                            .build()));

    // ---- 蓝莓曲奇 ----
    // 和原版曲奇数值一致：回复 2 点饥饿值，饱和度系数 0.1
    public static final DeferredItem<Item> BLUEBERRY_COOKIE =
            ITEMS.registerSimpleItem("blueberry_cookie", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(2)
                            .saturationModifier(0.1F)
                            .alwaysEdible()
                            .build()));

    // ---- 蓝莓果酱 ----
    // 回复 3 点饥饿值，饱和度系数 0.2；吃完返还空玻璃瓶
    public static final DeferredItem<Item> BLUEBERRY_JAM =
            ITEMS.registerSimpleItem("blueberry_jam", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(3)
                            .saturationModifier(0.2F)
                            .alwaysEdible()
                            .usingConvertsTo(Items.GLASS_BOTTLE)
                            .build()));

    // ---- 蓝莓蛋糕（方块形态，放下后可切 7 份）----
    public static final DeferredItem<BlockItem> BLUEBERRY_CAKE_ITEM =
            ITEMS.registerSimpleBlockItem("blueberry_cake", ModBlocks.BLUEBERRY_CAKE);

    public static final DeferredItem<Item> BLUEBERRY_ICE =
            ITEMS.registerSimpleItem("blueberry_ice", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.3F)
                            .alwaysEdible()
                            .build()));

    public static final DeferredItem<Item> BLUEBERRY_PIZZA =
            ITEMS.registerSimpleItem("blueberry_pizza", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(10)
                            .saturationModifier(0.8F)
                            .alwaysEdible()
                            .build()));

    public static final DeferredItem<Item> BLUEBERRY_LATTE =
            ITEMS.registerSimpleItem("blueberry_latte", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.4F)
                            .alwaysEdible()
                            .usingConvertsTo(Items.GLASS_BOTTLE)
                            .build()));

    public static final DeferredItem<Item> CHEESE =
            ITEMS.registerSimpleItem("cheese", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.4F)
                            .alwaysEdible()
                            .build()));

    public static final DeferredItem<Item> TIRAMISU=
            ITEMS.registerSimpleItem("tiramisu", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(7)
                            .saturationModifier(0.6F)
                            .alwaysEdible()
                            .build()));

    // ---- 蓝莓蛋挞 ----
    // 回复 5 点饥饿值，饱和度系数 0.6
    public static final DeferredItem<Item> BLUEBERRY_EGG_TART =
            ITEMS.registerSimpleItem("blueberry_egg_tart", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(5)
                            .saturationModifier(0.6F)
                            .alwaysEdible()
                            .build()));

    // ---- 蓝莓煎饼 ----
    // 回复 8 点饥饿值，饱和度系数 0.7
    public static final DeferredItem<Item> BLUEBERRY_PANCAKE =
            ITEMS.registerSimpleItem("blueberry_pancake", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.7F)
                            .alwaysEdible()
                            .build()));

    // ---- 蓝莓牛奶 ----
    // 饮用后返还空玻璃瓶
    public static final DeferredItem<Item> BLUEBERRY_MILK =
            ITEMS.registerSimpleItem("blueberry_milk", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.4F)
                            .alwaysEdible()
                            .usingConvertsTo(Items.GLASS_BOTTLE)
                            .build()));

    // ---- 蓝莓奶昔 ----
    public static final DeferredItem<Item> BLUEBERRY_MILKSHAKE =
            ITEMS.registerSimpleItem("blueberry_milkshake", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(5)
                            .saturationModifier(0.5F)
                            .alwaysEdible()
                            .usingConvertsTo(Items.GLASS_BOTTLE)
                            .build()));

    // ---- 蓝莓冰激凌 ----
    public static final DeferredItem<Item> BLUEBERRY_ICE_CREAM =
            ITEMS.registerSimpleItem("blueberry_ice_cream", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.4F)
                            .alwaysEdible()
                            .build()));

    // ---- 蓝莓松饼 ----
    public static final DeferredItem<Item> BLUEBERRY_WAFFLE =
            ITEMS.registerSimpleItem("blueberry_waffle", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(7)
                            .saturationModifier(0.6F)
                            .alwaysEdible()
                            .build()));

    // ---- 蓝莓芝士蛋糕 ----
    public static final DeferredItem<Item> BLUEBERRY_CHEESECAKE =
            ITEMS.registerSimpleItem("blueberry_cheesecake", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(9)
                            .saturationModifier(0.7F)
                            .alwaysEdible()
                            .build()));

    // ---- 蓝莓派 ----
    public static final DeferredItem<Item> BLUEBERRY_PIE =
            ITEMS.registerSimpleItem("blueberry_pie", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(8)
                            .saturationModifier(0.6F)
                            .alwaysEdible()
                            .build()));

    // ---- 蓝莓果酒（小桶发酵产物）----
    // 喝完返还空玻璃瓶，并给 5 秒生命恢复
    public static final DeferredItem<Item> BLUEBERRY_WINE =
            ITEMS.registerSimpleItem("blueberry_wine", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(4)
                            .saturationModifier(0.2F)
                            .alwaysEdible()
                            .usingConvertsTo(Items.GLASS_BOTTLE)
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0F)
                            .build()));

    // ---- 桌面摆件 ----
    public static final DeferredItem<BlockItem> COFFEE_CUP_ITEM =
            ITEMS.registerSimpleBlockItem("coffee_cup", ModBlocks.COFFEE_CUP);

    public static final DeferredItem<BlockItem> WINE_GLASS_ITEM =
            ITEMS.registerSimpleBlockItem("wine_glass", ModBlocks.WINE_GLASS);

    // ---- 咖啡三件套（咖啡豆 --研磨--> 咖啡粉 --萃取+水--> 咖啡）----
    // 咖啡豆也是种子：右键草方块/泥土可以种出咖啡灌木
    public static final DeferredItem<ItemNameBlockItem> COFFEE_BEANS =
            ITEMS.register("coffee_beans", () -> new ItemNameBlockItem(ModBlocks.COFFEE_BUSH.get(),
                    new Item.Properties()));

    public static final DeferredItem<Item> GROUND_COFFEE =
            ITEMS.registerSimpleItem("ground_coffee", new Item.Properties());

    public static final DeferredItem<Item> COFFEE =
            ITEMS.registerSimpleItem("coffee", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationModifier(0.6F)
                            .alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0), 1.0F)
                            .build()));

    // ---- 拿铁（咖啡机：咖啡粉 + 水 + 牛奶槽里的牛奶桶）----
    public static final DeferredItem<Item> LATTE =
            ITEMS.registerSimpleItem("latte", new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(6)
                            .saturationModifier(0.6F)
                            .alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 900, 0), 1.0F)
                            .build()));




    // ==== 新物品从这里往下加，一行一个 ====
    // 普通物品：ITEMS.registerSimpleItem(id, 属性)。
    // 限制堆叠：在属性里调用 stacksTo(16)。
    // 食物：在属性里接 food(FoodProperties.Builder)，可设 nutrition 与 saturationModifier。
    // 完整写法都能在本文件上面已有的条目里找到。

    /** 在主类构造函数里调用一次，把物品注册器挂到 mod 事件总线上。 */
    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
