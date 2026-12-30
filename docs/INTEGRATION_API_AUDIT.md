# Go Create Framework — integration API audit
Target: Minecraft 1.21.1 / NeoForge / Java 21. This separates verified public API names from integration points requiring exact installed-artifact validation.

## MineColonies
Verified upstream public names:
- IMinecoloniesAPI.getInstance()
- IMinecoloniesAPI.getColonyManager()
- IColonyManager.getIColonyByOwner(Level, Player) and getIColonyByOwner(Level, UUID)
- IColony.getName(), getID(), getCenter(), getDimension(), getCitizenManager(), getServerBuildingManager(), getResearchManager(), getPermissions(), getRequestManager()
- IColony.isCoordInColony(Level, BlockPos)
Sources: https://github.com/ldtteam/minecolonies/blob/version/main/src/main/java/com/minecolonies/api/IMinecoloniesAPI.java ; https://github.com/ldtteam/minecolonies/blob/version/main/src/main/java/com/minecolonies/api/colony/IColonyManager.java ; https://github.com/ldtteam/minecolonies/blob/version/main/src/main/java/com/minecolonies/api/colony/IColony.java
MineColonies' published addon policy requires public APIs/events and discourages mixins, bytecode transformation and invasive reflection. The current upstream checkout includes Forge package imports in parts of the API; no hard compile dependency should be added until the exact NeoForge JAR used by the server is verified. Combined Arms already has its own MineColonies raid/guard integration.

## MCA Reborn
Mod id: mca. 1.21.1 NeoForge line is 7.8.x; previously inspected server artefact was 7.8.8. Current addon ecosystem uses net.conczin.mca namespace, but data model changes across releases. Do not bind to guessed fields or reflective names. The framework's MCA bridge should read MCA-authoritative relationship, age, personality and family information only after exact 7.8.8 class signatures are inspected.
References: https://modrinth.com/mod/minecraft-comes-alive-reborn/changelog ; https://github.com/otectus/MCAQuests

## Simple Enemy
Public source interface net.nekoyuni.SimpleEnemyMod.entity.ai.orders.ICommandableMob exposes getOrder(), setOrder(OrderType), getOwnerUUID(), getMoveToTarget(). The user's earlier inspection of their 1.21.1 JAR also found UnitOrderEvent, UnitTargetEvent, UnitOwnerChangedEvent, GarrisonSpawnEvent, UnitLoadoutsLoadingEvent and UnitGoalsSetupEvent. Those JAR-only event names must have their exact constructors and payload signatures confirmed against that installed JAR before compile-time use.
Source: https://github.com/NekoYuni/Simple-Enemy-Mod-Public

## SBW: Combined Arms
Public source checkout exposes com.neoalive.tacz_sewv.compat.MineColoniesCompat and SewvArmoredRaidEvent implements IColonyRaidEvent. The code already integrates armoured raids with MineColonies, and imports Superb Warfare VehicleEntity. Do not duplicate raid, guard targeting, vehicle AI, crews or aircraft. Go Create should own civilisation/division records and only associate deployed units through verified Simple Enemy ownership and lifecycle events.
Source: https://github.com/NeoAlive/tacz-simple-enemies-vehicular-warfare

## Create production
The initial ledger counts player-crafted items through NeoForge PlayerEvent.ItemCraftedEvent. Machine production must be wired to Create's exact 1.21.1 output hooks / block-entity lifecycle after the installed Create and addon versions are audited. Possession, pickups, loot, trades, hoppers and inventory transfers are not manufacture.

## Required artefacts for complete hard integrations
The full server mods directory JAR list and exact MineColonies, MCA, Simple Enemy, Combined Arms, Create and Aeronautics JARs are required to safely wire optional bridges. A prior JAR inspection is noted in the conversation, but those binary files are not mounted in this execution session. Do not guess event signatures from class names.
