package com.underground.mod.client;

import com.underground.mod.entities.EntityDealer;
import com.underground.mod.main.UndergroundMod;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderDealer extends RenderLiving<EntityDealer> {
    private static final ResourceLocation SKIN =
            new ResourceLocation(UndergroundMod.MODID, "textures/entity/dealer.png");

    public RenderDealer(RenderManager manager) {
        super(manager, new ModelPlayer(0F, false), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityDealer dealer) {
        return SKIN;
    }
}
