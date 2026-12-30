package com.shadowrustofficial.gocreate.persistence;

import com.shadowrustofficial.gocreate.progression.Era;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Colony-owned progression, separate from each member's personal progression. */
public final class CivilisationProgress {
    private final int colonyId;
    private int eraTier;
    private final Set<String> completedObjectives = new LinkedHashSet<>();
    private final Set<String> discoveries = new LinkedHashSet<>();
    private final Map<String, Integer> objectiveProgress = new HashMap<>();

    public CivilisationProgress(int colonyId) { this.colonyId = colonyId; }
    public int colonyId() { return colonyId; }
    public int eraTier() { return eraTier; }
    public Era era() { return Era.byTier(eraTier); }
    public void setEraTier(int tier) { eraTier = Math.max(0, Math.min(Era.values().length - 1, tier)); }
    public boolean isComplete(String id) { return completedObjectives.contains(id); }
    public void complete(String id) { completedObjectives.add(id); }
    public Set<String> completedObjectives() { return Collections.unmodifiableSet(completedObjectives); }
    public boolean discover(String id) { return discoveries.add(id); }
    public Set<String> discoveries() { return Collections.unmodifiableSet(discoveries); }
    public Map<String, Integer> objectiveProgress() { return Collections.unmodifiableMap(objectiveProgress); }
    public int objectiveProgress(String id) { return objectiveProgress.getOrDefault(id, 0); }
    public void setObjectiveProgress(String id, int value, int target) {
        objectiveProgress.put(id, Math.max(0, Math.min(target, value)));
    }
    public int addObjectiveProgress(String id, int amount, int target) {
        if (amount <= 0) return objectiveProgress(id);
        int next = (int) Math.min(target, (long) objectiveProgress(id) + amount);
        objectiveProgress.put(id, next);
        return next;
    }
    void loadCompleted(Iterable<String> ids) { ids.forEach(completedObjectives::add); }
    void loadDiscoveries(Iterable<String> ids) { ids.forEach(discoveries::add); }
    void loadObjectiveProgress(Map<String, Integer> values) { objectiveProgress.putAll(values); }
}
