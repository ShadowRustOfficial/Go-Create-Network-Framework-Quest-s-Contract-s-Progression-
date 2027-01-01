package com.shadowrustofficial.gocreate.client;

import com.shadowrustofficial.gocreate.network.ProgressSyncCache;
import com.shadowrustofficial.gocreate.progression.QuestContentRegistry;
import java.util.Set;

public final class ClientProgressCache {
    private ClientProgressCache() {}
    public static int eraTier() { return ProgressSyncCache.eraTier(); }
    public static boolean complete(String id) { return ProgressSyncCache.complete(id); }
    public static boolean discovered(String id) { return ProgressSyncCache.discovered(id); }
    public static Set<String> discoveries() { return ProgressSyncCache.discoveries(); }
    public static int discoveryCount() { return ProgressSyncCache.discoveryCount(); }
    public static int objectiveProgress(String id) { return ProgressSyncCache.objectiveProgress(id); }
    public static boolean questAvailable(String id) {
        if (ProgressSyncCache.hasServerAvailability()) return ProgressSyncCache.questAvailable(id);
        // Wait for the server's authoritative dependency/config list before showing pack quests.
        return QuestContentRegistry.details(id).isEmpty();
    }
    public static java.util.List<String> nearbyResidents() { return ProgressSyncCache.nearbyResidents(); }\n    public static com.shadowrustofficial.gocreate.network.ProgressSyncPayload.ClaimData claims() { return ProgressSyncCache.claims(); }
    public static java.util.List<String> machineProduction() { return ProgressSyncCache.machineProduction(); }
    public static java.util.List<String> colonyProduction() { return ProgressSyncCache.colonyProduction(); }
    public static int civilisationId() { return ProgressSyncCache.civilisationId(); }
    public static int civilisationTier() { return ProgressSyncCache.civilisationTier(); }
    public static Set<String> civilisationCompleted() { return ProgressSyncCache.civilisationCompleted(); }
    public static boolean civilisationComplete(String id) { return ProgressSyncCache.civilisationComplete(id); }
    public static int civilisationProgress(String id) { return ProgressSyncCache.civilisationProgress(id); }
    public static String contractId() { return ProgressSyncCache.contractId(); }
    public static boolean contractComplete() { return ProgressSyncCache.contractComplete(); }
    public static boolean contractAccepted() { return ProgressSyncCache.contractAccepted(); }
    public static boolean contractDeclined() { return ProgressSyncCache.contractDeclined(); }
    public static int contractProgress() { return ProgressSyncCache.contractProgress(); }
    public static int contractTarget() { return ProgressSyncCache.contractTarget(); }
    public static boolean totalWarEnabled() { return ProgressSyncCache.totalWarEnabled(); }
    public static boolean militaryIntegrationsEnabled() { return ProgressSyncCache.militaryIntegrationsEnabled(); }
    public static boolean coreProgressionEnabled() { return ProgressSyncCache.coreProgressionEnabled(); }
    public static boolean discoveryEnabled() { return ProgressSyncCache.discoveryEnabled(); }
    public static boolean dailyContractsEnabled() { return ProgressSyncCache.dailyContractsEnabled(); }
    public static boolean manufacturingEnabled() { return ProgressSyncCache.manufacturingEnabled(); }
    public static boolean canManageConfig() { return ProgressSyncCache.canManageConfig(); }
}
