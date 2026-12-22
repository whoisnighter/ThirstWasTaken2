package com.thirstwastaken2.travelersbackpack.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.thirstwastaken2.travelersbackpack.GradedCauldron;
import com.tiviacz.travelersbackpack.items.HoseItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** The hose on a cauldron, which it reaches through NeoForge's block handler and not through its event. */
@Mixin(HoseItem.class)
abstract class HoseItemMixin {
    @WrapOperation(method = "use", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/fluids/FluidUtil;getFluidHandler(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Ljava/util/Optional;"))
    private Optional<IFluidHandler> thirst$graded(Level level, BlockPos pos, Direction side,
                                                  Operation<Optional<IFluidHandler>> original) {
        return original.call(level, pos, side).map(handler -> GradedCauldron.wrap(handler, level, pos));
    }
}
