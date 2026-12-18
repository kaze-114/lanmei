package com.kaze.lanmei.block;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
final class Rewards {
    static void init(IEventBus bus) {
        var music=ResourceLocation.parse("lanmei:afternoon");
        DeferredRegister<SoundEvent> sounds=DeferredRegister.create(Registries.SOUND_EVENT,"lanmei");
        sounds.register("afternoon",()->SoundEvent.createVariableRangeEvent(music));
        sounds.register(bus);
        Orchard.ITEMS.register("afternoon",()->new Item(new Item.Properties().stacksTo(1)
                .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG,music))));
    }
    static void check(Player p) {
        if(!(p instanceof ServerPlayer sp)) return;
        var tags=p.getPersistentData();
        if(tags.getInt("cafeMeals")>0) award(sp,"serve");
        if(tags.getInt("cafeSales")>=1000) award(sp,"rich");
        if(tags.getInt("cafeBerries")>=10000) award(sp,"berries");
        if(Service.stars(p)>=5) award(sp,"master");
    }
    private static void award(ServerPlayer p,String id){
        var entry=p.server.getAdvancements().get(ResourceLocation.parse("lanmei:bistro/"+id));
        if(entry!=null) p.getAdvancements().award(entry,"done");
    }
    static void process(net.minecraft.world.level.Level world,net.minecraft.core.BlockPos pos){
        if(world instanceof net.minecraft.server.level.ServerLevel w)
            w.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,pos.getX()+.5,pos.getY()+1.1,pos.getZ()+.5,4,.25,.1,.25,.02);
    }
}
