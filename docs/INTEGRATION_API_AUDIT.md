# Go Create Framework — integration API audit

## Exact environment and manifest lock

Source of truth: uploaded `Server Test 2027.zip` CurseForge manifest.
- Minecraft 1.21.1
- NeoForge 21.1.269
- Java 21

| Mod | Project ID | File ID | Exact pack file/version | Runtime mod ID |
|---|---:|---:|---|---|
| MineColonies | 245506 | 10458000 | minecolonies-1.1.1448-1.21.1.jar | minecolonies |
| MCA Reborn | 535291 | 10700562 | mca-neoforge-7.8.8-1.21.1.jar | mca |
| MCA x MineColonies Integration | 1776268 | 10243306 | mcaminecolonies-neoforge-1.21.1-1.0.9-Hotfix.jar | mcaminecolonies |
| Simple Enemy | 1596550 | 9265517 | simpleenemymod-1.21.1-0.1.6-hotfix.1.jar | simpleenemymod |
| Combined Arms | 1605176 | 10628381 | tacz_sewv-0.1.9-mc1.21.1.jar | tacz_sewv |
| Superb Warfare | 1218165 | 9470559 | superbwarfare-0.8.9.2-hotfix-mc1.21.1-e0c2b27f.jar | superbwarfare |
| TaCZ | 1353462 | 9027337 | tacz-neoforge-1.21.1-1.1.8-hotfix-r7.jar | tacz |
| Create | 328085 | 7963363 | create-1.21.1-6.0.10.jar | create |
| Create Aeronautics | 676721 | 9711672 | create-aeronautics-bundled-1.21.1-1.3.3.jar | aeronautics_bundled |
| Sable | 1312371 | 10459668 | sable-neoforge-1.21.1-2.0.7.jar | sable |
| Create Big Cannons | 646668 | 8303106 | createbigcannons-5.11.7+mc.1.21.1.jar / metadata 5.11.7 | createbigcannons |
| JEI | 238222 | 9882346 | jei-1.21.1-neoforge-19.76.1.484.jar / metadata 19.76.1.484 | jei |

The Gradle compile-only integrations use exact CurseForge file IDs. The local Cosmonautics override is recorded separately below.

## MineColonies 1.1.1448

Compile-verified against the exact 1.1.1448 CurseForge binary; API member names were cross-checked against the upstream 1.21 branch:
- `IColonyManager.getInstance()`
- `getIColonyByOwner(Level, Player)`
- `getColonyByPosFromWorld(Level, BlockPos)`
- `isCoordinateInAnyColony(Level, BlockPos)`
- `IColony.getID()`, `getName()`, `getCenter()`, `getDimension()`, `isCoordInColony(Level, BlockPos)`

The read-only bridge locates owned colonies and the colony at a machine position. Shared civilisation progression is available to the owner anywhere, or to a player inside the colony who passes the exact MineColonies `IPermissions.hasPermission(Player, Action.PLACE_BLOCKS)` check. This avoids granting colony progression to visitors who cannot build. MineColonies owns building, citizen, job, research, permission and raid simulation. Combined Arms already implements its own MineColonies raid/guard compatibility.

Source: https://github.com/ldtteam/minecolonies/tree/version/1.21

## MCA Reborn 7.8.8

The correct namespace is `net.conczin.mca`. The typed adapter uses:
- `VillagerEntityMCA`
- `getVillagerBrain()`, `getRelationships()`
- `VillagerLike.getProfessionId()`, `getAgeState()`
- `VillagerBrain.getPersonalityId()`
- `EntityRelationship.isMarried()`

The `/gocreate character` command reads nearby MCA residents. No MCA social/family state is written. The separate MCA x MineColonies Integration 1.0.9 Hotfix remains responsible for its own worker and MCA compatibility.

MCA file: https://www.curseforge.com/minecraft/mc-mods/minecraft-comes-alive-reborn/files/10700562
MCA API reference implementation: https://github.com/otectus/MCAQuests

## Simple Enemy 0.1.6-hotfix.1

The direct bridge uses the public `ICommandableMob` contract:
- `getOrder()`
- `setOrder(OrderType)`
- `getOwnerUUID()`
- `getMoveToTarget()`
- `OrderType` constants: `FOLLOW_COMMANDER`, `HOLD_POSITION`, `MOVE_TO_POSITION`, `FORM_WEDGE`, `FORM_COLUMN`, `CEASE_FIRE`, `FREE_FIRE`, `ATTACK_THAT_TARGET`.

The `/gocreate military` command inspects nearby units. `/gocreate military order <entityId> <OrderType>` enforces owner UUID or operator permission before calling `setOrder`. The runtime jar is the unofficial NeoForge port; do not assume original Forge event buses.

Source contract: https://github.com/NekoYuni/Simple-Enemy-Mod-Public

## Combined Arms 0.1.9 / Superb Warfare 0.8.9.2 / TaCZ 1.1.8

The exact Combined Arms 0.1.9 Curse Maven binary is a compile-only dependency. The isolated adapter calls `PlatoonRegistry.platoonOf(ServerLevel, int)` and reads the returned `Platoon` group ID, commander entity ID, size and member IDs. The call is made only behind the `tacz_sewv` ModList gate. Simple Enemy owns unit orders; Combined Arms owns platoons, vehicle crews, aircraft, runways and its MineColonies compatibility.

The public repository's 1.21.1 port branch is an earlier 0.1.8 line; it is not substituted for the exact 0.1.9 binary. The build validates the actual manifest-pinned binary.

Combined Arms file: https://www.curseforge.com/minecraft/mc-mods/tacz-combined-arms/files/10628381
Source repository: https://github.com/NeoAlive/tacz-simple-enemies-vehicular-warfare

## Create 6.0.10

The source tag is `mc1.21.1-6.0.10`. The current integration uses:
- `BlockEntityBehaviourEvent`
- `AllBlockEntityTypes.BASIN`
- `BasinBlockEntity.getOutputInventory()`
- `SmartInventory.whenContentsChanged(Consumer<Integer>)`

It observes positive output-stack increases in Basin output inventory only. Extraction and transfers are not counted. Output is recorded in the world machine ledger and by MineColonies colony ID when the machine is inside a colony. Other Create machines with direct belt/entity output still need their own output hooks.

Source: https://github.com/Creators-of-Create/Create/tree/mc1.21.1-6.0.10

## Create Aeronautics 1.3.3

The exact bundled JAR metadata declares runtime mod ID `aeronautics_bundled`, version `1.3.3`. Its internal Aeronautics registry namespace remains `aeronautics` (`Aeronautics.MOD_ID = "aeronautics"`), so item/block tag entries use `aeronautics:` while ModList checks use `aeronautics_bundled`.

Verified source API classes:
- `dev.eriksonn.aeronautics.content.blocks.propeller.bearing.contraption.PropellerBearingContraptionEntity`
- `dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.map.BalloonMap`
- `ServerBalloon.isValid()` and `getCenter()`

The bundled JAR contains Simulated, Aeronautics and Offroad. The optional bridge resolves the Aeronautics classes at runtime so nested jar-in-jar packaging does not create a hard startup dependency. The milestone requires the player to be inside a Sable sublevel and either inside the propeller contraption's entity bounds with its bearing entity reporting `isActive()`, or within 12 blocks of a valid (`ServerBalloon.isValid()`) balloon.

Source: https://github.com/Creators-of-Aeronautics/Simulated-Project

## Sable 2.0.7

The exact Curse Maven JAR metadata audit confirms runtime mod ID `sable`, version `2.0.7`. Sable Companion 1.6.0 is the supported addon API; its metadata identifies runtime mod ID `sablecompanion`, version `1.6.0`.
- `SableCompanion.INSTANCE.getContaining(Level, Position)`
- `SubLevelAccess.getUniqueId()`
- `SubLevelAccess.getName()`

The bridge compiles against the companion API and reads the UUID/display name of the containing sublevel. It does not modify physics, transforms or ownership.

Exact Sable source tag: https://github.com/ryanhcode/sable/tree/mc1.21.1-2.0.7-neoforge
Sable Companion API: https://github.com/ryanhcode/sable-companion

## Create: Cosmonautics

The pack contains a local override `cosmonautics-26.12.310-riftborne.jar` (runtime mod ID `rocketnautics`). Its actual `RocketDimensions` class defines `MOON` and `DEEP_SPACE` using resource keys `rocketnautics:moon` and `rocketnautics:deep_space`. The bridge checks those exact dimension keys; entering either dimension completes the Interplanetary Civilisation milestone if its prerequisites are complete.

The manifest also contains Cosmonautics: Warp Drive (project 1644245, file 8850481) and Create Cosmonautics Expansion (project 1640364, file 8582021).

**Pack dependency mismatches confirmed:** the local Cosmonautics override's `neoforge.mods.toml` declares required mod IDs `dimensional_sable` and `aeronautics`. The exact Sable 2.0.7 binary declares `sable`, and the exact Aeronautics bundle declares `aeronautics_bundled`; neither `dimensional_sable` nor `aeronautics` appears as a runtime mod ID in the uploaded manifest. The local Cosmonautics override is therefore not compatible with the Sable/Aeronautics JARs in this pack as currently assembled. It needs a build targeting Sable 2.0.7 and the Aeronautics 1.3.3 bundled mod IDs/APIs, or the missing dependencies must be supplied. Changing only the TOML dependency names is not proven safe because the Cosmonautics binary also references a `dev.egg.dimensionalsable.SubLevelWarper` class that is not packaged inside the override. Go Create safely checks `rocketnautics` at runtime and will not claim the space objective if that mod fails to load.

## Objective progress and colony ownership

Objectives have explicit progress targets. Discoveries increment personal exploration and optional explorer progress. Create 6.0.10 Basin output increments shared MineColonies civilisation progress: 32 produced items complete Begin Industrialisation; a further 256 complete Advanced Industry. The colony owner receives the corresponding personal milestone when the shared colony milestone is reached. Personal and colony objective state/progress are persisted separately and sent to the client.

## Technology restrictions and Create output tracking

The restriction framework uses server-side item/block tags. It blocks use, interaction and placement for gated technology; possession and storage are allowed. Tier IV Aeronautics tags use verified `aeronautics:` registry IDs. Craft-result prevention requires a pre-result-slot hook; `PlayerEvent.ItemCraftedEvent` is post-craft and cannot safely prevent crafting.

Create machine production is separate from player crafting. The current Basin hook records output-only inventory increases and attributes production to the MineColonies colony at that position where available. It is not yet a universal hook for every Create machine.


## Server configuration switches

The switches in `FrameworkConfig` are enforced:
- `ENABLE_CORE_PROGRESSION`: objective advancement and technology gates.
- `ENABLE_DISCOVERY`: structure and Sable sublevel discovery.
- `ENABLE_DAILY_CONTRACTS`: daily contact issuance, acceptance and progress.
- `ENABLE_MANUFACTURING`: player-craft and Create Basin production tracking.
- `ENABLE_TOTAL_WAR`: controls whether the Total War tab is sent to the client.
- `ENABLE_MILITARY_INTEGRATION`: controls Simple Enemy / Combined Arms commands and their UI state.

Total War and military integrations are independent toggles. Both default off; disabling either prevents military commands from operating.


## JEI 19.76.1.484

The pack pins JEI file ID 9882346, runtime mod ID `jei`. The optional plugin uses the JEI 19.76 API:
- `@JeiPlugin` / `IModPlugin`
- `IRecipeCategoryRegistration.addRecipeCategories`
- `IRecipeRegistration.addRecipes`
- `RecipeType.create`

The `Go Create Objectives` JEI category lists the same objective definitions and client-synced state as the dedicated objective screen. When JEI is absent, the client adds a small `GC` button to the vanilla inventory screen instead.
Source: https://github.com/mezz/JustEnoughItems/tree/1.21.1


## Daily contacts and validated contract sources

Nine reusable contact templates are registered:
- Travelling Merchant — deliver 8 `minecraft:gold_ingot` (inventory is checked and items are consumed).
- Prospector — discover one new structure.
- Colony Representative — establish a MineColonies settlement.
- Industrial Contractor — manufacture 32 items; production events, not inventory movement, advance this contract.
- Expedition Leader — discover two new structures.
- Bounty Broker — defeat three hostile entities implementing Minecraft's `Enemy` marker; this does not count player kills.
- Salvage Dealer — deliver 24 `minecraft:iron_nugget`.
- Military Contact — issue a valid order to a Simple Enemy unit owned by the player; progress is recorded only after the actual `ICommandableMob.setOrder(OrderType)` call succeeds.
- Researcher — complete an available civilisation objective.

The contract pool filters out tasks whose backing module is disabled or absent. Contracts are issued once per in-game server day, persist per player, and may be accepted or declined. Declining does not change core progression. A player-target bounty/revenge system is intentionally not part of this patch; it requires a separate claim/protection/PvP validation layer before it can be safely offered.
