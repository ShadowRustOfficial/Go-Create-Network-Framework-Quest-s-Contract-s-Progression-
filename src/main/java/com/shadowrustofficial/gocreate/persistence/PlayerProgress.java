package com.shadowrustofficial.gocreate.persistence;

import com.shadowrustofficial.gocreate.progression.Era;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class PlayerProgress {
    private final UUID playerId;
    private int eraTier;
    private final Set<String> completedObjectives = new HashSet<>();

    public PlayerProgress(UUID playerId) {
        this.playerId = playerId;
        this.eraTier = 0;
    }

    public UUID playerId() { return playerId; }
    public Era era() { return Era.byTier(eraTier); }
    public int eraTier() { return eraTier; }
    public Set<String> completedObjectives() {
        return Collections.unmodifiableSet(completedObjectives);
    }

    public boolean isComplete(String objectiveId) {
        return completedObjectives.contains(objectiveId);
    }

    public void complete(String objectiveId) {
        completedObjectives.add(objectiveId);
    }

    public void setEraTier(int tier) {
        eraTier = Math.max(0, Math.min(Era.values().length - 1, tier));
    }

    void loadCompleted(Iterable<String> ids) {
        ids.forEach(completedObjectives::add);
    }
}
