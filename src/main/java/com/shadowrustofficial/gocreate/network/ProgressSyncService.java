package com.shadowrustofficial.gocreate.network;

import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.contracts.DailyContract;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.integration.minecolonies.MineColoniesBridge;
import com.shadowrustofficial.gocreate.integration.mca.McaBridge;
import com.shadowrustofficial.gocreate.integration.aeronautics.AeronauticsClaimsBridge;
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
            .filter(objective -> QuestContentRegistry.enabled(objective.id()))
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

        var claimSummary = AeronauticsClaimsBridge.forPlayer(player.getUUID());
        var claimData = new ProgressSyncPayload.ClaimData(claimSummary.subLevelCount(), claimSummary.totalSize(),
            AeronauticsClaimsBridge.rank(player.getUUID()), claimSummary.owner());

        List<String> nearbyResidents = ModList.get().isLoaded("mca")
            ? McaBridge.nearbyResidents(player, 32, 8).stream()
                .map(resident -> String.join("|", safe(resident.name()), safe(resident.professionId()),
                    safe(resident.ageState()), safe(resident.personalityId()), Boolean.toString(resident.married())))
                .toList()
            : List.of();

        PacketDistributor.sendToPlayer(player, new ProgressSyncPayload(
            progress.eraTier(),
            List.copyOf(progress.completedObjectives()),
            List.copyOf(progress.discoveries()),
            objectiveProgress,
            civilisationData,
            new ProgressSyncPayload.ClientStateData(
                contractData,
                new ProgressSyncPayload.ModuleData(
                    (FrameworkConfig.ENABLE_TOTAL_WAR.get() ? 1 : 0)
                        | (FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get() ? 2 : 0)
                        | (FrameworkConfig.ENABLE_CORE_PROGRESSION.get() ? 4 : 0)
                        | (FrameworkConfig.ENABLE_DISCOVERY.get() ? 8 : 0)
                        | (FrameworkConfig.ENABLE_DAILY_CONTRACTS.get() ? 16 : 0)
                        | (FrameworkConfig.ENABLE_MANUFACTURING.get() ? 32 : 0),
                    player.hasPermissions(2)
                ),
                availableQuests,
                nearbyResidents,
                claimData,
                encodeProduction(worldData.machineProduction()),
                civilisationData.colonyId() < 0 ? List.of() :
                    encodeProduction(worldData.colonyMachineProduction(civilisationData.colonyId()))
            )
        ));
    }

    private static String safe(String value) { return value == null ? "" : value.replace("|", "/").replace("\n", " "); }

    private static List<String> encodeProduction(java.util.Map<String, Long> values) {
        return values.entrySet().stream()
            .sorted(java.util.Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(12)
            .map(entry -> entry.getKey() + "=" + entry.getValue())
            .toList();
    }

    private static List<String> encodeProgress(java.util.Map<String, Integer> values) {
        return values.entrySet().stream().map(entry -> entry.getKey() + "=" + entry.getValue()).toList();
    }
}
