package com.shadowrustofficial.gocreate.event;

import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.discovery.StructureDiscoveryDetector;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.ObjectiveService;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = "gocreate_civilisation")
public final class PlayerProgressEvents {
    private PlayerProgressEvents() {}

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) return;
        com.shadowrustofficial.gocreate.integration.aeronautics.AeronauticsClaimsBridge.refreshIfDue(player.server);\n        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        if (FrameworkConfig.ENABLE_CORE_PROGRESSION.get()) {
            ObjectiveService.completeWithReward(data, player, "gocreate.t0.first_steps");
        }
        if (FrameworkConfig.ENABLE_DAILY_CONTRACTS.get()) DailyContractService.issueIfDue(player);
        data.markDirtyData();
        ProgressSyncService.sync(player);
    }

    @SubscribeEvent
    public static void dimensionChanged(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) return;
        if (FrameworkConfig.ENABLE_CORE_PROGRESSION.get()) {
            QuestProgressEvents.recordDimension(player, event.getTo().location().toString());
            if (ModList.get().isLoaded("rocketnautics")) {
                com.shadowrustofficial.gocreate.integration.cosmonautics.CosmonauticsBridge.refreshProgress(player);
            }
        }
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) return;
        if (FrameworkConfig.ENABLE_DISCOVERY.get() && player.tickCount % 40 == 0) {
            StructureDiscoveryDetector.check(player);
            if (ModList.get().isLoaded("sablecompanion")) {
                com.shadowrustofficial.gocreate.integration.sable.SableBridge.detectAndDiscover(player);
            }
        }
        if (FrameworkConfig.ENABLE_DAILY_CONTRACTS.get() && player.tickCount % 1200 == 0) {
            DailyContractService.issueIfDue(player);
        }
        if (player.tickCount % 1200 == 0) {\n            com.shadowrustofficial.gocreate.integration.aeronautics.AeronauticsClaimsBridge.refreshIfDue(player.server);\n            ProgressSyncService.sync(player);\n        } else if (player.tickCount % 200 == 0) ProgressSyncService.sync(player);
        if (FrameworkConfig.ENABLE_CORE_PROGRESSION.get() && player.tickCount % 100 == 0) {
            QuestProgressEvents.scanInventory(player);
            if (ModList.get().isLoaded("minecolonies")) {
                com.shadowrustofficial.gocreate.integration.minecolonies.MineColoniesBridge.refreshProgress(player);
            }
            if (ModList.get().isLoaded("aeronautics_bundled")) {
                com.shadowrustofficial.gocreate.integration.aeronautics.AeronauticsBridge.refreshProgress(player);
            }
            if (ModList.get().isLoaded("rocketnautics")) {
                com.shadowrustofficial.gocreate.integration.cosmonautics.CosmonauticsBridge.refreshProgress(player);
            }
        }
    }
}
