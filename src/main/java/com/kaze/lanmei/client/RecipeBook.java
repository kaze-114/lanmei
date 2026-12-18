package com.kaze.lanmei.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import java.util.*;

public final class RecipeBook extends Screen {
    private final List<Row> rows=new ArrayList<>();
    private List<Row> shown=List.of();
    private int page;
    private record Row(ItemStack item,String text) {}
    public static void open(){Minecraft.getInstance().setScreen(new RecipeBook());}
    private RecipeBook(){super(Component.literal("蓝莓物语 · 制作图鉴"));}
    @Override protected void init(){
        rows.clear();
        try(var reader=minecraft.getResourceManager().openAsReader(ResourceLocation.parse("lanmei:cookbook.txt"))){
            reader.lines().forEach(line->{
                var parts=line.split(" ",2);
                rows.add(new Row(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(parts[0]))),parts[1]));
            });
        } catch(java.io.IOException e){com.kaze.lanmei.lanmei.LOGGER.error("Cookbook",e);}
        shown=rows;page=0;
        int x=width/2,y=height/2;
        EditBox search=addRenderableWidget(new EditBox(font,x-119,y-85,238,16,Component.literal("搜索")));
        search.setHint(Component.literal("搜索成品、原料或设备"));
        search.setResponder(t->{shown=rows.stream().filter(r->r.text.contains(t)||r.item.getHoverName().getString().contains(t)).toList();page=0;});
        addRenderableWidget(Button.builder(Component.literal("上一页"),b->page=Math.max(0,page-1)).bounds(x-120,y+78,65,18).build());
        addRenderableWidget(Button.builder(Component.literal("下一页"),b->page=Math.min(Math.max(0,shown.size()-1)/5,page+1)).bounds(x+55,y+78,65,18).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float tick){
        super.render(g,mx,my,tick);
        int x=width/2,y=height/2;
        g.drawCenteredString(font,title,x,y-101,0xffe4ab);
        g.fill(x-123,y-66,x+123,y+74,0xff664935);
        for(int i=0;i<5 && page*5+i<shown.size();i++){
            Row row=shown.get(page*5+i);
            int top=y-65+27*i;
            g.fill(x-122,top,x+122,top+26,0xfffce5bf);
            g.renderItem(row.item,x-118,top+5);
            g.drawString(font,row.item.getHoverName(),x-98,top+3,0x483765,false);
            g.drawString(font,font.plainSubstrByWidth(row.text,216),x-98,top+15,0x503832,false);
            if(my>=top && my<top+26 && mx>=x-122 && mx<x+122) setTooltipForNextRenderPass(Component.literal(row.text));
        }
        g.drawCenteredString(font,(page+1)+" / "+(Math.max(0,shown.size()-1)/5+1),x,y+83,0xffffff);
    }
}
