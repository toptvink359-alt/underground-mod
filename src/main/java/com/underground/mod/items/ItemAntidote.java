package com.underground.mod.items;

import com.underground.mod.effects.ModEffects;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

/** Лечение: вдвое снижает зависимость и толерантность, снимает тяжёлые эффекты. */
public class ItemAntidote extends Item {
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            NBTTagCompound data = ItemDose.data(player);
            for (Substance substance : Substance.values()) {
                data.setInteger("dep_" + substance.id, data.getInteger("dep_" + substance.id) / 2);
                data.setInteger("tolerance_" + substance.id, data.getInteger("tolerance_" + substance.id) / 2);
                data.setLong("last_" + substance.id, world.getTotalWorldTime());
            }
            data.setInteger("crash_timer", 0);
            player.removePotionEffect(ModEffects.withdrawal);
            player.removePotionEffect(ModEffects.psychosis);
            player.removePotionEffect(ModEffects.crash);
            player.removePotionEffect(ModEffects.blur);
            player.sendStatusMessage(new TextComponentTranslation("message.underground.antidote"), true);
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
