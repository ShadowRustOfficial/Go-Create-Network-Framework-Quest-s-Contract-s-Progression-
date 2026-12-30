package com.shadowrustofficial.gocreate.integration.combinedarms;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;
import java.util.Optional;

/** Optional Combined Arms capability gate and safe entrypoint into its platoon API. */
public final class CombinedArmsBridge {
    private CombinedArmsBridge() {}

    public static boolean isCombinedArmsLoaded() { return ModList.get().isLoaded("tacz_sewv"); }
    public static boolean isSuperbWarfareLoaded() { return ModList.get().isLoaded("superbwarfare"); }
    public static boolean isTaCZLoaded() { return ModList.get().isLoaded("tacz"); }
    public static boolean canUseVehicleStack() {
        return isCombinedArmsLoaded() && isSuperbWarfareLoaded() && isTaCZLoaded();
    }

    public static Optional<PlatoonView> inspectPlatoon(ServerLevel level, Entity unit) {
        if (!isCombinedArmsLoaded()) return Optional.empty();
        return CombinedArmsApi.inspect(level, unit).map(p ->
            new PlatoonView(p.groupId(), p.commanderEntityId(), p.size(), p.memberEntityIds()));
    }

    public static String status() {
        return "Combined Arms=" + isCombinedArmsLoaded()
            + ", Superb Warfare=" + isSuperbWarfareLoaded()
            + ", TaCZ=" + isTaCZLoaded();
    }

    public record PlatoonView(int groupId, int commanderEntityId, int size, java.util.List<Integer> memberEntityIds) {
        public PlatoonView { memberEntityIds = java.util.List.copyOf(memberEntityIds); }
    }
}
