package com.shadowrustofficial.gocreate.integration.combinedarms;

import com.neoalive.tacz_sewv.entity.ai.command.platoon.Platoon;
import com.neoalive.tacz_sewv.entity.ai.command.platoon.PlatoonRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import java.util.Arrays;
import java.util.Optional;

/**
 * Isolated direct adapter for the Combined Arms platoon API. Keep this class behind
 * CombinedArmsBridge's ModList gate so optional Combined Arms classes are never loaded
 * on installations without the mod.
 */
final class CombinedArmsApi {
    private CombinedArmsApi() {}

    static Optional<PlatoonSnapshot> inspect(ServerLevel level, Entity unit) {
        if (level == null || unit == null) return Optional.empty();
        Platoon platoon = PlatoonRegistry.platoonOf(level, unit.getId());
        if (platoon == null) return Optional.empty();
        return Optional.of(new PlatoonSnapshot(
            platoon.groupId(),
            platoon.commanderId(),
            platoon.size(),
            Arrays.stream(platoon.memberIds()).boxed().toList()
        ));
    }

    record PlatoonSnapshot(int groupId, int commanderEntityId, int size, java.util.List<Integer> memberEntityIds) {
        PlatoonSnapshot {
            memberEntityIds = java.util.List.copyOf(memberEntityIds);
        }
    }
}
