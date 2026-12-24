package com.underground.mod.blocks;

import com.underground.mod.common.ModRegistry;
import com.underground.mod.plants.BlockStrain;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;

public class BlockPlanter extends Block {
    public static final PropertyInteger WATER = PropertyInteger.create("water", 0, 3);
    public static final PropertyBool FERTILIZED = PropertyBool.create("fertilized");

    public BlockPlanter() {
        super(Material.WOOD);
        setHardness(1.5F);
        setSoundType(SoundType.WOOD);
        setDefaultState(blockState.getBaseState().withProperty(WATER, 0).withProperty(FERTILIZED, false));
    }

    @Override
    public boolean canSustainPlant(IBlockState state, IBlockAccess world, BlockPos pos,
                                   EnumFacing direction, IPlantable plantable) {
        return direction == EnumFacing.UP
                && plantable.getPlant(world, pos.up()).getBlock() instanceof BlockStrain;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem(hand);
        if (held.getItem() == Items.WATER_BUCKET && state.getValue(WATER) < 3) {
            if (!world.isRemote) {
                world.setBlockState(pos, state.withProperty(WATER, 3), 3);
                world.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 1F, 1F);
                if (!player.capabilities.isCreativeMode) {
                    player.setHeldItem(hand, new ItemStack(Items.BUCKET));
                }
            }
            return true;
        }
        if (held.getItem() == ModRegistry.fertilizer && !state.getValue(FERTILIZED)) {
            if (!world.isRemote) {
                world.setBlockState(pos, state.withProperty(FERTILIZED, true), 3);
                if (!player.capabilities.isCreativeMode) {
                    held.shrink(1);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, WATER, FERTILIZED);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(WATER) | (state.getValue(FERTILIZED) ? 4 : 0);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(WATER, meta & 3).withProperty(FERTILIZED, (meta & 4) != 0);
    }
}
