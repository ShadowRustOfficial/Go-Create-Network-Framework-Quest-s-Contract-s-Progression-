package com.shadowrustofficial.gocreate.progression;

import java.util.List;
import java.util.Objects;

public record ObjectiveDefinition(
        String id,
        String title,
        String description,
        Era era,
        ObjectiveCategory category,
        List<String> prerequisites
) {
    public ObjectiveDefinition {
        Objects.requireNonNull(id);
        Objects.requireNonNull(title);
        Objects.requireNonNull(description);
        Objects.requireNonNull(era);
        Objects.requireNonNull(category);
        prerequisites = List.copyOf(prerequisites);
        if (!id.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Objective id must be a stable namespaced-style identifier: " + id);
        }
    }
}
