# src/main/travelersbackpack: Traveler's Backpack on NeoForge

[Traveler's Backpack](https://modrinth.com/mod/travelersbackpack) (mod id `travelersbackpack`, package
`com.tiviacz.travelersbackpack`). Asked for in
[#70](https://github.com/whoisnighter/ThirstWasTaken2/issues/70).

**Built on `1.21.1-neoforge`.** The Fabric twin is
[travelersbackpackfabric](../travelersbackpackfabric/AGENTS.md); both name their loader's fluid API, so
they share no code. The mod has builds for the other nodes with the same `HoseEvent` API, not built yet.

| Where water moves | What carries the grade |
|---|---|
| Hose, from the world | `HoseWater.pickUp` on `HoseEvent.PickUp`, fired before the source is taken |
| Hose, on a cauldron | no event there: `HoseItemMixin` wraps the block handler in `GradedCauldron` |
| Hose, drinking | `HoseWater.drink` on `HoseEvent.Drink`: one serving, drunk as a bottle of that grade |
| A container in a tank's slot | `InventoryActionsMixin` opens `BackpackTransfer`, inside which `NeoForgeFluidUtilMixin` returns core's `WaterQualityFluidHandler` |
| A water bottle in a tank's slot | it becomes the backpack's own potion fluid; `FluidStackHelperMixin` keeps the grade on it |

The tanks compare components, so two grades never mix. The hose drinks 250 mB where the backpack took a
whole bucket, through the event's own `setAmount`.

`TravelersBackpackPresence` asks for the event classes by file. Injectors are `defaultRequire: 0`, so a
build that moves a method loses that path and not the game.

Checked in game with [travelers-backpack.jsonl](../../../tools/agent/integrations/travelers-backpack.jsonl).
