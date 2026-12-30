package com.shadowrustofficial.gocreate.progression;

import java.util.List;
import java.util.Objects;

public record ObjectiveDefinition(
        String id, String title, String description, Era era, ObjectiveCategory category,
        List<String> prerequisites, boolean skippable, int skipExperiencePoints, ObjectiveReward reward
) {
    public ObjectiveDefinition {
        Objects.requireNonNull(id); Objects.requireNonNull(title); Objects.requireNonNull(description);
        Objects.requireNonNull(era); Objects.requireNonNull(category);
        prerequisites = List.copyOf(prerequisites);
        reward = reward == null ? ObjectiveReward.none() : reward;
        if (!id.matches("[a-z0-9_.-]+")) throw new IllegalArgumentException("Invalid objective id: " + id);
        if (skipExperiencePoints < 0) throw new IllegalArgumentException("Skip XP cannot be negative");
        if (category == ObjectiveCategory.MANDATORY && skippable)
            throw new IllegalArgumentException("Mandatory objectives cannot be skipped");
        if (skippable && skipExperiencePoints == 0)
            throw new IllegalArgumentException("Skippable objectives need a positive XP cost");
    }
    public ObjectiveDefinition(String id, String title, String description, Era era,
                                ObjectiveCategory category, List<String> prerequisites) {
        this(id, title, description, era, category, prerequisites, false, 0, ObjectiveReward.none());
    }
}
