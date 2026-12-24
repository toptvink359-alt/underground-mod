package com.underground.mod.machines;

import com.underground.mod.common.ModRegistry;
import com.underground.mod.items.ItemBud;
import com.underground.mod.recipes.MachineRecipe;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;

public class TileEntityMachine extends TileEntity implements ITickable {
    public static final int FIELDS = 6;

    /** Слоты: 0 и 1 — сырьё, 2 — результат. */
    public final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };

    private MachineType type = MachineType.TABLE;
    private int progress;
    private int total;
    private int goodTicks;
    private int temperature = 20;
    private int target = 20;
    private boolean running;

    public TileEntityMachine() {
    }

    public TileEntityMachine(MachineType type) {
        this.type = type;
    }

    public void pressButton(int id) {
        if (id == 0) {
            running = !running;
        } else if (id == 1) {
            target = Math.max(0, target - 10);
        } else if (id == 2) {
            target = Math.min(100, target + 10);
        }
        markDirty();
    }

    @Override
    public void update() {
        if (world.isRemote) {
            return;
        }
        if (world.getTotalWorldTime() % 5 == 0 && temperature != target) {
            temperature += temperature < target ? 1 : -1;
            markDirty();
        }
        ItemStack a = inventory.getStackInSlot(0);
        ItemStack b = inventory.getStackInSlot(1);
        MachineRecipe recipe = MachineRecipe.find(type, a, b);
        if (recipe == null) {
            progress = 0;
            goodTicks = 0;
            total = 0;
            return;
        }
        if (total != recipe.time) {
            progress = 0;
            goodTicks = 0;
            total = recipe.time;
        }
        if (!running) {
            return;
        }
        ItemStack output = inventory.getStackInSlot(2);
        // Ждём, пока в результате хватит места под любой исход.
        if (output.getCount() + recipe.count > 64) {
            return;
        }
        if (progress < total) {
            progress++;
            if (temperature >= recipe.minTemp && temperature <= recipe.maxTemp) {
                goodTicks++;
            }
            markDirty();
            return;
        }
        finish(recipe, a, b);
    }

    private void finish(MachineRecipe recipe, ItemStack a, ItemStack b) {
        int process = goodTicks * 100 / total;
        int input = 0;
        int counted = 0;
        for (ItemStack stack : new ItemStack[]{a, b}) {
            if (stack.getItem() instanceof ItemBud) {
                input += ItemBud.getQuality(stack);
                counted++;
            }
        }
        int quality = counted == 0 ? process : (process + input / counted) / 2;
        if (type == MachineType.PURIFIER) {
            quality += 10;
        }
        quality = Math.max(1, Math.min(100, quality + world.rand.nextInt(11) - 5));

        boolean failed = process < 40 || world.rand.nextInt(100) < (100 - process) / 4;
        ItemStack result = failed ? new ItemStack(ModRegistry.sludge) : new ItemStack(recipe.result, recipe.count);
        if (!failed && result.getItem() instanceof ItemBud) {
            ItemBud.setQuality(result, quality);
        }
        ItemStack output = inventory.getStackInSlot(2);
        if (!output.isEmpty() && !ItemHandlerHelper.canItemStacksStack(output, result)) {
            return;
        }
        inventory.insertItem(2, result, false);
        inventory.extractItem(0, 1, false);
        inventory.extractItem(1, 1, false);
        progress = 0;
        goodTicks = 0;
        world.playSound(null, pos, failed ? SoundEvents.BLOCK_FIRE_EXTINGUISH : SoundEvents.BLOCK_BREWING_STAND_BREW,
                SoundCategory.BLOCKS, 1F, 1F);
    }

    /** Значения для интерфейса: прогресс, всего, температура, цель, качество, запуск. */
    public int getField(int id) {
        switch (id) {
            case 0:
                return progress;
            case 1:
                return total;
            case 2:
                return temperature;
            case 3:
                return target;
            case 4:
                return progress == 0 ? 0 : goodTicks * 100 / progress;
            default:
                return running ? 1 : 0;
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        inventory.deserializeNBT(tag.getCompoundTag("Items"));
        type = MachineType.values()[tag.getInteger("Type")];
        progress = tag.getInteger("Progress");
        total = tag.getInteger("Total");
        goodTicks = tag.getInteger("Good");
        temperature = tag.getInteger("Temperature");
        target = tag.getInteger("Target");
        running = tag.getBoolean("Running");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("Items", inventory.serializeNBT());
        tag.setInteger("Type", type.ordinal());
        tag.setInteger("Progress", progress);
        tag.setInteger("Total", total);
        tag.setInteger("Good", goodTicks);
        tag.setInteger("Temperature", temperature);
        tag.setInteger("Target", target);
        tag.setBoolean("Running", running);
        return tag;
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }
}
