package com.thirstwastaken2.travelersbackpackfabric;

/**
 * Run through the {@code thirstwastaken2:integration} entrypoint, which only the builds that compile this
 * directory declare. It names no Traveler's Backpack class, and hands over only after the presence check.
 */
public final class TravelersBackpackEntrypoint implements Runnable {
    @Override
    public void run() {
        if (TravelersBackpackPresence.isPresent()) HoseWater.register();
    }
}
