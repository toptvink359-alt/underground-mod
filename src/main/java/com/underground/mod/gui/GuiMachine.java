package com.underground.mod.gui;

import com.underground.mod.inventory.ContainerMachine;
import com.underground.mod.main.UndergroundMod;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

public class GuiMachine extends GuiContainer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(UndergroundMod.MODID, "textures/gui/machine.png");
    private final ContainerMachine container;

    public GuiMachine(ContainerMachine container) {
        super(container);
        this.container = container;
    }

    @Override
    public void initGui() {
        super.initGui();
        buttonList.add(new GuiButton(1, guiLeft + 52, guiTop + 58, 20, 20, "-"));
        buttonList.add(new GuiButton(0, guiLeft + 75, guiTop + 58, 50, 20, ""));
        buttonList.add(new GuiButton(2, guiLeft + 128, guiTop + 58, 20, 20, "+"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        mc.playerController.sendEnchantPacket(container.windowId, button.id);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        for (GuiButton button : buttonList) {
            if (button.id == 0) {
                button.displayString = I18n.format(container.fields[5] == 1
                        ? "gui.underground.stop" : "gui.underground.start");
            }
        }
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        int total = container.fields[1];
        if (total > 0) {
            drawRect(guiLeft + 50, guiTop + 20, guiLeft + 50 + container.fields[0] * 76 / total,
                    guiTop + 26, 0xFF44CC44);
        }
        drawRect(guiLeft + 158, guiTop + 70 - container.fields[2] / 2, guiLeft + 166, guiTop + 70, 0xFFDD5522);
        drawRect(guiLeft + 157, guiTop + 70 - container.fields[3] / 2, guiLeft + 167,
                guiTop + 71 - container.fields[3] / 2, 0xFFFFFFFF);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString(I18n.format("gui.underground.temperature",
                container.fields[2], container.fields[3]), 50, 31, 0x333333);
        fontRenderer.drawString(I18n.format("gui.underground.quality", container.fields[4]), 50, 43, 0x333333);
    }
}
