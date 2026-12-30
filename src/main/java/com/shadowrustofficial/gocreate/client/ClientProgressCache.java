package com.shadowrustofficial.gocreate.client;

import com.shadowrustofficial.gocreate.network.ProgressSyncCache;
import java.util.Set;

public final class ClientProgressCache {
    private ClientProgressCache() {}
    public static int eraTier() { return ProgressSyncCache.eraTier(); }
    public static boolean complete(String id) { return ProgressSyncCache.complete(id); }
    public static boolean discovered(String id) { return ProgressSyncCache.discovered(id); }
    public static Set<String> discoveries() { return ProgressSyncCache.discoveries(); }
    public static int discoveryCount() { return ProgressSyncCache.discoveryCount(); }
    public static String contractId() { return ProgressSyncCache.contractId(); }
    public static boolean contractComplete() { return ProgressSyncCache.contractComplete(); }
    public static boolean contractAccepted() { return ProgressSyncCache.contractAccepted(); }
    public static boolean contractDeclined() { return ProgressSyncCache.contractDeclined(); }
    public static int contractProgress() { return ProgressSyncCache.contractProgress(); }
    public static int contractTarget() { return ProgressSyncCache.contractTarget(); }
}
