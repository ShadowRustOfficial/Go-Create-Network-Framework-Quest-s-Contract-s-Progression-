package com.shadowrustofficial.gocreate.network;
import com.shadowrustofficial.gocreate.persistence.*;import net.minecraft.server.level.ServerPlayer;import net.neoforged.neoforge.network.PacketDistributor;import java.util.List;
public final class ProgressSyncService {
 private ProgressSyncService(){}
 public static void sync(ServerPlayer player){
  PlayerProgress p=GoCreateWorldData.get(player.server).getOrCreate(player.getUUID());
  PacketDistributor.sendToPlayer(player,new ProgressSyncPayload(p.eraTier(),List.copyOf(p.completedObjectives()),List.copyOf(p.discoveries()),p.activeContract(),p.contractComplete()));
 }
}
