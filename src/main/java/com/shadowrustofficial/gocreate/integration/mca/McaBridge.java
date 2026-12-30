package com.shadowrustofficial.gocreate.integration.mca;
import net.minecraft.world.entity.Entity;import java.lang.reflect.Method;import java.util.Optional;
/** Read-only MCA binding. MCA 7.8.x has no stable compile-time addon API; this probes documented public getters and known package roots. */
public final class McaBridge {
 private static final String[] ROOTS={"forge.net.conczin.mca.","forge.net.mca.","net.conczin.mca.","net.mca."};
 private McaBridge(){}
 public static Optional<ResidentSnapshot> inspect(Entity entity){
  if(entity==null)return Optional.empty();
  for(String root:ROOTS){try{
   ClassLoader loader=entity.getClass().getClassLoader();Class<?> villager=Class.forName(root+"entity.VillagerEntityMCA",false,loader);
   if(!villager.isInstance(entity))continue;
   Object brain=invoke(entity,"getVillagerBrain");Object personality=brain==null?null:invoke(brain,"getPersonality");
   Object personalityId=personality==null?null:invoke(personality,"getId");
   Object profession=invoke(entity,"getProfessionId");Object age=invoke(entity,"getAgeState");
   Object relationship=relationship(root,entity);Object married=relationship==null?null:invoke(relationship,"isMarried");
   return Optional.of(new ResidentSnapshot(entity.getUUID(),entity.getName().getString(),text(profession),text(age),text(personalityId==null?personality:personalityId),Boolean.TRUE.equals(married)));
  }catch(ClassNotFoundException ignored){}catch(Throwable ignored){return Optional.empty();}}
  return Optional.empty();
 }
 private static Object relationship(String root,Entity entity){try{Class<?> type=Class.forName(root+"entity.ai.relationship.EntityRelationship",false,entity.getClass().getClassLoader());for(Method m:type.getMethods())if(m.getName().equals("of")&&java.lang.reflect.Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==1&&m.getParameterTypes()[0].isAssignableFrom(entity.getClass()))return m.invoke(null,entity);}catch(Throwable ignored){}return null;}
 private static Object invoke(Object target,String name){if(target==null)return null;try{return target.getClass().getMethod(name).invoke(target);}catch(Throwable ignored){return null;}}
 private static String text(Object value){return value==null?"":value.toString();}
 public record ResidentSnapshot(java.util.UUID uuid,String name,String professionId,String ageState,String personalityId,boolean married){}
}
