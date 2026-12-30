package com.shadowrustofficial.gocreate.event;
import com.shadowrustofficial.gocreate.production.ProductionTracker;import net.minecraft.server.level.ServerPlayer;import net.neoforged.neoforge.event.entity.player.PlayerEvent;
public final class ProductionEvents {
 private ProductionEvents(){}
 public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event){
  if(!(event.getEntity() instanceof ServerPlayer player))return;var stack=event.getCrafting();
  if(!stack.isEmpty())ProductionTracker.record(player,net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()),stack.getCount(),ProductionTracker.Source.PLAYER_CRAFT);
 }
}
