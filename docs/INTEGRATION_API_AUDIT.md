# Go Create Framework — modpack-locked integration audit

## Exact environment

Source of truth: uploaded `Server Test 2027.zip` CurseForge manifest.
- Minecraft: 1.21.1
- NeoForge: 21.1.269
- Java: 21

## Integration mod versions locked by CurseForge file ID

| Mod | Project ID | File ID | Exact file/version |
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

## MineColonies 1.1.1448

Verified against the exact upstream release tag `v1.21.1-1.1.1448`:
- `IColonyManager.getInstance()`
- `getIColonyByOwner(Level, Player)`
- `getColonyByPosFromWorld(Level, BlockPos)`
- `isCoordinateInAnyColony(Level, BlockPos)`
- `IColony.getID()`, `getName()`, `getCenter()`, `getDimension()`, `isCoordInColony(Level, BlockPos)`

The bridge is read-only and leaves MineColonies buildings, citizens, jobs, research, permissions and raids authoritative. Combined Arms already ships its own MineColonies compatibility; Go Create does not duplicate that behaviour.

Exact source tag: https://github.com/ldtteam/minecolonies/tree/v1.21.1-1.1.1448

## MCA Reborn 7.8.8

The correct package root is `net.conczin.mca`. The bridge uses the typed API:
- `VillagerEntityMCA`
- `VillagerEntityMCA.getVillagerBrain()`
- `VillagerEntityMCA.getRelationships()`
- `VillagerLike.getProfessionId()`
- `VillagerLike.getAgeState()`
- `VillagerBrain.getPersonalityId()`
- `EntityRelationship.isMarried()`

Only identity/demographic/social metadata is read. MCA remains authoritative. The separate MCA x MineColonies Integration 1.0.9 Hotfix already connects worker AI with MCA appearance and social systems; the framework does not reimplement those features.

MCA 7.8.8 file page: https://www.curseforge.com/minecraft/mc-mods/minecraft-comes-alive-reborn/files/10700562
Source tree for the 1.21.1 line: https://github.com/DesJewel/minecraft-comes-alive/tree/1.21.1

## Simple Enemy 0.1.6-hotfix.1

The direct bridge compiles against the public `ICommandableMob` contract:
- `getOrder()`
- `setOrder(OrderType)`
- `getOwnerUUID()`
- `getMoveToTarget()`

The known `OrderType` values are `FOLLOW_COMMANDER`, `HOLD_POSITION`, `MOVE_TO_POSITION`, `FORM_WEDGE`, `FORM_COLUMN`, `CEASE_FIRE`, `FREE_FIRE`, `ATTACK_THAT_TARGET`. The runtime mod in this pack is the unofficial NeoForge port, so no Forge-only event buses or original Forge lifecycle assumptions are used.

Source contract: https://github.com/NekoYuni/Simple-Enemy-Mod-Public

## Combined Arms 0.1.9 + Superb Warfare 0.8.9.2 + TaCZ 1.1.8-hotfix-r7

The exact Combined Arms 0.1.9 NeoForge binary is a 1.21.1 build. Its Curse Maven artifact is included as compile-only and the bridge compiles against `PlatoonRegistry.platoonOf(ServerLevel, int)` and the returned `Platoon` accessors. The call is isolated behind the `tacz_sewv` ModList gate so Combined Arms remains optional. Simple Enemy remains responsible for individual unit order controls; Combined Arms remains responsible for vehicle crews, platoons, aircraft, runways and its MineColonies compatibility.

The source repository's published NeoForge 1.21.1 port branch is an earlier 0.1.8 line and its main branch is a different Forge 1.20.1 line. The current build therefore verifies the actual 0.1.9 Curse Maven binary rather than using either branch as a substitute.

Combined Arms 0.1.9 file page: https://www.curseforge.com/minecraft/mc-mods/tacz-combined-arms/files/10628381

## Create 6.0.10 / Aeronautics 1.3.3 / Sable 2.0.7

Create source tag: `mc1.21.1-6.0.10`.
- `BlockEntityBehaviourEvent` is posted on the NeoForge event bus before SmartBlockEntity behaviour initialization.
- `BasinBlockEntity.getOutputInventory()` exposes the output-only basin inventory.
- `SmartInventory.whenContentsChanged(Consumer<Integer>)` reports changes to that output inventory.
- The framework attaches a Create behaviour to basins and counts only positive output-stack increases. Extraction and inventory transfer are not production.
- Machine output is recorded separately from player crafting. Where a MineColonies colony owns the machine's location, the output is attributed to that colony ID; otherwise it is retained in the world machine-production ledger.

This is the first Create machine output integration (basin processing). Other Create machines that output directly to belts, item entities or non-basin inventories require their own exact 6.0.10 output hooks; they are not silently treated as covered.

Create source tag: https://github.com/Creators-of-Create/Create/tree/mc1.21.1-6.0.10
Aeronautics source: https://github.com/ryanhcode/CreateAeronautics
Sable 2.0.7 is the moving-sublevel platform and should be integrated for sublevel-aware discovery/territory only after its exact 2.0.7 API has been checked.
