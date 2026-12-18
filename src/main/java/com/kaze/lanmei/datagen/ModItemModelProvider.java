package com.kaze.lanmei.datagen;

import com.kaze.lanmei.lanmei;
import com.kaze.lanmei.registry.ModItems;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemNameBlockItem;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 普通物品的模型。basicItem 会生成：
 * assets/lanmei/models/item/<id>.json -> {"parent":"item/generated","textures":{"layer0":"lanmei:item/<id>"}}
 * <p>这里自动遍历 ModItems 里的所有物品，所以加新物品不用改这个文件；
 * 只要放好 textures/item/<id>.png 即可。方块物品的模型由 ModBlockStateProvider 生成，这里排除掉。
 */
public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, lanmei.MODID, helper);
    }

    @Override
    protected void registerModels() {
        ModItems.ITEMS.getEntries().forEach(holder -> {
            // 普通物品和 ItemNameBlockItem（如可种植的蓝莓）生成普通物品模型；
            // 方块物品的模型由 ModBlockStateProvider 的 simpleBlockWithItem 生成
            if (!(holder.get() instanceof BlockItem) || holder.get() instanceof ItemNameBlockItem) {
                basicItem(holder.get());
            }
        });
    }
}
