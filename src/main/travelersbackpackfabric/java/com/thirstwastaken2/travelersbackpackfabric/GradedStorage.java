package com.thirstwastaken2.travelersbackpackfabric;

import com.thirstwastaken2.fabric.WaterContainerStorage;
import com.thirstwastaken2.item.WaterContainers;
import com.thirstwastaken2.purity.WaterInteractions;
import com.thirstwastaken2.purity.WaterPurity;
import com.thirstwastaken2.purity.WaterQuality;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import java.util.Iterator;

/**
 * Fabric's own storage for a bucket, a bottle or a cauldron, which deals in plain water, with the grade
 * carried across: water leaves it as its graded variant, and what graded water filled is given the grade.
 */
public final class GradedStorage implements Storage<FluidVariant> {
    private static final FluidVariant PLAIN = FluidVariant.of(Fluids.WATER);

    /** Where the water went or came from, told once the plain storage has moved some. */
    private interface Holder {
        void filled(WaterQuality quality, TransactionContext transaction);

        void emptied(TransactionContext transaction);
    }

    private final Storage<FluidVariant> delegate;
    /** The grade of the water inside, or null while there is none. */
    private final WaterQuality held;
    private final Holder holder;

    private GradedStorage(Storage<FluidVariant> delegate, WaterQuality held, Holder holder) {
        this.delegate = delegate;
        this.held = held;
        this.holder = holder;
    }

    /** A container only looked at. This mod's own already carry their grade. */
    public static Storage<FluidVariant> of(Storage<FluidVariant> storage, ItemStack container) {
        return WaterContainers.handles(container) ? storage : new GradedStorage(storage, quality(container), null);
    }

    /** The container in {@code slot}, whose filled or emptied form is put back there by Fabric. */
    public static Storage<FluidVariant> of(Storage<FluidVariant> storage, SingleSlotStorage<ItemVariant> slot) {
        ItemStack container = slot.getResource().toStack();
        if (WaterContainers.handles(container)) return storage;
        return new GradedStorage(storage, quality(container), new Holder() {
            @Override
            public void filled(WaterQuality quality, TransactionContext transaction) {
                ItemStack filled = slot.getResource().toStack();
                if (WaterPurity.isWaterContainer(filled)) replace(slot, WaterPurity.setQuality(filled, quality), transaction);
            }

            /** Fabric hands the emptied container its old components, and an empty bucket has no grade. */
            @Override
            public void emptied(TransactionContext transaction) {
                ItemStack emptied = slot.getResource().toStack();
                if (!WaterPurity.isWaterContainer(emptied)) replace(slot, WaterPurity.unstamped(emptied), transaction);
            }
        });
    }

    /** {@code storage}, wrapped when the block it was found on is a cauldron with water or with nothing in it. */
    public static Storage<FluidVariant> of(Storage<FluidVariant> storage, Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        boolean water = state.is(Blocks.WATER_CAULDRON);
        if (!water && !state.is(Blocks.CAULDRON)) return storage;
        BlockPos cauldron = pos.immutable();
        return new GradedStorage(storage, water ? WaterPurity.sampleAt(level, pos) : null, new Holder() {
            @Override
            public void filled(WaterQuality quality, TransactionContext transaction) {
                transaction.addOuterCloseCallback(result -> {
                    if (result.wasCommitted()) WaterInteractions.storeInCauldron(level, cauldron, quality);
                });
            }

            @Override
            public void emptied(TransactionContext transaction) { }
        });
    }

    private static WaterQuality quality(ItemStack container) {
        return WaterPurity.isWaterContainer(container) ? WaterPurity.quality(container) : null;
    }

    private static void replace(SingleSlotStorage<ItemVariant> slot, ItemStack with, TransactionContext transaction) {
        ItemVariant now = slot.getResource();
        ItemVariant next = ItemVariant.of(with);
        long amount = slot.getAmount();
        if (!now.equals(next) && slot.extract(now, amount, transaction) == amount) slot.insert(next, amount, transaction);
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        WaterQuality quality = WaterContainerStorage.quality(resource);
        if (quality == null) return delegate.insert(resource, maxAmount, transaction);
        if (held != null && !held.equals(quality)) return 0;
        long inserted = delegate.insert(PLAIN, maxAmount, transaction);
        if (inserted > 0 && holder != null) holder.filled(quality, transaction);
        return inserted;
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        if (held == null || !resource.isOf(Fluids.WATER)) return delegate.extract(resource, maxAmount, transaction);
        if (!held.equals(WaterContainerStorage.quality(resource))) return 0;
        long extracted = delegate.extract(PLAIN, maxAmount, transaction);
        if (extracted > 0 && holder != null) holder.emptied(transaction);
        return extracted;
    }

    @Override
    public boolean supportsInsertion() {
        return delegate.supportsInsertion();
    }

    @Override
    public boolean supportsExtraction() {
        return delegate.supportsExtraction();
    }

    @Override
    public Iterator<StorageView<FluidVariant>> iterator() {
        Iterator<StorageView<FluidVariant>> views = delegate.iterator();
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return views.hasNext();
            }

            @Override
            public StorageView<FluidVariant> next() {
                return new View(views.next());
            }
        };
    }

    private final class View implements StorageView<FluidVariant> {
        private final StorageView<FluidVariant> view;

        private View(StorageView<FluidVariant> view) {
            this.view = view;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            return GradedStorage.this.extract(resource, maxAmount, transaction);
        }

        @Override
        public boolean isResourceBlank() {
            return view.isResourceBlank();
        }

        @Override
        public FluidVariant getResource() {
            FluidVariant resource = view.getResource();
            return held != null && resource.isOf(Fluids.WATER) ? WaterContainerStorage.water(held) : resource;
        }

        @Override
        public long getAmount() {
            return view.getAmount();
        }

        @Override
        public long getCapacity() {
            return view.getCapacity();
        }
    }
}
