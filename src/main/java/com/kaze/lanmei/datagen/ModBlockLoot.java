package com.kaze.lanmei.datagen;

import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.registry.ModBlocks;
import com.kaze.lanmei.registry.ModItems;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/**
 * 方块破坏后掉什么。
 * 蓝莓灌木和原版甜浆果灌木一致：age 2 掉 1-2 个蓝莓，age 3 掉 2-3 个，受时运加成。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class ModBlockLoot extends BlockLootSubProvider {

    public ModBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.LANMEI_BLOCK.get());
        dropSelf(ModBlocks.SMALL_BARREL.get());
        dropSelf(ModBlocks.COFFEE_MACHINE.get());
        dropSelf(ModBlocks.OVEN.get());
        dropSelf(ModBlocks.COFFEE_CUP.get());
        dropSelf(ModBlocks.WINE_GLASS.get());
        // 蛋糕和原版一样：破坏后什么都不掉
        add(ModBlocks.BLUEBERRY_CAKE.get(), noDrop());
        add(ModBlocks.BLUEBERRY_BUSH.get(), block -> this.createBushDrops(block, ModItems.LANMEI_ITEM.get()));
        add(ModBlocks.COFFEE_BUSH.get(), block -> this.createBushDrops(block, ModItems.COFFEE_BEANS.get()));
    }

    /** 浆果灌木：age 2 掉 1-2 个，age 3 掉 2-3 个，受时运加成。 */
    private LootTable.Builder createBushDrops(Block block, Item berry) {
        var enchantments = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.applyExplosionDecay(block, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(SweetBerryBushBlock.AGE, 3)))
                        .add(LootItem.lootTableItem(berry))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 3.0F)))
                        .apply(ApplyBonusCount.addUniformBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE))))
                .withPool(LootPool.lootPool()
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(SweetBerryBushBlock.AGE, 2)))
                        .add(LootItem.lootTableItem(berry))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(ApplyBonusCount.addUniformBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    /** 必须列出本模组所有方块，否则校验会报“缺少战利品表”。加新方块后记得回来补。 */
    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(h -> (Block) h.get()).toList();
    }
}
