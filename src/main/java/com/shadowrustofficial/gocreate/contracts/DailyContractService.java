package com.shadowrustofficial.gocreate.contracts;
import com.shadowrustofficial.gocreate.persistence.*;import net.minecraft.network.chat.Component;import net.minecraft.server.level.ServerPlayer;import java.util.List;
public final class DailyContractService {
 private static final List<DailyContract> CONTRACTS=List.of(
  new DailyContract("merchant_supply","Travelling Merchant","A Reliable Customer","Deliver a useful supply of processed materials.","delivery",80),
  new DailyContract("prospector_survey","Prospector","Survey the Land","Record a new structure or point of interest.","discovery",90),
  new DailyContract("colony_representative","Colony Representative","A Growing Settlement","Contribute to settlement infrastructure.","colony",100),
  new DailyContract("industrial_contractor","Industrial Contractor","Keep the Machines Running","Produce a batch of crafted components.","production",100),
  new DailyContract("expedition_leader","Expedition Leader","Beyond the Frontier","Travel beyond familiar territory and make a discovery.","exploration",120),
  new DailyContract("salvage_dealer","Salvage Dealer","Useful Salvage","Recover useful materials and bring them back safely.","salvage",80));
 private DailyContractService(){}
 public static DailyContract get(String id){return CONTRACTS.stream().filter(c->c.id().equals(id)).findFirst().orElse(null);}
 public static DailyContract issueIfDue(ServerPlayer player){
  GoCreateWorldData data=GoCreateWorldData.get(player.server);PlayerProgress p=data.getOrCreate(player.getUUID());
  long day=player.server.overworld().getDayTime()/24000L;
  if(!p.hasContractFor(day)){int i=Math.floorMod(player.getUUID().hashCode()+(int)day,CONTRACTS.size());DailyContract c=CONTRACTS.get(i);p.issueContract(day,c.id());data.markDirtyData();player.sendSystemMessage(Component.literal("Message received — "+c.persona()+": "+c.title()));}
  return get(p.activeContract());
 }
 /** Reserved for objective-specific validators; never call merely because a player claims completion. */
 public static boolean completeValidated(ServerPlayer player){
  GoCreateWorldData data=GoCreateWorldData.get(player.server);PlayerProgress p=data.getOrCreate(player.getUUID());DailyContract c=get(p.activeContract());
  if(c==null||p.contractComplete())return false;p.completeContract();data.markDirtyData();player.giveExperiencePoints(c.rewardExperience());
  player.sendSystemMessage(Component.literal("Contract completed: "+c.title()+" (+"+c.rewardExperience()+" XP)"));return true;
 }
}
