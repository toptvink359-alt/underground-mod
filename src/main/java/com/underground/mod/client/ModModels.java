package com.underground.mod.client;

import com.underground.mod.common.ModRegistry;
import com.underground.mod.main.UndergroundMod;
import com.underground.mod.entities.EntityDealer;
import com.underground.mod.vehicles.EntityCar;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = UndergroundMod.MODID, value = Side.CLIENT)
public final class ModModels {
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        RenderingRegistry.registerEntityRenderingHandler(EntityCar.class, RenderCar::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityDealer.class, RenderDealer::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityDemon.class, RenderDemon::new);
        for (Item item : ModRegistry.ITEMS) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }

    private ModModels() {
    }
}
