package com.shadowrustofficial.gocreate.contracts;
import com.shadowrustofficial.gocreate.config.FrameworkConfig;import com.shadowrustofficial.gocreate.network.ProgressSyncService;import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;import com.shadowrustofficial.gocreate.persistence.PlayerProgress;
import com.shadowrustofficial.gocreate.progression.ObjectiveRegistry;import net.minecraft.core.registries.BuiltInRegistries;import net.minecraft.network.chat.Component;import net.minecraft.resources.ResourceLocation;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.player.Inventory;import net.minecraft.world.item.Item;import net.minecraft.world.item.ItemStack;import net.minecraft.world.item.Items;import net.neoforged.fml.ModList;import java.util.List;import java.util.Random;
public final class DailyContractService {
 private static final List<DailyContract> CONTRACTS=List.of(
  new DailyContract("merchant_supply","Travelling Merchant","A Reliable Customer","Deliver 8 gold ingots to settle an outstanding trade.","delivery",8,80,"minecraft:gold_ingot"),
  new DailyContract("prospector_survey","Prospector","Survey the Frontier","Discover one new structure or registered point of interest.","discovery",1,90),
  new DailyContract("colony_representative","Colony Representative","A Growing Settlement","Establish a MineColonies settlement.","colony",1,120),
  new DailyContract("industrial_contractor","Industrial Contractor","Keep Production Moving","Manufacture 32 items through player crafting.","production",32,100),
  new DailyContract("expedition_frontier","Expedition Leader","Beyond the Known Map","Record two new structure discoveries.","discovery",2,120),
  new DailyContract("bounty_broker","Bounty Broker","Clear the Roads","Eliminate three hostile creatures.","combat",3,90),
  new DailyContract("salvage_dealer","Salvage Dealer","Useful Scrap","Deliver 24 iron nuggets for reclamation.","salvage",24,70,"minecraft:iron_nugget"),
  new DailyContract("military_contact","Military Contact","Prove Your Command","Issue a valid order to one of your Simple Enemy units.","military",1,110),
  new DailyContract("researcher","Researcher","Document Your Progress","Complete one available civilisation objective.","research",1,100)
 );
 private DailyContractService(){}
 public static DailyContract get(String id){return CONTRACTS.stream().filter(c->c.id().equals(id)).findFirst().orElse(null);}
 private static List<DailyContract> availableContracts(PlayerProgress progress){return CONTRACTS.stream().filter(c->switch(c.objectiveType()){
  case "discovery"->FrameworkConfig.ENABLE_DISCOVERY.get();
  case "colony"->FrameworkConfig.ENABLE_CORE_PROGRESSION.get()&&ModList.get().isLoaded("minecolonies");
  case "production"->FrameworkConfig.ENABLE_MANUFACTURING.get()&&ModList.get().isLoaded("create");
  case "military"->FrameworkConfig.ENABLE_TOTAL_WAR.get()&&FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get()&&ModList.get().isLoaded("simpleenemymod");
  case "research"->FrameworkConfig.ENABLE_CORE_PROGRESSION.get() && ObjectiveRegistry.all().stream().anyMatch(o -> !progress.isComplete(o.id()) && o.prerequisites().stream().allMatch(progress::isComplete));
  default->true;
 }).toList();}
 public static DailyContract issueIfDue(ServerPlayer player){
  if(player==null||!FrameworkConfig.ENABLE_DAILY_CONTRACTS.get())return null;
  GoCreateWorldData data=GoCreateWorldData.get(player.server);PlayerProgress p=data.getOrCreate(player.getUUID());long day=player.server.overworld().getDayTime()/24000L;
  List<DailyContract> available=availableContracts(p);
  DailyContract existing=get(p.activeContract());
  if(existing!=null && !available.contains(existing)){
   p.issueContract(Long.MIN_VALUE, "");
   data.markDirtyData();
   player.sendSystemMessage(Component.literal("A previous offer was withdrawn because its required integration is no longer available. Your core progression is unaffected."));
  }
  boolean unfinishedAccepted = !p.activeContract().isBlank() && p.contractAccepted()
      && !p.contractComplete() && !p.contractDeclined();
  if(!p.hasContractFor(day) && !unfinishedAccepted){
   if(available.isEmpty()){
    p.issueContract(day, "");
    data.markDirtyData();
    player.sendSystemMessage(Component.literal("No daily offer is available today: all contract categories are disabled or their required integrations are unavailable."));
    ProgressSyncService.sync(player);
    return null;
   }
   long seed=player.getUUID().getMostSignificantBits()^player.getUUID().getLeastSignificantBits()^(day*0x9E3779B97F4A7C15L);
   DailyContract c=available.get(new Random(seed).nextInt(available.size()));
   p.issueContract(day,c.id());
   data.markDirtyData();
   player.sendSystemMessage(Component.literal("A message has arrived from "+c.persona()+": "+c.title()+". Open Messages to review the offer."));
   ProgressSyncService.sync(player);
  }
  return get(p.activeContract());
 }
 public static boolean accept(ServerPlayer player){if(player==null||!FrameworkConfig.ENABLE_DAILY_CONTRACTS.get())return false;GoCreateWorldData d=GoCreateWorldData.get(player.server);PlayerProgress p=d.getOrCreate(player.getUUID());DailyContract c=get(p.activeContract());if(c==null||!p.acceptContract())return false;d.markDirtyData();player.sendSystemMessage(Component.literal("Contract accepted: "+c.title()));ProgressSyncService.sync(player);return true;}
 public static boolean decline(ServerPlayer player){if(player==null||!FrameworkConfig.ENABLE_DAILY_CONTRACTS.get())return false;GoCreateWorldData d=GoCreateWorldData.get(player.server);PlayerProgress p=d.getOrCreate(player.getUUID());DailyContract c=get(p.activeContract());if(c==null||!p.declineContract())return false;d.markDirtyData();player.sendSystemMessage(Component.literal("Contract declined. Your civilisation progression is unaffected."));ProgressSyncService.sync(player);return true;}
 public static boolean deliverItems(ServerPlayer player){
  if(player==null||!FrameworkConfig.ENABLE_DAILY_CONTRACTS.get())return false;GoCreateWorldData d=GoCreateWorldData.get(player.server);PlayerProgress p=d.getOrCreate(player.getUUID());DailyContract c=get(p.activeContract());
  if(c==null||!p.contractAccepted()||p.contractComplete()||!(c.objectiveType().equals("delivery")||c.objectiveType().equals("salvage"))){player.sendSystemMessage(Component.literal("You do not have an accepted delivery contract."));return false;}
  ResourceLocation id=ResourceLocation.tryParse(c.requiredItemId());if(id==null)return false;Item item=BuiltInRegistries.ITEM.get(id);if(item==Items.AIR){player.sendSystemMessage(Component.literal("The required contract item is not registered: "+c.requiredItemId()));return false;}
  Inventory inv=player.getInventory();int slots=Math.min(36,inv.getContainerSize()),available=0;for(int i=0;i<slots;i++){ItemStack stack=inv.getItem(i);if(stack.is(item))available+=stack.getCount();}
  if(available<c.targetCount()){player.sendSystemMessage(Component.literal("Required: "+c.targetCount()+" "+item.getDescription().getString()+". You have: "+available+"."));return false;}
  int remaining=c.targetCount();for(int i=0;i<slots&&remaining>0;i++){ItemStack stack=inv.getItem(i);if(!stack.is(item))continue;int remove=Math.min(remaining,stack.getCount());inv.removeItem(i,remove);remaining-=remove;}
  player.inventoryMenu.broadcastChanges();return recordProgress(player,c.objectiveType(),c.targetCount());
 }
 public static boolean recordProgress(ServerPlayer player,String type,int amount){
  if(player==null||amount<=0||!FrameworkConfig.ENABLE_DAILY_CONTRACTS.get())return false;GoCreateWorldData d=GoCreateWorldData.get(player.server);PlayerProgress p=d.getOrCreate(player.getUUID());DailyContract c=get(p.activeContract());
  if(c==null||!p.contractAccepted()||p.contractComplete()||!c.objectiveType().equals(type))return false;
  int current=p.addContractProgress(amount);if(current>=c.targetCount()){p.completeContract();player.giveExperiencePoints(c.rewardExperience());player.sendSystemMessage(Component.literal("Contract completed: "+c.title()+" (+"+c.rewardExperience()+" XP)"));}

  d.markDirtyData();ProgressSyncService.sync(player);return true;
 }
 public static String status(PlayerProgress p){DailyContract c=get(p.activeContract());if(c==null)return "No contract issued";if(p.contractComplete())return "Complete";if(p.contractDeclined())return "Declined";if(!p.contractAccepted())return "Awaiting acceptance";return "In progress: "+Math.min(p.contractProgress(),c.targetCount())+"/"+c.targetCount();}
}
