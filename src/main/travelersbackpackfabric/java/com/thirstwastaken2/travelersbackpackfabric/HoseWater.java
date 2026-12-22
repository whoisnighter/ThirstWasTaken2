package com.thirstwastaken2.travelersbackpackfabric;

import com.thirstwastaken2.data.ThirstManager;
import com.thirstwastaken2.fabric.WaterContainerStorage;
import com.thirstwastaken2.platform.Vanilla;
import com.thirstwastaken2.purity.WaterPurity;
import com.thirstwastaken2.purity.WaterQuality;
import com.tiviacz.travelersbackpack.api.event.HoseEvent;
import com.tiviacz.travelersbackpack.init.ModFluids;
import com.tiviacz.travelersbackpack.inventory.FluidVariantWrapper;
import com.tiviacz.travelersbackpack.util.FluidStackHelper;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.world.item.ItemStack;

/** The hose of a Traveler's Backpack, through the mod's own events (issue #70). */
final class HoseWater {
    private HoseWater() { }

    static void register() {
        HoseEvent.PickUp.EVENT.register(HoseWater::pickUp);
        HoseEvent.Drink.EVENT.register(HoseWater::drink);
    }

    /** Sampled before the source block is taken. Runs on both sides, as the hose fills its tank on both. */
    private static void pickUp(HoseEvent.PickUp event) {
        FluidVariantWrapper fluid = event.getFluid();
        if (WaterContainerStorage.quality(fluid.fluidVariant()) == null) return;
        WaterQuality quality = WaterPurity.sampleAt(event.getLevel(), event.getPos());
        event.setFluid(new FluidVariantWrapper(WaterContainerStorage.water(quality), fluid.amount()));
    }

    /**
     * One drink through the hose is one serving, a bottle's worth, and quenches as that bottle would. The
     * backpack would take a whole bucket for it. A potion in the tank is drunk as the potion it came from.
     */
    private static void drink(HoseEvent.Drink event) {
        if (event.isCanceled()) return;
        FluidVariant fluid = event.getFluid().fluidVariant();
        WaterQuality quality = WaterContainerStorage.quality(fluid);
        ItemStack drunk;
        if (quality != null) {
            event.setAmount(WaterContainerStorage.SERVING);
            drunk = WaterPurity.setQuality(Vanilla.waterBottle(), quality);
        } else if (fluid.isOf(ModFluids.POTION_STILL)) {
            drunk = FluidStackHelper.getItemStackFromFluidStack(fluid);
        } else {
            return;
        }
        if (!event.getLevel().isClientSide()) ThirstManager.drinkItem(event.getPlayer(), drunk);
    }
}
