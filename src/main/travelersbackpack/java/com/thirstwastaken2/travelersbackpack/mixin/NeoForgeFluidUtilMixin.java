package com.thirstwastaken2.travelersbackpack.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.thirstwastaken2.neoforge.WaterQualityFluidHandler;
import com.thirstwastaken2.travelersbackpack.BackpackTransfer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Inside {@link InventoryActionsMixin}, and only there, a container's handler carries the grade. */
@Mixin(FluidUtil.class)
abstract class NeoForgeFluidUtilMixin {
    @ModifyReturnValue(method = "getFluidHandler(Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;", at = @At("RETURN"))
    private static Optional<IFluidHandlerItem> thirst$graded(Optional<IFluidHandlerItem> handler, ItemStack container) {
        return BackpackTransfer.isRunning() ? handler.map(WaterQualityFluidHandler::of) : handler;
    }
}
