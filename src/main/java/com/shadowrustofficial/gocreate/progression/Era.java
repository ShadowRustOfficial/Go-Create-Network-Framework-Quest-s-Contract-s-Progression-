package com.shadowrustofficial.gocreate.progression;

public enum Era {
    SURVIVAL_AND_EXPLORATION(0, "Survival & Exploration"),
    SETTLEMENT_AND_AGRICULTURE(1, "Settlement & Agriculture"),
    EARLY_INDUSTRIALISATION(2, "Early Industrialisation"),
    ADVANCED_INDUSTRY(3, "Advanced Industry"),
    AERONAUTICS_AND_ENGINEERING(4, "Aeronautics & Advanced Engineering"),
    INTERPLANETARY_CIVILISATION(5, "Interplanetary Civilisation");

    private final int tier;
    private final String displayName;

    Era(int tier, String displayName) {
        this.tier = tier;
        this.displayName = displayName;
    }

    public int tier() { return tier; }
    public String displayName() { return displayName; }

    public static Era byTier(int tier) {
        for (Era era : values()) if (era.tier == tier) return era;
        return SURVIVAL_AND_EXPLORATION;
    }
}
