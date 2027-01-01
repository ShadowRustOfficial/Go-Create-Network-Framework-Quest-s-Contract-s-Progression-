package com.shadowrustofficial.gocreate.integration;

import com.shadowrustofficial.gocreate.integration.combinedarms.CombinedArmsBridge;
import net.neoforged.fml.ModList;

/** Runtime mod-id diagnostics. IDs intentionally match the supplied Server Test 2027 pack metadata. */
public final class IntegrationStatus {
    private IntegrationStatus() {}

    public static String report() {
        return "MineColonies=" + loaded("minecolonies")
            + ", MCA=" + loaded("mca")
            + ", Create=" + loaded("create")
            + ", Create Big Cannons=" + loaded("createbigcannons")
            + ", Aeronautics bundle=" + loaded("aeronautics_bundled")
            + ", Sable=" + loaded("sable")
            + ", Sable Companion=" + loaded("sablecompanion")
            + ", Farmer's Delight=" + loaded("farmersdelight")
            + ", Hands-On Delight=" + loaded("handson_delight")
            + ", Apocalypse Delight=" + loaded("apocalypsedelight")
            + ", MCA-MineColonies bridge=" + loaded("mcaminecolonies")
            + ", Cosmonautics=" + loaded("rocketnautics")
            + ", Simple Enemy=" + loaded("simpleenemymod")
            + ", Combined Arms=" + CombinedArmsBridge.isCombinedArmsLoaded()
            + ", Superb Warfare=" + CombinedArmsBridge.isSuperbWarfareLoaded()
            + ", TaCZ=" + CombinedArmsBridge.isTaCZLoaded()
            + ", Modpack chapters={" + ModpackChapterStatus.report() + "}";
    }

    private static boolean loaded(String modId) { return ModList.get().isLoaded(modId); }
}
