package com.shadowrustofficial.gocreate.persistence;

import com.shadowrustofficial.gocreate.progression.Era;
import java.util.*;

public final class PlayerProgress {
    private final UUID playerId;
    private int eraTier;
    private final Set<String> completedObjectives = new HashSet<>();
    private final Set<String> discoveries = new LinkedHashSet<>();
    private final Map<String, Long> production = new HashMap<>();
    private final Map<String, Integer> objectiveProgress = new HashMap<>();
    private long contractDay = Long.MIN_VALUE;
    private String activeContract = "";
    private boolean contractComplete;
    private boolean contractAccepted;
    private boolean contractDeclined;
    private int contractProgress;

    public PlayerProgress(UUID id) { playerId = id; }
    public UUID playerId() { return playerId; }
    public Era era() { return Era.byTier(eraTier); }
    public int eraTier() { return eraTier; }
    public Set<String> completedObjectives() { return Collections.unmodifiableSet(completedObjectives); }
    public Set<String> discoveries() { return Collections.unmodifiableSet(discoveries); }
    public Map<String, Long> production() { return Collections.unmodifiableMap(production); }
    public Map<String, Integer> objectiveProgress() { return Collections.unmodifiableMap(objectiveProgress); }
    public boolean isComplete(String id) { return completedObjectives.contains(id); }
    public void complete(String id) { completedObjectives.add(id); }
    public void setEraTier(int tier) { eraTier = Math.max(0, Math.min(Era.values().length - 1, tier)); }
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
    public boolean discover(String id) { return discoveries.add(id); }
    public long recordProduction(String item, int amount) {
        if (amount <= 0) return produced(item);
        return production.merge(item, (long) amount, Long::sum);
    }
    public long produced(String item) { return production.getOrDefault(item, 0L); }
    public boolean hasContractFor(long day) { return contractDay == day && !activeContract.isBlank(); }
    public void issueContract(long day, String id) {
        contractDay = day; activeContract = id; contractComplete = false;
        contractAccepted = false; contractDeclined = false; contractProgress = 0;
    }
    public long contractDay() { return contractDay; }
    public String activeContract() { return activeContract; }
    public boolean contractComplete() { return contractComplete; }
    public boolean contractAccepted() { return contractAccepted; }
    public boolean contractDeclined() { return contractDeclined; }
    public int contractProgress() { return contractProgress; }
    public int addContractProgress(int amount) {
        if (amount > 0) contractProgress = Math.addExact(contractProgress, amount);
        return contractProgress;
    }
    public boolean acceptContract() {
        if (activeContract.isBlank() || contractComplete || contractDeclined || contractAccepted) return false;
        contractAccepted = true; return true;
    }
    public boolean declineContract() {
        if (activeContract.isBlank() || contractComplete || contractAccepted || contractDeclined) return false;
        contractDeclined = true; return true;
    }
    public void completeContract() { contractComplete = true; }
    void loadCompleted(Iterable<String> ids) { ids.forEach(completedObjectives::add); }
    void loadDiscoveries(Iterable<String> ids) { ids.forEach(discoveries::add); }
    void loadProduction(Map<String, Long> values) { production.putAll(values); }
    void loadObjectiveProgress(Map<String, Integer> values) { objectiveProgress.putAll(values); }
    void loadContract(long day, String id, boolean complete, boolean accepted, boolean declined, int progress) {
        contractDay = day; activeContract = id; contractComplete = complete;
        contractAccepted = accepted; contractDeclined = declined; contractProgress = Math.max(0, progress);
    }
}
