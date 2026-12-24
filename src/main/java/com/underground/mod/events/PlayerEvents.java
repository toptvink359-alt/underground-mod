package com.underground.mod.events;

import com.underground.mod.effects.ModEffects;
import com.underground.mod.items.ItemDose;
import com.underground.mod.items.Substance;
import com.underground.mod.main.UndergroundMod;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = UndergroundMod.MODID)
public final class PlayerEvents {
    /** Через сколько тиков без дозы начинается ломка (около трёх минут). */
    private static final long CLEAN_LIMIT = 3600;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || player.world.isRemote || player.ticksExisted % 100 != 0) {
            return;
        }
        NBTTagCompound data = ItemDose.data(player);

        int crashTimer = data.getInteger("crash_timer");
        if (crashTimer > 0) {
            crashTimer -= 100;
            data.setInteger("crash_timer", Math.max(0, crashTimer));
            if (crashTimer <= 0) {
                add(player, ModEffects.crash, 1200, 1);
            }
        }

        int worst = 0;
        for (Substance substance : Substance.values()) {
            String dependence = "dep_" + substance.id;
            // Толерантность спадает раз в минуту, зависимость втрое медленнее.
            if (player.ticksExisted % 1200 == 0) {
                String tolerance = "tolerance_" + substance.id;
                data.setInteger(tolerance, Math.max(0, data.getInteger(tolerance) - 3));
            }
            if (player.ticksExisted % 3600 == 0) {
                data.setInteger(dependence, Math.max(0, data.getInteger(dependence) - 1));
            }
            if (player.world.getTotalWorldTime() - data.getLong("last_" + substance.id) > CLEAN_LIMIT) {
                worst = Math.max(worst, data.getInteger(dependence));
            }
        }
        if (worst >= 20) {
            withdraw(player, worst < 45 ? 1 : worst < 75 ? 2 : 3);
        }
    }

    private static void withdraw(EntityPlayer player, int stage) {
        add(player, ModEffects.withdrawal, 220, stage - 1);
        add(player, MobEffects.SLOWNESS, 220, stage - 1);
        add(player, MobEffects.HUNGER, 220, stage - 1);
        if (stage >= 2) {
            add(player, MobEffects.WEAKNESS, 220, stage - 2);
            add(player, MobEffects.MINING_FATIGUE, 220, stage - 2);
            if (player.ticksExisted % 600 == 0) {
                add(player, MobEffects.NAUSEA, 200, 0);
            }
        }
        if (stage == 3) {
            // Урон не опускает здоровье ниже трёх сердец.
            if (player.ticksExisted % 200 == 0 && player.getHealth() > 6F) {
                player.attackEntityFrom(DamageSource.MAGIC, 2F);
            }
            if (player.ticksExisted % 1200 == 0) {
                add(player, ModEffects.psychosis, 400, 0);
                add(player, MobEffects.BLINDNESS, 60, 0);
            }
        }
        if (player.ticksExisted % 600 == 0) {
            player.sendStatusMessage(new TextComponentTranslation("message.underground.withdrawal" + stage), true);
        }
    }

    private static void add(EntityPlayer player, Potion potion, int duration, int amplifier) {
        player.addPotionEffect(new PotionEffect(potion, duration, amplifier));
    }

    private PlayerEvents() {
    }
}
