package com.shadowrustofficial.gocreate.integration.simpleenemy;
import net.minecraft.world.entity.Entity;import java.lang.reflect.Method;import java.util.Optional;import java.util.UUID;
/** Adapter for Simple Enemy's ICommandableMob interface. Uses its public getters/setter without linking the optional mod at class load. */
public final class SimpleEnemyBridge {
 private static final String API="net.nekoyuni.SimpleEnemyMod.entity.ai.orders.ICommandableMob";private SimpleEnemyBridge(){}
 public static Optional<UnitSnapshot> inspect(Entity entity){if(entity==null)return Optional.empty();try{Class<?> api=Class.forName(API,false,entity.getClass().getClassLoader());if(!api.isInstance(entity))return Optional.empty();Object owner=api.getMethod("getOwnerUUID").invoke(entity);Object order=api.getMethod("getOrder").invoke(entity);Object target=api.getMethod("getMoveToTarget").invoke(entity);return Optional.of(new UnitSnapshot(entity.getUUID(),owner instanceof UUID u?u:null,order==null?"":order.toString(),target==null?"":target.toString()));}catch(Throwable ignored){return Optional.empty();}}
 /** Order names are read from the installed API enum at runtime; caller must supply an exact enum constant. */
 @SuppressWarnings({"unchecked","rawtypes"}) public static boolean setOrder(Entity entity,String exactEnumConstant){if(entity==null||exactEnumConstant==null)return false;try{Class<?> api=Class.forName(API,false,entity.getClass().getClassLoader());if(!api.isInstance(entity))return false;Method getter=api.getMethod("getOrder");Class<?> orderType=getter.getReturnType();if(!orderType.isEnum())return false;Object value=Enum.valueOf((Class<? extends Enum>)orderType.asSubclass(Enum.class),exactEnumConstant);api.getMethod("setOrder",orderType).invoke(entity,value);return true;}catch(Throwable ignored){return false;}}
 public record UnitSnapshot(UUID entityId,UUID ownerUuid,String order,String moveTarget){}
}
