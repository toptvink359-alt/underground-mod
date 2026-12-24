package com.underground.mod.common;

import com.underground.mod.blocks.BlockPlanter;
import com.underground.mod.items.ItemBud;
import com.underground.mod.main.UndergroundMod;
import com.underground.mod.plants.BlockStrain;
import com.underground.mod.plants.Strain;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = UndergroundMod.MODID)
public final class ModRegistry {
    public static final CreativeTabs TAB = new CreativeTabs(UndergroundMod.MODID) {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(BUDS.get(Strain.NIGHT));
        }
    };

    public static final List<Item> ITEMS = new ArrayList<>();
    public static final Map<Strain, BlockStrain> PLANTS = new EnumMap<>(Strain.class);
    public static final Map<Strain, Item> SEEDS = new EnumMap<>(Strain.class);
    public static final Map<Strain, Item> BUDS = new EnumMap<>(Strain.class);

    public static BlockPlanter planter;
    public static Item fertilizer;

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        planter = new BlockPlanter();
        setup(planter, "planter");
        planter.setCreativeTab(TAB);
        event.getRegistry().register(planter);

        for (Strain strain : Strain.values()) {
            BlockStrain plant = new BlockStrain(strain);
            setup(plant, "plant_" + strain.id);
            PLANTS.put(strain, plant);
            event.getRegistry().register(plant);
        }
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        add(new ItemBlock(planter), "planter");
        fertilizer = add(new Item(), "fertilizer");
        for (Strain strain : Strain.values()) {
            SEEDS.put(strain, add(new ItemSeeds(PLANTS.get(strain), planter), "seeds_" + strain.id));
            BUDS.put(strain, add(new ItemBud(), "bud_" + strain.id));
        }
        for (Item item : ITEMS) {
            event.getRegistry().register(item);
        }
    }

    private static void setup(Block block, String name) {
        block.setRegistryName(UndergroundMod.MODID, name);
        block.setUnlocalizedName(UndergroundMod.MODID + "." + name);
    }

    private static Item add(Item item, String name) {
        item.setRegistryName(UndergroundMod.MODID, name);
        item.setUnlocalizedName(UndergroundMod.MODID + "." + name);
        item.setCreativeTab(TAB);
        ITEMS.add(item);
        return item;
    }

    private ModRegistry() {
    }
}
