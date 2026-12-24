package com.underground.mod.items;

import com.underground.mod.effects.ModEffects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

/** Употребляемый предмет: эффекты, толерантность, зависимость и передозировка. */
public class ItemDose extends ItemBud {
    private final Substance substance;

    public ItemDose(Substance substance) {
        this.substance = substance;
    }

    /** Данные игрока, которые переживают смерть и перезаход. */
    public static NBTTagCompound data(EntityPlayer player) {
        NBTTagCompound root = player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        root.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
        NBTTagCompound mine = persisted.getCompoundTag("underground");
        persisted.setTag("underground", mine);
        return mine;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return substance == Substance.CRYSTAL || substance == Substance.DUST ? EnumAction.EAT : EnumAction.BOW;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 40;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World world, EntityLivingBase entity) {
        if (entity instanceof EntityPlayer && !world.isRemote) {
            apply((EntityPlayer) entity, getQuality(stack));
            world.playSound(null, entity.getPosition(), SoundEvents.ENTITY_PLAYER_BREATH,
                    SoundCategory.PLAYERS, 1F, 0.6F);
        }
        if (!(entity instanceof EntityPlayer) || !((EntityPlayer) entity).capabilities.isCreativeMode) {
            stack.shrink(1);
        }
        return stack;
    }

    private void apply(EntityPlayer player, int quality) {
        NBTTagCompound data = data(player);
        int tolerance = data.getInteger("tolerance_" + substance.id);
        boolean hard = substance == Substance.CRYSTAL || substance == Substance.DUST;
        float power = (0.5F + quality / 200F) * (1F - tolerance / 150F);
        int time = Math.max(300, (int) (1800 * power));
        int level = quality >= 75 && tolerance < 40 ? 1 : 0;

        switch (substance) {
            case EMERALD:
                add(player, ModEffects.haze, time, 0);
                add(player, ModEffects.recovery, time / 3, level);
                break;
            case NIGHT:
                add(player, ModEffects.haze, time, 1);
                add(player, ModEffects.blur, time / 4, 0);
                add(player, ModEffects.recovery, time / 2, level);
                break;
            case SUN:
                add(player, ModEffects.haze, time / 2, 2);
                add(player, ModEffects.stamina, time, level);
                break;
            case CRYSTAL:
                add(player, ModEffects.crystalHigh, time, 0);
                add(player, ModEffects.rush, time, level + 1);
                add(player, ModEffects.stamina, time, level);
                add(player, MobEffects.HASTE, time, level + 1);
                break;
            default:
                add(player, ModEffects.dustHigh, time / 2, 0);
                add(player, ModEffects.rush, time / 2, level + 2);
                add(player, MobEffects.STRENGTH, time / 2, level + 1);
                break;
        }

        if (hard) {
            data.setInteger("crash_timer", time);
        }
        if (tolerance >= (hard ? 50 : 60)) {
            add(player, ModEffects.psychosis, 900, 0);
            add(player, MobEffects.NAUSEA, 300, 0);
            add(player, ModEffects.crash, 1200, 1);
            player.attackEntityFrom(DamageSource.MAGIC, hard ? 8F : 4F);
            player.sendStatusMessage(new TextComponentTranslation("message.underground.overdose"), true);
        }
        data.setInteger("tolerance_" + substance.id, Math.min(100, tolerance + (hard ? 25 : 15)));
        String dependence = "dep_" + substance.id;
        data.setInteger(dependence, Math.min(100, data.getInteger(dependence) + (hard ? 30 : 12)));
        data.setLong("last_" + substance.id, player.world.getTotalWorldTime());
        player.removePotionEffect(ModEffects.withdrawal);
    }

    private static void add(EntityPlayer player, Potion potion, int duration, int amplifier) {
        player.addPotionEffect(new PotionEffect(potion, duration, amplifier));
    }
}
