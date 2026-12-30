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
        if (OBJECTIVES.putIfAbsent(definition.id(), definition) != null) throw new IllegalStateException("Duplicate objective id: " + definition.id());
    }
    public static Optional<ObjectiveDefinition> get(String id) { return Optional.ofNullable(OBJECTIVES.get(id)); }
    public static Collection<ObjectiveDefinition> all() { return List.copyOf(OBJECTIVES.values()); }

    public static void bootstrapDefaults() {
        if (bootstrapped) return;
        bootstrapped = true;
        register(new ObjectiveDefinition("gocreate.t0.first_steps","First Steps","Begin your journey by establishing yourself in the world.",Era.SURVIVAL_AND_EXPLORATION,ObjectiveCategory.MANDATORY,List.of(),false,0,new ObjectiveReward(25,"Your journey has begun.")));
        register(new ObjectiveDefinition("gocreate.t0.explore_surroundings","Explore Your Surroundings","Explore the world and begin recording discoveries.",Era.SURVIVAL_AND_EXPLORATION,ObjectiveCategory.CORE,List.of("gocreate.t0.first_steps"),true,120,new ObjectiveReward(50,"Exploration is the beginning of civilisation.")));
        register(new ObjectiveDefinition("gocreate.t1.establish_settlement","Establish a Settlement","Establish a MineColonies settlement and begin developing its infrastructure.",Era.SETTLEMENT_AND_AGRICULTURE,ObjectiveCategory.CORE,List.of("gocreate.t0.explore_surroundings"),true,350,new ObjectiveReward(100,"Your settlement has become the foundation of a civilisation.")));
        register(new ObjectiveDefinition("gocreate.t2.begin_industry","Begin Industrialisation","Establish the foundations of mechanical production.",Era.EARLY_INDUSTRIALISATION,ObjectiveCategory.CORE,List.of("gocreate.t1.establish_settlement"),true,900,new ObjectiveReward(200,"The industrial age has begun.")));
        register(new ObjectiveDefinition("gocreate.t3.advanced_industry","Advanced Industry","Develop advanced industrial production chains.",Era.ADVANCED_INDUSTRY,ObjectiveCategory.CORE,List.of("gocreate.t2.begin_industry"),true,1800,new ObjectiveReward(300,"Your industrial capability has advanced.")));
        register(new ObjectiveDefinition("gocreate.t4.aeronautics","Aeronautics & Advanced Engineering","Build and operate an advanced aircraft or airship.",Era.AERONAUTICS_AND_ADVANCED_ENGINEERING,ObjectiveCategory.CORE,List.of("gocreate.t3.advanced_industry"),true,3500,new ObjectiveReward(500,"The skies are now within reach.")));
        register(new ObjectiveDefinition("gocreate.t5.interplanetary","Interplanetary Civilisation","Establish a functioning interplanetary presence.",Era.INTERPLANETARY_CIVILISATION,ObjectiveCategory.CORE,List.of("gocreate.t4.aeronautics"),true,7000,new ObjectiveReward(1000,"Your civilisation has reached the stars.")));
        register(new ObjectiveDefinition("gocreate.optional.explorer","Cartographer","Discover five distinct structures.",Era.SURVIVAL_AND_EXPLORATION,ObjectiveCategory.OPTIONAL,List.of("gocreate.t0.first_steps"),false,0,new ObjectiveReward(75,"A well-travelled explorer.")));
    }
}
