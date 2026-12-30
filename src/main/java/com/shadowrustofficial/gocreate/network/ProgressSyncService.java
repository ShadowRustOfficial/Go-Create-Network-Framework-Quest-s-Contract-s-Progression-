package com.shadowrustofficial.gocreate.network;

import com.shadowrustofficial.gocreate.contracts.DailyContract;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.persistence.PlayerProgress;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.List;

public final class ProgressSyncService {
    private ProgressSyncService() {}

    public static void sync(ServerPlayer player) {
        PlayerProgress progress = GoCreateWorldData.get(player.server).getOrCreate(player.getUUID());
        DailyContract contract = DailyContractService.get(progress.activeContract());
        int target = contract == null ? 0 : contract.targetCount();
        ProgressSyncPayload.ContractData contractData = new ProgressSyncPayload.ContractData(
            progress.activeContract(), progress.contractComplete(), progress.contractAccepted(),
            progress.contractDeclined(), progress.contractProgress(), target
        );
        PacketDistributor.sendToPlayer(player, new ProgressSyncPayload(
            progress.eraTier(),
            List.copyOf(progress.completedObjectives()),
            List.copyOf(progress.discoveries()),
            contractData
        ));
    }
}
