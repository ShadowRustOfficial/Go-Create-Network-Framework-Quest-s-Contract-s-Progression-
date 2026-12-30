package com.shadowrustofficial.gocreate.progression;
public record ObjectiveReward(int experiencePoints, String message) {
    public ObjectiveReward { if (experiencePoints < 0) throw new IllegalArgumentException("Reward XP cannot be negative"); message = message == null ? "" : message; }
    public static ObjectiveReward none() { return new ObjectiveReward(0, ""); }
}
