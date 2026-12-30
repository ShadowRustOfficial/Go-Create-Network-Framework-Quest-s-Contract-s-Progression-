package com.shadowrustofficial.gocreate.integration.minecolonies;

import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.ObjectiveService;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import java.util.Optional;

/** Read-only adapter against MineColonies 1.1.1448's 1.21.1 public API. */
public final class MineColoniesBridge {
    private MineColoniesBridge() {}

    public static Optional<ColonySnapshot> findOwnedColony(ServerPlayer player) {
        IColony colony = IColonyManager.getInstance().getIColonyByOwner(player.serverLevel(), player);
        return Optional.ofNullable(colony).map(MineColoniesBridge::snapshot);
    }

    public static Optional<ColonySnapshot> findColonyAt(ServerLevel level, BlockPos pos) {
        IColony colony = IColonyManager.getInstance().getColonyByPosFromWorld(level, pos);
        return Optional.ofNullable(colony).map(MineColoniesBridge::snapshot);
    }

    public static boolean isInsideColony(ServerLevel level, BlockPos pos) {
        IColony colony = IColonyManager.getInstance().getColonyByPosFromWorld(level, pos);
        return colony != null && colony.isCoordInColony(level, pos);
    }

    public static boolean refreshProgress(ServerPlayer player) {
        Optional<ColonySnapshot> colony = findOwnedColony(player);
        if (colony.isEmpty()) return false;
        DailyContractService.recordProgress(player, "colony", 1);
        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        var progress = data.getOrCreate(player.getUUID());
        if (!progress.isComplete("gocreate.t0.explore_surroundings")) return false;
        var result = ObjectiveService.completeWithReward(data, player, "gocreate.t1.establish_settlement");
        if (result.completed()) ProgressSyncService.sync(player);
        return result.completed();
    }

    private static ColonySnapshot snapshot(IColony colony) {
        return new ColonySnapshot(colony.getID(), colony.getName(), colony.getCenter().immutable(),
            colony.getDimension().location().toString());
    }

    public record ColonySnapshot(int colonyId, String name, BlockPos center, String dimension) {}
}
