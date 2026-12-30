package com.shadowrustofficial.gocreate.discovery;

import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.persistence.PlayerProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class DiscoveryService {
    private DiscoveryService() {}

    /** Structure/location adapters must validate the discovery server-side before calling. */
    public static boolean discover(ServerPlayer player, ResourceLocation id, String displayName) {
        if (player == null || player.level().isClientSide()) return false;
        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        if (!progress.discover(id.toString())) return false;
        data.markDirtyData();
        player.displayClientMessage(Component.literal("✦ Discovery recorded: " + displayName), true);
        player.sendSystemMessage(Component.literal("New discovery added to your journal: " + displayName));
        DailyContractService.recordProgress(player, "discovery", 1);
        ProgressSyncService.sync(player);
        return true;
    }
}
