package com.underground.mod.client;

import com.underground.mod.main.UndergroundMod;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderDemon extends Render<EntityDemon> {
    private static final ResourceLocation SKIN =
            new ResourceLocation(UndergroundMod.MODID, "textures/entity/demon.png");
    private static final ResourceLocation EYES =
            new ResourceLocation(UndergroundMod.MODID, "textures/entity/car_tail.png");

    private final ModelRenderer body;
    private final ModelRenderer eyes;

    public RenderDemon(RenderManager manager) {
        super(manager);
        ModelBase model = new ModelBase() {
        };
        model.textureWidth = 256;
        model.textureHeight = 128;
        body = new ModelRenderer(model, 0, 0);
        body.addBox(-5F, -38F, -5F, 10, 10, 10);
        body.addBox(-7F, -28F, -3F, 14, 16, 6);
        body.addBox(-12F, -28F, -2F, 4, 22, 4);
        body.addBox(8F, -28F, -2F, 4, 22, 4);
        body.addBox(-5F, -12F, -2F, 4, 12, 4);
        body.addBox(1F, -12F, -2F, 4, 12, 4);
        body.addBox(-8F, -45F, -1F, 3, 9, 2);
        body.addBox(5F, -45F, -1F, 3, 9, 2);
        eyes = new ModelRenderer(model, 0, 0);
        eyes.addBox(-4F, -35F, -5.5F, 3, 2, 1);
        eyes.addBox(1F, -35F, -5.5F, 3, 2, 1);
    }

    @Override
    public void doRender(EntityDemon demon, double x, double y, double z, float yaw, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.rotate(180F - demon.rotationYaw, 0F, 1F, 0F);
        GlStateManager.scale(-1F, -1F, 1F);
        GlStateManager.disableLighting();
        bindTexture(SKIN);
        body.render(0.0625F);
        bindTexture(EYES);
        eyes.render(0.0625F);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityDemon demon) {
        return SKIN;
    }
}
