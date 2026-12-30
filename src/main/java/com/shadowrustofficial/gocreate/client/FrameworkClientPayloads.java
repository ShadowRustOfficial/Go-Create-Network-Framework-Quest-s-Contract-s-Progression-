package com.shadowrustofficial.gocreate.client;
import com.shadowrustofficial.gocreate.network.ProgressSyncPayload;import net.neoforged.api.distmarker.Dist;import net.neoforged.bus.api.SubscribeEvent;import net.neoforged.fml.common.EventBusSubscriber;import net.neoforged.neoforge.network.event.RegisterClientPayloadHandlersEvent;
@EventBusSubscriber(modid="gocreate_civilisation",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class FrameworkClientPayloads {
 private FrameworkClientPayloads(){}
 @SubscribeEvent public static void register(RegisterClientPayloadHandlersEvent event){event.register(ProgressSyncPayload.TYPE,(payload,context)->context.enqueueWork(()->ClientProgressCache.apply(payload)));}
}
