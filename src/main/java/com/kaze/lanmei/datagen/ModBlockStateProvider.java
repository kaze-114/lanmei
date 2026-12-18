package com.kaze.lanmei.datagen;

import com.kaze.lanmei.registry.ModBlocks;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 方块的方块状态 + 方块模型 + 方块物品模型。
 * 蓝莓灌木按 age 0-3 生成四套 cross 模型（和原版甜浆果灌木一样）。
 */
public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, com.kaze.lanmei.lanmei.MODID, helper);
    }

    @Override
    protected void registerStatesAndModels() {
        // 蓝莓方块：六面用同一组顶/侧/底贴图
        ModelFile lanmeiBlock = models().cube("lanmei_block",
                modLoc("block/lanmei_block_bottom"),
                modLoc("block/lanmei_block_top"),
                modLoc("block/lanmei_block_side"),
                modLoc("block/lanmei_block_side"),
                modLoc("block/lanmei_block_side"),
                modLoc("block/lanmei_block_side"));
        simpleBlockWithItem(ModBlocks.LANMEI_BLOCK.get(), lanmeiBlock);
        ageBasedCross(ModBlocks.BLUEBERRY_BUSH.get(), "blueberry_bush");
        ageBasedCross(ModBlocks.COFFEE_BUSH.get(), "coffee_bush");
        smallBarrel();
        coffeeMachine();
        oven();
    }

    /** 烤箱：按朝向旋转。 */
    private void oven() {
        ModelFile model = models().orientable("oven",
                modLoc("block/oven_side"), modLoc("block/oven_front"), modLoc("block/oven_top"));
        horizontalBlock(ModBlocks.OVEN.get(), model);
        simpleBlockItem(ModBlocks.OVEN.get(), model);
    }

    /** 小桶：按朝向旋转。 */
    private void smallBarrel() {
        ModelFile model = models().orientable("small_barrel",
                modLoc("block/small_barrel_side"), modLoc("block/small_barrel_front"),
                modLoc("block/small_barrel_top"));
        horizontalBlock(ModBlocks.SMALL_BARREL.get(), model);
        simpleBlockItem(ModBlocks.SMALL_BARREL.get(), model);
    }

    /** 咖啡机：正面贴图随朝向旋转。 */
    private void coffeeMachine() {
        ModelFile model = models().orientable("coffee_machine",
                modLoc("block/coffee_machine_side"), modLoc("block/coffee_machine_front"),
                modLoc("block/coffee_machine_top"));
        horizontalBlock(ModBlocks.COFFEE_MACHINE.get(), model);
        simpleBlockItem(ModBlocks.COFFEE_MACHINE.get(), model);
    }

    private void ageBasedCross(Block block, String texturePrefix) {
        var variants = getVariantBuilder(block);
        for (int age = 0; age <= SweetBerryBushBlock.MAX_AGE; age++) {
            String modelName = texturePrefix + "_stage" + age;
            variants.partialState()
                    .with(SweetBerryBushBlock.AGE, age)
                    .modelForState()
                    .modelFile(models().cross(modelName, modLoc("block/" + modelName)).renderType("cutout"))
                    .addModel();
        }
    }
}
