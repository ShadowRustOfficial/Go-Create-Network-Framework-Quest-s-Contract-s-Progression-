package com.shadowrustofficial.gocreate.event;

import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.ObjectiveService;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = "gocreate_civilisation")
public final class PlayerProgressEvents {
    private PlayerProgressEvents() {}

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        var player = (net.minecraft.server.level.ServerPlayer) event.getEntity();
        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        var progress = data.getOrCreate(player.getUUID());

        // The first milestone is granted once when a player first joins this world.
        ObjectiveService.complete(data, progress, "gocreate.t0.first_steps");
        data.markDirtyData();
    }
}
