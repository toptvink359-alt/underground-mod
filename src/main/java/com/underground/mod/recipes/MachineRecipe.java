package com.underground.mod.recipes;

import com.underground.mod.common.ModRegistry;
import com.underground.mod.machines.MachineType;
import com.underground.mod.plants.Strain;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Все рецепты фантастические и существуют только внутри игры. */
public class MachineRecipe {
    private static final List<MachineRecipe> ALL = new ArrayList<>();

    public final MachineType machine;
    public final Item first;
    public final Item second;
    public final Item result;
    public final int count;
    public final int minTemp;
    public final int maxTemp;
    public final int time;

    private MachineRecipe(MachineType machine, Item first, Item second, Item result, int count,
                          int minTemp, int maxTemp, int time) {
        this.machine = machine;
        this.first = first;
        this.second = second;
        this.result = result;
        this.count = count;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
        this.time = time;
    }

    private static void init() {
        Item[] rolls = {ModRegistry.rollEmerald, ModRegistry.rollNight, ModRegistry.rollSun};
        for (Strain strain : Strain.values()) {
            add(MachineType.TABLE, ModRegistry.BUDS.get(strain), Items.PAPER, rolls[strain.ordinal()], 2, 0, 100, 100);
        }
        add(MachineType.TABLE, ModRegistry.frostLeaf, Items.SUGAR, ModRegistry.frostPaste, 1, 0, 100, 160);
        add(MachineType.LAB, ModRegistry.moonEssence, ModRegistry.emberSalt, ModRegistry.rawCrystal, 2, 60, 80, 400);
        add(MachineType.LAB, ModRegistry.frostPaste, ModRegistry.moonEssence, ModRegistry.rawDust, 1, 30, 50, 500);
        add(MachineType.PURIFIER, ModRegistry.rawCrystal, Items.QUARTZ, ModRegistry.crystal, 1, 10, 30, 300);
        add(MachineType.PURIFIER, ModRegistry.rawDust, Items.COAL, ModRegistry.pureDust, 1, 40, 60, 300);
    }

    private static void add(MachineType machine, Item first, Item second, Item result, int count,
                            int min, int max, int time) {
        ALL.add(new MachineRecipe(machine, first, second, result, count, min, max, time));
    }

    public static MachineRecipe find(MachineType machine, ItemStack a, ItemStack b) {
        if (ALL.isEmpty()) {
            init();
        }
        for (MachineRecipe recipe : ALL) {
            if (recipe.machine == machine && a.getItem() == recipe.first && b.getItem() == recipe.second) {
                return recipe;
            }
        }
        return null;
    }
}
