package com.shadowrustofficial.gocreate.progression;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class ObjectiveRegistry {
    private static final Map<String, ObjectiveDefinition> OBJECTIVES = new LinkedHashMap<>();

    private ObjectiveRegistry() {}

    public static void register(ObjectiveDefinition definition) {
        ObjectiveDefinition previous = OBJECTIVES.putIfAbsent(definition.id(), definition);
        if (previous != null) {
            throw new IllegalStateException("Duplicate objective id: " + definition.id());
        }
    }

    public static Optional<ObjectiveDefinition> get(String id) {
        return Optional.ofNullable(OBJECTIVES.get(id));
    }

    public static Collection<ObjectiveDefinition> all() {
        return ListCopy.copy(OBJECTIVES.values());
    }

    private static final class ListCopy {
        private static <T> Collection<T> copy(Collection<T> values) {
            return java.util.List.copyOf(values);
        }
    }

    public static void bootstrapDefaults() {
        if (!OBJECTIVES.isEmpty()) return;
        register(new ObjectiveDefinition(
                "gocreate.t0.first_steps",
                "First Steps",
                "Begin your journey by establishing yourself in the world.",
                Era.SURVIVAL_AND_EXPLORATION,
                ObjectiveCategory.MANDATORY,
                java.util.List.of()
        ));
        register(new ObjectiveDefinition(
                "gocreate.t0.explore_surroundings",
                "Explore Your Surroundings",
                "Explore the world and begin recording discoveries.",
                Era.SURVIVAL_AND_EXPLORATION,
                ObjectiveCategory.CORE,
                java.util.List.of("gocreate.t0.first_steps")
        ));
        register(new ObjectiveDefinition(
                "gocreate.t1.establish_settlement",
                "Establish a Settlement",
                "Establish a MineColonies settlement and begin developing its infrastructure.",
                Era.SETTLEMENT_AND_AGRICULTURE,
                ObjectiveCategory.CORE,
                java.util.List.of("gocreate.t0.explore_surroundings")
        ));
        register(new ObjectiveDefinition(
                "gocreate.t2.begin_industry",
                "Begin Industrialisation",
                "Establish the foundations of mechanical production.",
                Era.EARLY_INDUSTRIALISATION,
                ObjectiveCategory.CORE,
                java.util.List.of("gocreate.t1.establish_settlement")
        ));
    }
}
