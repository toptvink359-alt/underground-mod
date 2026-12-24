package com.underground.mod.plants;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Хранит историю ухода за растением. Сохраняется вместе с миром. */
public class TileEntityStrain extends TileEntity {
    private int checks;
    private int score;

    /** points: от 0 до 100 за одну проверку роста. */
    public void record(int points) {
        checks++;
        score += points;
        markDirty();
    }

    public int averageCare() {
        return checks == 0 ? 0 : score / checks;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        checks = tag.getInteger("Checks");
        score = tag.getInteger("Score");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Checks", checks);
        tag.setInteger("Score", score);
        return tag;
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }
}
