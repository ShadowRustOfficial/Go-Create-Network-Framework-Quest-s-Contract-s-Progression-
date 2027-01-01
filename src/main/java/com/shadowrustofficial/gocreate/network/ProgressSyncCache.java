package com.shadowrustofficial.gocreate.network;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class ProgressSyncCache {
    private static int tier;
    private static Set<String> completed = Set.of(), discoveries = Set.of();
    private static Map<String, Integer> objectiveProgress = Map.of();
    private static Set<String> availableQuests = Set.of();
    private static java.util.List<String> nearbyResidents = java.util.List.of();\n    private static ProgressSyncPayload.ClaimData claims = ProgressSyncPayload.ClaimData.none();
    private static java.util.List<String> machineProduction = java.util.List.of(), colonyProduction = java.util.List.of();
    private static boolean serverAvailabilityReceived;
    private static int civilisationId = -1, civilisationTier;
    private static Set<String> civilisationCompleted = Set.of();
    private static Map<String, Integer> civilisationProgress = Map.of();
    private static String contract = "";
    private static boolean contractComplete, contractAccepted, contractDeclined;
    private static int contractProgress, contractTarget;
    private static boolean totalWarEnabled, militaryIntegrationsEnabled, coreProgression = true, discoveryEnabled = true, dailyContractsEnabled = true, manufacturingEnabled = true, canManageConfig;

    private ProgressSyncCache() {}

    public static void apply(ProgressSyncPayload payload) {
        tier = payload.eraTier();
        completed = Set.copyOf(payload.completed());
        discoveries = Set.copyOf(payload.discoveries());
        objectiveProgress = decodeProgress(payload.objectiveProgress());
        availableQuests = Set.copyOf(payload.clientState().availableQuests());
        serverAvailabilityReceived = true;
        nearbyResidents = java.util.List.copyOf(payload.clientState().nearbyResidents());\n        claims = payload.clientState().claims();
        machineProduction = java.util.List.copyOf(payload.clientState().machineProduction());
        colonyProduction = java.util.List.copyOf(payload.clientState().colonyProduction());

        ProgressSyncPayload.CivilisationData civilisation = payload.civilisation();
        civilisationId = civilisation.colonyId();
        civilisationTier = civilisation.eraTier();
        civilisationCompleted = Set.copyOf(civilisation.completed());
        civilisationProgress = decodeProgress(civilisation.objectiveProgress());

        ProgressSyncPayload.ContractData data = payload.clientState().contract();
        contract = data.id();
        contractComplete = data.complete();
        contractAccepted = data.accepted();
        contractDeclined = data.declined();
        contractProgress = data.progress();
        contractTarget = data.target();

        totalWarEnabled = payload.clientState().modules().totalWarEnabled();
        militaryIntegrationsEnabled = payload.clientState().modules().militaryIntegrationEnabled();
        coreProgression = payload.clientState().modules().coreProgression();
        discoveryEnabled = payload.clientState().modules().discovery();
        dailyContractsEnabled = payload.clientState().modules().dailyContracts();
        manufacturingEnabled = payload.clientState().modules().manufacturing();
        canManageConfig = payload.clientState().modules().canManageConfig();
    }

    private static Map<String, Integer> decodeProgress(Iterable<String> entries) {
        Map<String, Integer> progress = new HashMap<>();
        for (String entry : entries) {
            int separator = entry.lastIndexOf('=');
            if (separator <= 0) continue;
            try {
                progress.put(entry.substring(0, separator), Integer.parseInt(entry.substring(separator + 1)));
            } catch (NumberFormatException ignored) {}
        }
        return Map.copyOf(progress);
    }

    public static int eraTier() { return tier; }
    public static boolean complete(String id) { return completed.contains(id); }
    public static boolean discovered(String id) { return discoveries.contains(id); }
    public static Set<String> discoveries() { return discoveries; }
    public static int discoveryCount() { return discoveries.size(); }
    public static int objectiveProgress(String id) { return objectiveProgress.getOrDefault(id, 0); }
    public static boolean questAvailable(String id) { return !serverAvailabilityReceived || availableQuests.contains(id); }
    public static boolean hasServerAvailability() { return serverAvailabilityReceived; }
    public static java.util.List<String> nearbyResidents() { return nearbyResidents; }\n    public static ProgressSyncPayload.ClaimData claims() { return claims; }
    public static java.util.List<String> machineProduction() { return machineProduction; }
    public static java.util.List<String> colonyProduction() { return colonyProduction; }
    public static int civilisationId() { return civilisationId; }
    public static int civilisationTier() { return civilisationTier; }
    public static Set<String> civilisationCompleted() { return civilisationCompleted; }
    public static boolean civilisationComplete(String id) { return civilisationCompleted.contains(id); }
    public static int civilisationProgress(String id) { return civilisationProgress.getOrDefault(id, 0); }
    public static String contractId() { return contract; }
    public static boolean contractComplete() { return contractComplete; }
    public static boolean contractAccepted() { return contractAccepted; }
    public static boolean contractDeclined() { return contractDeclined; }
    public static int contractProgress() { return contractProgress; }
    public static int contractTarget() { return contractTarget; }
    public static boolean totalWarEnabled() { return totalWarEnabled; }
    public static boolean militaryIntegrationsEnabled() { return militaryIntegrationsEnabled; }
    public static boolean coreProgressionEnabled() { return coreProgression; }
    public static boolean discoveryEnabled() { return discoveryEnabled; }
    public static boolean dailyContractsEnabled() { return dailyContractsEnabled; }
    public static boolean manufacturingEnabled() { return manufacturingEnabled; }
    public static boolean canManageConfig() { return canManageConfig; }
}
