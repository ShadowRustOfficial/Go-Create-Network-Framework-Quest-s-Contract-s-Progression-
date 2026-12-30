package com.shadowrustofficial.gocreate.contracts;

public record DailyContract(
    String id,
    String persona,
    String title,
    String description,
    String objectiveType,
    int targetCount,
    int rewardExperience
) {
    public DailyContract {
        if (targetCount < 1) throw new IllegalArgumentException("Contract target must be positive");
        if (rewardExperience < 0) throw new IllegalArgumentException("Contract reward cannot be negative");
    }
}
