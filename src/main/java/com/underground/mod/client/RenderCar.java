package com.underground.mod.client;

import com.underground.mod.main.UndergroundMod;
import com.underground.mod.vehicles.EntityCar;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

/** Седан: кузов, стёкла, бамперы, фары, салон и вращающиеся колёса. */
public class RenderCar extends Render<EntityCar> {
    private final ModelBase model = new ModelBase() {
    };
    private final ModelRenderer paint;
    private final ModelRenderer trim;
    private final ModelRenderer chrome;
    private final ModelRenderer lamps;
    private final ModelRenderer tails;
    private final ModelRenderer glass;
    private final ModelRenderer[] tires = new ModelRenderer[4];
    private final ModelRenderer[] hubs = new ModelRenderer[4];

    public RenderCar(RenderManager manager) {
        super(manager);
        shadowSize = 1.3F;
        model.textureWidth = 256;
        model.textureHeight = 128;

        paint = part();
        paint.addBox(-13F, -12F, -26F, 26, 6, 52);
        paint.addBox(-12F, -14F, -25F, 24, 2, 17);
        paint.addBox(-12F, -15F, 14F, 24, 3, 11);
        paint.addBox(-13F, -16F, -8F, 26, 4, 22);
        paint.addBox(-11F, -26F, -2F, 22, 2, 14);
        paint.addBox(-12F, -24F, -3F, 2, 8, 2);
        paint.addBox(10F, -24F, -3F, 2, 8, 2);
        paint.addBox(-12F, -24F, 11F, 2, 8, 2);
        paint.addBox(10F, -24F, 11F, 2, 8, 2);
        paint.addBox(-12F, -24F, 4F, 1, 8, 2);
        paint.addBox(11F, -24F, 4F, 1, 8, 2);

        trim = part();
        trim.addBox(-14F, -10F, -28F, 28, 4, 2);
        trim.addBox(-14F, -10F, 26F, 28, 4, 2);
        trim.addBox(-6F, -12F, -27F, 12, 2, 1);
        trim.addBox(-16F, -18F, -8F, 3, 3, 2);
        trim.addBox(13F, -18F, -8F, 3, 3, 2);
        trim.addBox(-15F, -12F, -21F, 2, 2, 12);
        trim.addBox(13F, -12F, -21F, 2, 2, 12);
        trim.addBox(-15F, -12F, 9F, 2, 2, 12);
        trim.addBox(13F, -12F, 9F, 2, 2, 12);
        trim.addBox(-9F, -21F, 6F, 7, 6, 2);
        trim.addBox(2F, -21F, 6F, 7, 6, 2);
        trim.addBox(3F, -19F, -5F, 6, 5, 1);

        chrome = part();
        chrome.addBox(-5F, -11.5F, -27.5F, 10, 1, 1);
        chrome.addBox(-13.5F, -14F, -1F, 1, 1, 4);
        chrome.addBox(12.5F, -14F, -1F, 1, 1, 4);
        chrome.addBox(-9F, -8F, 27F, 3, 2, 3);

        lamps = part();
        lamps.addBox(-12F, -12.5F, -27F, 5, 2, 1);
        lamps.addBox(7F, -12.5F, -27F, 5, 2, 1);
        tails = part();
        tails.addBox(-12F, -13F, 26F, 5, 3, 1);
        tails.addBox(7F, -13F, 26F, 5, 3, 1);

        glass = part();
        glass.addBox(-10F, -24F, -4F, 20, 8, 1);
        glass.addBox(-10F, -24F, 12F, 20, 8, 1);
        glass.addBox(-11.5F, -24F, -1F, 1, 8, 12);
        glass.addBox(10.5F, -24F, -1F, 1, 8, 12);

        for (int i = 0; i < 4; i++) {
            float x = i % 2 == 0 ? -14.5F : 14.5F;
            float z = i < 2 ? -15F : 15F;
            tires[i] = part();
            tires[i].addBox(-2F, -5F, -3F, 4, 10, 6);
            tires[i].addBox(-2F, -3F, -5F, 4, 6, 10);
            tires[i].addBox(-1.9F, -4F, -4F, 4, 8, 8);
            tires[i].setRotationPoint(x, -5F, z);
            hubs[i] = part();
            hubs[i].addBox(-2.5F, -2F, -2F, 5, 4, 4);
            hubs[i].setRotationPoint(x, -5F, z);
        }
    }

    private ModelRenderer part() {
        return new ModelRenderer(model, 0, 0);
    }

    private void draw(String texture, ModelRenderer... parts) {
        bindTexture(new ResourceLocation(UndergroundMod.MODID, "textures/entity/car_" + texture + ".png"));
        for (ModelRenderer part : parts) {
            part.render(0.0625F);
        }
    }

    @Override
    public void doRender(EntityCar car, double x, double y, double z, float yaw, float partialTicks) {
        float angle = car.prevWheelAngle + (car.wheelAngle - car.prevWheelAngle) * partialTicks;
        for (int i = 0; i < 4; i++) {
            tires[i].rotateAngleX = angle;
            hubs[i].rotateAngleX = angle;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.rotate(180F - yaw, 0F, 1F, 0F);
        GlStateManager.scale(-1F, -1F, 1F);
        draw("body", paint);
        draw("wheel", trim);
        draw("wheel", tires);
        draw("chrome", chrome);
        draw("chrome", hubs);
        draw("lamp", lamps);
        draw("tail", tails);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        draw("glass", glass);
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        super.doRender(car, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityCar car) {
        return new ResourceLocation(UndergroundMod.MODID, "textures/entity/car_body.png");
    }
}
