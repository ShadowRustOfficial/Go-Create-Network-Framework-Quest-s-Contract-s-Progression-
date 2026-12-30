# Technology gate datapack contract

The framework uses explicit data-pack item and block tags. The tag files are intentionally empty in the base mod until the exact item registry IDs for the server's selected mods have been checked. This avoids accidentally locking the wrong items or blocking ordinary progression components.

| Tier | Item tag | Block tag | Required objective |
|---|---|---|---|
| I | `#gocreate_civilisation:restricted/tier_1` | `#gocreate_civilisation:restricted/tier_1` | `gocreate.t1.establish_settlement` |
| II | `#gocreate_civilisation:restricted/tier_2` | `#gocreate_civilisation:restricted/tier_2` | `gocreate.t2.begin_industry` |
| III | `#gocreate_civilisation:restricted/tier_3` | `#gocreate_civilisation:restricted/tier_3` | `gocreate.t3.advanced_industry` |
| IV | `#gocreate_civilisation:restricted/tier_4` | `#gocreate_civilisation:restricted/tier_4` | `gocreate.t4.aeronautics` |
| V | `#gocreate_civilisation:restricted/tier_5` | `#gocreate_civilisation:restricted/tier_5` | `gocreate.t5.interplanetary` |

Current server hooks:
- Right-click item operation is denied if its item tag requires an incomplete objective.
- Right-click block interaction is denied if the held item or target block is gated.
- Block placement is denied if the placed block is gated.
- Possession, pickup and storage are not blocked. Looting or trading an advanced item therefore does not grant the ability to operate/place it.
- Player crafting itself is not yet cancelled at the result-slot stage. NeoForge 1.21.1's `PlayerEvent.ItemCraftedEvent` is a post-craft notification, not a cancellable pre-craft event. A result-slot hook is required to stop crafting without deleting legitimate existing inventory stacks.
- Loot/trade acquisition is recorded as possession only; it never increments production totals.

The first Create machine production hook observes Create 6.0.10 Basin output inventory changes, not all machine types. It counts positive output-stack increases and ignores extraction/inventory transfer. Outputs are stored in the world machine ledger and additionally by MineColonies colony ID when the machine is inside a colony.

Before populating the tags, inspect the actual 1.21.1 JAR registry IDs for the exact selected mods. Do not guess registry names from display names.
