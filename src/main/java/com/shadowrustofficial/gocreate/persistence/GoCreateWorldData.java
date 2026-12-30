package com.shadowrustofficial.gocreate.persistence;
import net.minecraft.core.HolderLookup; import net.minecraft.nbt.*; import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes; import net.minecraft.world.level.saveddata.SavedData; import java.util.*;
public final class GoCreateWorldData extends SavedData {
 private static final String DATA_NAME="gocreate_civilisation_framework";
 public static final Factory<GoCreateWorldData> FACTORY=new Factory<>(GoCreateWorldData::new,GoCreateWorldData::load,DataFixTypes.LEVEL);
 private final Map<UUID,PlayerProgress> players=new HashMap<>(); public GoCreateWorldData(){}
 public static GoCreateWorldData load(CompoundTag tag,HolderLookup.Provider registries){
  GoCreateWorldData data=new GoCreateWorldData(); ListTag list=tag.getList("Players",Tag.TAG_COMPOUND);
  for(int i=0;i<list.size();i++){CompoundTag p=list.getCompound(i);try{
   UUID id=p.getUUID("UUID"); PlayerProgress progress=new PlayerProgress(id); progress.setEraTier(p.getInt("EraTier"));
   ListTag o=p.getList("CompletedObjectives",Tag.TAG_STRING); List<String> ids=new ArrayList<>();for(int j=0;j<o.size();j++)ids.add(o.getString(j));progress.loadCompleted(ids);
   ListTag d=p.getList("Discoveries",Tag.TAG_STRING);List<String> found=new ArrayList<>();for(int j=0;j<d.size();j++)found.add(d.getString(j));progress.loadDiscoveries(found);
   CompoundTag pt=p.getCompound("Production");Map<String,Long> prod=new HashMap<>();for(String key:pt.getAllKeys())prod.put(key,pt.getLong(key));progress.loadProduction(prod);
   progress.loadContract(p.getLong("ContractDay"),p.getString("ActiveContract"),p.getBoolean("ContractComplete"));data.players.put(id,progress);
  }catch(IllegalArgumentException ignored){}}
  return data;
 }
 public PlayerProgress getOrCreate(UUID id){PlayerProgress p=players.get(id);if(p==null){p=new PlayerProgress(id);players.put(id,p);setDirty();}return p;}
 public Collection<PlayerProgress> allPlayers(){return Collections.unmodifiableCollection(players.values());}
 public void markDirtyData(){setDirty();}
 @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries){
  ListTag list=new ListTag();for(PlayerProgress p:players.values()){CompoundTag n=new CompoundTag();n.putUUID("UUID",p.playerId());n.putInt("EraTier",p.eraTier());
   ListTag o=new ListTag();p.completedObjectives().forEach(id->o.add(StringTag.valueOf(id)));n.put("CompletedObjectives",o);
   ListTag d=new ListTag();p.discoveries().forEach(id->d.add(StringTag.valueOf(id)));n.put("Discoveries",d);
   CompoundTag prod=new CompoundTag();p.production().forEach(prod::putLong);n.put("Production",prod);
   n.putLong("ContractDay",p.contractDay());n.putString("ActiveContract",p.activeContract());n.putBoolean("ContractComplete",p.contractComplete());list.add(n);}
  tag.put("Players",list);return tag;
 }
 public static GoCreateWorldData get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(FACTORY,DATA_NAME);}
}
