package com.shadowrustofficial.gocreate.integration;
import net.neoforged.fml.ModList;import com.shadowrustofficial.gocreate.integration.combinedarms.CombinedArmsBridge;
public final class IntegrationStatus {
 private IntegrationStatus(){}
 public static String report(){return "MineColonies="+ModList.get().isLoaded("minecolonies")+", MCA="+ModList.get().isLoaded("mca")+", Simple Enemy="+ModList.get().isLoaded("simpleenemymod")+", "+CombinedArmsBridge.status();}
}
