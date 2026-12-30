package com.shadowrustofficial.gocreate.integration.cosmonautics;

import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.ObjectiveService;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/** Adapter for the pack's local Create: Cosmonautics 26.12.310-riftborne build. */
public final class CosmonauticsBridge {
    private static final ResourceKey<Level> MOON = ResourceKey.create(
        Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("rocketnautics", "moon"));
    private static final ResourceKey<Level> DEEP_SPACE = ResourceKey.create(
        Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("rocketnautics", "deep_space"));

    private CosmonauticsBridge() {}

    public static boolean isInterplanetaryDimension(ServerPlayer player) {
        if (player == null) return false;
        ResourceKey<Level> current = player.serverLevel().dimension();
        return current.equals(MOON) || current.equals(DEEP_SPACE);
    }

    /** Reaching a real Cosmonautics moon/deep-space dimension completes the final core milestone. */
    public static boolean refreshProgress(ServerPlayer player) {
        if (!isInterplanetaryDimension(player)) return false;
        var data = GoCreateWorldData.get(player.server);
        var result = ObjectiveService.completeWithReward(data, player, "gocreate.t5.interplanetary");
        if (result.completed()) ProgressSyncService.sync(player);
        return result.completed();
    }
}
