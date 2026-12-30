package com.shadowrustofficial.gocreate.progression;
import com.shadowrustofficial.gocreate.persistence.*;import net.minecraft.server.level.ServerPlayer;import java.util.*;
public final class ObjectiveService {
 private ObjectiveService(){}
 public static ObjectiveState state(PlayerProgress p,ObjectiveDefinition o){if(p.isComplete(o.id()))return ObjectiveState.COMPLETE;for(String id:o.prerequisites())if(!p.isComplete(id))return ObjectiveState.LOCKED;return o.category()==ObjectiveCategory.OPTIONAL?ObjectiveState.OPTIONAL:ObjectiveState.ACTIVE;}
 public static CompletionResult complete(GoCreateWorldData data,PlayerProgress p,String id){
  ObjectiveDefinition o=ObjectiveRegistry.get(id).orElse(null);if(o==null)return CompletionResult.unknownObjectiveResult();if(p.isComplete(id))return CompletionResult.alreadyCompleteResult();
  List<String> missing=missing(p,o);if(!missing.isEmpty())return CompletionResult.missingPrerequisites(missing);
  p.complete(id);p.setEraTier(Math.max(p.eraTier(),o.era().tier()));data.markDirtyData();return CompletionResult.successResult();
 }
 public static CompletionResult completeWithReward(GoCreateWorldData data,ServerPlayer player,String id){
  PlayerProgress p=data.getOrCreate(player.getUUID());CompletionResult result=complete(data,p,id);
  if(result.completed())ObjectiveRegistry.get(id).ifPresent(o->grantReward(player,o));return result;
 }
 public static CompletionResult skip(GoCreateWorldData data,ServerPlayer player,String id){
  ObjectiveDefinition o=ObjectiveRegistry.get(id).orElse(null);if(o==null)return CompletionResult.unknownObjectiveResult();
  PlayerProgress p=data.getOrCreate(player.getUUID());if(p.isComplete(id))return CompletionResult.alreadyCompleteResult();
  if(!o.skippable()||o.category()==ObjectiveCategory.MANDATORY)return CompletionResult.notSkippableResult();
  List<String> missing=missing(p,o);if(!missing.isEmpty())return CompletionResult.missingPrerequisites(missing);
  int cost=o.skipExperiencePoints();if(player.totalExperience<cost)return CompletionResult.insufficientExperience(cost,player.totalExperience);
  player.giveExperiencePoints(-cost);CompletionResult result=complete(data,p,id);if(result.completed())grantReward(player,o);return result;
 }
 private static List<String> missing(PlayerProgress p,ObjectiveDefinition o){List<String> m=new ArrayList<>();for(String id:o.prerequisites())if(!p.isComplete(id))m.add(id);return m;}
 private static void grantReward(ServerPlayer player,ObjectiveDefinition o){if(o.reward().experiencePoints()>0)player.giveExperiencePoints(o.reward().experiencePoints());if(!o.reward().message().isBlank())player.sendSystemMessage(net.minecraft.network.chat.Component.literal(o.reward().message()));}
 public record CompletionResult(boolean completed,boolean alreadyComplete,boolean unknownObjective,boolean notSkippable,int requiredExperience,int availableExperience,List<String> missingPrerequisites){
  public CompletionResult{missingPrerequisites=List.copyOf(missingPrerequisites);}
  public static CompletionResult successResult(){return new CompletionResult(true,false,false,false,0,0,List.of());}
  public static CompletionResult alreadyCompleteResult(){return new CompletionResult(false,true,false,false,0,0,List.of());}
  public static CompletionResult unknownObjectiveResult(){return new CompletionResult(false,false,true,false,0,0,List.of());}
  public static CompletionResult notSkippableResult(){return new CompletionResult(false,false,false,true,0,0,List.of());}
  public static CompletionResult insufficientExperience(int r,int a){return new CompletionResult(false,false,false,false,r,a,List.of());}
  public static CompletionResult missingPrerequisites(List<String> ids){return new CompletionResult(false,false,false,false,0,0,ids);}
 }
}
