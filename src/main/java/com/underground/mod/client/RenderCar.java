package com.underground.mod.client;

import com.underground.mod.main.UndergroundMod;
import com.underground.mod.vehicles.EntityCar;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderCar extends Render<EntityCar> {
    private static final ResourceLocation BODY =
            new ResourceLocation(UndergroundMod.MODID, "textures/entity/car_body.png");
    private static final ResourceLocation WHEEL =
            new ResourceLocation(UndergroundMod.MODID, "textures/entity/car_wheel.png");

    private final ModelRenderer body;
    private final ModelRenderer wheels;

    public RenderCar(RenderManager manager) {
        super(manager);
        shadowSize = 1.0F;
        ModelBase model = new ModelBase() {
        };
        model.textureWidth = 256;
        model.textureHeight = 128;
        body = new ModelRenderer(model, 0, 0);
        body.addBox(-14F, -13F, -24F, 28, 9, 48);
        body.addBox(-12F, -22F, -6F, 24, 9, 20);
        wheels = new ModelRenderer(model, 0, 0);
        wheels.addBox(-17F, -8F, -19F, 4, 8, 8);
        wheels.addBox(13F, -8F, -19F, 4, 8, 8);
        wheels.addBox(-17F, -8F, 11F, 4, 8, 8);
        wheels.addBox(13F, -8F, 11F, 4, 8, 8);
    }

    @Override
    public void doRender(EntityCar car, double x, double y, double z, float yaw, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.rotate(180F - yaw, 0F, 1F, 0F);
        GlStateManager.scale(-1F, -1F, 1F);
        bindTexture(BODY);
        body.render(0.0625F);
        bindTexture(WHEEL);
        wheels.render(0.0625F);
        GlStateManager.popMatrix();
        super.doRender(car, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityCar car) {
        return BODY;
    }
}
