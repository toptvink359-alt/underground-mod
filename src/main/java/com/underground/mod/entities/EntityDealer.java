package com.underground.mod.entities;

import com.underground.mod.common.ModRegistry;
import com.underground.mod.plants.Strain;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Торговец: стандартное окно обмена Minecraft, валюта — изумруды. */
public class EntityDealer extends EntityCreature implements IMerchant {
    private EntityPlayer customer;
    private MerchantRecipeList recipes;

    public EntityDealer(World world) {
        super(world);
        setSize(0.6F, 1.95F);
        enablePersistence();
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIWatchClosest(this, EntityPlayer.class, 8F));
    }

    @Override
    protected boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (!isEntityAlive() || customer != null) {
            return false;
        }
        if (!world.isRemote) {
            setCustomer(player);
            player.displayVillagerTradeGui(this);
        }
        return true;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        // Освобождаем торговца, когда окно закрыто или игрок ушёл.
        if (!world.isRemote && customer != null
                && (customer.openContainer == customer.inventoryContainer || getDistanceSq(customer) > 64D)) {
            customer = null;
        }
    }

    @Override
    public void setCustomer(@Nullable EntityPlayer player) {
        customer = player;
    }

    @Override
    @Nullable
    public EntityPlayer getCustomer() {
        return customer;
    }

    @Override
    public MerchantRecipeList getRecipes(EntityPlayer player) {
        if (recipes == null) {
            recipes = new MerchantRecipeList();
            for (Strain strain : Strain.values()) {
                sell(ModRegistry.SEEDS.get(strain), 2, 3);
            }
            sell(ModRegistry.moonEssence, 4, 2);
            sell(ModRegistry.emberSalt, 4, 2);
            sell(ModRegistry.frostLeaf, 4, 2);
            sell(ModRegistry.antidote, 1, 6);
            sell(ModRegistry.fuelCan, 1, 4);
            buy(ModRegistry.rollEmerald, 2, 3);
            buy(ModRegistry.rollNight, 2, 5);
            buy(ModRegistry.rollSun, 2, 2);
            buy(ModRegistry.crystal, 1, 8);
            buy(ModRegistry.pureDust, 1, 14);
        }
        return recipes;
    }

    private void sell(Item item, int count, int price) {
        recipes.add(new MerchantRecipe(new ItemStack(Items.EMERALD, price), ItemStack.EMPTY,
                new ItemStack(item, count), 0, 999999));
    }

    private void buy(Item item, int count, int price) {
        recipes.add(new MerchantRecipe(new ItemStack(item, count), ItemStack.EMPTY,
                new ItemStack(Items.EMERALD, price), 0, 999999));
    }

    @Override
    public void setRecipes(@Nullable MerchantRecipeList list) {
        recipes = list;
    }

    @Override
    public void useRecipe(MerchantRecipe recipe) {
        recipe.incrementToolUses();
        playSound(SoundEvents.ENTITY_VILLAGER_YES, 1F, 0.7F);
    }

    @Override
    public void verifySellingItem(ItemStack stack) {
    }

    @Override
    public World getWorld() {
        return world;
    }

    @Override
    public BlockPos getPos() {
        return new BlockPos(this);
    }
}
