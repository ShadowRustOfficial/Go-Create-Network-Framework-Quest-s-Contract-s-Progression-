package com.shadowrustofficial.gocreate.progression;

import com.shadowrustofficial.gocreate.persistence.CivilisationProgress;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.persistence.PlayerProgress;
import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayList;
import java.util.List;

public final class ObjectiveService {
    private ObjectiveService() {}

    public static ObjectiveState state(PlayerProgress progress, ObjectiveDefinition objective) {
        return state(progress::isComplete, objective);
    }

    public static ObjectiveState state(CivilisationProgress progress, ObjectiveDefinition objective) {
        return state(progress::isComplete, objective);
    }

    private static ObjectiveState state(java.util.function.Predicate<String> completed, ObjectiveDefinition objective) {
        if (completed.test(objective.id())) return ObjectiveState.COMPLETE;
        // Optional activities are always available; only core progression follows prerequisite chains.
        if (objective.category() == ObjectiveCategory.OPTIONAL) return ObjectiveState.OPTIONAL;
        for (String prerequisite : objective.prerequisites()) {
            if (!completed.test(prerequisite)) return ObjectiveState.LOCKED;
        }
        return ObjectiveState.ACTIVE;
    }

    public static CompletionResult complete(GoCreateWorldData data, PlayerProgress progress, String id) {
        ObjectiveDefinition objective = ObjectiveRegistry.get(id).orElse(null);
        if (objective == null) return CompletionResult.unknown();
        if (progress.isComplete(id)) return CompletionResult.already();
        List<String> missing = missing(progress::isComplete, objective);
        if (!missing.isEmpty()) return CompletionResult.missing(missing);
        progress.complete(id);
        progress.setObjectiveProgress(id, objective.targetCount(), objective.targetCount());
        progress.setEraTier(Math.max(progress.eraTier(), objective.era().tier()));
        data.markDirtyData();
        return CompletionResult.success();
    }

    public static CompletionResult completeCivilisation(GoCreateWorldData data, CivilisationProgress progress, String id) {
        ObjectiveDefinition objective = ObjectiveRegistry.get(id).orElse(null);
        if (objective == null) return CompletionResult.unknown();
        if (progress.isComplete(id)) return CompletionResult.already();
        List<String> missing = missing(progress::isComplete, objective);
        if (!missing.isEmpty()) return CompletionResult.missing(missing);
        progress.complete(id);
        progress.setObjectiveProgress(id, objective.targetCount(), objective.targetCount());
        progress.setEraTier(Math.max(progress.eraTier(), objective.era().tier()));
        data.markDirtyData();
        return CompletionResult.success();
    }

    /** Adds validated player-side progress and grants the objective reward exactly once at the target. */
    public static boolean addProgress(GoCreateWorldData data, ServerPlayer player, String id, int amount) {
        if (amount <= 0) return false;
        ObjectiveDefinition objective = ObjectiveRegistry.get(id).orElse(null);
        if (objective == null) return false;
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        if (progress.isComplete(id) || !missing(progress::isComplete, objective).isEmpty()) return false;
        int current = progress.addObjectiveProgress(id, amount, objective.targetCount());
        data.markDirtyData();
        if (current < objective.targetCount()) return false;
        return completeWithReward(data, player, id).completed();
    }

    /** Sets progress from a live inventory snapshot without consuming the player's items. */
    public static boolean setInventoryProgress(GoCreateWorldData data, ServerPlayer player, String id, int amount) {
        ObjectiveDefinition objective = ObjectiveRegistry.get(id).orElse(null);
        if (objective == null || objective.category() != ObjectiveCategory.OPTIONAL) return false;
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        if (progress.isComplete(id)) return false;
        int before = progress.objectiveProgress(id);
        int current = Math.max(0, Math.min(objective.targetCount(), amount));
        if (before == current) return false;
        progress.setObjectiveProgress(id, current, objective.targetCount());
        data.markDirtyData();
        if (current >= objective.targetCount()) completeWithReward(data, player, id);
        return true;
    }

    /** Adds validated colony-side progress; colony milestones never grant personal XP directly. */
    public static boolean addCivilisationProgress(GoCreateWorldData data, CivilisationProgress progress,
                                                   String id, int amount) {
        if (amount <= 0) return false;
        ObjectiveDefinition objective = ObjectiveRegistry.get(id).orElse(null);
        if (objective == null || progress.isComplete(id)
            || !missing(progress::isComplete, objective).isEmpty()) return false;
        int current = progress.addObjectiveProgress(id, amount, objective.targetCount());
        data.markDirtyData();
        if (current < objective.targetCount()) return false;
        return completeCivilisation(data, progress, id).completed();
    }

    public static CompletionResult completeWithReward(GoCreateWorldData data, ServerPlayer player, String id) {
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        CompletionResult result = complete(data, progress, id);
        if (result.completed()) ObjectiveRegistry.get(id).ifPresent(objective -> reward(player, objective));
        return result;
    }

    public static CompletionResult skip(GoCreateWorldData data, ServerPlayer player, String id) {
        ObjectiveDefinition objective = ObjectiveRegistry.get(id).orElse(null);
        if (objective == null) return CompletionResult.unknown();
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        if (progress.isComplete(id)) return CompletionResult.already();
        if (!objective.skippable() || objective.category() == ObjectiveCategory.MANDATORY) return CompletionResult.cannotSkip();
        List<String> missing = missing(progress::isComplete, objective);
        if (!missing.isEmpty()) return CompletionResult.missing(missing);
        int cost = objective.skipExperiencePoints();
        int availableExperience = XpLevelMath.currentTotalXp(player);
        if (availableExperience < cost) return CompletionResult.insufficient(cost, availableExperience);
        player.giveExperiencePoints(-cost);
        CompletionResult result = complete(data, progress, id);
        if (result.completed()) {
            reward(player, objective);
            com.shadowrustofficial.gocreate.contracts.DailyContractService.recordProgress(player, "research", 1);
        }
        return result;
    }

    private static List<String> missing(java.util.function.Predicate<String> completed, ObjectiveDefinition objective) {
        if (objective.category() == ObjectiveCategory.OPTIONAL) return List.of();
        List<String> missing = new ArrayList<>();
        for (String prerequisite : objective.prerequisites()) {
            if (!completed.test(prerequisite)) missing.add(prerequisite);
        }
        return missing;
    }

    private static void reward(ServerPlayer player, ObjectiveDefinition objective) {
        if (objective.reward().experiencePoints() > 0) player.giveExperiencePoints(objective.reward().experiencePoints());
        if (!objective.reward().message().isBlank()) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(objective.reward().message()));
        }
    }

    public record CompletionResult(boolean completed, boolean alreadyComplete, boolean unknownObjective,
                                   boolean notSkippable, int requiredExperience, int availableExperience,
                                   List<String> missingPrerequisites) {
        public CompletionResult { missingPrerequisites = List.copyOf(missingPrerequisites); }
        static CompletionResult success() { return new CompletionResult(true, false, false, false, 0, 0, List.of()); }
        static CompletionResult already() { return new CompletionResult(false, true, false, false, 0, 0, List.of()); }
        static CompletionResult unknown() { return new CompletionResult(false, false, true, false, 0, 0, List.of()); }
        static CompletionResult cannotSkip() { return new CompletionResult(false, false, false, true, 0, 0, List.of()); }
        static CompletionResult insufficient(int required, int available) { return new CompletionResult(false, false, false, false, required, available, List.of()); }
        static CompletionResult missing(List<String> missing) { return new CompletionResult(false, false, false, false, 0, 0, missing); }
    }
}
