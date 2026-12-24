package com.underground.mod.main;

import com.underground.mod.plants.TileEntityStrain;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = UndergroundMod.MODID, name = "Crime & Underground", version = "0.1.0",
        acceptedMinecraftVersions = "[1.12.2]")
public class UndergroundMod {
    public static final String MODID = "underground";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GameRegistry.registerTileEntity(TileEntityStrain.class, new ResourceLocation(MODID, "strain"));
    }
}
