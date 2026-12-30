package com.shadowrustofficial.gocreate.persistence;

import com.shadowrustofficial.gocreate.progression.Era;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Colony-owned progression, separate from each member's personal progression. */
public final class CivilisationProgress {
    private final int colonyId;
    private int eraTier;
    private final Set<String> completedObjectives = new LinkedHashSet<>();
    private final Set<String> discoveries = new LinkedHashSet<>();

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
    void loadCompleted(Iterable<String> ids) { ids.forEach(completedObjectives::add); }
    void loadDiscoveries(Iterable<String> ids) { ids.forEach(discoveries::add); }
}
