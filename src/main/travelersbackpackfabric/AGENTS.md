# src/main/travelersbackpackfabric: Traveler's Backpack on Fabric

The Fabric 1.21.1 twin of [travelersbackpack](../travelersbackpack/AGENTS.md), which says what it does.
What differs:

- Run through the `thirstwastaken2:integration` entrypoint; the events are Fabric `Event`s.
- Fluids are `FluidVariant`s in droplets, so a drink is `WaterContainerStorage.SERVING`.
- Fabric's storage for a bucket or a cauldron deals in plain water. `GradedStorage` wraps it: the water
  inside shows as its graded variant, and once graded water has gone in, the filled container in the slot
  is given the grade inside the same transaction, a cauldron when the outer one commits.
- `InventoryActionsMixin` wraps the storages the tank's slot asks for, `HoseItemMixin` the cauldron's.

At runtime the mod needs Cardinal Components API (base and entity) and Cloth Config.
