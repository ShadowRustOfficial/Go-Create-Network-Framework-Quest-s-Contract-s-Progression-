package com.shadowrustofficial.gocreate.integration.aeronautics;

import com.shadowrustofficial.gocreate.integration.sable.SableBridge;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.ObjectiveService;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.ServerBalloon;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.map.BalloonMap;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.contraption.PropellerBearingContraptionEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

/** Aeronautics 1.3.3 adapter for active balloon and propeller-bearing craft. */
public final class AeronauticsBridge {
    private AeronauticsBridge() {}

    public static boolean isOnActiveAircraft(ServerPlayer player) {
        if (player == null || SableBridge.containing(player).isEmpty()) return false;
        AABB search = player.getBoundingBox().inflate(48.0);
        if (!player.serverLevel().getEntitiesOfClass(PropellerBearingContraptionEntity.class, search).isEmpty()) {
            return true;
        }
        for (var balloon : BalloonMap.MAP.get(player.serverLevel()).getBalloons()) {
            if (balloon instanceof ServerBalloon active && active.isValid()
                && player.position().distanceToSqr(active.getCenter()) <= 48.0 * 48.0) {
                return true;
            }
        }
        return false;
    }

    /** Completes the aeronautics milestone only after industrial prerequisites and active craft presence. */
    public static boolean refreshProgress(ServerPlayer player) {
        if (!isOnActiveAircraft(player)) return false;
        var data = GoCreateWorldData.get(player.server);
        var progress = data.getOrCreate(player.getUUID());
        if (!progress.isComplete("gocreate.t3.advanced_industry")) return false;
        var result = ObjectiveService.completeWithReward(data, player, "gocreate.t4.aeronautics");
        if (result.completed()) ProgressSyncService.sync(player);
        return result.completed();
    }
}
