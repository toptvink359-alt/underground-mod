package com.underground.mod.inventory;

import com.underground.mod.vehicles.EntityCar;
import com.underground.mod.vehicles.Stash;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerStash extends ContainerBase {
    private final EntityCar car;
    public final Stash stash;

    public ContainerStash(InventoryPlayer player, EntityCar car, Stash stash) {
        this.car = car;
        this.stash = stash;
        int columns = Math.min(9, stash.size);
        for (int i = 0; i < stash.size; i++) {
            int x = 8 + (9 - columns) * 9 + (i % 9) * 18;
            addSlotToContainer(new SlotItemHandler(car.inventory, stash.start + i, x, 18 + (i / 9) * 18));
        }
        addPlayerSlots(player);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return !car.isDead && player.getDistanceSq(car) <= 64;
    }
}
