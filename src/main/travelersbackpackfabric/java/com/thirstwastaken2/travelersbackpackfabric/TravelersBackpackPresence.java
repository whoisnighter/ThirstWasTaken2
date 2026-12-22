package com.thirstwastaken2.travelersbackpackfabric;

/**
 * Whether the Traveler's Backpack installed has what the integration uses, asked by class file, which loads
 * nothing of the mod. Its hose events came during 10.1; an older build keeps plain water, as before.
 */
public final class TravelersBackpackPresence {
    private static final String[] MARKERS = {
            "com/tiviacz/travelersbackpack/api/event/HoseEvent$PickUp.class",
            "com/tiviacz/travelersbackpack/api/event/HoseEvent$Drink.class",
            "com/tiviacz/travelersbackpack/inventory/InventoryActions.class",
    };

    private TravelersBackpackPresence() { }

    public static boolean isPresent() {
        ClassLoader loader = TravelersBackpackPresence.class.getClassLoader();
        for (String marker : MARKERS) {
            if (loader.getResource(marker) == null) return false;
        }
        return true;
    }
}
