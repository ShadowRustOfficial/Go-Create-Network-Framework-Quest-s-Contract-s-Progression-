package com.shadowrustofficial.gocreate.production;
import com.shadowrustofficial.gocreate.persistence.*;import net.minecraft.resources.ResourceLocation;import net.minecraft.server.level.ServerPlayer;
public final class ProductionTracker {
 public enum Source{PLAYER_CRAFT,MACHINE_OUTPUT,MANUAL_INTEGRATION} private ProductionTracker(){}
 /** Counts verified manufacture only; never count pickup, loot, trade or inventory transfer. */
 public static void record(ServerPlayer player,ResourceLocation item,int amount,Source source){
  if(player==null||item==null||amount<=0)return;GoCreateWorldData data=GoCreateWorldData.get(player.server);
  data.getOrCreate(player.getUUID()).recordProduction(item.toString(),amount);data.markDirtyData();
 }
}
