package com.thirstwastaken2.travelersbackpack;

import com.thirstwastaken2.data.ThirstManager;
import com.thirstwastaken2.neoforge.WaterContainerFluids;
import com.thirstwastaken2.neoforge.WaterFluids;
import com.thirstwastaken2.platform.Vanilla;
import com.thirstwastaken2.purity.WaterPurity;
import com.tiviacz.travelersbackpack.api.event.HoseEvent;
import com.tiviacz.travelersbackpack.init.ModFluids;
import com.tiviacz.travelersbackpack.util.FluidStackHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;

/** The hose of a Traveler's Backpack, through the mod's own events (issue #70). */
final class HoseWater {
    private HoseWater() { }

    static void register() {
        NeoForge.EVENT_BUS.addListener(HoseEvent.PickUp.class, HoseWater::pickUp);
        NeoForge.EVENT_BUS.addListener(HoseEvent.Drink.class, HoseWater::drink);
    }

    /** Sampled before the source block is taken. Runs on both sides, as the hose fills its tank on both. */
    private static void pickUp(HoseEvent.PickUp event) {
        FluidStack fluid = event.getFluid();
        if (!WaterFluids.isWater(fluid)) return;
        event.setFluid(WaterFluids.stamp(fluid.copy(), WaterPurity.sampleAt(event.getLevel(), event.getPos())));
    }

    /**
     * One drink through the hose is one serving, a bottle's worth, and quenches as that bottle would. The
     * backpack would take a whole bucket for it. A potion in the tank is drunk as the potion it came from.
     */
    private static void drink(HoseEvent.Drink event) {
        if (event.isCanceled()) return;
        FluidStack fluid = event.getFluid();
        ItemStack drunk;
        if (WaterFluids.isWater(fluid)) {
            event.setAmount(WaterContainerFluids.SERVING);
            drunk = WaterPurity.setQuality(Vanilla.waterBottle(), WaterFluids.quality(fluid));
        } else if (fluid.is(ModFluids.POTION_FLUID.get())) {
            drunk = FluidStackHelper.getItemStackFromFluidStack(fluid);
        } else {
            return;
        }
        if (!event.getLevel().isClientSide()) ThirstManager.drinkItem(event.getPlayer(), drunk);
    }
}
