package com.kaze.lanmei.block;



import com.kaze.lanmei.registry.ModItems;

import net.minecraft.core.BlockPos;

import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.network.chat.Component;

import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.*;

import net.minecraft.world.effect.*;

import net.minecraft.world.entity.player.Player;

import net.minecraft.world.food.FoodProperties;

import net.minecraft.world.item.*;

import net.minecraft.world.level.Level;

import net.minecraft.world.level.block.*;

import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.world.phys.BlockHitResult;

import net.neoforged.bus.api.IEventBus;

import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.*;



public final class Orchard {

    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("lanmei");

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("lanmei");



    public static final net.neoforged.neoforge.registries.DeferredBlock<Cabinet> DISPLAY = BLOCKS.register("display_case", Cabinet::new);

    public static final net.neoforged.neoforge.registries.DeferredBlock<Cabinet> FRIDGE = BLOCKS.register("fridge", Cabinet::new);

    public static final java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<Cabinet.Shelf>> SHELF =

        com.kaze.lanmei.registry.ModBlockEntities.BLOCK_ENTITY_TYPES.register("shelf", () ->

            net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(Cabinet.Shelf::new, DISPLAY.get(), FRIDGE.get(), Town.block("plate")).build(null));



    private static final DeferredRegister<net.minecraft.world.entity.ai.village.poi.PoiType> POINTS =

        DeferredRegister.create(net.minecraft.core.registries.Registries.POINT_OF_INTEREST_TYPE,"lanmei");

    private static final DeferredRegister<net.minecraft.world.entity.npc.VillagerProfession> JOBS =

        DeferredRegister.create(net.minecraft.core.registries.Registries.VILLAGER_PROFESSION,"lanmei");

    private static final java.util.function.Supplier<net.minecraft.world.entity.ai.village.poi.PoiType> CAFE =

        POINTS.register("coffee_bar", () -> new net.minecraft.world.entity.ai.village.poi.PoiType(

            Set.copyOf(com.kaze.lanmei.registry.ModBlocks.COFFEE_MACHINE.get().getStateDefinition().getPossibleStates()),1,1));

    private static final java.util.function.Supplier<net.minecraft.world.entity.npc.VillagerProfession> BARISTA =

        JOBS.register("barista", () -> new net.minecraft.world.entity.npc.VillagerProfession("lanmei:barista",

            h -> h.value()==CAFE.get(), h -> h.value()==CAFE.get(),

            com.google.common.collect.ImmutableSet.of(),com.google.common.collect.ImmutableSet.of(),

            net.minecraft.sounds.SoundEvents.VILLAGER_WORK_FARMER));



    private static void copyProgress(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone event) {
        var old = event.getOriginal().getPersistentData();
        var current = event.getEntity().getPersistentData();
        for (String key : List.of("lanmeiRep","lanmeiDay","lanmeiDay1","lanmeiDay2","cafeRating","cafeBalance","cafeMeals","cafeSales","cafeMaster","cafeBerries")) {
            if (old.contains(key)) current.put(key,old.get(key).copy());
        }
    }

    private static void trades(net.neoforged.neoforge.event.village.VillagerTradesEvent event) {

        if (event.getType()!=BARISTA.get()) return;

        String[] buys = {"lanmei","coffee_beans","strawberry","raspberry","hazelnut"};

        String[] sells = {"mint","tea","vanilla","cappuccino","cafe_lamp"};

        for (int i=0;i<5;i++) {

            int tier=i+1;

            Item in=item("lanmei:"+buys[i]), out=item("lanmei:"+sells[i]);

            event.getTrades().get(tier).add((v,r) -> new net.minecraft.world.item.trading.MerchantOffer(

                new net.minecraft.world.item.trading.ItemCost(in,12),new ItemStack(Items.EMERALD),12,5*tier,.05f));

            event.getTrades().get(tier).add((v,r) -> new net.minecraft.world.item.trading.MerchantOffer(

                new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,tier),new ItemStack(out),8,5*tier,.05f));

        }

    }



    static Item item(String id) {

        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));

    }



    private static void plant(String id) {

        var bush = BLOCKS.register(id + "_bush", () -> new BerryBushBlock(

                Block.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)) {

            @Override protected Item berry() { return item("lanmei:" + id); }

        });

        ITEMS.register(id, () -> new ItemNameBlockItem(bush.get(), new Item.Properties()

                .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.25f).build())));

    }



    static void food(String id, int hunger, String bonus) {

        ITEMS.register(id, () -> {

            var props = new Item.Properties();

            if (hunger > 0) {

                var builder = new FoodProperties.Builder().nutrition(hunger).saturationModifier(0.55f);

                if (!bonus.isEmpty()) {

                    var effect = switch (bonus) {

                        case "haste" -> MobEffects.DIG_SPEED;

                        case "speed" -> MobEffects.MOVEMENT_SPEED;

                        case "shield" -> MobEffects.ABSORPTION;

                        case "warm" -> MobEffects.DAMAGE_RESISTANCE;

                        default -> MobEffects.REGENERATION;

                    };

                    builder.alwaysEdible().effect(() -> new MobEffectInstance(effect,

                            bonus.equals("heal") ? 100 : 600), 1f);

                }

                props.food(builder.build());

            }

            return new Item(props);

        });

    }



    static void station(String id, String conversions) {

        var block = BLOCKS.register(id, () -> new Station(id, conversions));

        ITEMS.registerSimpleBlockItem(block);

    }



    public static void register(IEventBus bus) {

        Town.init();
        Rewards.init(bus);
        Service.init();
        Festival.register();
        ITEMS.registerSimpleBlockItem(DISPLAY);

        ITEMS.registerSimpleBlockItem(FRIDGE);

        plant("strawberry");

        plant("raspberry");

        plant("blackberry");

        plant("cranberry");

        plant("mint");

        plant("vanilla");

        plant("lemon");

        plant("hazelnut");

        plant("tea");

        food("flour", 0, "");

        food("dough", 0, "");

        food("cream", 0, "");

        food("butter", 0, "");

        food("chocolate", 3, "");

        food("caramel", 3, "");

        food("honey_syrup", 3, "");

        food("yogurt", 3, "");

        food("condensed_milk", 3, "");

        food("vanilla_extract", 3, "");

        food("green_tea", 3, "");

        food("black_tea", 3, "");

        food("matcha", 0, "");

        food("dried_tea", 0, "");

        food("dried_berries", 3, "");

        food("light_roast", 0, "");

        food("medium_roast", 0, "");

        food("dark_roast", 0, "");

        food("light_grounds", 0, "");

        food("medium_grounds", 0, "");

        food("dark_grounds", 0, "");

        food("espresso", 3, "haste");

        food("americano", 3, "");

        food("strong_coffee", 3, "haste");

        food("cappuccino", 3, "");

        food("mocha", 3, "");

        food("caramel_macchiato", 3, "");

        food("hazelnut_latte", 3, "");

        food("iced_americano", 3, "speed");

        food("coconut", 0, "");

        food("coconut_latte", 3, "");

        food("affogato", 3, "");

        food("matcha_latte", 3, "");

        food("bubble_tea", 3, "");

        food("lemon_tea", 3, "");

        food("berry_tea", 3, "");

        food("mint_tea", 3, "heal");

        food("honey_tea", 3, "");

        food("hot_chocolate", 3, "warm");

        food("blueberry_yogurt", 3, "heal");

        food("blueberry_macaron", 7, "");

        food("strawberry_cake", 7, "");

        food("lava_cake", 7, "");

        food("berry_tart", 7, "");

        food("berry_pie", 7, "shield");

        food("matcha_roll", 7, "");

        food("croissant", 7, "");

        food("donut", 7, "");

        food("puff", 7, "");

        food("pudding", 7, "");

        food("blueberry_bagel", 7, "");

        food("vanilla_ice_cream", 3, "");

        food("yeast", 0, "");

        food("sweet_bread", 7, "");

        food("strawberry_jam", 3, "");

        food("strawberry_juice", 3, "");

        food("strawberry_shake", 3, "");

        food("strawberry_ice_cream", 3, "");

        food("strawberry_cookie", 7, "");

        food("strawberry_pie", 7, "");

        food("strawberry_yogurt", 3, "");

        food("raspberry_jam", 3, "");

        food("raspberry_juice", 3, "");

        food("raspberry_shake", 3, "");

        food("raspberry_ice_cream", 3, "");

        food("raspberry_cookie", 7, "");

        food("raspberry_pie", 7, "");

        food("raspberry_yogurt", 3, "");

        food("blackberry_jam", 3, "");

        food("blackberry_juice", 3, "");

        food("blackberry_shake", 3, "");

        food("blackberry_ice_cream", 3, "");

        food("blackberry_cookie", 7, "");

        food("blackberry_pie", 7, "");

        food("blackberry_yogurt", 3, "");

        food("cranberry_jam", 3, "");

        food("cranberry_juice", 3, "");

        food("cranberry_shake", 3, "");

        food("cranberry_ice_cream", 3, "");

        food("cranberry_cookie", 7, "");

        food("cranberry_pie", 7, "");

        food("cranberry_yogurt", 3, "");

        food("lemon_jam", 3, "");

        food("lemon_juice", 3, "");

        food("lemon_shake", 3, "");

        food("lemon_ice_cream", 3, "");

        food("lemon_cookie", 7, "");

        food("lemon_pie", 7, "");

        food("lemon_yogurt", 3, "");

        food("hazelnut_jam", 3, "");

        food("hazelnut_juice", 3, "");

        food("hazelnut_shake", 3, "");

        food("hazelnut_ice_cream", 3, "");

        food("hazelnut_cookie", 7, "");

        food("hazelnut_pie", 7, "");

        food("hazelnut_yogurt", 3, "");

        station("hand_mill", "minecraft:wheat>lanmei:flour lanmei:coffee_beans>lanmei:ground_coffee lanmei:light_roast>lanmei:light_grounds lanmei:medium_roast>lanmei:medium_grounds lanmei:dark_roast>lanmei:dark_grounds lanmei:dried_tea>lanmei:matcha");

        station("roaster", "lanmei:coffee_beans>lanmei:light_roast lanmei:light_roast>lanmei:medium_roast lanmei:medium_roast>lanmei:dark_roast");

        station("blender", "minecraft:milk_bucket>lanmei:cream lanmei:strawberry>lanmei:strawberry_juice lanmei:raspberry>lanmei:raspberry_juice lanmei:blackberry>lanmei:blackberry_juice lanmei:cranberry>lanmei:cranberry_juice lanmei:lemon>lanmei:lemon_juice");

        station("ice_cream_maker", "lanmei:cream>lanmei:vanilla_ice_cream lanmei:strawberry_shake>lanmei:strawberry_ice_cream lanmei:raspberry_shake>lanmei:raspberry_ice_cream lanmei:blackberry_shake>lanmei:blackberry_ice_cream");

        station("cheese_press", "minecraft:milk_bucket>lanmei:cheese lanmei:cream>lanmei:butter");

        station("drying_rack", "lanmei:tea>lanmei:dried_tea lanmei:lanmei>lanmei:dried_berries lanmei:cranberry>lanmei:dried_berries lanmei:raspberry>lanmei:dried_berries");

        station("fermenter", "minecraft:milk_bucket>lanmei:yogurt minecraft:wheat>lanmei:yeast");

        station("syrup_pot", "minecraft:sugar>lanmei:caramel minecraft:honeycomb>lanmei:honey_syrup lanmei:vanilla>lanmei:vanilla_extract");

        station("order_board", "");
        ITEMS.register("cafe_token", () -> new Item(new Item.Properties()));
        station("brunch_board", "");
        station("banquet_board", "");
        station("berry_lantern", "");
        station("matcha_lantern", "");
        station("peach_lantern", "");
        station("golden_cup", "");
        station("berry_tile", "");
        station("mint_tile", "");

        station("counter", "");

        station("cafe_table", "");

        station("stool", "");

        station("menu_board", "");

        station("fruit_basket", "");

        station("bean_crate", "");

        station("cafe_lamp", "");

        POINTS.register(bus);

        JOBS.register(bus);

        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Orchard::trades);

        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Orchard::copyProgress);
        BLOCKS.register(bus);

        ITEMS.register(bus);

    }



    public static final class CafeMenu extends net.minecraft.world.inventory.AbstractContainerMenu {
        private final net.minecraft.world.inventory.SimpleContainerData data =
                new net.minecraft.world.inventory.SimpleContainerData(32);
        private final Player owner;
        private final Station station;
        private final BlockPos pos;
        private final int tier;
        private final List<Map.Entry<String,String>> choices;

        public CafeMenu(int id, net.minecraft.world.entity.player.Inventory inv) {
            this(id, inv.player, null, null, -1);
        }

        CafeMenu(int id, Player player, Station station, BlockPos pos, int tier) {
            super(com.kaze.lanmei.registry.ModMenus.CAFE.get(), id);
            this.station = station;
            this.pos = pos;
            this.owner = player;
            this.tier = tier;
            choices = station == null ? List.of() : List.copyOf(station.recipes.entrySet());
            refresh();
            addDataSlots(data);
        }

        public int value(int index) { return data.get(index); }
        public ItemStack icon(int index) { return new ItemStack(Item.byId(value(index))); }

        private void refresh() {
            if (station == null) return;
            var inv = owner.getInventory();
            data.set(0,tier+1);
            if (tier < 0) {
                data.set(1, choices.size());
                int i = 2;
                for (var entry : choices) {
                    Item ingredient = item(entry.getKey());
                    data.set(i++,Item.getId(ingredient));
                    data.set(i++,Item.getId(item(entry.getValue())));
                    data.set(i++,inv.countItem(ingredient));
                }
                return;
            }
            long day = Math.floorDiv(owner.level().getDayTime(),24000L);
            var tags = owner.getPersistentData();
            String key = tier==0 ? "lanmeiDay" : "lanmeiDay"+tier;
            var options = Station.MENU[tier];
            var ticket = options[Math.floorMod(day, options.length)];
            var cake = item("lanmei:"+ticket.dessert());
            var drink = item("lanmei:"+ticket.drink());
            int rep = tags.getInt("lanmeiRep");
            data.set(1,Math.min(32767,rep));
            data.set(2,Item.getId(cake));
            data.set(3,Item.getId(drink));
            data.set(4,inv.countItem(cake));
            data.set(5,inv.countItem(drink));
            data.set(6,ticket.count());
            data.set(7,ticket.emeralds()+Math.min(5,rep/100));
            data.set(8,ticket.reputation());
            data.set(9,Station.REQUIRED[tier]);
            data.set(10,tags.contains(key) && tags.getLong(key)>=day ? 1 : 0);
        }

        @Override public void broadcastChanges() {
            refresh();
            super.broadcastChanges();
        }
        @Override public boolean stillValid(Player p) {
            return p==owner && (station==null || (p.canInteractWithBlock(pos,4)
                    && p.level().getBlockState(pos).is(station)));
        }
        @Override public ItemStack quickMoveStack(Player p,int slot) { return ItemStack.EMPTY; }
        @Override public boolean clickMenuButton(Player p,int button) {
            if (station==null || !stillValid(p) || p.isSpectator() || button<0) return false;
            if (tier>=0) {
                if (button!=0) return false;
                Station.fulfill(p.level(),p,tier);
            } else {
                if (button>=choices.size()) return false;
                var entry=choices.get(button);
                var inv=p.getInventory();
                int slot=inv.findSlotMatchingItem(new ItemStack(item(entry.getKey())));
                if (slot<0) return false;
                if (!p.isCreative()) {
                    inv.removeItem(slot,1);
                    if (entry.getKey().equals("minecraft:water_bucket") || entry.getKey().equals("minecraft:milk_bucket")) Station.give(p,Items.BUCKET,1);
                }
                Station.give(p,item(entry.getValue()),1);
                Rewards.process(p.level(),pos);
                station.animate(p.level(),pos);
                p.level().playSound(null,pos,net.minecraft.sounds.SoundEvents.WOODEN_BUTTON_CLICK_ON,net.minecraft.sounds.SoundSource.BLOCKS,.5f,1.1f);
                p.level().levelEvent(1505,pos,0);
            }
            broadcastChanges();
            return true;
        }
    }


    static class Station extends Block {

        private final String id;

        @Override protected void tick(BlockState s,net.minecraft.server.level.ServerLevel w,BlockPos pos,net.minecraft.util.RandomSource random) {
            var key=w.dimension().location().toString()+"@"+pos.asLong();
            var end=spin.get(key);
            if(end==null)return;
            if(end<=w.getGameTime()){spin.remove(key);return;}
            double a=(end-w.getGameTime())*.9;
            for(int i=0;i<3;i++,a+=Math.PI*2/3)
                w.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.78f,.4f,.85f),.65f),
                    pos.getX()+.5+.36*Math.cos(a),pos.getY()+.68,pos.getZ()+.5+.36*Math.sin(a),1,0,0,0,0);
            w.scheduleTick(pos,this,1);
        }
        private final java.util.Map<String,Long> spin=new java.util.HashMap<>();
        void animate(Level l,BlockPos pos){
            if(!id.equals("blender") && !id.equals("frother") && !id.equals("juicer"))return;
            if(spin.size()>1024)spin.clear();
            spin.put(l.dimension().location().toString()+"@"+pos.asLong(),l.getGameTime()+16);
            l.scheduleTick(pos,this,1);
        }
        private final Map<String,String> recipes = new LinkedHashMap<>();

        Station(String id, String conversions) {

            super(Properties.of().strength(2f).sound(SoundType.WOOD).dynamicShape().noOcclusion().lightLevel(s -> (id.endsWith("_lamp") || id.endsWith("_lantern")) ? 14 : 0));

            this.id = id;

            if (conversions.isEmpty()) return;

            for (String pair : conversions.split(" ")) {

                String[] parts = pair.split(">");

                recipes.put(parts[0], parts[1]);

            }

        }



        @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,

                net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {

            if (id == null) return super.getShape(state,level,pos,context);
            if (id.endsWith("_table") && !id.equals("cafe_table")) return net.minecraft.world.phys.shapes.Shapes.or(Block.box(0,14,0,16,16,16),Block.box(6,0,6,10,14,10));
            if(id.endsWith("_lamp") && !id.equals("cafe_lamp")) return Block.box(3,3,3,13,16,13);
            if(id.endsWith("_curtain")) return Block.box(0,0,6,16,15,10);
            if(id.endsWith("_awning")) return Block.box(0,8,0,16,16,16);
            if(id.equals("pan")) return Block.box(0,0,0,16,6,16);
            if(id.equals("cutting_board")) return Block.box(0,0,0,16,7,16);
            var shape = BistroShapes.BY_ID.get(id);
            if (shape != null) return shape;
            if (id.endsWith("_lantern") || id.equals("golden_cup"))
                return Block.box(2,0,2,14,14,14);
            if (id.equals("stool") || id.equals("cafe_table")) {

                int h = id.equals("stool") ? 12 : 16;

                return net.minecraft.world.phys.shapes.Shapes.or(Block.box(0,h-3,0,16,h,16),

                        Block.box(6,1,6,10,h-3,10), Block.box(2,0,2,14,2,14));

            }

            return super.getShape(state,level,pos,context);

        }

        @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state,

                Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {

            if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

            String result = recipes.get(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());

            if (result == null) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

            if (!level.isClientSide) {

                boolean bucket=stack.is(Items.WATER_BUCKET) || stack.is(Items.MILK_BUCKET);
                stack.consume(1, player);

                if (bucket && !player.isCreative()) give(player, Items.BUCKET, 1);

                give(player, item(result), 1);
                Rewards.process(level,pos);
                animate(level,pos);

                level.levelEvent(1505, pos, 0);

            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide);

        }

        private record Ticket(String dessert, String drink, int count, int emeralds, int reputation) {}
        private static final Ticket[][] MENU = {
            {
                new Ticket("blueberry_cookie","espresso",2,6,20),
                new Ticket("berry_pie","mocha",2,6,20),
                new Ticket("puff","cappuccino",2,6,20),
                new Ticket("strawberry_cake","mint_tea",2,6,20),
                new Ticket("matcha_roll","americano",2,6,20),
                new Ticket("croissant","lemon_tea",2,6,20),
                new Ticket("berry_tart","green_tea",2,6,20)
            },{
                new Ticket("blueberry_macaron","matcha_latte",3,9,30),
                new Ticket("lava_cake","hazelnut_latte",3,9,30),
                new Ticket("donut","iced_americano",3,9,30),
                new Ticket("pudding","bubble_tea",3,9,30)
            },{
                new Ticket("sweet_bread","caramel_macchiato",4,14,40),
                new Ticket("blueberry_bagel","affogato",4,14,40),
                new Ticket("strawberry_pie","coconut_latte",4,14,40)
            }
        };
        private static final int[] REQUIRED = {0,60,160};

        private void order(Level level, Player p) {
            int tier = switch(id) {
                case "brunch_board" -> 1;
                case "banquet_board" -> 2;
                default -> 0;
            };
            fulfill(level,p,tier);
        }

        static void fulfill(Level level, Player p, int tier) {
            long day = Math.floorDiv(level.getDayTime(),24000L);
            var data = p.getPersistentData();
            String key = tier == 0 ? "lanmeiDay" : "lanmeiDay" + tier;
            int rep = data.getInt("lanmeiRep");
            if (rep < REQUIRED[tier]) {
                p.displayClientMessage(Component.translatable("cafe.lanmei.locked",rep,REQUIRED[tier]),false);
                return;
            }
            if (data.contains(key) && data.getLong(key) >= day) {
                p.displayClientMessage(Component.translatable("cafe.lanmei.done",rep),false);
                return;
            }
            Ticket ticket = MENU[tier][Math.floorMod(day,MENU[tier].length)];
            Item cake = item("lanmei:" + ticket.dessert());
            Item drink = item("lanmei:" + ticket.drink());
            var inv = p.getInventory();
            int qty = ticket.count();
            if (inv.countItem(cake)<qty || inv.countItem(drink)<qty) {
                p.displayClientMessage(Component.translatable("cafe.lanmei.ticket",
                    cake.getDescription(),inv.countItem(cake),qty,drink.getDescription(),
                    inv.countItem(drink),qty,ticket.emeralds()+Math.min(5,rep/100),ticket.reputation(),tier+1,rep),false);
                return;
            }
            for (Item target : List.of(cake, drink)) {
                int left = qty;
                for (int i=0; i<inv.getContainerSize() && left>0; i++) {
                    if (inv.getItem(i).is(target)) left -= inv.removeItem(i,left).getCount();
                }
            }
            int next = rep+ticket.reputation();
            data.putInt("lanmeiRep",next);
            data.putLong(key,day);
            give(p,Items.EMERALD,ticket.emeralds()+Math.min(5,rep/100));
            give(p,item("lanmei:cafe_token"),tier+1);
            if (next/100 > rep/100) give(p,item("lanmei:cafe_lamp"),1);
            p.displayClientMessage(Component.translatable("cafe.lanmei.success",next,tier+1),false);
        }

        static void give(Player p, Item i, int count) {

            var stack = new ItemStack(i,count);

            if (!p.addItem(stack)) p.drop(stack,false);

        }

        @Override protected InteractionResult useWithoutItem(BlockState state, Level level,

                BlockPos pos, Player p, BlockHitResult hit) {

            int tier = switch(id) {
                case "order_board" -> 0;
                case "brunch_board" -> 1;
                case "banquet_board" -> 2;
                default -> -1;
            };
            if(id.equals("menu_board")){
                if(!level.isClientSide){
                    for(var tickets:MENU){
                        var order=tickets[Math.floorMod(Math.floorDiv(level.getDayTime(),24000L),tickets.length)];
                        p.displayClientMessage(Component.literal("• ").append(item("lanmei:"+order.dessert()).getDescription()).append(" + ").append(item("lanmei:"+order.drink()).getDescription()).append(" ×"+order.count()),false);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (tier<0 && recipes.isEmpty()) return InteractionResult.PASS;
            if (!level.isClientSide) {
                if (tier>=0 && p.isShiftKeyDown()) order(level,p);
                else p.openMenu(new SimpleMenuProvider((id, inv, player) ->
                    new CafeMenu(id,player,this,pos.immutable(),tier), getName()));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }
}
