package com.underground.mod.client;

import com.underground.mod.effects.ModEffects;
import com.underground.mod.main.UndergroundMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = UndergroundMod.MODID, value = Side.CLIENT)
public final class ScreenEffects {
    private static final int[] TINTS = {0x2233AA33, 0x22662299, 0x22CC9911, 0x1888CCFF};
    private static boolean blurLoaded;

    @SubscribeEvent
    public static void tint(RenderGameOverlayEvent.Post event) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || player == null) {
            return;
        }
        PotionEffect haze = player.getActivePotionEffect(ModEffects.haze);
        if (haze != null) {
            Gui.drawRect(0, 0, event.getResolution().getScaledWidth(),
                    event.getResolution().getScaledHeight(), TINTS[haze.getAmplifier() % TINTS.length]);
            GlStateManager.color(1F, 1F, 1F, 1F);
        }
    }

    @SubscribeEvent
    public static void fov(EntityViewRenderEvent.FOVModifier event) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player != null && player.isPotionActive(ModEffects.haze)) {
            float wave = MathHelper.sin((player.ticksExisted + (float) event.getRenderPartialTicks()) * 0.05F);
            event.setFOV(event.getFOV() * (1F + 0.06F * wave));
        }
    }

    @SubscribeEvent
    public static void sway(EntityViewRenderEvent.CameraSetup event) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player != null && (player.isPotionActive(ModEffects.crash) || player.isPotionActive(ModEffects.blur))) {
            float time = player.ticksExisted + (float) event.getRenderPartialTicks();
            event.setRoll(event.getRoll() + 3F * MathHelper.sin(time * 0.07F));
        }
    }

    @SubscribeEvent
    public static void blur(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.player == null || !OpenGlHelper.shadersSupported) {
            return;
        }
        boolean wanted = mc.player.isPotionActive(ModEffects.blur);
        if (wanted && !mc.entityRenderer.isShaderActive()) {
            mc.entityRenderer.loadShader(new ResourceLocation("shaders/post/blur.json"));
            blurLoaded = true;
        } else if (!wanted && blurLoaded) {
            mc.entityRenderer.stopUseShader();
            blurLoaded = false;
        }
    }

    private ScreenEffects() {
    }
}
