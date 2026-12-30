package com.shadowrustofficial.gocreate.network;
import com.shadowrustofficial.gocreate.client.ClientProgressCache;import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public final class FrameworkNetwork {private FrameworkNetwork(){}public static void register(RegisterPayloadHandlersEvent e){e.registrar("1").playToClient(ProgressSyncPayload.TYPE,ProgressSyncPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->ClientProgressCache.apply(payload)));}}
