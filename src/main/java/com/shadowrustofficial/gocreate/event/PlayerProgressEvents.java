package com.shadowrustofficial.gocreate.event;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;import com.shadowrustofficial.gocreate.network.ProgressSyncService;import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;import com.shadowrustofficial.gocreate.progression.ObjectiveService;import net.minecraft.server.level.ServerPlayer;import net.neoforged.bus.api.SubscribeEvent;import net.neoforged.fml.ModList;import net.neoforged.fml.common.EventBusSubscriber;import net.neoforged.neoforge.event.entity.player.PlayerEvent;import net.neoforged.neoforge.event.tick.PlayerTickEvent;
@EventBusSubscriber(modid="gocreate_civilisation")
public final class PlayerProgressEvents {
 private PlayerProgressEvents(){}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity().level().isClientSide())return;ServerPlayer p=(ServerPlayer)e.getEntity();GoCreateWorldData d=GoCreateWorldData.get(p.server);var pr=d.getOrCreate(p.getUUID());ObjectiveService.complete(d,pr,"gocreate.t0.first_steps");DailyContractService.issueIfDue(p);d.markDirtyData();ProgressSyncService.sync(p);}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.level().isClientSide()||p.tickCount%100!=0)return;if(ModList.get().isLoaded("minecolonies"))com.shadowrustofficial.gocreate.integration.minecolonies.MineColoniesBridge.refreshProgress(p);}
}
