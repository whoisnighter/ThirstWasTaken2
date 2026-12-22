package com.thirstwastaken2.travelersbackpack.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.thirstwastaken2.platform.ThirstComponents;
import com.thirstwastaken2.purity.WaterPurity;
import com.thirstwastaken2.purity.WaterQuality;
import com.tiviacz.travelersbackpack.util.FluidStackHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A water bottle poured into a tank becomes the backpack's potion fluid, which kept only the potion: a Dirty
 * bottle put in came back out Clean. The fluid keeps the grade too, by the rule {@code WaterFluids} has.
 */
@Mixin(FluidStackHelper.class)
abstract class FluidStackHelperMixin {
    @Inject(method = "setFluidStackData", at = @At("TAIL"))
    private static void thirst$keepGrade(ItemStack bottle, FluidStack fluid, int potionType, CallbackInfo ci) {
        if (!WaterPurity.isWaterContainer(bottle)) return;
        if (WaterPurity.quality(bottle) instanceof WaterQuality.Fresh fresh) {
            fluid.set(ThirstComponents.WATER_PURITY, fresh.purity());
        } else {
            fluid.set(ThirstComponents.WATER_SALTY, true);
        }
    }

    @ModifyReturnValue(method = "getItemStackFromFluidStack", at = @At("RETURN"))
    private static ItemStack thirst$giveGrade(ItemStack bottle, FluidStack fluid) {
        if (!WaterPurity.isWaterContainer(bottle)) return bottle;
        if (Boolean.TRUE.equals(fluid.get(ThirstComponents.WATER_SALTY))) return WaterPurity.setQuality(bottle, WaterQuality.SALT);
        Integer purity = fluid.get(ThirstComponents.WATER_PURITY);
        return purity == null ? bottle : WaterPurity.setQuality(bottle, WaterQuality.fresh(purity));
    }
}
