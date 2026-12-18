package com.kaze.lanmei.block;

import com.kaze.lanmei.registry.ModBlockEntities;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class Cabinet extends Block implements EntityBlock {
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty DOOR =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("door",0,3);
    public Cabinet() { super(Properties.of().strength(2).noOcclusion()); registerDefaultState(defaultBlockState().setValue(DOOR,0)); }
    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> b){b.add(DOOR);}
    @Override protected void tick(BlockState state,net.minecraft.server.level.ServerLevel world,BlockPos pos,net.minecraft.util.RandomSource r){
        if(this!=Orchard.FRIDGE.get() || !(world.getBlockEntity(pos) instanceof Shelf shelf)) return;
        int current=state.getValue(DOOR);
        int target=shelf.viewers>0 ? 3 : 0;
        if(current==target)return;
        world.setBlock(pos,state.setValue(DOOR,current+Integer.signum(target-current)),2);
        world.scheduleTick(pos,this,2);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Shelf(pos,state);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (!world.isClientSide && world.getBlockEntity(pos) instanceof Shelf shelf) {
            player.openMenu(new SimpleMenuProvider((id,inv,p) -> ChestMenu.threeRows(id, inv, shelf.contents),getName()));
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    @Override protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock()) && world.getBlockEntity(pos) instanceof Shelf shelf) {
            if (!world.isClientSide) Containers.dropContents(world,pos,shelf.contents);
        }
        super.onRemove(state,world,pos,next,moving);
    }

    public static class Shelf extends BlockEntity {
        private int viewers;
        private void door(int delta){
            if(level==null || level.isClientSide || !getBlockState().is(Orchard.FRIDGE.get()))return;
            viewers=Math.max(0,viewers+delta);
            level.scheduleTick(worldPosition,getBlockState().getBlock(),1);
            if ((viewers==1 && delta>0) || viewers==0)
                level.playSound(null,worldPosition,delta>0?net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN:net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE,net.minecraft.sounds.SoundSource.BLOCKS,.25f,1.4f);
        }
        @Override public void onLoad(){
            super.onLoad();
            if(level!=null && !level.isClientSide && getBlockState().is(Orchard.FRIDGE.get()) && getBlockState().getValue(DOOR)>0)
                level.scheduleTick(worldPosition,getBlockState().getBlock(),1);
        }
        public final SimpleContainer contents = new SimpleContainer(27) {
            @Override public void startOpen(Player p){door(1);}
            @Override public void stopOpen(Player p){door(-1);}
            @Override public boolean stillValid(Player p) {
                return level != null && level.getBlockEntity(worldPosition)==Shelf.this && p.canInteractWithBlock(worldPosition,4);
            }
        };

        public Shelf(BlockPos pos, BlockState state) {
            super(Orchard.SHELF.get(),pos,state);
            contents.addListener(c -> {
                if (level!=null && !level.isClientSide) {
                    setChanged();
                    if (!getBlockState().is(Orchard.FRIDGE.get()))
                        level.sendBlockUpdated(pos,state,state,2);
                }
            });
        }

        @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
            super.saveAdditional(tag,provider);
            ContainerHelper.saveAllItems(tag,contents.getItems(),provider);
        }

        @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
            super.loadAdditional(tag,provider);
            contents.getItems().clear();
            ContainerHelper.loadAllItems(tag,contents.getItems(),provider);
        }

        @Override public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
            return !getBlockState().is(Orchard.FRIDGE.get()) ? saveWithoutMetadata(provider) : new CompoundTag();
        }
        @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }
    }
}