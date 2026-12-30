package com.shadowrustofficial.gocreate.client;
import com.shadowrustofficial.gocreate.network.ProgressSyncPayload;import java.util.*;
public final class ClientProgressCache {
 private static int eraTier;private static Set<String> completed=Set.of(),discoveries=Set.of();private static String contractId="";private static boolean contractComplete;
 private ClientProgressCache(){}
 public static void apply(ProgressSyncPayload p){eraTier=p.eraTier();completed=Set.copyOf(p.completed());discoveries=Set.copyOf(p.discoveries());contractId=p.contractId();contractComplete=p.contractComplete();}
 public static int eraTier(){return eraTier;}public static boolean complete(String id){return completed.contains(id);}
 public static boolean discovered(String id){return discoveries.contains(id);}public static String contractId(){return contractId;}public static boolean contractComplete(){return contractComplete;}
}
