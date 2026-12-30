package com.shadowrustofficial.gocreate.integration.minecolonies;
import com.minecolonies.api.colony.IColony;import com.minecolonies.api.colony.IColonyManager;import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;import com.shadowrustofficial.gocreate.progression.ObjectiveService;import com.shadowrustofficial.gocreate.network.ProgressSyncService;import net.minecraft.core.BlockPos;import net.minecraft.server.level.ServerPlayer;import net.minecraft.server.level.ServerLevel;import java.util.Optional;
/** Read-only adapter against the MineColonies 1.21.1 public API. MineColonies owns colony simulation. */
public final class MineColoniesBridge {
 private MineColoniesBridge(){}
 public static Optional<ColonySnapshot> findOwnedColony(ServerPlayer p){IColony c=IColonyManager.getInstance().getIColonyByOwner(p.serverLevel(),p);return Optional.ofNullable(c).map(MineColoniesBridge::snapshot);}
 public static Optional<ColonySnapshot> findColonyAt(ServerLevel level,BlockPos pos){IColony c=IColonyManager.getInstance().getColonyByPosFromWorld(level,pos);return Optional.ofNullable(c).map(MineColoniesBridge::snapshot);}
 public static boolean isInsideColony(ServerLevel level,BlockPos pos){IColony c=IColonyManager.getInstance().getColonyByPosFromWorld(level,pos);return c!=null&&c.isCoordInColony(level,pos);}
 /** Completes the settlement milestone only after the player owns a real MineColonies colony and the prerequisite is met. */
 public static boolean refreshProgress(ServerPlayer p){if(findOwnedColony(p).isEmpty())return false;GoCreateWorldData d=GoCreateWorldData.get(p.server);var progress=d.getOrCreate(p.getUUID());if(!progress.isComplete("gocreate.t0.explore_surroundings"))return false;var result=ObjectiveService.completeWithReward(d,p,"gocreate.t1.establish_settlement");if(result.completed())ProgressSyncService.sync(p);return result.completed();}
 private static ColonySnapshot snapshot(IColony c){return new ColonySnapshot(c.getID(),c.getName(),c.getCenter().immutable(),c.getDimension().location().toString());}
 public record ColonySnapshot(int colonyId,String name,BlockPos center,String dimension){}
}
