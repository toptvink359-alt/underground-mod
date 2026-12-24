package com.underground.mod.client;

import com.underground.mod.effects.ModEffects;
import com.underground.mod.main.UndergroundMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Галлюцинации существуют только на клиенте: другие игроки их не видят. */
@Mod.EventBusSubscriber(modid = UndergroundMod.MODID, value = Side.CLIENT)
public final class Hallucinations {
    private static final Random RANDOM = new Random();
    private static final List<Entity> GHOSTS = new ArrayList<>();
    private static WorldClient world;
    private static int nextId = -900000;
    private static int age;
    private static int savedView = -1;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.isGamePaused()) {
            return;
        }
        EntityPlayerSP player = mc.player;
        if (player == null || mc.world != world || !player.isPotionActive(ModEffects.psychosis)) {
            stop(mc);
            world = mc.world;
            if (player == null || !player.isPotionActive(ModEffects.psychosis)) {
                return;
            }
        }
        age++;
        if (age % 300 == 1) {
            spawnDouble(mc, player);
        }
        // Взгляд на себя со стороны: камера уходит от первого лица на четыре секунды.
        if (age % 240 == 60) {
            savedView = mc.gameSettings.thirdPersonView;
            mc.gameSettings.thirdPersonView = RANDOM.nextBoolean() ? 1 : 2;
        } else if (age % 240 == 140) {
            restoreView(mc);
        }
        if (age % 30 == 10 && demons() < 5) {
            spawnDemon(mc, player);
        }
        for (int i = GHOSTS.size() - 1; i >= 0; i--) {
            Entity ghost = GHOSTS.get(i);
            if (ghost instanceof EntityDemon && ghost.getDistanceSq(player) < 3D) {
                play(mc, ghost, 1.6F);
                mc.world.removeEntityFromWorld(ghost.getEntityId());
                GHOSTS.remove(i);
            }
        }
    }

    private static int demons() {
        int count = 0;
        for (Entity ghost : GHOSTS) {
            if (ghost instanceof EntityDemon) {
                count++;
            }
        }
        return count;
    }

    private static void spawnDouble(Minecraft mc, EntityPlayerSP player) {
        for (int i = GHOSTS.size() - 1; i >= 0; i--) {
            if (GHOSTS.get(i) instanceof EntityOtherPlayerMP) {
                mc.world.removeEntityFromWorld(GHOSTS.remove(i).getEntityId());
            }
        }
        EntityOtherPlayerMP copy = new EntityOtherPlayerMP(mc.world, player.getGameProfile());
        float rad = player.rotationYaw * 0.017453292F;
        float yaw = player.rotationYaw + 180F;
        copy.setPositionAndRotation(player.posX - MathHelper.sin(rad) * 3D, player.posY,
                player.posZ + MathHelper.cos(rad) * 3D, yaw, 0F);
        copy.rotationYawHead = yaw;
        copy.renderYawOffset = yaw;
        add(mc, copy);
        play(mc, copy, 0.5F);
    }

    private static void spawnDemon(Minecraft mc, EntityPlayerSP player) {
        EntityDemon demon = new EntityDemon(mc.world);
        double angle = RANDOM.nextDouble() * Math.PI * 2D;
        double distance = 5D + RANDOM.nextDouble() * 5D;
        demon.setPosition(player.posX + Math.cos(angle) * distance, player.posY,
                player.posZ + Math.sin(angle) * distance);
        add(mc, demon);
        play(mc, demon, 0.6F);
    }

    private static void add(Minecraft mc, Entity entity) {
        int id = nextId--;
        mc.world.addEntityToWorld(id, entity);
        GHOSTS.add(entity);
    }

    private static void play(Minecraft mc, Entity at, float pitch) {
        mc.world.playSound(at.posX, at.posY, at.posZ, SoundEvents.ENTITY_GHAST_AMBIENT,
                SoundCategory.HOSTILE, 0.8F, pitch, false);
    }

    private static void restoreView(Minecraft mc) {
        if (savedView >= 0) {
            mc.gameSettings.thirdPersonView = savedView;
            savedView = -1;
        }
    }

    private static void stop(Minecraft mc) {
        if (mc.world != null && mc.world == world) {
            for (Entity ghost : GHOSTS) {
                mc.world.removeEntityFromWorld(ghost.getEntityId());
            }
        }
        GHOSTS.clear();
        restoreView(mc);
        age = 0;
    }

    private Hallucinations() {
    }
}
