package com.shadowrustofficial.gocreate.network;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;import net.neoforged.neoforge.network.registration.PayloadRegistrar;
public final class FrameworkNetwork {
 private FrameworkNetwork(){}
 public static void register(RegisterPayloadHandlersEvent event){PayloadRegistrar registrar=event.registrar("1");registrar.playToClient(ProgressSyncPayload.TYPE,ProgressSyncPayload.STREAM_CODEC);}
}
