package com.thirstwastaken2.travelersbackpackfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.thirstwastaken2.travelersbackpackfabric.GradedStorage;
import com.tiviacz.travelersbackpack.item.HoseItem;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The hose on a cauldron, which it reaches through Fabric's block storage and not through its event. */
@Mixin(HoseItem.class)
abstract class HoseItemMixin {
    @SuppressWarnings("unchecked")
    @WrapOperation(method = "use", at = @At(value = "INVOKE",
            target = "Lnet/fabricmc/fabric/api/lookup/v1/block/BlockApiLookup;find(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object thirst$graded(BlockApiLookup<?, ?> lookup, Level level, BlockPos pos, Object side,
                                 Operation<Object> original) {
        Object storage = original.call(lookup, level, pos, side);
        return storage instanceof Storage<?> found
                ? GradedStorage.of((Storage<FluidVariant>) found, level, pos) : storage;
    }
}
