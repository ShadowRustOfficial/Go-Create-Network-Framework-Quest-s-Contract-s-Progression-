package com.shadowrustofficial.gocreate.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
@EventBusSubscriber(modid="gocreate_civilisation",value=Dist.CLIENT)
public final class InventoryObjectiveButton {
 private InventoryObjectiveButton(){}
 @SubscribeEvent public static void onScreenInit(ScreenEvent.Init.Post event){
  if(!(event.getScreen() instanceof InventoryScreen screen)||ModList.get().isLoaded("jei"))return;
  int left=(screen.width-176)/2;int top=(screen.height-166)/2;
  Button button=Button.builder(Component.literal("GC"),b->Minecraft.getInstance().setScreen(new ObjectiveScreen()))
   .bounds(left+5,top+5,20,20).tooltip(Tooltip.create(Component.literal("Open Go Create objectives"))).build();
  event.addListener(button);
 }
}
