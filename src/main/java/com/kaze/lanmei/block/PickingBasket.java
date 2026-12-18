package com.kaze.lanmei.block;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
public final class PickingBasket extends Item {
    PickingBasket(){super(new Properties().stacksTo(1));}
    @Override public InteractionResult useOn(UseOnContext c){
        var w=c.getLevel();var p=c.getPlayer();
        if(p==null || !p.mayBuild())return InteractionResult.PASS;
        if(w.isClientSide)return InteractionResult.SUCCESS;
        var center=c.getClickedPos();
        for(BlockPos pos:BlockPos.betweenClosed(center.offset(-2,-1,-2),center.offset(2,2,2))){
            if(!w.mayInteract(p,pos) || !p.canInteractWithBlock(pos,1))continue;
            var state=w.getBlockState(pos);
            if(state.getBlock() instanceof BerryBushBlock bush && state.getValue(SweetBerryBushBlock.AGE)==3)
                bush.useWithoutItem(state,w,pos.immutable(),p,null);
            if(state.getBlock() instanceof FruitTree.Canopy leaves && state.getValue(BlockStateProperties.BERRIES))
                leaves.useWithoutItem(state,w,pos.immutable(),p,null);
        }
        return InteractionResult.CONSUME;
    }
}