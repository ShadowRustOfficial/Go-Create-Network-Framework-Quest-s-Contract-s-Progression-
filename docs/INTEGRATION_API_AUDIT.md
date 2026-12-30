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

These versions are pinned to the uploaded pack's file IDs, not to whichever versions happen to be latest now.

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

The correct package root is `net.conczin.mca`. The bridge now uses the typed API:
- `VillagerEntityMCA`
- `VillagerEntityMCA.getVillagerBrain()`
- `VillagerEntityMCA.getRelationships()`
- `VillagerLike.getProfessionId()`
- `VillagerLike.getAgeState()`
- `VillagerBrain.getPersonalityId()`
- `EntityRelationship.isMarried()`

Only identity/demographic/social metadata is read. MCA remains authoritative. The separate MCA x MineColonies Integration 1.0.9 Hotfix already connects worker AI with MCA appearance and social systems; the framework does not reimplement those features.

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

The project is pinned to the exact pack binaries. The build now compile-checks the Combined Arms platoon adapter against file ID 10628381 and its required runtime stack. The adapter is isolated behind the `tacz_sewv` ModList gate and reads the public `PlatoonRegistry.platoonOf(ServerLevel, int)` / `Platoon` member snapshot API. Simple Enemy remains responsible for unit order controls; Combined Arms remains responsible for vehicle crews, platoons, aircraft, runways and MineColonies compatibility.

The source repository's published NeoForge 1.21.1 port branch is an earlier 0.1.8 line; it is not used as a substitute for the 0.1.9 artifact. The exact Curse Maven compile dependency is used to verify the 0.1.9 method signatures. If this binary does not expose the same API, CI will reject the adapter and the bridge will be revised rather than silently falling back to guessed signatures.

## Create 6.0.10 / Aeronautics 1.3.3 / Sable 2.0.7

The Create source tag is `mc1.21.1-6.0.10`. In that exact source, the central recipe output helper is `com.simibubi.create.foundation.recipe.RecipeApplier.applyRecipeOn(Level, ItemStack, Recipe, boolean)`, and it returns the actual item outputs. This is a Create implementation helper, not a documented stable public addon event. A machine-output tracker must hook machine completion/output transfer with attribution and must not treat inventory movement, pickup, loot or trade as production.

Create source tag: https://github.com/Creators-of-Create/Create/tree/mc1.21.1-6.0.10
Aeronautics source: https://github.com/ryanhcode/CreateAeronautics
Sable 2.0.7 is the moving-sublevel platform and should be integrated for sublevel-aware discovery/territory only after its exact 2.0.7 API has been checked.
