package com.kaze.lanmei.block;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

final class FruitTree extends BushBlock implements BonemealableBlock {
    final String fruit;
    static Block create(String name) {
        String fruit=name.split("_")[0];
        return name.endsWith("sapling") ? new FruitTree(fruit) : new Canopy(fruit);
    }
    FruitTree(String fruit) {
        super(Properties.ofFullCopy(Blocks.OAK_SAPLING));
        this.fruit=fruit;
    }
    @Override protected com.mojang.serialization.MapCodec<FruitTree> codec() {return simpleCodec(p->new FruitTree(fruit));}
    @Override public boolean isValidBonemealTarget(LevelReader l,BlockPos pos,BlockState s){return true;}
    @Override public boolean isBonemealSuccess(Level l,RandomSource r,BlockPos pos,BlockState s){return true;}
    @Override protected void randomTick(BlockState s,ServerLevel l,BlockPos pos,RandomSource r){
        if (l.getMaxLocalRawBrightness(pos.above())>=9 && r.nextInt(7)==0) performBonemeal(l,r,pos,s);
    }
    @Override public void performBonemeal(ServerLevel l,RandomSource r,BlockPos pos,BlockState s) {
        if(l.isOutsideBuildHeight(pos.above(5))) return;
        for(BlockPos p:BlockPos.betweenClosed(pos.offset(-2,0,-2),pos.offset(2,5,2))) {
            int dy=p.getY()-pos.getY();
            if(dy<2 && (p.getX()!=pos.getX() || p.getZ()!=pos.getZ())) continue;
            if(!p.equals(pos) && !l.isEmptyBlock(p)) return;
        }
        for(int y=0;y<5;y++) l.setBlockAndUpdate(pos.above(y),Blocks.OAK_LOG.defaultBlockState());
        for(int y=2;y<=5;y++) for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++){
            int d=Math.abs(x)+Math.abs(z);
            if(d>(y==5?1:y==4?2:3) || (d==0 && y<5)) continue;
            l.setBlockAndUpdate(pos.offset(x,y,z),Town.block(fruit+"_leaves").defaultBlockState()
                .setValue(LeavesBlock.DISTANCE,Math.max(1,d))
                .setValue(BlockStateProperties.BERRIES,r.nextInt(4)==0));
        }
    }
    static final class Canopy extends LeavesBlock {
        final String fruit;
        Canopy(String fruit){
            super(Properties.ofFullCopy(Blocks.OAK_LEAVES));
            this.fruit=fruit;
            registerDefaultState(defaultBlockState().setValue(BlockStateProperties.BERRIES,false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            super.createBlockStateDefinition(b);
            b.add(BlockStateProperties.BERRIES);
        }
        @Override public boolean isRandomlyTicking(BlockState s){return true;}
        @Override protected void randomTick(BlockState s,ServerLevel l,BlockPos pos,RandomSource r){
            if(decaying(s)) super.randomTick(s,l,pos,r);
            else if(!s.getValue(PERSISTENT) && !s.getValue(BlockStateProperties.BERRIES) && r.nextInt(12)==0 &&
                    l.getMaxLocalRawBrightness(pos)>=8) l.setBlockAndUpdate(pos,s.setValue(BlockStateProperties.BERRIES,true));
        }
        @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult h){
            if(!s.getValue(BlockStateProperties.BERRIES)) return InteractionResult.PASS;
            if(!l.isClientSide){
                l.setBlockAndUpdate(pos,s.setValue(BlockStateProperties.BERRIES,false));
                popResource(l,pos,new ItemStack(Orchard.item("lanmei:"+fruit)));
                if(l.random.nextInt(8)==0) popResource(l,pos,new ItemStack(Orchard.item("lanmei:select_fruit")));
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
    }
}
