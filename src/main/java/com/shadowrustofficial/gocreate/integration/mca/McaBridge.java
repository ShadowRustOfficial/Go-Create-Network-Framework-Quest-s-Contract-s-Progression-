package com.shadowrustofficial.gocreate.integration.mca;

import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.world.entity.Entity;
import java.util.Optional;
import java.util.UUID;

/**
 * Read-only adapter against MCA Reborn 7.8.8 (Minecraft 1.21.1).
 * MCA remains authoritative for villager identity, age, profession, personality and relationships.
 */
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

    public record ResidentSnapshot(UUID uuid, String name, String professionId,
                                   String ageState, String personalityId, boolean married) {}
}
