# Go Create Framework — modpack-locked integration audit

## Exact environment

Source of truth: uploaded `Server Test 2027.zip` CurseForge manifest.
- Minecraft: 1.21.1
- NeoForge: 21.1.269
- Java: 21 (project toolchain)

## Integration mod versions locked by CurseForge file ID

| Mod | Manifest project ID | Manifest file ID | Resolved file/version |
|---|---:|---:|---|
| MineColonies | 245506 | 10458000 | minecolonies-1.1.1448-1.21.1.jar |
| MCA Reborn | 535291 | 10700562 | mca-neoforge-7.8.8-1.21.1.jar |
| MCA x MineColonies Integration | 1776268 | 10243306 | mcaminecolonies-neoforge-1.21.1-1.0.9-Hotfix.jar |
| TaCZ: Simple Enemy (unofficial NeoForge port) | 1596550 | 9265517 | simpleenemymod-1.21.1-0.1.6-hotfix.1.jar |
| TaCZ/SBW Combined Arms | 1605176 | 10628381 | tacz_sewv-0.1.9-mc1.21.1.jar |
| Superb Warfare | 1218165 | 9470559 | superbwarfare-0.8.9.2-hotfix-mc1.21.1-e0c2b27f.jar |
| TaCZ NeoForge Port | 1353462 | 9027337 | tacz-neoforge-1.21.1-1.1.8-hotfix-r7.jar |
| Create | 328085 | 7963363 | create-1.21.1-6.0.10.jar |
| Create Aeronautics | 676721 | 9711672 | create-aeronautics-bundled-1.21.1-1.3.3.jar |
| Sable | 1312371 | 10459668 | sable-neoforge-1.21.1-2.0.7.jar |
| Create Big Cannons | 646668 | 8303106 | createbigcannons-5.11.7+mc.1.21.1.jar |

These are locked to the uploaded pack's file IDs, not the latest versions currently available on CurseForge.

## MineColonies 1.1.1448

The bridge uses the MineColonies 1.21.1 public API:
- `IColonyManager.getInstance()`
- `getIColonyByOwner(Level, Player)`
- `getColonyByPosFromWorld(Level, BlockPos)`
- `isCoordinateInAnyColony(Level, BlockPos)`
- `IColony.getID()`, `getName()`, `getCenter()`, `getDimension()`, `isCoordInColony(Level, BlockPos)`

The implementation remains read-only and does not duplicate colony building, citizen, worker, research or raid systems. The exact MineColonies artifact is compile-only at file ID 10458000. Combined Arms already contains its own MineColonies compatibility; this framework does not replace it.

API source snapshot: https://github.com/ldtteam/minecolonies/tree/version/1.21

## MCA Reborn 7.8.8

MCA's actual package root is `net.conczin.mca`, not the previously guessed `forge.net.conczin.mca` or `net.mca` roots. The bridge now uses the typed API:
- `VillagerEntityMCA`
- `VillagerEntityMCA.getVillagerBrain()`
- `VillagerEntityMCA.getRelationships()`
- `VillagerLike.getProfessionId()`
- `VillagerLike.getAgeState()`
- `VillagerBrain.getPersonalityId()`
- `EntityRelationship.isMarried()`

The adapter only reads identity/demographic/social metadata. MCA remains authoritative. The separate MCA x MineColonies Integration mod (1.0.9 Hotfix) already bridges worker AI and MCA presentation/social systems; we do not duplicate its functionality.

Source: https://github.com/DesJewel/minecraft-comes-alive/tree/1.21.1

## Simple Enemy 0.1.6-hotfix.1

The bridge now compiles against the actual public `ICommandableMob` contract:
- `getOrder()`
- `setOrder(OrderType)`
- `getOwnerUUID()`
- `getMoveToTarget()`

The verified `OrderType` constants in the public source are:
`FOLLOW_COMMANDER`, `HOLD_POSITION`, `MOVE_TO_POSITION`, `FORM_WEDGE`, `FORM_COLUMN`, `CEASE_FIRE`, `FREE_FIRE`, `ATTACK_THAT_TARGET`.

The Simple Enemy jar in this pack is the NeoForge unofficial port, not the original Forge build. Compile-time dependency is pinned to its exact CurseForge file ID 9265517. Do not use the original mod's Forge event buses or assume original Forge runtime event signatures.

Source contract: https://github.com/NekoYuni/Simple-Enemy-Mod-Public

## Combined Arms 0.1.9 + Superb Warfare 0.8.9.2

The modpack uses Combined Arms 0.1.9 for 1.21.1, paired with Superb Warfare 0.8.9.2-hotfix and TaCZ 1.1.8-hotfix-r7. The source repository's public NeoForge 1.21.1 port branch is still version 0.1.8 and pins Superb Warfare 0.8.9.1; the current main branch is a different Forge 1.20.1 line. Neither source branch is an exact match for the uploaded 0.1.9/1.21.1 binary. Therefore, no method from those branches is being called as though it were the 0.1.9 API. The current bridge only performs mod-presence/capability checks; deeper platoon/vehicle integration is held until the exact 0.1.9 binary API is inspected.

The existing Combined Arms MineColonies compatibility already handles armoured raids, guard hostility/targeting and vehicle-related MineColonies reactions. Avoid duplicating those systems.

Binary API inspection needed: the exact 97.6 MB `tacz_sewv-0.1.9-mc1.21.1.jar` (file ID 10628381). The CurseForge export gives its exact identity but does not include the downloaded binary under `overrides/mods`.

Source repository: https://github.com/NeoAlive/tacz-simple-enemies-vehicular-warfare

## Create 6.0.10 / Aeronautics 1.3.3 / Sable 2.0.7

Versions are pinned by the pack manifest. Player craft production currently uses NeoForge's `PlayerEvent.ItemCraftedEvent`. Machine output tracking must use Create 6.0.10's actual block-entity/item-handler lifecycle or an exposed Create event. Do not use the previously guessed older Create version or count inventory transfers/loot as production.

Create API source: https://github.com/Creators-of-Create/Create
Aeronautics source: https://github.com/ryanhcode/CreateAeronautics
Sable is the moving-sublevel platform; it is not a production API and should only be integrated for sublevel-aware discovery/territory metadata where the 2.0.7 API is confirmed.
