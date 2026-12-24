package com.underground.mod.effects;

import com.underground.mod.main.UndergroundMod;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.potion.Potion;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = UndergroundMod.MODID)
public final class ModEffects {
    public static Potion rush;
    public static Potion stamina;
    public static Potion haze;
    public static Potion blur;
    public static Potion recovery;
    public static Potion crash;
    public static Potion withdrawal;
    public static Potion crystalHigh;
    public static Potion dustHigh;
    public static Potion psychosis;

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Potion> event) {
        rush = new ModPotion("rush", false, 0x55CCFF).registerPotionAttributeModifier(
                SharedMonsterAttributes.MOVEMENT_SPEED, "8b1f0f0a-1c2d-4e3f-9a4b-5c6d7e8f9a01", 0.2D, 2);
        stamina = new ModPotion("stamina", false, 0xFFAA33);
        haze = new ModPotion("haze", false, 0x66CC66);
        blur = new ModPotion("blur", true, 0xAAAAAA);
        recovery = new ModPotion("recovery", false, 0xFF6688);
        crash = new ModPotion("crash", true, 0x444466).registerPotionAttributeModifier(
                SharedMonsterAttributes.MOVEMENT_SPEED, "8b1f0f0a-1c2d-4e3f-9a4b-5c6d7e8f9a02", -0.2D, 2);
        withdrawal = new ModPotion("withdrawal", true, 0x663333).registerPotionAttributeModifier(
                SharedMonsterAttributes.ATTACK_SPEED, "8b1f0f0a-1c2d-4e3f-9a4b-5c6d7e8f9a03", -0.25D, 2);
        crystalHigh = new ModPotion("crystal_high", false, 0x33BBFF);
        dustHigh = new ModPotion("dust_high", false, 0xFFFFFF);
        psychosis = new ModPotion("psychosis", true, 0xAA0000);
        event.getRegistry().registerAll(rush, stamina, haze, blur, recovery, crash, withdrawal,
                crystalHigh, dustHigh, psychosis);
    }

    private ModEffects() {
    }
}
