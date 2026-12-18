package com.kaze.lanmei.client;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.lanmei;
import com.kaze.lanmei.menu.OvenMenu;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * 烤箱 GUI：底板 + 像熔炉一样的火苗进度。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class OvenScreen extends AbstractContainerScreen<OvenMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "textures/gui/container/oven.png");
    private static final ResourceLocation FLAME =
            ResourceLocation.withDefaultNamespace("container/furnace/lit_progress");

    private static final int FLAME_X = 89;
    private static final int FLAME_Y = 31;
    private static final int FLAME_SIZE = 14;

    public OvenScreen(OvenMenu menu, Inventory inventory, Component title) {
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
            int height = Mth.clamp(Mth.ceil(FLAME_SIZE * (float) progress / total), 0, FLAME_SIZE);
            if (height > 0) {
                guiGraphics.blitSprite(FLAME,
                        FLAME_SIZE, FLAME_SIZE, 0, FLAME_SIZE - height,
                        x + FLAME_X, y + FLAME_Y + FLAME_SIZE - height,
                        FLAME_SIZE, height);
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
