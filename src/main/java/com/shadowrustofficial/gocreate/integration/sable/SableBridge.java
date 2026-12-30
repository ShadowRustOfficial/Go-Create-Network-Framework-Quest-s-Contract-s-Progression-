package com.shadowrustofficial.gocreate.integration.sable;

import com.shadowrustofficial.gocreate.discovery.DiscoveryService;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import java.util.Optional;

/** Uses Sable Companion 1.6.0's stable read-only SubLevelAccess API. */
public final class SableBridge {
    private SableBridge() {}

    public static Optional<SubLevelSnapshot> containing(ServerPlayer player) {
        if (player == null) return Optional.empty();
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(
            player.serverLevel(), player.blockPosition());
        if (subLevel == null) return Optional.empty();
        String name = subLevel.getName();
        return Optional.of(new SubLevelSnapshot(subLevel.getUniqueId(), name == null ? "" : name));
    }

    public static boolean detectAndDiscover(ServerPlayer player) {
        Optional<SubLevelSnapshot> current = containing(player);
        if (current.isEmpty()) return false;
        SubLevelSnapshot snapshot = current.get();
        String displayName = snapshot.name().isBlank() ? "Moving Structure" : snapshot.name();
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("sable",
            "sublevel/" + snapshot.id().toString().replace('-', '_'));
        return DiscoveryService.discover(player, id, displayName);
    }

    public record SubLevelSnapshot(java.util.UUID id, String name) {}
}
