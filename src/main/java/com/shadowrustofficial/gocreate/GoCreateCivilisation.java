package com.shadowrustofficial.gocreate;

import com.mojang.logging.LogUtils;
import com.shadowrustofficial.gocreate.command.FrameworkCommands;
import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.event.ProductionEvents;
import com.shadowrustofficial.gocreate.integration.create.CreateProductionIntegration;
import com.shadowrustofficial.gocreate.network.FrameworkNetwork;
import com.shadowrustofficial.gocreate.progression.ObjectiveRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(GoCreateCivilisation.MOD_ID)
public final class GoCreateCivilisation {
    public static final String MOD_ID = "gocreate_civilisation";
    public static final Logger LOGGER = LogUtils.getLogger();

    public GoCreateCivilisation(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, FrameworkConfig.SPEC);
        ObjectiveRegistry.bootstrapDefaults();
        bus.addListener(FrameworkNetwork::register);
        NeoForge.EVENT_BUS.addListener(FrameworkCommands::register);
        NeoForge.EVENT_BUS.addListener(ProductionEvents::onItemCrafted);

        if (ModList.get().isLoaded("create")) {
            NeoForge.EVENT_BUS.addListener(CreateProductionIntegration::onBlockEntityBehaviour);
            LOGGER.info("Create 6.0.10 production observation enabled");
        }
        LOGGER.info("Go Create: Civilisation Framework initialising");
    }
}
