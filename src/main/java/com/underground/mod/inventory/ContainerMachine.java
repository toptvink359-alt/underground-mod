package com.underground.mod.inventory;

import com.underground.mod.machines.TileEntityMachine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

import javax.annotation.Nonnull;

public class ContainerMachine extends ContainerBase {
    private final TileEntityMachine machine;
    public final int[] fields = new int[TileEntityMachine.FIELDS];

    public ContainerMachine(InventoryPlayer player, TileEntityMachine machine) {
        this.machine = machine;
        addSlotToContainer(new SlotItemHandler(machine.inventory, 0, 26, 22));
        addSlotToContainer(new SlotItemHandler(machine.inventory, 1, 26, 46));
        addSlotToContainer(new SlotItemHandler(machine.inventory, 2, 134, 34) {
            @Override
            public boolean isItemValid(@Nonnull ItemStack stack) {
                return false;
            }
        });
        addPlayerSlots(player);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return !machine.isInvalid() && player.getDistanceSqToCenter(machine.getPos()) <= 64;
    }

    /** Кнопки: стандартный пакет Minecraft, своя сеть не нужна. */
    @Override
    public boolean enchantItem(EntityPlayer player, int id) {
        machine.pressButton(id);
        return true;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (IContainerListener listener : listeners) {
            for (int i = 0; i < fields.length; i++) {
                listener.sendWindowProperty(this, i, machine.getField(i));
            }
        }
    }

    @Override
    public void updateProgressBar(int id, int data) {
        if (id >= 0 && id < fields.length) {
            fields[id] = data;
        }
    }
}
