package com.underground.mod.plants;

import com.underground.mod.blocks.BlockPlanter;
import com.underground.mod.common.ModRegistry;
import com.underground.mod.items.ItemBud;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

public class BlockStrain extends BlockCrops {
    private final Strain strain;

    public BlockStrain(Strain strain) {
        this.strain = strain;
    }

    @Override
    protected boolean canSustainBush(IBlockState state) {
        return state.getBlock() instanceof BlockPlanter;
    }

    @Override
    public boolean canBlockStay(World world, BlockPos pos, IBlockState state) {
        return canSustainBush(world.getBlockState(pos.down()));
    }

    @Override
    protected Item getSeed() {
        return ModRegistry.SEEDS.get(strain);
    }

    @Override
    protected Item getCrop() {
        return ModRegistry.BUDS.get(strain);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        checkAndDropBlock(world, pos, state);
        if (world.isRemote || !world.isAreaLoaded(pos, 1) || world.getBlockState(pos).getBlock() != this) {
            return;
        }
        IBlockState soil = world.getBlockState(pos.down());
        if (!(soil.getBlock() instanceof BlockPlanter) || isMaxAge(state)
                || world.getLightFromNeighbors(pos.up()) < 9) {
            return;
        }
        int water = soil.getValue(BlockPlanter.WATER);
        boolean fertilized = soil.getValue(BlockPlanter.FERTILIZED);
        if (water == 0 || rand.nextInt(fertilized ? Math.max(2, strain.growthChance / 2) : strain.growthChance) != 0) {
            return;
        }
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntityStrain) {
            int points = water * 20 + (fertilized ? 20 : 0) + (hasGreenhouseRoof(world, pos) ? 20 : 0);
            ((TileEntityStrain) te).record(points);
        }
        world.setBlockState(pos, withAge(getAge(state) + 1), 2);
        if (rand.nextInt(3) == 0) {
            world.setBlockState(pos.down(), soil.withProperty(BlockPlanter.WATER, water - 1), 2);
        }
    }

    /** Теплица: стекло над растением не выше четырёх блоков. */
    private boolean hasGreenhouseRoof(World world, BlockPos pos) {
        for (int dy = 1; dy <= 4; dy++) {
            Block block = world.getBlockState(pos.up(dy)).getBlock();
            if (block == Blocks.GLASS || block == Blocks.STAINED_GLASS) {
                return true;
            }
        }
        return false;
    }

    /** Костная мука не действует: растению нужен уход. */
    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        return false;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityStrain();
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : RANDOM;
        if (!isMaxAge(state)) {
            drops.add(new ItemStack(getSeed()));
            return;
        }
        TileEntity te = world.getTileEntity(pos);
        int care = te instanceof TileEntityStrain ? ((TileEntityStrain) te).averageCare() : 0;
        int quality = MathHelper.clamp(care + strain.qualityBonus, 1, 100);

        ItemStack buds = new ItemStack(getCrop(), strain.baseYield + rand.nextInt(2));
        ItemBud.setQuality(buds, quality);
        drops.add(buds);
        drops.add(new ItemStack(getSeed(), 1 + rand.nextInt(2)));
    }

    // Откладываем удаление блока, чтобы TileEntity был доступен в getDrops.
    @Override
    public boolean removedByPlayer(IBlockState state, World world, BlockPos pos,
                                   EntityPlayer player, boolean willHarvest) {
        return willHarvest || super.removedByPlayer(state, world, pos, player, false);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, BlockPos pos, IBlockState state,
                             @Nullable TileEntity te, ItemStack tool) {
        super.harvestBlock(world, player, pos, state, te, tool);
        world.setBlockToAir(pos);
    }
}
