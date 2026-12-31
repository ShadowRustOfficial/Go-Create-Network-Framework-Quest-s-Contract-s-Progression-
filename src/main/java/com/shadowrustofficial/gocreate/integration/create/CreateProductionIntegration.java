package com.shadowrustofficial.gocreate.integration.create;

import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.event.BlockEntityBehaviourEvent;

/** Attach production observation to Create 6.0.10's output-only Basin inventory. */
public final class CreateProductionIntegration {
    private CreateProductionIntegration() {}

    public static void onBlockEntityBehaviour(BlockEntityBehaviourEvent event) {
        if (!FrameworkConfig.ENABLE_MANUFACTURING.get()) return;
        event.forType(AllBlockEntityTypes.BASIN.get(),
            basin -> event.attach(new BasinOutputProductionBehaviour(basin)));
    }
}
