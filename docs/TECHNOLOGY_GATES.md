# Technology gate datapack contract

The framework uses explicit data-pack item and block tags. Registry IDs below were checked against the exact Create 6.0.10 source tag and the Create Aeronautics 1.3.3 source tree.

| Tier | Item tag | Block tag | Required objective |
|---|---|---|---|
| I | `#gocreate_civilisation:restricted/tier_1` | `#gocreate_civilisation:restricted/tier_1` | `gocreate.t1.establish_settlement` |
| II | `#gocreate_civilisation:restricted/tier_2` | `#gocreate_civilisation:restricted/tier_2` | `gocreate.t2.begin_industry` |
| III | `#gocreate_civilisation:restricted/tier_3` | `#gocreate_civilisation:restricted/tier_3` | `gocreate.t3.advanced_industry` |
| IV | `#gocreate_civilisation:restricted/tier_4` | `#gocreate_civilisation:restricted/tier_4` | `gocreate.t4.aeronautics` |
| V | `#gocreate_civilisation:restricted/tier_5` | `#gocreate_civilisation:restricted/tier_5` | `gocreate.t5.interplanetary` |

Tier III gates verified advanced Create components:
- Items: `create:precision_mechanism`, `create:incomplete_precision_mechanism`, `create:mechanical_arm`, `create:mechanical_crafter`, `create:sequenced_gearshift`, `create:rotation_speed_controller`, `create:gantry_carriage`.
- Blocks: `create:mechanical_arm`, `create:mechanical_crafter`, `create:sequenced_gearshift`, `create:rotation_speed_controller`, `create:gantry_carriage`.

The mechanical bearing and basic Create machinery are intentionally not gated: players need ordinary Create equipment to build the Basin production chain that completes the industrialisation objectives.

Tier IV currently gates these confirmed Aeronautics registry IDs:
- `aeronautics:gyroscopic_propeller_bearing`
- `aeronautics:levitite`
- `aeronautics:pearlescent_levitite`

The basic propeller bearing, balloon envelope and burner are intentionally not gated: they are part of the equipment players can use to reach the Aeronautics milestone itself. The advanced gyroscopic bearing and levitating materials are gated after that milestone.

Current server hooks:
- Right-click item operation is denied if its item tag requires an incomplete objective.
- Right-click block interaction is denied if the held item or target block is gated.
- Block placement is denied if the placed block is gated.
- Vanilla 2x2 and 3x3 crafting results are checked before the result slot is taken by a narrowly scoped mixin on `AbstractContainerMenu.clicked`. The guard only applies to `CraftingMenu` slot 0 and is server-side; it does not delete already-owned stacks.
- Create automation and third-party machine recipe outputs are not cancelled at recipe-evaluation time. Their products remain subject to the item-use and block-placement gates, and production is tracked separately.
- Possession, pickup and storage are not blocked. Looting or trading an advanced item therefore does not grant the ability to operate/place it.
- Loot/trade acquisition is recorded as possession only; it never increments production totals.

The first Create machine production hook observes Create 6.0.10 Basin output inventory changes, not all machine types. It counts positive output-stack increases and ignores extraction/inventory transfer. Outputs are stored in the world machine ledger and additionally by MineColonies colony ID when the machine is inside a colony.

Do not add mod item IDs based only on display names. Check the actual registry ID in the pack's exact version before adding it to a gate tag.
