# Go Create: Civilisation Framework

Server-authoritative civilisation progression for the Go Create Network. Target runtime: Minecraft 1.21.1, NeoForge 21.1.269 and Java 21.

## Verified Server Test 2027 integration lock

The following exact CurseForge file IDs are pinned as compile-only integration artifacts in build.gradle:

| Integration | Version in supplied pack |
|---|---|
| MineColonies | 1.1.1448 |
| MCA Reborn | 7.8.8 |
| Create | 6.0.10 |
| Create Aeronautics | bundled 1.3.3 (aeronautics_bundled mod ID) |
| Sable | 2.0.7 |
| TaCZ | 1.1.8 |
| Simple Enemy | 0.1.6-hotfix.1 |
| SBW: Combined Arms | 0.1.9 |
| Superb Warfare | 0.8.9.2 |

The pack also contains MCA x MineColonies Integration 1.0.9 Hotfix. Its own compatibility behavior is left to that mod; this framework does not duplicate it. The detailed API/member audit and exact CurseForge project/file IDs are in docs/INTEGRATION_API_AUDIT.md.

**Known pack incompatibility:** the local cosmonautics-26.12.310-riftborne.jar requires runtime mod IDs dimensional_sable and aeronautics; the supplied pack provides sable and aeronautics_bundled. The local Cosmonautics override must be replaced with a compatible build or its missing dependencies supplied. The framework detects Cosmonautics only if it actually loads.

## Implemented systems

- Six-era objective registry with locked, active, optional and complete states.
- Prerequisite validation, objective rewards, server-authoritative XP-point skips and persisted objective progress.
- Separate personal and MineColonies civilisation progress.
- Shared colony progression available to the owner, or to players with MineColonies PLACE_BLOCKS permission while inside the colony.
- Approved client objective interface with progress bars, detail panel, skip action, discovery journal, daily messages/contracts and civilisation progress.
- MineColonies 1.1.1448 bridge and MCA 7.8.8 read-only resident bridge.
- Structure and Sable sublevel discovery journal.
- Daily optional contracts with accept/decline and validated progress.
- Create 6.0.10 Basin output tracking and colony industrialisation milestones.
- Server-side item/block technology gates, including a vanilla crafting-result guard.
- Simple Enemy commandable-unit adapter and Combined Arms platoon adapter.
- Runtime integration diagnostics via /gocreate integrations.

## Commands

- /gocreate integrations — report which verified integration mod IDs loaded.
- /gocreate status — view personal era, objectives and discoveries.
- /gocreate objectives — list personal objective states and progress.
- /gocreate skip <objective_id> — pay the configured XP-point cost to skip an eligible objective.
- /gocreate colony — inspect shared MineColonies civilisation milestones.
- /gocreate character — inspect nearby MCA residents.
- /gocreate contract, /gocreate contract accept, /gocreate contract decline — view and manage the daily optional contract.
- /gocreate space — check Cosmonautics dimension presence if that mod loaded.
- /gocreate military — inspect nearby Simple Enemy units and Combined Arms platoons.
- /gocreate military order <entityId> <OrderType> — issue an order to a unit you own (or as an operator).

## Build and verification

    gradle auditPackMetadata
    gradle build

GitHub Actions audits the pinned Sable/Aeronautics JAR metadata, builds the mod and performs a dedicated-server smoke test for mixin loading. The output JAR is in build/libs/.

## Design rules

- The server owns all progression state and completion decisions.
- Player and civilisation progression are distinct.
- MineColonies, MCA, Create, Aeronautics, Sable, Simple Enemy and Combined Arms remain authoritative for their own simulation.
- Optional integrations must not become hard dependencies.
- Possession, loot and trade do not grant technology operation rights.
- No progression is granted from client-reported state.
- Objective IDs are stable for save compatibility.
- PvP, warfare and domination remain optional and do not gate core civilisation progression.
