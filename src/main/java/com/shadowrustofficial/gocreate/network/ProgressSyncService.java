package com.shadowrustofficial.gocreate.network;

import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.contracts.DailyContract;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.integration.minecolonies.MineColoniesBridge;
import com.shadowrustofficial.gocreate.persistence.CivilisationProgress;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.persistence.PlayerProgress;
import com.shadowrustofficial.gocreate.progression.ObjectiveRegistry;
import com.shadowrustofficial.gocreate.progression.QuestContentRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.List;

public final class ProgressSyncService {
    private ProgressSyncService() {}

    public static void sync(ServerPlayer player) {
        GoCreateWorldData worldData = GoCreateWorldData.get(player.server);
        PlayerProgress progress = worldData.getOrCreate(player.getUUID());
        DailyContract contract = DailyContractService.get(progress.activeContract());
        int target = contract == null ? 0 : contract.targetCount();
        ProgressSyncPayload.ContractData contractData = new ProgressSyncPayload.ContractData(
            progress.activeContract(), progress.contractComplete(), progress.contractAccepted(),
            progress.contractDeclined(), progress.contractProgress(), target
        );
        List<String> objectiveProgress = encodeProgress(progress.objectiveProgress());
        ObjectiveRegistry.bootstrapDefaults();
        List<String> availableQuests = ObjectiveRegistry.all().stream()
            .filter(objective -> {
                var details = QuestContentRegistry.details(objective.id()).orElse(null);
                if (details == null) return true;
                return QuestContentRegistry.available(details)
                    && (!details.totalWar() || FrameworkConfig.ENABLE_TOTAL_WAR.get())
                    && (!QuestContentRegistry.requiresMilitaryIntegration(objective.id())
                        || FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get());
            })
            .map(objective -> objective.id())
            .toList();

        ProgressSyncPayload.CivilisationData civilisationData = ProgressSyncPayload.CivilisationData.none();
        if (ModList.get().isLoaded("minecolonies")) {
            var colony = MineColoniesBridge.findAccessibleColony(player);
            if (colony.isPresent()) {
                CivilisationProgress civilisation = worldData.getOrCreateCivilisation(colony.get().colonyId());
                civilisationData = new ProgressSyncPayload.CivilisationData(
                    civilisation.colonyId(), civilisation.eraTier(),
                    List.copyOf(civilisation.completedObjectives()),
                    encodeProgress(civilisation.objectiveProgress())
                );
            }
        }

        PacketDistributor.sendToPlayer(player, new ProgressSyncPayload(
            progress.eraTier(),
            List.copyOf(progress.completedObjectives()),
            List.copyOf(progress.discoveries()),
            objectiveProgress,
            civilisationData,
            new ProgressSyncPayload.ClientStateData(
                contractData,
                new ProgressSyncPayload.ModuleData(
                    FrameworkConfig.ENABLE_TOTAL_WAR.get(),
                    FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get()
                ),
                availableQuests
            )
        ));
    }

    private static List<String> encodeProgress(java.util.Map<String, Integer> values) {
        return values.entrySet().stream().map(entry -> entry.getKey() + "=" + entry.getValue()).toList();
    }
}
