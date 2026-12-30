package com.shadowrustofficial.gocreate.discovery;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import java.util.Map;

/** Chunk-structure-reference lookup only; this does not scan blocks or force-load chunks. */
public final class StructureDiscoveryDetector {
    private StructureDiscoveryDetector() {}

    public static void check(ServerPlayer player) {
        if (player == null || player.level().isClientSide()) return;
        ServerLevel level = player.serverLevel();
        var pos = player.blockPosition();
        var manager = level.structureManager();
        Map<Structure, it.unimi.dsi.fastutil.longs.LongSet> candidates = manager.getAllStructuresAt(pos);
        if (candidates.isEmpty()) return;

        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (Structure structure : candidates.keySet()) {
            StructureStart start = manager.getStructureWithPieceAt(pos, structure);
            if (start == null || !start.isValid()) continue;
            ResourceLocation id = registry.getKey(structure);
            if (id == null) continue;
            DiscoveryService.discover(player, id, displayName(id));
        }
    }

    private static String displayName(ResourceLocation id) {
        String path = id.getPath().replace('_', ' ').replace('-', ' ');
        StringBuilder result = new StringBuilder();
        for (String word : path.split("\\s+")) {
            if (word.isBlank()) continue;
            if (!result.isEmpty()) result.append(' ');
            result.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) result.append(word.substring(1));
        }
        return result.toString();
    }
}
