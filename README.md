# Go Create: Civilisation Framework

Server-authoritative civilisation progression for the Go Create Network. Target runtime: Minecraft 1.21.1, NeoForge 21.1.269 and Java 21.

## Verified Server Test 2027 integration lock

The following exact CurseForge file IDs are pinned as compile-only integration artifacts in build.gradle:

| Integration | Version in supplied pack |
|---|---|
| MineColonies | 1.1.1448-1.21.1 |
| MCA Reborn | 7.8.8+1.21.1 |
| MCA x MineColonies Integration | 1.0.9-Hotfix |
| Create | 6.0.10 |
| Create Aeronautics | bundled 1.3.3; nested `aeronautics` mod ID |
| Sable | 2.0.7 |
| Sable Companion | 1.6.0 (exact compatible version) |
| TaCZ | 1.1.8-hotfix-r7 |
| Simple Enemy | 1.21.1-0.1.6-hotfix.1 |
| SBW: Combined Arms | 0.1.9 |
| Superb Warfare | 0.8.9.2 (hotfix file) |
| Create Big Cannons | 5.11.7 |
| JEI | 19.76.1.484 |
| Ponder (Create compile API) | 1.0.82 |

The pack also contains MCA x MineColonies Integration 1.0.9 Hotfix. Its own compatibility behavior is left to that mod; this framework does not duplicate it. The detailed API/member audit and exact CurseForge project/file IDs are in docs/INTEGRATION_API_AUDIT.md.

**Cosmonautics compatibility verified:** the uploaded `cosmonautics-26.12.310-riftborne.jar` embeds `dimensional_sable` 1.1.0. The Create Aeronautics 1.3.3 bundle embeds a second mod JAR declaring runtime mod ID `aeronautics`. Both dependencies required by the Cosmonautics override are therefore supplied by the actual pack. Its dimension keys are `rocketnautics:moon` and `rocketnautics:deep_space`.

## Implemented systems

- Six-era objective registry with locked, active, optional and complete states.
- Prerequisite validation, objective rewards, server-authoritative XP-point skips and persisted objective progress.
- Separate personal and MineColonies civilisation progress.
- Shared colony progression available to the owner, or to players with MineColonies PLACE_BLOCKS permission while inside the colony.
- Approved client objective interface with progress bars, detail panel, skip action, discovery journal, daily messages/contracts and civilisation progress.
- JEI objective category when JEI 19.76.1.484 is installed; otherwise a small Go Create button is added to the player inventory screen.
- MineColonies 1.1.1448 bridge and MCA 7.8.8 read-only resident bridge.
- Structure and Sable sublevel discovery journal.
- Nine daily contact personas: Travelling Merchant, Prospector, Colony Representative, Industrial Contractor, Expedition Leader, Bounty Broker, Salvage Dealer, Military Contact and Researcher. Delivery contracts validate and consume inventory items; combat contracts count hostile mobs; military contracts require a successful order to a player-owned Simple Enemy unit. Player-target bounties are not enabled in this patch.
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
- /gocreate contract, /gocreate contract accept, /gocreate contract decline, /gocreate contract deliver — view, accept/decline and complete delivery contracts.
- /gocreate space — check Cosmonautics dimension presence if that mod loaded.
- /gocreate military — inspect nearby Simple Enemy units and Combined Arms platoons (requires `ENABLE_TOTAL_WAR=true` and `ENABLE_MILITARY_INTEGRATION=true` in the server config).
- /gocreate military order <entityId> <OrderType> — issue an order to a unit you own (or as an operator), with the same module switches enabled.

## Build and verification

    gradle auditPackMetadata
    gradle build

GitHub Actions audits the pinned integration JAR metadata (including nested Aeronautics and Sable Companion JARs), builds the mod and performs a dedicated-server smoke test for mixin loading. The output JAR is in build/libs/.

## Design rules

- The server owns all progression state and completion decisions.
- Player and civilisation progression are distinct.
- MineColonies, MCA, Create, Aeronautics, Sable, Simple Enemy and Combined Arms remain authoritative for their own simulation.
- Optional integrations must not become hard dependencies.
- Possession, loot and trade do not grant technology operation rights.
- No progression is granted from client-reported state.
- Objective IDs are stable for save compatibility.
- PvP, warfare and domination remain optional and do not gate core civilisation progression.


## Server Test 2027 modpack expansion

The uploaded mod archives have now been inspected recursively, including nested Jar-in-Jar metadata. The first source-grounded quest chapter catalogue is in [docs/MODPACK_QUEST_CHAPTERS.md](docs/MODPACK_QUEST_CHAPTERS.md). The uploaded binary and dependency audit is in [docs/MODPACK_JAR_AUDIT.md](docs/MODPACK_JAR_AUDIT.md).

The chapter catalogue covers settlement building, MCA social progression, Create industry, railways, heavy industry, electricity, aircraft, submarines, spaceflight, artillery, optional military systems, food/cooking, exploration, wayfinding, commerce, storage and construction. It preserves the existing progression systems and explicitly marks chapters that still need a server-side completion validator.

**Do not enable quests for missing dependencies.** The six uploaded archives are missing the required runtime mod IDs `farmersdelight`, `superbwarfare` and `kotlinforforge`. See the JAR audit for affected mods and the next steps. The full modpack still needs a live client/server launch test after those dependencies are restored.


## In-game quest expansion

The modpack expansion now registers 93 additional quest objectives across the installed gameplay chapters. Open the framework with **J**, select **Optional Activities**, and browse the chapter headings. Selecting a quest shows its practical steps, completion method, reward and progress.

Server-side validation includes MineColonies ownership, MCA resident interaction, actual Create Basin output, Aeronautics/Sable activity, Cosmonautics dimension entry, namespaced structure discoveries, UndeadNights kills and owner-checked Simple Enemy orders. Broad item/block event hooks are available, but complex quests use staff verification rather than completing on a single incidental interaction.

For complex constructions and features that do not expose a dependable server-side API, authorised staff use:

`/gocreate admin verify <player> <objective_id>`

This only accepts staff-verifiable quests, checks prerequisites and required mod availability, then persists and synchronises completion. The quest list and validators hide quests whose optional mod dependencies are not loaded. Total War objectives remain gated by the server's optional module settings.

See [docs/MODPACK_QUEST_CHAPTERS.md](docs/MODPACK_QUEST_CHAPTERS.md) for the full task catalogue, validation rules, mod dependency gaps and source references.


To enable the optional military chapters, set `totalWarAndDomination = true` in the framework's `[modules]` server config. Set `militaryIntegrations = true` as well only if you want the Simple Enemy and SBW: Combined Arms API bridges. The two switches are independent; the rest of the optional Total War content does not require the military API bridge.


The current catalogue contains 93 additional quests: 18 use automatic server-side event/API validation, while 75 complex construction or multi-step objectives require explicit staff verification through the command above. This is deliberate: the framework avoids completing a functional-build objective merely because a player placed or clicked one block.
