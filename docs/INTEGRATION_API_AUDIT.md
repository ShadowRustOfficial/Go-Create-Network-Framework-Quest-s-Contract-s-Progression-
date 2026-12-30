# Go Create Framework — integration API audit
Target: Minecraft 1.21.1 / NeoForge 21.1.233–21.1.234 / Java 21. The Library's July 2026 mod loading log records MineColonies 1.1.1319-1.21.1, Create 6.0.10, Create Aeronautics 1.3.0, Sable 2.0.3, TaCZ 1.1.8-hotfix-r1 and Superb Warfare 0.8.9. The MineColonies API compile-only artifact is pinned to the exact recorded 1.1.1319 file ID (Curse Maven 8138370).

## MineColonies — implemented read-only bridge
Compiled against the 1.21.1 public API from upstream branch version/1.21:
- IMinecoloniesAPI.getInstance().getColonyManager()
- IColonyManager.getIColonyByOwner(Level, Player)
- IColonyManager.getColonyByPosFromWorld(Level, BlockPos)
- IColony.getID(), getName(), getCenter(), getDimension(), isCoordInColony(Level, BlockPos)
The bridge snapshots owner colony identity/position and completes the settlement milestone only when an owned colony exists and the previous objective is complete. It does not mutate MineColonies buildings, citizens, jobs, research or permissions.
Source: https://github.com/ldtteam/minecolonies/tree/version/1.21

## MCA Reborn 7.8.x — read-only runtime binding
MCA's add-on ecosystem documents package-root changes; the adapter probes forge.net.conczin.mca, forge.net.mca, net.conczin.mca and net.mca. It uses documented public getters: VillagerEntityMCA.getVillagerBrain(), VillagerLike.getProfessionId()/getAgeState(), VillagerBrain.getPersonality(), Personality.getId(), and EntityRelationship.of(...).isMarried(). No MCA state is written. If the known root or methods are absent, the bridge returns no snapshot.
Reference implementation and member manifest: https://github.com/otectus/MCAQuests/blob/main/src/main/java/dev/otectus/mcaquests/compat/mca/McaBinding.java

## Simple Enemy
Simple Enemy's public ICommandableMob contract is getOrder(), setOrder(OrderType), getOwnerUUID(), getMoveToTarget(). The bridge probes that exact interface at runtime and exposes current owner/order/target; it can set an order only when the requested exact enum constant exists. JAR-only events found in the earlier binary inspection (UnitOrderEvent, UnitTargetEvent, UnitOwnerChangedEvent, GarrisonSpawnEvent, UnitLoadoutsLoadingEvent, UnitGoalsSetupEvent) are not wired until their exact event signatures can be tested against the installed 1.21.1 jar.
Source: https://github.com/NekoYuni/Simple-Enemy-Mod-Public

## SBW: Combined Arms / Superb Warfare
The current modpack log contains Superb Warfare 0.8.9 and TaCZ 1.1.8. Combined Arms 0.1.9 was separately inspected earlier and already includes MineColonies raid/guard compatibility. The bridge checks the optional Combined Arms/Superb Warfare/TaCZ stack; it deliberately does not duplicate vehicle AI, crews, aircraft, raids or guard targeting. A direct Combined Arms vehicle API call is deferred until the exact 1.21.1 binary's public entrypoints are confirmed.
Source: https://github.com/NeoAlive/tacz-simple-enemies-vehicular-warfare

## Create production
Player crafting is counted via NeoForge PlayerEvent.ItemCraftedEvent. The modpack log records Create 6.0.10 and Create Aeronautics 1.3.0. Machine output hooks still need the exact Create 6.0.10 / Aeronautics 1.3.0 API signatures. Possession, pickup, loot, trade and inventory transfer are never counted as manufacture.
