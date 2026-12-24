package com.underground.mod.gui;

import com.underground.mod.inventory.ContainerMachine;
import com.underground.mod.inventory.ContainerStash;
import com.underground.mod.machines.TileEntityMachine;
import com.underground.mod.vehicles.EntityCar;
import com.underground.mod.vehicles.Stash;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    public static final int MACHINE = 0;
    public static final int STASH = 1;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == MACHINE) {
            TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
            return te instanceof TileEntityMachine
                    ? new ContainerMachine(player.inventory, (TileEntityMachine) te) : null;
        }
        // Для тайника: x — id машины, y — номер тайника.
        Entity entity = world.getEntityByID(x);
        return entity instanceof EntityCar
                ? new ContainerStash(player.inventory, (EntityCar) entity, Stash.values()[y]) : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        Object container = getServerGuiElement(id, player, world, x, y, z);
        if (container instanceof ContainerMachine) {
            return new GuiMachine((ContainerMachine) container);
        }
        if (container instanceof ContainerStash) {
            return new GuiStash((ContainerStash) container);
        }
        return null;
    }
}
