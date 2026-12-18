package com.kaze.lanmei.client;

import com.kaze.lanmei.block.Orchard.CafeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;

public final class CafeScreen extends AbstractContainerScreen<CafeMenu> {
    private static final ResourceLocation BG = ResourceLocation.parse("lanmei:textures/gui/container/cafe.png");
    private static final int INK=0x493246, BERRY=0x51448c;
    public CafeScreen(CafeMenu menu,Inventory inventory,Component title) {
        super(menu,inventory,title);
        imageWidth=216;
        imageHeight=184;
    }
    private int v(int i) {return menu.value(i);}
    private Component tr(String key,Object... args) {return Component.translatable("gui.lanmei."+key,args);}
    @Override protected void renderBg(GuiGraphics g,float tick,int x,int y) {
        g.blit(BG,leftPos,topPos,0,0,imageWidth,imageHeight);
    }
    private boolean ready(int row) {
        return v(0)==0 ? row<v(1) && v(4+3*row)>0 :
            v(10)==0 && v(1)>=v(9) && v(4)>=v(6) && v(5)>=v(6);
    }
    private int hit(int x,int y) {
        if (v(0)!=0) return x>=48 && x<168 && y>=141 && y<163 ? 0 : -1;
        int i=(y-28)/23;
        return y>=28 && i<v(1) && (y-28)%23<21 && x>=12 && x<204 ? i : -1;
    }
    private void button(GuiGraphics g,int x,int y,int w,Component label,boolean enabled,boolean hover) {
        g.fill(x,y,x+w,y+21,enabled?0xff3d305e:0xff987e75);
        g.fill(x+1,y+1,x+w-1,y+18,!enabled?0xffab958d:hover?0xff8878d6:0xff6258a1);
        g.drawCenteredString(font,label,x+w/2,y+6,0xfff6db);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my) {
        int hover=hit(mx-leftPos,my-topPos);
        g.drawString(font,title,14,11,INK,false);
        if (v(0)==0) {
            for(int i=0;i<v(1);i++) {
                int y=28+i*23,k=2+3*i;
                g.fill(12,y,204,y+21,i==hover?0xfffff4ce:0xfff4d7af);
                g.renderItem(menu.icon(k),16,y+2);
                g.drawString(font,"×"+v(k+2),35,y+6,INK,false);
                g.drawString(font,"→",62,y+6,BERRY,false);
                g.renderItem(menu.icon(k+1),76,y+2);
                g.drawString(font,font.plainSubstrByWidth(menu.icon(k+1).getHoverName().getString(),53),95,y+6,INK,false);
                button(g,150,y,54,tr("make"),ready(i),hover==i);
            }
            if(v(1)<6) g.drawString(font,tr("source"),16,157,INK,false);
        } else {
            g.drawString(font,tr("rep",v(1)),14,31,BERRY,false);
            for(int i=0;i<2;i++) {
                int y=47+i*24;
                g.fill(14,y,202,y+22,0xfff4d7af);
                g.renderItem(menu.icon(2+i),20,y+3);
                g.drawString(font,font.plainSubstrByWidth(menu.icon(2+i).getHoverName().getString(),111),42,y+7,INK,false);
                g.drawString(font,v(4+i)+"/"+v(6),157,y+7,v(4+i)<v(6)?0xa33939:0x326347,false);
            }
            g.renderItem(new ItemStack(Items.EMERALD),22,104);
            g.drawString(font,"×"+v(7),40,108,INK,false);
            g.renderItem(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("lanmei:cafe_token"))),72,104);
            g.drawString(font,"×"+v(0),90,108,INK,false);
            g.drawString(font,tr("rep","+"+v(8)),122,108,BERRY,false);
            Component action=v(10)>0?tr("sent"):v(1)<v(9)?tr("need",v(9)):ready(0)?tr("deliver"):tr("missing");
            button(g,48,141,120,action,ready(0),hover==0);
        }
    }
    @Override public boolean mouseClicked(double x,double y,int button) {
        int row=hit((int)x-leftPos,(int)y-topPos);
        if(button==0 && row>=0 && ready(row)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,row);
            return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public void render(GuiGraphics g,int x,int y,float tick) {
        super.render(g,x,y,tick);
        int row=hit(x-leftPos,y-topPos);
        if(v(0)==0 && row>=0 && x-leftPos<150)
            g.renderTooltip(font,menu.icon(2+row*3+(x-leftPos>70?1:0)),x,y);
    }
}
