package com.underground.mod.client;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Видение: не имеет урона и столкновений, медленно плывёт к игроку. */
public class EntityDemon extends Entity {
    public EntityDemon(World world) {
        super(world);
        setSize(0.8F, 2.4F);
        noClip = true;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        EntityPlayer player = world.getClosestPlayerToEntity(this, 32D);
        if (player == null) {
            return;
        }
        double dx = player.posX - posX;
        double dz = player.posZ - posZ;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length > 0.1D) {
            setPosition(posX + dx / length * 0.06D, player.posY + MathHelper.sin(ticksExisted * 0.15F) * 0.2D,
                    posZ + dz / length * 0.06D);
            rotationYaw = (float) (MathHelper.atan2(dz, dx) * 180D / Math.PI) - 90F;
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
    }
}
