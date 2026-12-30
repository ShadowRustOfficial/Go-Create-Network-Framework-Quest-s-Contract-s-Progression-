package com.shadowrustofficial.gocreate.client;
import com.shadowrustofficial.gocreate.network.ProgressSyncPayload;import net.neoforged.api.distmarker.Dist;import net.neoforged.bus.api.SubscribeEvent;import net.neoforged.fml.common.EventBusSubscriber;import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
@EventBusSubscriber(modid="gocreate_civilisation",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class FrameworkClientPayloads {private FrameworkClientPayloads(){}@SubscribeEvent public static void register(RegisterClientPayloadHandlersEvent e){e.register(ProgressSyncPayload.TYPE,(payload,context)->ClientProgressCache.apply(payload));}}
