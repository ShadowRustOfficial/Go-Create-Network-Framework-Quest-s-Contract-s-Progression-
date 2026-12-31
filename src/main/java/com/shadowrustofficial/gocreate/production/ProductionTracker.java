package com.shadowrustofficial.gocreate.production;

import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.event.QuestProgressEvents;
import com.shadowrustofficial.gocreate.integration.minecolonies.MineColoniesBridge;
import com.shadowrustofficial.gocreate.persistence.CivilisationProgress;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.ObjectiveService;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

public final class ProductionTracker {
    public enum Source { PLAYER_CRAFT, MACHINE_OUTPUT, MANUAL_INTEGRATION }
    private ProductionTracker() {}

    public static void record(ServerPlayer player, ResourceLocation item, int amount, Source source) {
        if (player == null || item == null || amount <= 0 || !FrameworkConfig.ENABLE_MANUFACTURING.get()) return;
        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        data.getOrCreate(player.getUUID()).recordProduction(item.toString(), amount);
        data.markDirtyData();
        if (source == Source.PLAYER_CRAFT) DailyContractService.recordProgress(player, "production", amount);
    }

    public static void recordCreateMachineOutput(ServerLevel level, BlockPos machinePos,
                                                 ResourceLocation item, int amount) {
        if (level == null || machinePos == null || item == null || amount <= 0
            || !FrameworkConfig.ENABLE_MANUFACTURING.get()) return;
        Integer colonyId = null;
        if (ModList.get().isLoaded("minecolonies")) {
            colonyId = MineColoniesBridge.findColonyAt(level, machinePos)
                .map(MineColoniesBridge.ColonySnapshot::colonyId).orElse(null);
        }
        GoCreateWorldData data = GoCreateWorldData.get(level.getServer());
        data.recordMachineProduction(item.toString(), amount, colonyId);
        if (colonyId == null || !FrameworkConfig.ENABLE_CORE_PROGRESSION.get()) return;

        CivilisationProgress civilisation = data.getOrCreateCivilisation(colonyId);
        if (!civilisation.isComplete("gocreate.t1.establish_settlement")) return;
        if (!civilisation.isComplete("gocreate.t2.begin_industry")) {
            ObjectiveService.addCivilisationProgress(data, civilisation, "gocreate.t2.begin_industry", amount);
        } else if (!civilisation.isComplete("gocreate.t3.advanced_industry")) {
            ObjectiveService.addCivilisationProgress(data, civilisation, "gocreate.t3.advanced_industry", amount);
        }

        // Personal quest credit is granted only to players with access to the colony
        // containing the machine; items moved into a Basin are never counted as output.
        final int trackedColonyId = colonyId;
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            MineColoniesBridge.findAccessibleColony(player)
                .filter(colony -> colony.colonyId() == trackedColonyId)
                .ifPresent(colony -> QuestProgressEvents.recordMachineOutput(player, amount));
        }
    }
}
