package com.underground.mod.effects;

import com.underground.mod.main.UndergroundMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ModPotion extends Potion {
    private final ResourceLocation icon;

    public ModPotion(String name, boolean bad, int color) {
        super(bad, color);
        setRegistryName(UndergroundMod.MODID, name);
        setPotionName("effect.underground." + name);
        icon = new ResourceLocation(UndergroundMod.MODID, "textures/effects/" + name + ".png");
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {
        if (entity.world.isRemote || !(entity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        if (this == ModEffects.stamina) {
            player.getFoodStats().addStats(1, 0.2F);
        } else if (this == ModEffects.recovery && player.getHealth() < player.getMaxHealth()) {
            player.heal(0.5F + 0.5F * amplifier);
        } else if (this == ModEffects.crash || this == ModEffects.withdrawal) {
            player.addExhaustion(0.6F * (amplifier + 1));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
        draw(mc, x + 6, y + 7, 1F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderHUDEffect(int x, int y, PotionEffect effect, Minecraft mc, float alpha) {
        draw(mc, x + 3, y + 3, alpha);
    }

    @SideOnly(Side.CLIENT)
    private void draw(Minecraft mc, int x, int y, float alpha) {
        mc.getTextureManager().bindTexture(icon);
        GlStateManager.color(1F, 1F, 1F, alpha);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, 18, 18, 18, 18);
    }
}
