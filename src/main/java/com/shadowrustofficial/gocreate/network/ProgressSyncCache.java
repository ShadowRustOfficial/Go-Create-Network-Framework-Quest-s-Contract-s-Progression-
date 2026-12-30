package com.shadowrustofficial.gocreate.network;

import java.util.Set;

public final class ProgressSyncCache {
    private static int tier;
    private static Set<String> completed = Set.of(), discoveries = Set.of();
    private static String contract = "";
    private static boolean contractComplete, contractAccepted, contractDeclined;
    private static int contractProgress, contractTarget;

    private ProgressSyncCache() {}

    public static void apply(ProgressSyncPayload payload) {
        tier = payload.eraTier();
        completed = Set.copyOf(payload.completed());
        discoveries = Set.copyOf(payload.discoveries());
        ProgressSyncPayload.ContractData data = payload.contract();
        contract = data.id();
        contractComplete = data.complete();
        contractAccepted = data.accepted();
        contractDeclined = data.declined();
        contractProgress = data.progress();
        contractTarget = data.target();
    }

    public static int eraTier() { return tier; }
    public static boolean complete(String id) { return completed.contains(id); }
    public static boolean discovered(String id) { return discoveries.contains(id); }
    public static Set<String> discoveries() { return discoveries; }
    public static int discoveryCount() { return discoveries.size(); }
    public static String contractId() { return contract; }
    public static boolean contractComplete() { return contractComplete; }
    public static boolean contractAccepted() { return contractAccepted; }
    public static boolean contractDeclined() { return contractDeclined; }
    public static int contractProgress() { return contractProgress; }
    public static int contractTarget() { return contractTarget; }
}
