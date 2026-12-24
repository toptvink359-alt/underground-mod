package com.underground.mod.client;

import com.underground.mod.effects.ModEffects;
import com.underground.mod.main.UndergroundMod;
import com.underground.mod.vehicles.EntityCar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Random;

@Mod.EventBusSubscriber(modid = UndergroundMod.MODID, value = Side.CLIENT)
public final class ScreenEffects {
    private static final int[] TINTS = {0x2233AA33, 0x30662299, 0x28CC9911};
    private static final Random RANDOM = new Random();
    private static String shader;

    @SubscribeEvent
    public static void overlay(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || player == null) {
            return;
        }
        int width = event.getResolution().getScaledWidth();
        int height = event.getResolution().getScaledHeight();
        float time = player.ticksExisted + event.getPartialTicks();
        float pulse = 0.5F + 0.5F * MathHelper.sin(time * 0.25F);

        PotionEffect haze = player.getActivePotionEffect(ModEffects.haze);
        if (haze != null) {
            Gui.drawRect(0, 0, width, height, TINTS[haze.getAmplifier() % TINTS.length]);
            frame(width, height, 0x226622, 0.5F + 0.5F * MathHelper.sin(time * 0.04F));
        }
        if (player.isPotionActive(ModEffects.crystalHigh)) {
            frame(width, height, 0x1199FF, pulse);
            for (int i = 0; i < 14; i++) {
                int y = RANDOM.nextInt(height);
                int length = 20 + RANDOM.nextInt(60);
                int x = RANDOM.nextBoolean() ? 0 : width - length;
                Gui.drawRect(x, y, x + length, y + 1, 0x66AAEEFF);
            }
        }
        if (player.isPotionActive(ModEffects.dustHigh)) {
            frame(width, height, 0xFFFFFF, pulse);
            for (int i = 0; i < 40; i++) {
                int x = RANDOM.nextInt(width);
                int y = RANDOM.nextInt(height);
                Gui.drawRect(x, y, x + 2, y + 2, 0x99FFFFFF);
            }
        }
        if (player.isPotionActive(ModEffects.psychosis)) {
            Gui.drawRect(0, 0, width, height, 0x33200000);
            frame(width, height, 0x990000, pulse);
            frame(width, height, 0x000000, 1F - pulse);
        }
        if (player.getRidingEntity() instanceof EntityCar) {
            int fuel = ((EntityCar) player.getRidingEntity()).getFuel();
            Gui.drawRect(9, height - 21, 111, height - 11, 0xAA000000);
            Gui.drawRect(10, height - 20, 10 + fuel * 100 / EntityCar.MAX_FUEL, height - 12, 0xFFDD8822);
            mc.fontRenderer.drawStringWithShadow(I18n.format("gui.underground.fuel",
                    fuel * 100 / EntityCar.MAX_FUEL), 10, height - 32, 0xFFFFFF);
        }
        GlStateManager.color(1F, 1F, 1F, 1F);
    }

    private static void frame(int width, int height, int rgb, float strength) {
        int step = Math.max(3, height / 40);
        for (int i = 0; i < 7; i++) {
            int alpha = (int) ((7 - i) * 16 * (0.4F + 0.6F * strength));
            int color = alpha << 24 | rgb;
            int a = i * step;
            int b = a + step;
            Gui.drawRect(a, a, width - a, b, color);
            Gui.drawRect(a, height - b, width - a, height - a, color);
            Gui.drawRect(a, b, b, height - b, color);
            Gui.drawRect(width - b, b, width - a, height - b, color);
        }
    }

    @SubscribeEvent
    public static void fov(EntityViewRenderEvent.FOVModifier event) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player == null) {
            return;
        }
        float time = player.ticksExisted + (float) event.getRenderPartialTicks();
        float factor = 1F;
        if (player.isPotionActive(ModEffects.haze)) {
            factor += 0.08F * MathHelper.sin(time * 0.05F);
        }
        if (player.isPotionActive(ModEffects.crystalHigh)) {
            factor += 0.12F + 0.04F * MathHelper.sin(time * 0.5F);
        }
        if (player.isPotionActive(ModEffects.dustHigh)) {
            factor += 0.22F;
        }
        if (player.isPotionActive(ModEffects.psychosis)) {
            factor += 0.2F * MathHelper.sin(time * 0.12F);
        }
        event.setFOV(event.getFOV() * factor);
    }

    @SubscribeEvent
    public static void sway(EntityViewRenderEvent.CameraSetup event) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player == null) {
            return;
        }
        float time = player.ticksExisted + (float) event.getRenderPartialTicks();
        float roll = 0F;
        if (player.isPotionActive(ModEffects.crash) || player.isPotionActive(ModEffects.blur)) {
            roll += 3F * MathHelper.sin(time * 0.07F);
        }
        if (player.isPotionActive(ModEffects.psychosis)) {
            roll += 12F * MathHelper.sin(time * 0.09F);
        }
        if (player.isPotionActive(ModEffects.crystalHigh)) {
            roll += 0.8F * MathHelper.sin(time * 2.3F);
        }
        event.setRoll(event.getRoll() + roll);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (event.phase != TickEvent.Phase.END || player == null || mc.isGamePaused()) {
            return;
        }
        particles(mc, player);
        if (player.ticksExisted % 16 == 0 && (player.isPotionActive(ModEffects.crystalHigh)
                || player.isPotionActive(ModEffects.dustHigh) || player.isPotionActive(ModEffects.psychosis))) {
            player.playSound(SoundEvents.BLOCK_NOTE_BASEDRUM, 1F, 0.5F);
        }
        if (!OpenGlHelper.shadersSupported) {
            return;
        }
        String wanted = player.isPotionActive(ModEffects.psychosis) ? "wobble"
                : player.isPotionActive(ModEffects.dustHigh) ? "phosphor"
                : player.isPotionActive(ModEffects.crystalHigh) ? "deconverge"
                : player.isPotionActive(ModEffects.withdrawal) ? "desaturate"
                : player.isPotionActive(ModEffects.blur) ? "blur" : null;
        if (wanted == null) {
            if (shader != null) {
                mc.entityRenderer.stopUseShader();
                shader = null;
            }
        } else if (!wanted.equals(shader) || !mc.entityRenderer.isShaderActive()) {
            mc.entityRenderer.loadShader(new ResourceLocation("shaders/post/" + wanted + ".json"));
            shader = wanted;
        }
    }

    private static void particles(Minecraft mc, EntityPlayerSP player) {
        EnumParticleTypes type = player.isPotionActive(ModEffects.crystalHigh) ? EnumParticleTypes.CRIT_MAGIC
                : player.isPotionActive(ModEffects.dustHigh) ? EnumParticleTypes.FIREWORKS_SPARK
                : player.isPotionActive(ModEffects.haze) ? EnumParticleTypes.VILLAGER_HAPPY : null;
        if (type == null) {
            return;
        }
        for (int i = 0; i < 2; i++) {
            mc.world.spawnParticle(type, player.posX + (RANDOM.nextDouble() - 0.5D) * 8D,
                    player.posY + RANDOM.nextDouble() * 3D,
                    player.posZ + (RANDOM.nextDouble() - 0.5D) * 8D, 0D, 0.02D, 0D);
        }
    }

    private ScreenEffects() {
    }
}
