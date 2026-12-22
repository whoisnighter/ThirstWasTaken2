package com.thirstwastaken2.travelersbackpack;

import com.thirstwastaken2.neoforge.WaterFluids;
import com.thirstwastaken2.purity.WaterInteractions;
import com.thirstwastaken2.purity.WaterPurity;
import com.thirstwastaken2.purity.WaterQuality;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** NeoForge's handler for a cauldron, which deals in plain water, with the cauldron's grade carried across. */
public record GradedCauldron(IFluidHandler delegate, Level level, BlockPos pos) implements IFluidHandler {
    /** {@code handler}, wrapped when the block it was found on is a cauldron with water or with nothing in it. */
    public static IFluidHandler wrap(IFluidHandler handler, Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(Blocks.WATER_CAULDRON) || state.is(Blocks.CAULDRON)
                ? new GradedCauldron(handler, level, pos.immutable()) : handler;
    }

    @Override
    public int getTanks() {
        return delegate.getTanks();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return stamped(delegate.getFluidInTank(tank), WaterPurity.sampleAt(level, pos));
    }

    @Override
    public int getTankCapacity(int tank) {
        return delegate.getTankCapacity(tank);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return delegate.isFluidValid(tank, WaterFluids.unstamped(stack));
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (!WaterFluids.isWater(resource)) return delegate.fill(resource, action);
        WaterQuality quality = WaterFluids.quality(resource);
        int filled = delegate.fill(WaterFluids.unstamped(resource), action);
        if (filled > 0 && action.execute()) WaterInteractions.storeInCauldron(level, pos, quality);
        return filled;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (!WaterFluids.isWater(resource)) return delegate.drain(resource, action);
        WaterQuality quality = WaterPurity.sampleAt(level, pos);
        if (!quality.equals(WaterFluids.quality(resource))) return FluidStack.EMPTY;
        return stamped(delegate.drain(WaterFluids.unstamped(resource), action), quality);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        // Read first: a drained cauldron no longer holds its grade.
        WaterQuality quality = WaterPurity.sampleAt(level, pos);
        return stamped(delegate.drain(maxDrain, action), quality);
    }

    private static FluidStack stamped(FluidStack fluid, WaterQuality quality) {
        return WaterFluids.isWater(fluid) ? WaterFluids.stamp(fluid.copy(), quality) : fluid;
    }
}
