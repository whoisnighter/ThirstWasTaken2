package com.thirstwastaken2.travelersbackpackfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.thirstwastaken2.travelersbackpackfabric.GradedStorage;
import com.tiviacz.travelersbackpack.inventory.InventoryActions;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** A bucket or a bottle in a tank's slot: Fabric's storage for either gives and takes plain water. */
@Mixin(InventoryActions.class)
abstract class InventoryActionsMixin {
    @WrapOperation(method = "transferContainerTank", at = @At(value = "INVOKE",
            target = "Lcom/tiviacz/travelersbackpack/util/FluidUtil;getFluidStorageConstant(Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;"))
    private static Optional<Storage<FluidVariant>> thirst$gradedLook(ItemStack container,
                                                                     Operation<Optional<Storage<FluidVariant>>> original) {
        return original.call(container).map(storage -> GradedStorage.of(storage, container));
    }

    @WrapOperation(method = "transferFluid", at = @At(value = "INVOKE",
            target = "Lcom/tiviacz/travelersbackpack/util/FluidUtil;getFluidStorageAtSlot(Lnet/fabricmc/fabric/api/transfer/v1/storage/base/SingleSlotStorage;)Ljava/util/Optional;"))
    private static Optional<Storage<FluidVariant>> thirst$gradedMove(SingleSlotStorage<ItemVariant> slot,
                                                                     Operation<Optional<Storage<FluidVariant>>> original) {
        return original.call(slot).map(storage -> GradedStorage.of(storage, slot));
    }
}
