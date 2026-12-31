package com.shadowrustofficial.gocreate.restrictions;

import com.shadowrustofficial.gocreate.progression.ObjectiveRegistry;
import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Server-authoritative operation/placement gates. Obtaining an item does not grant permission to operate it. */
@EventBusSubscriber(modid = "gocreate_civilisation")
public final class TechnologyRestrictionEvents {
    private TechnologyRestrictionEvents() {}

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!FrameworkConfig.ENABLE_CORE_PROGRESSION.get() || !(event.getEntity() instanceof ServerPlayer player) || event.getLevel().isClientSide()) return;
        TechnologyGateRegistry.deniedObjective(player, event.getItemStack()).ifPresent(id -> deny(event, player, id));
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getLevel().isClientSide()) return;
        var heldItemGate = TechnologyGateRegistry.deniedObjective(player, event.getItemStack());
        if (heldItemGate.isPresent()) {
            deny(event, player, heldItemGate.get());
            return;
        }
        TechnologyGateRegistry.deniedObjective(player, event.getLevel().getBlockState(event.getPos()))
            .ifPresent(id -> deny(event, player, id));
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getLevel().isClientSide()) return;
        TechnologyGateRegistry.deniedObjective(player, event.getPlacedBlock())
            .ifPresent(id -> deny(event, player, id));
    }

    private static void deny(ICancellableEvent event, ServerPlayer player, String objectiveId) {
        event.setCanceled(true);
        String title = ObjectiveRegistry.get(objectiveId)
            .map(com.shadowrustofficial.gocreate.progression.ObjectiveDefinition::title)
            .orElse(objectiveId);
        player.sendSystemMessage(Component.literal("Technology locked. Complete: " + title));
    }
}
