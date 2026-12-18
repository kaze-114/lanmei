package com.kaze.lanmei.block;

import com.kaze.lanmei.mixin.PoolAccess;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.pools.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public final class Town {
    static void init() {
        for (String name : new String[]{"chair","sofa","plate","lemon_sapling","hazelnut_sapling","lemon_leaves","hazelnut_leaves"}) {
            var block = Orchard.BLOCKS.register(name, () -> switch(name) {
                case "plate" -> new Plate();
                case "chair","sofa" -> new Seat(name.equals("sofa"));
                default -> FruitTree.create(name);
            });
            Orchard.ITEMS.registerSimpleBlockItem(block);
        }
        Orchard.ITEMS.register("cookbook", () -> new Item(new Item.Properties().stacksTo(1)) {
            @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand) {
                if (level.isClientSide) com.kaze.lanmei.client.RecipeBook.open();
                return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand),level.isClientSide);
            }
        });
        NeoForge.EVENT_BUS.addListener(Town::villages);
        NeoForge.EVENT_BUS.addListener(Town::cleanup);
    }

    public static Block block(String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse("lanmei:"+name));
    }
    private static void villages(ServerAboutToStartEvent event) {
        var pools=event.getServer().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        for (String biome : new String[]{"plains","taiga","savanna"}) {
            var pool=pools.get(ResourceLocation.withDefaultNamespace("village/"+biome+"/houses"));
            if (pool==null) continue;
            var templates=((PoolAccess)pool).lanmeiTemplates();
            for (String shop : new String[]{"cafe","bakery"}) {
                var house=StructurePoolElement.legacy("lanmei:village/"+shop).apply(StructureTemplatePool.Projection.RIGID);
                for (int i=0;i<4;i++) templates.add(house);
            }
        }
    }
    static final class Plate extends Cabinet {
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos pos,CollisionContext c) {
            return Block.box(2,0,2,14,2,14);
        }
        @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos pos,Player p,InteractionHand hand,BlockHitResult hit) {
            if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (l.getBlockEntity(pos) instanceof Shelf shelf && shelf.contents.isEmpty() &&
                    stack.has(net.minecraft.core.component.DataComponents.FOOD)) {
                if (!l.isClientSide) {
                    shelf.contents.setItem(0,stack.copyWithCount(1));
                    stack.consume(1,p);
                }
                if(!l.isClientSide) l.playSound(null,pos,net.minecraft.sounds.SoundEvents.GLASS_PLACE,net.minecraft.sounds.SoundSource.BLOCKS,.35f,1.6f);
                return ItemInteractionResult.sidedSuccess(l.isClientSide);
            }
            return ItemInteractionResult.FAIL;
        }
        @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult hit) {
            if (!l.isClientSide && l.getBlockEntity(pos) instanceof Shelf shelf) {
                var food=shelf.contents.removeItem(0,1);
                if (!food.isEmpty() && !p.addItem(food)) p.drop(food,false);
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
    }

    static class Seat extends net.minecraft.world.level.block.HorizontalDirectionalBlock {
        final boolean sofa;
        Seat(boolean sofa) {
            super(Properties.of().strength(1.5f).noOcclusion().dynamicShape().sound(SoundType.WOOD));
            this.sofa=sofa;
        }
        @Override protected com.mojang.serialization.MapCodec<Seat> codec() {
            return simpleCodec(props -> new Seat(sofa));
        }
        @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> b) {b.add(FACING);}
        @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) {
            return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());
        }
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos pos,CollisionContext c) {
            return Shapes.or(Block.box(0,0,0,16,8,16),switch(s.getValue(FACING)){
                case NORTH -> Block.box(0,8,13,16,16,16);
                case SOUTH -> Block.box(0,8,0,16,16,3);
                case WEST -> Block.box(13,8,0,16,16,16);
                default -> Block.box(0,8,0,3,16,16);
            });
        }
        @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult hit) {
            if (p.isPassenger() || !l.getBlockState(pos.above()).isAir()) return InteractionResult.PASS;
            if (!l.isClientSide && l.getEntitiesOfClass(ArmorStand.class,new AABB(pos).inflate(.4),
                    e->e.getTags().contains("lanmei_seat")).isEmpty()) {
                mount(l,pos,p);
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
    }
    static ArmorStand mount(Level l,BlockPos pos,net.minecraft.world.entity.LivingEntity p){
                ArmorStand seat=new ArmorStand(l,pos.getX()+.5,pos.getY()+.12,pos.getZ()+.5);
                var nbt=seat.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                nbt.putBoolean("Small",true);
                nbt.putBoolean("Invisible",true);
                nbt.putInt("DisabledSlots",0xffffff);
                seat.load(nbt);
                seat.setNoGravity(true);
                seat.setInvulnerable(true);
                seat.setSilent(true);
                seat.addTag("lanmei_seat");
        if (!l.addFreshEntity(seat)) return null;
        if (!p.startRiding(seat,true)) {seat.discard();return null;}
        return seat;
    }
    private static void cleanup(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof ArmorStand seat && !seat.level().isClientSide &&
                seat.getTags().contains("lanmei_seat") && (!seat.isVehicle() ||
                !(seat.level().getBlockState(seat.blockPosition()).getBlock() instanceof Seat))) seat.discard();
    }
}
