package com.underground.mod.vehicles;

import com.underground.mod.common.ModRegistry;
import com.underground.mod.gui.GuiHandler;
import com.underground.mod.main.UndergroundMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

public class EntityCar extends Entity {
    /** Тики езды на полном баке (пять минут). */
    public static final int MAX_FUEL = 6000;
    private static final DataParameter<Integer> FUEL =
            EntityDataManager.createKey(EntityCar.class, DataSerializers.VARINT);

    public final ItemStackHandler inventory = new ItemStackHandler(Stash.TOTAL);
    public float wheelAngle;
    public float prevWheelAngle;

    private float speed;
    private double lastX;
    private double lastZ;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private float lerpYaw;

    public EntityCar(World world) {
        super(world);
        setSize(1.9F, 1.2F);
        stepHeight = 1.0F;
        preventEntitySpawning = true;
    }

    @Override
    protected void entityInit() {
        dataManager.register(FUEL, 0);
    }

    public int getFuel() {
        return dataManager.get(FUEL);
    }

    public void setFuel(int fuel) {
        dataManager.set(FUEL, MathHelper.clamp(fuel, 0, MAX_FUEL));
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isDead;
    }

    @Override
    @Nullable
    public AxisAlignedBB getCollisionBoundingBox() {
        return getEntityBoundingBox();
    }

    @Override
    public double getMountedYOffset() {
        return 0.2D;
    }

    @Override
    @Nullable
    public Entity getControllingPassenger() {
        return getPassengers().isEmpty() ? null : getPassengers().get(0);
    }

    @Override
    public EnumActionResult applyPlayerInteraction(EntityPlayer player, Vec3d vec, EnumHand hand) {
        if (hand != EnumHand.MAIN_HAND) {
            return EnumActionResult.PASS;
        }
        if (!world.isRemote) {
            ItemStack held = player.getHeldItem(hand);
            int refill = held.getItem() == ModRegistry.fuelCan ? 3000 : held.getItem() == Items.COAL ? 600 : 0;
            if (player.isSneaking()) {
                player.openGui(UndergroundMod.instance, GuiHandler.STASH, world,
                        getEntityId(), pick(vec).ordinal(), 0);
            } else if (refill > 0 && getFuel() < MAX_FUEL) {
                setFuel(getFuel() + refill);
                if (!player.capabilities.isCreativeMode) {
                    held.shrink(1);
                }
                playSound(SoundEvents.ITEM_BUCKET_FILL, 1F, 0.8F);
                player.sendStatusMessage(new TextComponentTranslation("message.underground.fuel",
                        getFuel() * 100 / MAX_FUEL), true);
            } else if (getPassengers().isEmpty()) {
                player.startRiding(this);
            }
        }
        return EnumActionResult.SUCCESS;
    }

    /** Выбирает тайник по месту клика относительно направления машины. */
    private Stash pick(Vec3d vec) {
        float rad = rotationYaw * 0.017453292F;
        double forward = -vec.x * MathHelper.sin(rad) + vec.z * MathHelper.cos(rad);
        double left = vec.x * MathHelper.cos(rad) + vec.z * MathHelper.sin(rad);
        if (vec.y < 0.55D && Math.abs(forward) > 0.35D) {
            if (forward > 0) {
                return left > 0 ? Stash.WHEEL_FL : Stash.WHEEL_FR;
            }
            return left > 0 ? Stash.WHEEL_BL : Stash.WHEEL_BR;
        }
        if (forward < -0.6D) {
            return Stash.TRUNK;
        }
        if (forward > 0.6D) {
            return Stash.HOOD;
        }
        return left > 0 ? Stash.SEAT_LEFT : Stash.SEAT_RIGHT;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        Entity attacker = source.getTrueSource();
        if (world.isRemote || isDead || !(attacker instanceof EntityPlayer) || isPassenger(attacker)) {
            return false;
        }
        for (int i = 0; i < inventory.getSlots(); i++) {
            InventoryHelper.spawnItemStack(world, posX, posY, posZ, inventory.getStackInSlot(i));
        }
        if (!((EntityPlayer) attacker).capabilities.isCreativeMode) {
            dropItem(ModRegistry.car, 1);
        }
        setDead();
        return true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        if (canPassengerSteer()) {
            lerpSteps = 0;
            drive();
        } else if (world.isRemote) {
            if (lerpSteps > 0) {
                setPosition(posX + (lerpX - posX) / lerpSteps, posY + (lerpY - posY) / lerpSteps,
                        posZ + (lerpZ - posZ) / lerpSteps);
                rotationYaw += MathHelper.wrapDegrees(lerpYaw - rotationYaw) / lerpSteps;
                lerpSteps--;
            }
        } else if (getPassengers().isEmpty()) {
            speed = 0;
            motionX = 0;
            motionZ = 0;
            motionY -= 0.04D;
            move(MoverType.SELF, motionX, motionY, motionZ);
        }

        if (world.isRemote) {
            float rad = rotationYaw * 0.017453292F;
            double forward = -(posX - prevPosX) * MathHelper.sin(rad) + (posZ - prevPosZ) * MathHelper.cos(rad);
            prevWheelAngle = wheelAngle;
            wheelAngle += (float) forward * 3F;
        } else {
            // Движение присылает клиент водителя, поэтому расход считаем по смещению.
            double dx = posX - lastX;
            double dz = posZ - lastZ;
            if (!getPassengers().isEmpty() && dx * dx + dz * dz > 0.0009D && getFuel() > 0) {
                setFuel(getFuel() - 1);
            }
            lastX = posX;
            lastZ = posZ;
        }
    }

    private void drive() {
        Entity driver = getControllingPassenger();
        float gas = 0;
        float turn = 0;
        if (driver instanceof EntityPlayer) {
            gas = getFuel() > 0 ? ((EntityPlayer) driver).moveForward : 0;
            turn = ((EntityPlayer) driver).moveStrafing;
        }
        speed = MathHelper.clamp(speed * 0.94F + gas * 0.04F, -0.2F, 0.6F);
        float steer = turn * 5F * MathHelper.clamp(speed * 4F, -1F, 1F);
        rotationYaw += steer;
        if (driver != null) {
            driver.rotationYaw += steer;
        }
        float rad = rotationYaw * 0.017453292F;
        motionX = -MathHelper.sin(rad) * speed;
        motionZ = MathHelper.cos(rad) * speed;
        motionY -= 0.04D;
        move(MoverType.SELF, motionX, motionY, motionZ);
        if (collidedHorizontally) {
            speed *= 0.5F;
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch,
                                             int increments, boolean teleport) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYaw = yaw;
        lerpSteps = 5;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        inventory.deserializeNBT(tag.getCompoundTag("Items"));
        setFuel(tag.getInteger("Fuel"));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setTag("Items", inventory.serializeNBT());
        tag.setInteger("Fuel", getFuel());
    }
}
