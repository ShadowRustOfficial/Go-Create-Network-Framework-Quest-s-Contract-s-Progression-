package com.shadowrustofficial.gocreate.progression;

import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.persistence.PlayerProgress;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-side objective rules. Callers must only invoke this from the logical server.
 * Completion is rejected unless every declared prerequisite is already complete.
 */
public final class ObjectiveService {
    private ObjectiveService() {}

    public static CompletionResult complete(GoCreateWorldData data, PlayerProgress progress, String objectiveId) {
        ObjectiveDefinition objective = ObjectiveRegistry.get(objectiveId).orElse(null);
        if (objective == null) return CompletionResult.unknownObjective();

        if (progress.isComplete(objectiveId)) return CompletionResult.alreadyComplete();

        List<String> missing = new ArrayList<>();
        for (String prerequisiteId : objective.prerequisites()) {
            if (!progress.isComplete(prerequisiteId)) missing.add(prerequisiteId);
        }
        if (!missing.isEmpty()) return CompletionResult.missingPrerequisites(missing);

        progress.complete(objectiveId);
        progress.setEraTier(Math.max(progress.eraTier(), objective.era().tier()));
        data.markDirtyData();
        return CompletionResult.completed();
    }

    public record CompletionResult(boolean completed, boolean alreadyComplete, boolean unknownObjective,
                                   List<String> missingPrerequisites) {
        public CompletionResult {
            missingPrerequisites = List.copyOf(missingPrerequisites);
        }

        public static CompletionResult completed() {
            return new CompletionResult(true, false, false, List.of());
        }
        public static CompletionResult alreadyComplete() {
            return new CompletionResult(false, true, false, List.of());
        }
        public static CompletionResult unknownObjective() {
            return new CompletionResult(false, false, true, List.of());
        }
        public static CompletionResult missingPrerequisites(List<String> ids) {
            return new CompletionResult(false, false, false, ids);
        }
    }
}
