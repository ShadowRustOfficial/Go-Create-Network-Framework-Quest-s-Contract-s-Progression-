package com.shadowrustofficial.gocreate.integration.combinedarms;
import net.neoforged.fml.ModList;
/** Capability gate for the optional Combined Arms stack. Tactical/vehicle behaviour remains owned by the dependency mods. */
public final class CombinedArmsBridge {
 private CombinedArmsBridge(){}
 public static boolean isCombinedArmsLoaded(){return ModList.get().isLoaded("tacz_sewv");}
 public static boolean isSuperbWarfareLoaded(){return ModList.get().isLoaded("superbwarfare");}
 public static boolean isTaCZLoaded(){return ModList.get().isLoaded("tacz");}
 public static boolean canUseVehicleStack(){return isCombinedArmsLoaded()&&isSuperbWarfareLoaded()&&isTaCZLoaded();}
 public static String status(){return "Combined Arms="+isCombinedArmsLoaded()+", Superb Warfare="+isSuperbWarfareLoaded()+", TaCZ="+isTaCZLoaded();}
}
