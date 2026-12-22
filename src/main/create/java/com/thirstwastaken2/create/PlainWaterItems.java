package com.thirstwastaken2.create;

import com.thirstwastaken2.item.WaterContainers;
import com.thirstwastaken2.neoforge.WaterFluids;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * Items of other mods that hold water but keep only its fluid id, as Create Stuff 'N Additions' jetpacks and
 * tanks do. The first bucket goes in and loses its grade; the next, still graded, is then a different fluid
 * to the plain water inside, and the item refuses it for good (issue #78).
 */
public final class PlainWaterItems {
    private PlainWaterItems() { }

    /**
     * What to pour into {@code container}: {@code water} itself, or a plain copy when the container takes
     * that and refuses the graded water. This mod's own containers are never offered the plain copy, since
     * they refuse a grade on purpose.
     */
    public static FluidStack pourable(ItemStack container, FluidStack water) {
        if (!WaterFluids.isWater(water) || WaterContainers.handles(container)) return water;
        FluidStack plain = WaterFluids.unstamped(water);
        if (plain == water) return water;
        ItemStack one = container.copyWithCount(1);
        IFluidHandlerItem handler = one.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null || handler.fill(water, FluidAction.SIMULATE) > 0) return water;
        return handler.fill(plain, FluidAction.SIMULATE) > 0 ? plain : water;
    }
}
