package com.kaze.lanmei.block;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public final class Service extends Block {
    private final String id;
    Service(String id) {
        super(Properties.of().strength(2f).noOcclusion().sound(SoundType.WOOD));
        this.id=id;
    }
    static void init(){
        for (String name:List.of("open_sign","register","sprinkler","market_stall")){
            var b=Orchard.BLOCKS.register(name,()->new Service(name));
            Orchard.ITEMS.registerSimpleBlockItem(b);
        }
        NeoForge.EVENT_BUS.addListener(Service::stop);
        NeoForge.EVENT_BUS.addListener(Service::logout);
        NeoForge.EVENT_BUS.addListener(Service::checkSeat);
    }
    private static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){
        var shift=shops.remove(e.getEntity().getUUID());
        if(shift!=null) shift.release();
    }
    private static void stop(ServerStoppedEvent event){shops.clear();}
    private static final Map<UUID,Shift> shops=new HashMap<>();
    private static final String[] DISHES={"blueberry_cookie","coffee","croissant","strawberry_cake","mocha","lemon_tea","berry_tart","matcha_latte","donut","hot_chocolate"};
    static int stars(Player p){return 1+Math.min(4,p.getPersistentData().getInt("cafeRating")/5);}
    private static void tell(Player p,String message){
        p.displayClientMessage(Component.literal(message),false);
    }
    private static void checkSeat(EntityTickEvent.Post e){
        if(e.getEntity() instanceof ArmorStand s && !s.level().isClientSide && s.getTags().contains("lanmei_guest") &&
                shops.values().stream().noneMatch(v->s.getUUID().equals(v.mount) || s.getUUID().equals(v.label))) s.discard();
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level l,BlockPos pos,Player p,BlockHitResult hit){
        if (!(l instanceof ServerLevel w)) return InteractionResult.SUCCESS;
        var tags=p.getPersistentData();
        if(id.equals("register")){
            int coins=tags.getInt("cafeBalance");
            if(!p.isShiftKeyDown() && coins>0) {
                int payout=Math.min(64,coins);
                tags.putInt("cafeBalance",coins-payout);
                Orchard.Station.give(p,Orchard.item("lanmei:cafe_token"),payout);
                w.playSound(null,pos,SoundEvents.EXPERIENCE_ORB_PICKUP,SoundSource.BLOCKS,1,1);
                tell(p,"已领取 "+payout+" 枚蓝莓金币");
            }
            tell(p,"★".repeat(stars(p))+" · 满意度 "+tags.getInt("cafeRating")+" · 已服务 "+tags.getInt("cafeMeals")+" 位 · 累计 "+tags.getInt("cafeSales")+" 金币 · 待领 "+tags.getInt("cafeBalance"));
        } else if(id.equals("market_stall")){
            String[] offers={"coffee_beans","vanilla","giant_blueberry","golden_mango","royal_parfait"};
            int rank=stars(p);
            String sale=offers[rank-1];
            var token=Orchard.item("lanmei:cafe_token");
            if(p.isShiftKeyDown() && p.getInventory().countItem(token)>=rank){
                int left=rank;
                for(int i=0;i<p.getInventory().getContainerSize() && left>0;i++){
                    if(p.getInventory().getItem(i).is(token)) left-=p.getInventory().removeItem(i,left).getCount();
                }
                Orchard.Station.give(p,Orchard.item("lanmei:"+sale),1);
            }else p.displayClientMessage(Component.literal("星级特供 · ").append(Orchard.item("lanmei:"+sale).getDescription()).append(" · "+rank+" 金币 · 潜行空手右击购买"),false);
        } else if(id.equals("sprinkler")) {
            tell(p,"洒水器 · 紧邻水源时每 5 秒浇灌周围 7×7 区域");
        } else {
            Shift old=shops.get(p.getUUID());
            if(old!=null){
                if(p.isShiftKeyDown()){tell(p,old.status());return InteractionResult.CONSUME;}
                old.release();shops.remove(p.getUUID());tell(p,"已打烊，收入可在收银机领取");
            }else if(shops.values().stream().anyMatch(s->s.level==w && s.sign.equals(pos))){
                tell(p,"这块营业牌正在使用");
            }else{
                shops.put(p.getUUID(),new Shift(w,pos.immutable()));
                w.scheduleTick(pos,this,10);
                tell(p,"开始营业 · 在椅子正前方的桌上放空餐盘，潜行右击查看进度");
            }
        }
        return InteractionResult.CONSUME;
    }
    @Override protected void onPlace(BlockState s,Level l,BlockPos pos,BlockState old,boolean moving){
        if("sprinkler".equals(id) && !l.isClientSide) l.scheduleTick(pos,this,100);
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos pos,BlockState next,boolean moving){
        if(!l.isClientSide && !next.is(this)) shops.values().removeIf(v->{
            if(v.level!=l || !pos.equals(v.sign)) return false;
            v.release();return true;
        });
        super.onRemove(s,l,pos,next,moving);
    }
    @Override protected void tick(BlockState s,ServerLevel w,BlockPos pos,RandomSource r){
        if(id.equals("sprinkler")){
            w.scheduleTick(pos,this,100);
            boolean water=false;
            for(Direction dir:Direction.values()){
                var fluid=w.getFluidState(pos.relative(dir));
                if(fluid.is(net.minecraft.tags.FluidTags.WATER) && fluid.isSource()) water=true;
            }
            if(!water)return;
            for(BlockPos target:BlockPos.betweenClosed(pos.offset(-3,-1,-3),pos.offset(3,0,3))){
                var crop=w.getBlockState(target);
                if(crop.is(Blocks.FARMLAND) && crop.getValue(FarmBlock.MOISTURE)<7)
                    w.setBlockAndUpdate(target,crop.setValue(FarmBlock.MOISTURE,7));
                else if((crop.getBlock() instanceof CropBlock || crop.getBlock() instanceof BerryBushBlock) && r.nextInt(4)==0)
                    crop.randomTick(w,target.immutable(),r);
            }
            w.sendParticles(ParticleTypes.SPLASH,pos.getX()+.5,pos.getY()+.8,pos.getZ()+.5,24,1.5,.3,1.5,.04);return;
        }
        for(var entry:List.copyOf(shops.entrySet())){
            var v=entry.getValue();
            if(v.level!=w || !v.sign.equals(pos))continue;
            var p=w.getPlayerByUUID(entry.getKey());
            if(p==null || !p.isAlive() || !p.blockPosition().closerThan(pos,36)){
                v.release();shops.remove(entry.getKey());return;
            }
            w.sendParticles(ParticleTypes.HAPPY_VILLAGER,pos.getX()+.5,pos.getY()+1.12,pos.getZ()+.5,1,.25,.02,.1,0);
            v.step(p);
            w.scheduleTick(pos,this,10);
        }
    }
    static final class Shift {
        final ServerLevel level;
        final BlockPos sign;
        BlockPos chair,plate;
        UUID visitor,mount,label;
        int waiting,cooldown;
        Item dish;
        Shift(ServerLevel l,BlockPos pos){level=l;sign=pos;}
        String status(){
            return visitor==null?"营业中 · 等待附近 24 格内的成年村民与空餐位":
                mount==null?"顾客正在前往座位":"顾客需要 "+dish.getDescription().getString()+" · 剩余 "+Math.max(0,120-waiting/2)+" 秒";
        }
        void release(){
            if(label!=null && level.getEntity(label) instanceof ArmorStand tag) tag.discard();
            label=null;
            if(mount!=null && level.getEntity(mount) instanceof ArmorStand seat)seat.discard();
            if(visitor!=null && level.getEntity(visitor) instanceof AbstractVillager v){
                v.getNavigation().stop();
                v.getPersistentData().putLong("lanmeiRest",level.getGameTime()+600);
            }
            visitor=null;mount=null;waiting=0;cooldown=10;
        }
        boolean findSeat(){
            for(BlockPos pos:BlockPos.betweenClosed(sign.offset(-7,-2,-7),sign.offset(7,2,7))){
                var state=level.getBlockState(pos);
                if(!(state.getBlock() instanceof Town.Seat) || !level.isEmptyBlock(pos.above()))continue;
                BlockPos table=pos.relative(state.getValue(HorizontalDirectionalBlock.FACING)).above();
                if(!(level.getBlockState(table).getBlock() instanceof Town.Plate) ||
                    !(level.getBlockEntity(table) instanceof Cabinet.Shelf shelf) || !shelf.contents.isEmpty())continue;
                if(!level.getEntitiesOfClass(ArmorStand.class,new AABB(pos),a->a.getTags().contains("lanmei_seat")).isEmpty())continue;
                if(shops.values().stream().anyMatch(s->s!=this && s.level==level && table.equals(s.plate) && s.visitor!=null))continue;
                chair=pos.immutable();plate=table.immutable();return true;
            }
            return false;
        }
        void step(Player owner){
            if(cooldown-->0)return;
            if(visitor==null){
                cooldown=8;
                if(!findSeat())return;
                for(var v:level.getEntitiesOfClass(AbstractVillager.class,new AABB(sign).inflate(24))){
                    if(v.isBaby() || v.isTrading() || v.isSleeping() || !v.isAlive() || v.isPassenger() || v.isLeashed() ||
                       (v instanceof WanderingTrader && stars(owner)<3) ||
                       v.getPersistentData().getLong("lanmeiRest")>level.getGameTime() ||
                       shops.values().stream().anyMatch(s->v.getUUID().equals(s.visitor)))continue;
                    visitor=v.getUUID();cooldown=0;break;
                }
                return;
            }
            if(!(level.getEntity(visitor) instanceof AbstractVillager v) || !v.isAlive() || v.isTrading() ||
                    !(level.getBlockState(chair).getBlock() instanceof Town.Seat) ||
                    !(level.getBlockState(plate).getBlock() instanceof Town.Plate) ||
                    !(level.getBlockEntity(plate) instanceof Cabinet.Shelf shelf)){release();return;}
            waiting++;
            if(mount==null){
                if(waiting>48 || v.isPassenger() || v.isSleeping()){release();return;}
                if(v.distanceToSqr(Vec3.atBottomCenterOf(chair))>4){
                    v.getNavigation().moveTo(chair.getX()+.5,chair.getY()+.5,chair.getZ()+.5,1.05);return;
                }
                if(!level.getEntitiesOfClass(ArmorStand.class,new AABB(chair),a->a.getTags().contains("lanmei_seat")).isEmpty()){release();return;}
                v.getNavigation().stop();
                ArmorStand seat=Town.mount(level,chair,v);
                if(seat==null){release();return;}
                mount=seat.getUUID();seat.addTag("lanmei_guest");
                dish=Orchard.item("lanmei:"+DISHES[level.random.nextInt(stars(owner)*2)]);
                waiting=0;
                ArmorStand tag=new ArmorStand(level,v.getX(),v.getY()+2.1,v.getZ());
                var tagData=tag.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                tagData.putBoolean("Marker",true);
                tagData.putBoolean("Invisible",true);
                tag.load(tagData);
                tag.setNoGravity(true);
                tag.setInvulnerable(true);
                tag.setCustomName(dish.getDescription());
                tag.setCustomNameVisible(true);
                tag.addTag("lanmei_guest");
                if(level.addFreshEntity(tag))label=tag.getUUID();
                owner.displayClientMessage(Component.literal("新订单 · ").append(dish.getDescription()),false);
                return;
            }
            if(v.getVehicle()==null || !mount.equals(v.getVehicle().getUUID())){release();return;}
            var tags=owner.getPersistentData();
            if(waiting>=240){
                tags.putInt("cafeRating",Math.max(0,tags.getInt("cafeRating")-1));
                tell(owner,"顾客等候超时 · 满意度 −1");release();return;
            }
            if(waiting%2==0)level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM,new ItemStack(dish)),
                    v.getX(),v.getY()+2.3,v.getZ(),3,.04,.02,.04,.01);
            if(shelf.contents.getItem(0).is(dish)){
                shelf.contents.removeItem(0,1);
                int earned=1+stars(owner)+(v instanceof WanderingTrader?3:0)+(waiting<=60?1:0);
                for(String k:List.of("cafeBalance","cafeSales"))tags.putInt(k,tags.getInt(k)+earned);
                tags.putInt("cafeMeals",tags.getInt("cafeMeals")+1);
                tags.putInt("cafeRating",tags.getInt("cafeRating")+1);
                level.sendParticles(ParticleTypes.HEART,v.getX(),v.getY()+2,v.getZ(),4,.2,.2,.2,.01);
                level.playSound(null,plate,SoundEvents.VILLAGER_YES,SoundSource.NEUTRAL,1,1);
                Rewards.check(owner);
                tell(owner,"用餐完成 · +"+earned+" 蓝莓金币 · "+"★".repeat(stars(owner)));
                if(stars(owner)==5 && !tags.getBoolean("cafeMaster")){
                    tags.putBoolean("cafeMaster",true);Orchard.Station.give(owner,Orchard.item("lanmei:master_plaque"),1);
                }
                release();
            }
        }
    }
}
