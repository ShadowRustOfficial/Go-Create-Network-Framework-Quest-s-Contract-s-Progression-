package com.shadowrustofficial.gocreate.progression;

import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.persistence.PlayerProgress;
import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayList;
import java.util.List;

public final class ObjectiveService {
    private ObjectiveService() {}

    public static ObjectiveState state(PlayerProgress progress, ObjectiveDefinition objective) {
        if (progress.isComplete(objective.id())) return ObjectiveState.COMPLETE;
        for (String prerequisite : objective.prerequisites()) if (!progress.isComplete(prerequisite)) return ObjectiveState.LOCKED;
        return objective.category() == ObjectiveCategory.OPTIONAL ? ObjectiveState.OPTIONAL : ObjectiveState.ACTIVE;
    }

    public static CompletionResult complete(GoCreateWorldData data, PlayerProgress progress, String objectiveId) {
        ObjectiveDefinition objective = ObjectiveRegistry.get(objectiveId).orElse(null);
        if (objective == null) return CompletionResult.unknownObjectiveResult();
        if (progress.isComplete(objectiveId)) return CompletionResult.alreadyCompleteResult();
        List<String> missing = missing(progress, objective);
        if (!missing.isEmpty()) return CompletionResult.missingPrerequisites(missing);
        progress.complete(objectiveId);
        progress.setEraTier(Math.max(progress.eraTier(), objective.era().tier()));
        data.markDirtyData();
        return CompletionResult.successResult();
    }

    public static CompletionResult skip(GoCreateWorldData data, ServerPlayer player, String objectiveId) {
        ObjectiveDefinition objective = ObjectiveRegistry.get(objectiveId).orElse(null);
        if (objective == null) return CompletionResult.unknownObjectiveResult();
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        if (progress.isComplete(objectiveId)) return CompletionResult.alreadyCompleteResult();
        if (!objective.skippable() || objective.category() == ObjectiveCategory.MANDATORY)
            return CompletionResult.notSkippableResult();
        List<String> missing = missing(progress, objective);
        if (!missing.isEmpty()) return CompletionResult.missingPrerequisites(missing);
        int cost = objective.skipExperiencePoints();
        if (player.totalExperience < cost) return CompletionResult.insufficientExperience(cost, player.totalExperience);
        player.giveExperiencePoints(-cost);
        CompletionResult result = complete(data, progress, objectiveId);
        if (result.completed()) grantReward(player, objective);
        return result;
    }

    public static CompletionResult completeWithReward(GoCreateWorldData data, ServerPlayer player, String id) {
        PlayerProgress progress = data.getOrCreate(player.getUUID());
        CompletionResult result = complete(data, progress, id);
        if (result.completed()) ObjectiveRegistry.get(id).ifPresent(o -> grantReward(player, o));
        return result;
    }

    private static void grantReward(ServerPlayer player, ObjectiveDefinition objective) {
        int xp = objective.reward().experiencePoints();
        if (xp > 0) player.giveExperiencePoints(xp);
        if (!objective.reward().message().isBlank()) player.sendSystemMessage(net.minecraft.network.chat.Component.literal(objective.reward().message()));
    }

    private static List<String> missing(PlayerProgress progress, ObjectiveDefinition objective) {
        List<String> missing = new ArrayList<>();
        for (String prerequisite : objective.prerequisites()) if (!progress.isComplete(prerequisite)) missing.add(prerequisite);
        return missing;
    }

    public record CompletionResult(boolean completed, boolean alreadyComplete, boolean unknownObjective,
            boolean notSkippable, int requiredExperience, int availableExperience, List<String> missingPrerequisites) {
        public CompletionResult { missingPrerequisites = List.copyOf(missingPrerequisites); }
        public static CompletionResult successResult() { return new CompletionResult(true,false,false,false,0,0,List.of()); }
        public static CompletionResult alreadyCompleteResult() { return new CompletionResult(false,true,false,false,0,0,List.of()); }
        public static CompletionResult unknownObjectiveResult() { return new CompletionResult(false,false,true,false,0,0,List.of()); }
        public static CompletionResult notSkippableResult() { return new CompletionResult(false,false,false,true,0,0,List.of()); }
        public static CompletionResult insufficientExperience(int required,int available) { return new CompletionResult(false,false,false,false,required,available,List.of()); }
        public static CompletionResult missingPrerequisites(List<String> ids) { return new CompletionResult(false,false,false,false,0,0,ids); }
    }
}
