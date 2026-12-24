package com.underground.mod.main;

import com.underground.mod.gui.GuiHandler;
import com.underground.mod.machines.TileEntityMachine;
import com.underground.mod.plants.TileEntityStrain;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = UndergroundMod.MODID, name = "Crime & Underground", version = "0.2.0",
        acceptedMinecraftVersions = "[1.12.2]")
public class UndergroundMod {
    public static final String MODID = "underground";

    @Mod.Instance(MODID)
    public static UndergroundMod instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GameRegistry.registerTileEntity(TileEntityStrain.class, new ResourceLocation(MODID, "strain"));
        GameRegistry.registerTileEntity(TileEntityMachine.class, new ResourceLocation(MODID, "machine"));
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
    }
}
