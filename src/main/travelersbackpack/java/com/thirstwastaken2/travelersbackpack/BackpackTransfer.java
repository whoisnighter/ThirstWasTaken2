package com.thirstwastaken2.travelersbackpack;

import java.util.function.BooleanSupplier;

/**
 * Whether this thread is moving fluid between a container and a backpack's tank. Only there does
 * {@code NeoForgeFluidUtilMixin} wrap a container's handler, so no other use of {@code FluidUtil} changes.
 */
public final class BackpackTransfer {
    private static final ThreadLocal<int[]> DEPTH = ThreadLocal.withInitial(() -> new int[1]);

    private BackpackTransfer() { }

    public static boolean graded(BooleanSupplier transfer) {
        int[] depth = DEPTH.get();
        depth[0]++;
        try {
            return transfer.getAsBoolean();
        } finally {
            depth[0]--;
        }
    }

    public static boolean isRunning() {
        return DEPTH.get()[0] > 0;
    }
}
