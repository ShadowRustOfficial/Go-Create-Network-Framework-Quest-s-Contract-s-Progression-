package com.shadowrustofficial.gocreate.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FrameworkConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLE_CORE_PROGRESSION;
    public static final ModConfigSpec.BooleanValue ENABLE_DISCOVERY;
    public static final ModConfigSpec.BooleanValue ENABLE_DAILY_CONTRACTS;
    public static final ModConfigSpec.BooleanValue ENABLE_MANUFACTURING;
    public static final ModConfigSpec.BooleanValue ENABLE_TOTAL_WAR;
    public static final ModConfigSpec.BooleanValue ENABLE_MILITARY_INTEGRATION;

    static {
        BUILDER.push("modules");
        ENABLE_CORE_PROGRESSION = BUILDER
                .comment("Master switch for the civilisation progression framework.")
                .define("coreProgression", true);
        ENABLE_DISCOVERY = BUILDER
                .comment("Enable structure discovery and the discovery journal.")
                .define("discovery", true);
        ENABLE_DAILY_CONTRACTS = BUILDER
                .comment("Enable daily character messages and optional contracts.")
                .define("dailyContracts", true);
        ENABLE_MANUFACTURING = BUILDER
                .comment("Enable framework manufacturing progression and production tracking.")
                .define("manufacturing", true);
        ENABLE_TOTAL_WAR = BUILDER
                .comment("Enable the optional Total War & Domination module.")
                .define("totalWarAndDomination", false);
        ENABLE_MILITARY_INTEGRATION = BUILDER
                .comment("Enable optional Simple Enemy and SBW Combined Arms bridges.")
                .define("militaryIntegrations", false);
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FrameworkConfig() {}
}
