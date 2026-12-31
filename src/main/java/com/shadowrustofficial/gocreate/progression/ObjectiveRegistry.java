package com.shadowrustofficial.gocreate.progression;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ObjectiveRegistry {
    private static final Map<String, ObjectiveDefinition> OBJECTIVES = new LinkedHashMap<>();
    private static boolean bootstrapped;
    private ObjectiveRegistry() {}

    public static void register(ObjectiveDefinition definition) {
        if (OBJECTIVES.putIfAbsent(definition.id(), definition) != null) {
            throw new IllegalStateException("Duplicate objective: " + definition.id());
        }
    }

    public static Optional<ObjectiveDefinition> get(String id) {
        return Optional.ofNullable(OBJECTIVES.get(id));
    }

    public static Collection<ObjectiveDefinition> all() {
        return List.copyOf(OBJECTIVES.values());
    }

    public static void bootstrapDefaults() {
        if (bootstrapped) return;
        bootstrapped = true;

        register(new ObjectiveDefinition("gocreate.t0.first_steps", "First Steps",
            "Begin your journey by establishing yourself in the world.",
            Era.SURVIVAL_AND_EXPLORATION, ObjectiveCategory.MANDATORY, List.of(),
            false, 0, new ObjectiveReward(25, "Your journey has begun."), 1));

        register(new ObjectiveDefinition("gocreate.t0.explore_surroundings", "Explore Your Surroundings",
            "Discover one structure or registered point of interest.",
            Era.SURVIVAL_AND_EXPLORATION, ObjectiveCategory.CORE, List.of("gocreate.t0.first_steps"),
            true, 120, new ObjectiveReward(50, "Exploration is the beginning of civilisation."), 1));

        register(new ObjectiveDefinition("gocreate.t1.establish_settlement", "Establish a Settlement",
            "Establish a MineColonies settlement and develop its infrastructure.",
            Era.SETTLEMENT_AND_AGRICULTURE, ObjectiveCategory.CORE, List.of("gocreate.t0.explore_surroundings"),
            true, 350, new ObjectiveReward(100, "Your settlement is the foundation of a civilisation."), 1));

        register(new ObjectiveDefinition("gocreate.t2.begin_industry", "Begin Industrialisation",
            "Produce 32 items through a Create Basin inside your civilisation's colony.",
            Era.EARLY_INDUSTRIALISATION, ObjectiveCategory.CORE, List.of("gocreate.t1.establish_settlement"),
            true, 900, new ObjectiveReward(200, "The industrial age has begun."), 32));

        register(new ObjectiveDefinition("gocreate.t3.advanced_industry", "Advanced Industry",
            "Produce a further 256 items through Create Basin output inside your colony.",
            Era.ADVANCED_INDUSTRY, ObjectiveCategory.CORE, List.of("gocreate.t2.begin_industry"),
            true, 1800, new ObjectiveReward(300, "Industrial capability advanced."), 256));

        register(new ObjectiveDefinition("gocreate.t4.aeronautics", "Aeronautics & Advanced Engineering",
            "Operate an active Aeronautics aircraft or balloon while aboard a Sable sublevel.",
            Era.AERONAUTICS_AND_ENGINEERING, ObjectiveCategory.CORE, List.of("gocreate.t3.advanced_industry"),
            true, 3500, new ObjectiveReward(500, "The skies are within reach."), 1));

        register(new ObjectiveDefinition("gocreate.t5.interplanetary", "Interplanetary Civilisation",
            "Reach the Moon or Deep Space through Cosmonautics.",
            Era.INTERPLANETARY_CIVILISATION, ObjectiveCategory.CORE, List.of("gocreate.t4.aeronautics"),
            true, 7000, new ObjectiveReward(1000, "Your civilisation has reached the stars."), 1));

        register(new ObjectiveDefinition("gocreate.optional.explorer", "Cartographer",
            "Discover five distinct structures or registered locations.",
            Era.SURVIVAL_AND_EXPLORATION, ObjectiveCategory.OPTIONAL, List.of("gocreate.t0.first_steps"),
            false, 0, new ObjectiveReward(75, "A well-travelled explorer."), 5));

        QuestContentRegistry.bootstrap();
    }
}
