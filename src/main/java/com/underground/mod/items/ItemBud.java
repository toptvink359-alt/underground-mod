package com.underground.mod.items;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** Урожай с качеством 1-100 в NBT. Стопки разного качества не смешиваются. */
public class ItemBud extends Item {
    public static void setQuality(ItemStack stack, int quality) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setInteger("Quality", quality);
    }

    public static int getQuality(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag == null ? 1 : tag.getInteger("Quality");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.format("tooltip.underground.quality", getQuality(stack)));
    }
}
