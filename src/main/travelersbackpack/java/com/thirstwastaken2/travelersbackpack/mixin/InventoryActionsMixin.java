package com.thirstwastaken2.travelersbackpack.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thirstwastaken2.travelersbackpack.BackpackTransfer;
import com.tiviacz.travelersbackpack.inventory.InventoryActions;
import com.tiviacz.travelersbackpack.inventory.upgrades.tanks.TanksUpgrade;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.spongepowered.asm.mixin.Mixin;

/** A bucket in a tank's slot; inside it, {@link NeoForgeFluidUtilMixin} carries the grade across. */
@Mixin(value = InventoryActions.class, remap = false)
abstract class InventoryActionsMixin {
    @WrapMethod(method = "transferContainerTank")
    private static boolean thirst$graded(TanksUpgrade upgrade, ItemStack container, FluidTank tank, int slot,
                                         Operation<Boolean> original) {
        return BackpackTransfer.graded(() -> original.call(upgrade, container, tank, slot));
    }
}
