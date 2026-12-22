package com.thirstwastaken2.travelersbackpack;

import com.thirstwastaken2.ThirstWasTaken2;
import net.neoforged.fml.common.Mod;

/**
 * A second mod class for the same mod id, as Create's is, so the loader's own entrypoint never names this
 * one. It names no Traveler's Backpack class, and hands over only after the presence check.
 */
@Mod(ThirstWasTaken2.MOD_ID)
public final class TravelersBackpackEntrypoint {
    public TravelersBackpackEntrypoint() {
        if (TravelersBackpackPresence.isPresent()) HoseWater.register();
    }
}
