package com.shadowrustofficial.gocreate.contracts;

import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.persistence.PlayerProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import java.util.Random;

public final class DailyContractService {
    private static final List<DailyContract> CONTRACTS = List.of(
        new DailyContract("prospector_survey", "Prospector", "Survey the Frontier",
            "Discover one new structure or registered point of interest.", "discovery", 1, 90),
        new DailyContract("industrial_contractor", "Industrial Contractor", "Keep Production Moving",
            "Manufacture 32 items through player crafting.", "production", 32, 100),
        new DailyContract("colony_representative", "Colony Representative", "A Growing Settlement",
            "Establish a MineColonies settlement.", "colony", 1, 120)
    );

    private DailyContractService() {}

    public static DailyContract get(String id) {
        return CONTRACTS.stream().filter(c -> c.id().equals(id)).findFirst().orElse(null);
    }

    public static DailyContract issueIfDue(ServerPlayer player) {
        if (player == null || !FrameworkConfig.ENABLE_DAILY_CONTRACTS.get()) return null;
        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        long day = player.server.overworld().getDayTime() / 24000L;
        if (!progress.hasContractFor(day)) {
            long seed = player.getUUID().getMostSignificantBits()
                ^ player.getUUID().getLeastSignificantBits() ^ (day * 0x9E3779B97F4A7C15L);
            DailyContract contract = CONTRACTS.get(new Random(seed).nextInt(CONTRACTS.size()));
            progress.issueContract(day, contract.id());
            data.markDirtyData();
            player.sendSystemMessage(Component.literal("A message has arrived from " + contract.persona()
                + ": " + contract.title() + ". Use /gocreate contract accept to take the contract."));
            ProgressSyncService.sync(player);
        }
        return get(progress.activeContract());
    }

    public static boolean accept(ServerPlayer player) {
        if (player == null || !FrameworkConfig.ENABLE_DAILY_CONTRACTS.get()) return false;
        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        DailyContract contract = get(progress.activeContract());
        if (contract == null || !progress.acceptContract()) return false;
        data.markDirtyData();
        player.sendSystemMessage(Component.literal("Contract accepted: " + contract.title()));
        ProgressSyncService.sync(player);
        return true;
    }

    public static boolean decline(ServerPlayer player) {
        if (player == null || !FrameworkConfig.ENABLE_DAILY_CONTRACTS.get()) return false;
        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        DailyContract contract = get(progress.activeContract());
        if (contract == null || !progress.declineContract()) return false;
        data.markDirtyData();
        player.sendSystemMessage(Component.literal("Contract declined. Your civilisation progression is unaffected."));
        ProgressSyncService.sync(player);
        return true;
    }

    /** Progress is accepted only from a matching server-side event source. */
    public static boolean recordProgress(ServerPlayer player, String objectiveType, int amount) {
        if (player == null || amount <= 0 || !FrameworkConfig.ENABLE_DAILY_CONTRACTS.get()) return false;
        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        DailyContract contract = get(progress.activeContract());
        if (contract == null || !progress.contractAccepted() || progress.contractComplete()
            || !contract.objectiveType().equals(objectiveType)) return false;

        int current = progress.addContractProgress(amount);
        if (current >= contract.targetCount()) {
            progress.completeContract();
            player.giveExperiencePoints(contract.rewardExperience());
            player.sendSystemMessage(Component.literal("Contract completed: " + contract.title()
                + " (+" + contract.rewardExperience() + " XP)"));
        } else {
            player.sendSystemMessage(Component.literal("Contract progress: "
                + Math.min(current, contract.targetCount()) + "/" + contract.targetCount()));
        }
        data.markDirtyData();
        ProgressSyncService.sync(player);
        return true;
    }

    public static String status(PlayerProgress progress) {
        DailyContract contract = get(progress.activeContract());
        if (contract == null) return "No contract issued";
        if (progress.contractComplete()) return "Complete";
        if (progress.contractDeclined()) return "Declined";
        if (!progress.contractAccepted()) return "Awaiting acceptance";
        return "In progress: " + Math.min(progress.contractProgress(), contract.targetCount())
            + "/" + contract.targetCount();
    }
}
