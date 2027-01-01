package com.shadowrustofficial.gocreate.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "gocreate_civilisation", dist = net.neoforged.api.distmarker.Dist.CLIENT)
public final class ClientEntrypoint {
    public ClientEntrypoint(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
            (minecraft, parent) -> new ObjectiveScreen(parent, "ADMIN CONFIG"));
    }
}
