# Go Create Framework — integration API audit
Target: Minecraft 1.21.1 / NeoForge / Java 21.

## MineColonies
Verified upstream public API names: IMinecoloniesAPI.getInstance(), IMinecoloniesAPI.getColonyManager(), IColonyManager.getIColonyByOwner(Level, Player), getIColonyByOwner(Level, UUID), IColony.getName(), getID(), getCenter(), getDimension(), getCitizenManager(), getServerBuildingManager(), getResearchManager(), getPermissions(), getRequestManager(), and IColony.isCoordInColony(Level, BlockPos).
Sources: https://github.com/ldtteam/minecolonies/blob/version/main/src/main/java/com/minecolonies/api/IMinecoloniesAPI.java ; https://github.com/ldtteam/minecolonies/blob/version/main/src/main/java/com/minecolonies/api/colony/IColonyManager.java ; https://github.com/ldtteam/minecolonies/blob/version/main/src/main/java/com/minecolonies/api/colony/IColony.java
MineColonies addon policy recommends public APIs/events and discourages mixins, bytecode transformation and invasive reflection. Some upstream source imports Forge packages; exact NeoForge artifact and dependency namespace must be validated before hard linkage. Combined Arms already implements MineColonies raid/guard compatibility.

## MCA Reborn
Mod id mca; target line 7.8.x and the previously inspected server jar was 7.8.8. Addon documentation records the net.conczin.mca namespace and evolving personality/trait data models. Until the exact 7.8.8 jar is inspected, avoid guessed fields or reflective member names. MCA remains authoritative for age, personality, family and relationships.
References: https://modrinth.com/mod/minecraft-comes-alive-reborn/changelog ; https://github.com/otectus/MCAQuests

## Simple Enemy
Public source interface net.nekoyuni.SimpleEnemyMod.entity.ai.orders.ICommandableMob exposes getOrder(), setOrder(OrderType), getOwnerUUID(), and getMoveToTarget(). Earlier inspection of the user's 1.21.1 jar also found UnitOrderEvent, UnitTargetEvent, UnitOwnerChangedEvent, GarrisonSpawnEvent, UnitLoadoutsLoadingEvent and UnitGoalsSetupEvent. Their constructors and payload accessors must be confirmed from the exact binary before compile-time use.
Source: https://github.com/NekoYuni/Simple-Enemy-Mod-Public

## SBW Combined Arms
The public source checkout contains com.neoalive.tacz_sewv.compat.MineColoniesCompat and SewvArmoredRaidEvent implements IColonyRaidEvent. It already handles armoured raids and MineColonies compatibility; do not duplicate raids, guard targeting, vehicle AI, crews or aircraft. Go Create should own civilisation/division metadata and use verified Simple Enemy ownership and lifecycle events.
Source: https://github.com/NeoAlive/tacz-simple-enemies-vehicular-warfare

## Create
Player crafting is counted via NeoForge PlayerEvent.ItemCraftedEvent. Machine output hooks must be tied to the exact installed Create 1.21.1 API and distinguish production from inventory movement, loot, pickups and trades.

## Still needed
The complete mods folder JAR list and exact MineColonies, MCA, Simple Enemy, Combined Arms, Create and Aeronautics JARs are required for safe compile-time API integration. Those binaries were not mounted in this execution session, so no event signatures are guessed.
