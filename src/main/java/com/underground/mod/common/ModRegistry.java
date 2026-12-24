package com.underground.mod.common;

import com.underground.mod.blocks.BlockPlanter;
import com.underground.mod.entities.EntityDealer;
import com.underground.mod.entities.ItemDealer;
import com.underground.mod.items.ItemAntidote;
import com.underground.mod.items.ItemBud;
import com.underground.mod.items.ItemDose;
import com.underground.mod.items.Substance;
import com.underground.mod.machines.BlockMachine;
import com.underground.mod.machines.MachineType;
import com.underground.mod.vehicles.EntityCar;
import com.underground.mod.vehicles.ItemCar;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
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
        public ItemStack createIcon() {
            return new ItemStack(BUDS.get(Strain.NIGHT));
        }
    };

    public static final List<Item> ITEMS = new ArrayList<>();
    public static final Map<Strain, BlockStrain> PLANTS = new EnumMap<>(Strain.class);
    public static final Map<Strain, Item> SEEDS = new EnumMap<>(Strain.class);
    public static final Map<Strain, Item> BUDS = new EnumMap<>(Strain.class);

    public static BlockPlanter planter;
    public static Item fertilizer;
    public static Item moonEssence, emberSalt, frostLeaf, frostPaste, rawCrystal, rawDust, sludge;
    public static Item rollEmerald, rollNight, rollSun, crystal, pureDust, car;
    public static Item antidote, fuelCan, dealerContract;
    public static final Map<MachineType, Block> MACHINES = new EnumMap<>(MachineType.class);

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        planter = new BlockPlanter();
        setup(planter, "planter");
        planter.setCreativeTab(TAB);
        event.getRegistry().register(planter);

        for (MachineType type : MachineType.values()) {
            Block machine = new BlockMachine(type);
            setup(machine, type.id);
            machine.setCreativeTab(TAB);
            MACHINES.put(type, machine);
            event.getRegistry().register(machine);
        }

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
        for (MachineType type : MachineType.values()) {
            add(new ItemBlock(MACHINES.get(type)), type.id);
        }
        moonEssence = add(new Item(), "moon_essence");
        emberSalt = add(new Item(), "ember_salt");
        frostLeaf = add(new Item(), "frost_leaf");
        frostPaste = add(new Item(), "frost_paste");
        rawCrystal = add(new ItemBud(), "raw_crystal");
        rawDust = add(new ItemBud(), "raw_dust");
        sludge = add(new Item(), "sludge");
        rollEmerald = dose(Substance.EMERALD);
        rollNight = dose(Substance.NIGHT);
        rollSun = dose(Substance.SUN);
        crystal = dose(Substance.CRYSTAL);
        pureDust = dose(Substance.DUST);
        car = add(new ItemCar(), "car");
        antidote = add(new ItemAntidote(), "antidote");
        fuelCan = add(new Item(), "fuel_can");
        dealerContract = add(new ItemDealer(), "dealer_contract");
        for (Item item : ITEMS) {
            event.getRegistry().register(item);
        }
    }

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        event.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityCar.class)
                .id(new ResourceLocation(UndergroundMod.MODID, "car"), 0)
                .name("underground.car")
                .tracker(80, 1, true)
                .build());
        event.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityDealer.class)
                .id(new ResourceLocation(UndergroundMod.MODID, "dealer"), 1)
                .name("underground.dealer")
                .tracker(64, 3, true)
                .build());
    }

    private static Item dose(Substance substance) {
        return add(new ItemDose(substance), substance.id);
    }

    private static void setup(Block block, String name) {
        block.setRegistryName(UndergroundMod.MODID, name);
        block.setTranslationKey(UndergroundMod.MODID + "." + name);
    }

    private static Item add(Item item, String name) {
        item.setRegistryName(UndergroundMod.MODID, name);
        item.setTranslationKey(UndergroundMod.MODID + "." + name);
        item.setCreativeTab(TAB);
        ITEMS.add(item);
        return item;
    }

    private ModRegistry() {
    }
}
