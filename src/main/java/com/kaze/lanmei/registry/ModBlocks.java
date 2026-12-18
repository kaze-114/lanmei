package com.kaze.lanmei.registry;

import com.kaze.lanmei.block.BlueberryBushBlock;
import com.kaze.lanmei.block.BlueberryCakeBlock;
import com.kaze.lanmei.block.CoffeeBushBlock;
import com.kaze.lanmei.block.CoffeeMachineBlock;
import com.kaze.lanmei.block.DrinkCupBlock;
import com.kaze.lanmei.block.OvenBlock;
import com.kaze.lanmei.block.SmallBarrelBlock;
import com.kaze.lanmei.lanmei;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 所有方块的注册入口。 */
public final class ModBlocks {
    private ModBlocks() {
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(lanmei.MODID);

    // ---- 蓝莓方块 ----
    public static final DeferredBlock<Block> LANMEI_BLOCK = BLOCKS.registerSimpleBlock("lanmei_block",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(3.0f, 6.0f));

    // ---- 蓝莓灌木（属性照抄原版甜浆果灌木）----
    public static final DeferredBlock<BlueberryBushBlock> BLUEBERRY_BUSH = BLOCKS.register("blueberry_bush",
            () -> new BlueberryBushBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .randomTicks()
                    .noCollission()
                    .sound(SoundType.SWEET_BERRY_BUSH)
                    .pushReaction(PushReaction.DESTROY)));

    // ---- 烤箱（第三台机器：批量烘焙）----
    public static final DeferredBlock<OvenBlock> OVEN = BLOCKS.register("oven",
            () -> new OvenBlock(BlockBehaviour.Properties.of().lightLevel(s->s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)?12:0)
                    .mapColor(MapColor.STONE)
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.STONE)));

    // ---- 桌面摆件：咖啡杯 / 酒杯 ----
    public static final DeferredBlock<Block> COFFEE_CUP = BLOCKS.register("coffee_cup",
            () -> new DrinkCupBlock(BlockBehaviour.Properties.of()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.GLASS)
                    .pushReaction(PushReaction.DESTROY),
                    Block.box(5, 0, 5, 11, 6, 11)));

    public static final DeferredBlock<Block> WINE_GLASS = BLOCKS.register("wine_glass",
            () -> new DrinkCupBlock(BlockBehaviour.Properties.of()
                    .instabreak()
                    .noOcclusion()
                    .sound(SoundType.GLASS)
                    .pushReaction(PushReaction.DESTROY),
                    Shapes.or(Block.box(7, 0, 7, 9, 4, 9), Block.box(5, 4, 5, 11, 9, 11))));

    // ---- 咖啡灌木（属性照抄浆果灌木，可种在草方块/泥土上）----
    public static final DeferredBlock<CoffeeBushBlock> COFFEE_BUSH = BLOCKS.register("coffee_bush",
            () -> new CoffeeBushBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .randomTicks()
                    .noCollission()
                    .sound(SoundType.SWEET_BERRY_BUSH)
                    .pushReaction(PushReaction.DESTROY)));

    // ---- 蓝莓蛋糕（可放置，和原版蛋糕一样切 7 份）----
    public static final DeferredBlock<BlueberryCakeBlock> BLUEBERRY_CAKE = BLOCKS.register("blueberry_cake",
            () -> new BlueberryCakeBlock(BlockBehaviour.Properties.of()
                    .forceSolidOn()
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .pushReaction(PushReaction.DESTROY)));

    // ---- 小桶（机器方块）----
    // 木桶属性：斧头加速、木质音效
    public static final DeferredBlock<SmallBarrelBlock> SMALL_BARREL = BLOCKS.register("small_barrel",
            () -> new SmallBarrelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)));

    // ---- 咖啡机 ----
    // 金属质感、挖掘比木桶稍硬
    public static final DeferredBlock<CoffeeMachineBlock> COFFEE_MACHINE = BLOCKS.register("coffee_machine",
            () -> new CoffeeMachineBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.METAL)));

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}
