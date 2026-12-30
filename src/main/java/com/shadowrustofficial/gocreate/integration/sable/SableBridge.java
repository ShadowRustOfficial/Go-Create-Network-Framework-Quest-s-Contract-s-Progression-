package com.shadowrustofficial.gocreate.integration.sable;

import com.shadowrustofficial.gocreate.discovery.DiscoveryService;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import java.util.Optional;

/** Sable 2.0.7 API adapter. Sublevel identity/name are read from Sable; no physics state is modified. */
public final class SableBridge {
    private SableBridge() {}

    public static Optional<SubLevelSnapshot> containing(ServerPlayer player) {
        if (player == null) return Optional.empty();
        SubLevel subLevel = Sable.HELPER.getContaining(player.serverLevel(), player.blockPosition());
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
