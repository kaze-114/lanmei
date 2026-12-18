package com.kaze.lanmei.client;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.lanmei;
import com.kaze.lanmei.menu.SmallBarrelMenu;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * 小桶 GUI：底板 + 从下往上生长的酿造台气泡。
 * 气泡的 12×29 绘制区域与 small_barrel.png 里的凹槽对齐。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class SmallBarrelScreen extends AbstractContainerScreen<SmallBarrelMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "textures/gui/container/small_barrel.png");
    private static final ResourceLocation BUBBLES =
            ResourceLocation.withDefaultNamespace("container/brewing_stand/bubbles");

    private static final int BUBBLE_X = 91;
    private static final int BUBBLE_Y = 18;
    private static final int BUBBLE_WIDTH = 12;
    private static final int BUBBLE_HEIGHT = 29;

    public SmallBarrelScreen(SmallBarrelMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        int total = this.menu.getTotal();
        int progress = this.menu.getProgress();
        if (total > 0 && progress > 0) {
            int height = Mth.clamp(Mth.ceil(BUBBLE_HEIGHT * (float) progress / total), 0, BUBBLE_HEIGHT);
            if (height > 0) {
                guiGraphics.blitSprite(BUBBLES,
                        BUBBLE_WIDTH, BUBBLE_HEIGHT, 0, BUBBLE_HEIGHT - height,
                        x + BUBBLE_X, y + BUBBLE_Y + BUBBLE_HEIGHT - height,
                        BUBBLE_WIDTH, height);
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
