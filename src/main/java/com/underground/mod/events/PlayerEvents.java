package com.underground.mod.events;

import com.underground.mod.effects.ModEffects;
import com.underground.mod.items.ItemDose;
import com.underground.mod.items.Substance;
import com.underground.mod.main.UndergroundMod;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = UndergroundMod.MODID)
public final class PlayerEvents {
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
                player.addPotionEffect(new PotionEffect(ModEffects.crash, 900, 0));
            }
        }

        // Раз в минуту толерантность и зависимость понемногу спадают.
        if (player.ticksExisted % 1200 == 0) {
            for (Substance substance : Substance.values()) {
                String key = "tolerance_" + substance.id;
                data.setInteger(key, Math.max(0, data.getInteger(key) - 3));
            }
            data.setInteger("dependence", Math.max(0, data.getInteger("dependence") - 1));
        }

        long sinceUse = player.world.getTotalWorldTime() - data.getLong("last_use");
        if (data.getInteger("dependence") >= 50 && sinceUse > 6000 && player.ticksExisted % 600 == 0) {
            player.addPotionEffect(new PotionEffect(ModEffects.withdrawal, 620, 0));
            player.sendStatusMessage(new TextComponentTranslation("message.underground.withdrawal"), true);
        }
    }

    private PlayerEvents() {
    }
}
