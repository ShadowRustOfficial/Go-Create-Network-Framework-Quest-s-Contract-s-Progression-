package com.shadowrustofficial.gocreate.integration.mca;

import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Read-only adapter against MCA Reborn 7.8.8 (Minecraft 1.21.1). */
public final class McaBridge {
    private McaBridge() {}

    public static Optional<ResidentSnapshot> inspect(Entity entity) {
        if (!(entity instanceof VillagerEntityMCA villager)) return Optional.empty();
        var brain = villager.getVillagerBrain();
        var relationships = villager.getRelationships();
        return Optional.of(new ResidentSnapshot(
            villager.getUUID(),
            villager.getName().getString(),
            villager.getProfessionId().toString(),
            villager.getAgeState().name(),
            brain == null || brain.getPersonalityId() == null ? "" : brain.getPersonalityId().toString(),
            relationships != null && relationships.isMarried()
        ));
    }

    public static List<ResidentSnapshot> nearbyResidents(ServerPlayer player, double radius, int limit) {
        if (player == null || limit <= 0) return List.of();
        return player.serverLevel()
            .getEntitiesOfClass(VillagerEntityMCA.class, player.getBoundingBox().inflate(radius))
            .stream().map(McaBridge::inspect).flatMap(Optional::stream).limit(limit).toList();
    }

    public record ResidentSnapshot(UUID uuid, String name, String professionId,
                                   String ageState, String personalityId, boolean married) {}
}
