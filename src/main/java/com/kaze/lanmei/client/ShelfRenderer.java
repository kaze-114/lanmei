package com.kaze.lanmei.client;

import com.kaze.lanmei.block.Cabinet;
import com.kaze.lanmei.block.Orchard;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;

public class ShelfRenderer implements BlockEntityRenderer<Cabinet.Shelf> {
    private final ItemRenderer items;
    public ShelfRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
    }
    public void render(Cabinet.Shelf shelf,float delta,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        if (shelf.getBlockState().getBlock() instanceof Cabinet && !shelf.getBlockState().is(Orchard.DISPLAY.get()) && !shelf.getBlockState().is(Orchard.FRIDGE.get())) {
            pose.pushPose();
            pose.translate(.5,.16,.5);
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90));
            pose.scale(.65f,.65f,.65f);
            items.renderStatic(shelf.contents.getItem(0),ItemDisplayContext.FIXED,light,overlay,pose,buffers,shelf.getLevel(),0);
            pose.popPose();
            return;
        }
        if (!shelf.getBlockState().is(Orchard.DISPLAY.get())) return;
        for (int i=0;i<4;i++) {
            var stack=shelf.contents.getItem(i);
            if (stack.isEmpty()) continue;
            pose.pushPose();
            pose.translate(.28+.44*(i%2),.72-.43*(i/2),.5);
            pose.scale(.42f,.42f,.42f);
            items.renderStatic(stack,ItemDisplayContext.FIXED,light,overlay,pose,buffers,shelf.getLevel(),i);
            pose.popPose();
        }
    }
}