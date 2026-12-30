package com.shadowrustofficial.gocreate.client;
import net.minecraft.client.Minecraft;import net.neoforged.api.distmarker.Dist;import net.neoforged.bus.api.SubscribeEvent;import net.neoforged.fml.common.EventBusSubscriber;import net.neoforged.neoforge.client.event.ClientTickEvent;
@EventBusSubscriber(modid="gocreate_civilisation",value=Dist.CLIENT)
public final class FrameworkClientEvents {
 private FrameworkClientEvents(){}
 @SubscribeEvent public static void onClientTick(ClientTickEvent.Post event){while(FrameworkKeyMappings.OPEN_OBJECTIVES.consumeClick()){Minecraft mc=Minecraft.getInstance();if(mc.player!=null)mc.setScreen(new ObjectiveScreen());}}
}
