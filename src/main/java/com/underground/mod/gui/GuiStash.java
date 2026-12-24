package com.underground.mod.gui;

import com.underground.mod.inventory.ContainerStash;
import com.underground.mod.main.UndergroundMod;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;

public class GuiStash extends GuiContainer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(UndergroundMod.MODID, "textures/gui/stash.png");
    private final ContainerStash container;

    public GuiStash(ContainerStash container) {
        super(container);
        this.container = container;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        for (int i = 0; i < container.stash.size; i++) {
            Slot slot = container.inventorySlots.get(i);
            int x = guiLeft + slot.xPos;
            int y = guiTop + slot.yPos;
            drawRect(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
            drawRect(x, y, x + 16, y + 16, 0xFF8B8B8B);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString(I18n.format("gui.underground.stash." + container.stash.id), 8, 6, 0x333333);
    }
}
