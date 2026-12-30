package com.shadowrustofficial.gocreate.discovery;
import com.shadowrustofficial.gocreate.persistence.*; import net.minecraft.network.chat.Component; import net.minecraft.server.level.ServerPlayer; import net.minecraft.resources.ResourceLocation;
public final class DiscoveryService {
 private DiscoveryService(){}
 /** Integrations call this only after a server-side structure/location validation. */
 public static boolean discover(ServerPlayer player,ResourceLocation discoveryId,String displayName){
  if(player==null||player.level().isClientSide())return false;
  GoCreateWorldData data=GoCreateWorldData.get(player.server);PlayerProgress progress=data.getOrCreate(player.getUUID());
  if(!progress.discover(discoveryId.toString()))return false;data.markDirtyData();
  player.displayClientMessage(Component.literal("✦ Discovery recorded: "+displayName),true);
  player.sendSystemMessage(Component.literal("New discovery added to your journal: "+displayName));return true;
 }
}
