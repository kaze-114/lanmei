package com.kaze.lanmei.client;

import javax.annotation.ParametersAreNonnullByDefault;

import com.kaze.lanmei.blockentity.CoffeeMachineBlockEntity;
import com.kaze.lanmei.lanmei;
import com.kaze.lanmei.menu.CoffeeMachineMenu;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 咖啡机 GUI（熔炉风格）：
 * 两个箭头进度条 + 中间格下方的水箱，水箱里的水按 mB 显示，悬停看具体数值。
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class CoffeeMachineScreen extends AbstractContainerScreen<CoffeeMachineMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(lanmei.MODID, "textures/gui/container/coffee_machine.png");

    private static final int ARROW_WIDTH = 14;
    private static final int ARROW_HEIGHT = 8;
    private static final int ARROW_LEFT_X = 55;
    private static final int ARROW_RIGHT_X = 91;
    private static final int ARROW_Y = 26;

    private static final int TANK_X = 92;
    private static final int TANK_Y = 39;
    private static final int TANK_WIDTH = 10;
    private static final int TANK_HEIGHT = 28;

    private static final int PROGRESS_COLOR = 0xFFC08040;
    private static final int WATER_COLOR = 0xFF3F76E4;

    public CoffeeMachineScreen(CoffeeMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        drawArrow(guiGraphics, x + ARROW_LEFT_X, y + ARROW_Y,
                this.menu.getGrindProgress(), this.menu.getGrindTotal());
        drawArrow(guiGraphics, x + ARROW_RIGHT_X, y + ARROW_Y,
                this.menu.getBrewProgress(), this.menu.getBrewTotal());

        int water = this.menu.getWater();
        int height = Math.min(TANK_HEIGHT,
                water * TANK_HEIGHT / CoffeeMachineBlockEntity.TANK_CAPACITY);
        if (height > 0) {
            int top = y + TANK_Y + TANK_HEIGHT - height;
            guiGraphics.fill(x + TANK_X, top, x + TANK_X + TANK_WIDTH, y + TANK_Y + TANK_HEIGHT, WATER_COLOR);
        }
    }

    private static void drawArrow(GuiGraphics guiGraphics, int x, int y, int progress, int total) {
        if (total <= 0 || progress <= 0) {
            return;
        }
        int width = Math.min(ARROW_WIDTH, ARROW_WIDTH * progress / total);
        if (width > 0) {
            guiGraphics.fill(x, y, x + width, y + ARROW_HEIGHT, PROGRESS_COLOR);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (this.isHovering(TANK_X, TANK_Y, TANK_WIDTH, TANK_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(this.font,
                    Component.translatable("gui.lanmei.coffee_machine.water",
                            this.menu.getWater(), CoffeeMachineBlockEntity.TANK_CAPACITY),
                    mouseX, mouseY);
        } else {
            this.renderTooltip(guiGraphics, mouseX, mouseY);
        }
    }
}
