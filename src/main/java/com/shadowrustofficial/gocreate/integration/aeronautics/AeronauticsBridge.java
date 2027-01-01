package com.shadowrustofficial.gocreate.integration.aeronautics;

import com.shadowrustofficial.gocreate.integration.sable.SableBridge;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.ObjectiveService;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Aeronautics 1.3.3 adapter. Its entity/balloon classes are discovered by their exact
 * package names at runtime so the optional bundle is not linked during mod startup.
 */
public final class AeronauticsBridge {
    private static final String PROPELLER_ENTITY =
        "dev.eriksonn.aeronautics.content.blocks.propeller.bearing.contraption.PropellerBearingContraptionEntity";
    private static final String BALLOON_MAP =
        "dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.map.BalloonMap";
    private static final String SERVER_BALLOON =
        "dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.ServerBalloon";

    private AeronauticsBridge() {}

    public static boolean isOnActiveAircraft(ServerPlayer player) {
        if (player == null || !ModList.get().isLoaded("sablecompanion")
            || SableBridge.containing(player).isEmpty()) return false;
        if (hasNearbyPropellerContraption(player)) return true;
        return hasNearbyActiveBalloon(player);
    }

    private static boolean hasNearbyPropellerContraption(ServerPlayer player) {
        try {
            Class<?> type = Class.forName(PROPELLER_ENTITY, false, player.getClass().getClassLoader());
            AABB search = player.getBoundingBox().inflate(48.0);
            for (Entity entity : player.serverLevel().getEntities(player, search, candidate -> type.isInstance(candidate))) {
                if (!type.isInstance(entity) || !entity.getBoundingBox().inflate(1.0).contains(player.position())) continue;
                Object bearing = type.getMethod("getBearingEntity").invoke(entity);
                if (bearing == null) continue;
                boolean active = Boolean.TRUE.equals(bearing.getClass().getMethod("isActive").invoke(bearing));
                if (active) return true;
            }
        } catch (ReflectiveOperationException | LinkageError ignored) {}
        return false;
    }

    private static boolean hasNearbyActiveBalloon(ServerPlayer player) {
        try {
            ClassLoader loader = player.getClass().getClassLoader();
            Class<?> mapType = Class.forName(BALLOON_MAP, false, loader);
            Class<?> balloonType = Class.forName(SERVER_BALLOON, false, loader);
            Field mapField = mapType.getField("MAP");
            Object worldAttached = mapField.get(null);
            Method getMap = findOneArgumentMethod(worldAttached.getClass(), "get", player.serverLevel().getClass());
            if (getMap == null) return false;
            Object map = getMap.invoke(worldAttached, player.serverLevel());
            if (map == null) return false;
            Object balloons = mapType.getMethod("getBalloons").invoke(map);
            if (!(balloons instanceof Iterable<?> iterable)) return false;
            for (Object balloon : iterable) {
                if (!balloonType.isInstance(balloon)) continue;
                boolean valid = Boolean.TRUE.equals(balloonType.getMethod("isValid").invoke(balloon));
                Object center = balloonType.getMethod("getCenter").invoke(balloon);
                if (valid && center instanceof Vec3 position
                    && player.position().distanceToSqr(position) <= 12.0 * 12.0) return true;
            }
        } catch (ReflectiveOperationException | LinkageError ignored) {}
        return false;
    }

    private static Method findOneArgumentMethod(Class<?> type, String name, Class<?> argumentType) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 1
                && method.getParameterTypes()[0].isAssignableFrom(argumentType)) return method;
        }
        return null;
    }

    /** Completes the aeronautics milestone only after industrial prerequisites and active craft presence. */
    public static boolean refreshProgress(ServerPlayer player) {
        if (!isOnActiveAircraft(player)) return false;
        com.shadowrustofficial.gocreate.event.QuestProgressEvents.recordAeronauticsActive(player);
        var data = GoCreateWorldData.get(player.server);
        var progress = data.getOrCreate(player.getUUID());
        if (!progress.isComplete("gocreate.t3.advanced_industry")) return false;
        var result = ObjectiveService.completeWithReward(data, player, "gocreate.t4.aeronautics");
        if (result.completed()) ProgressSyncService.sync(player);
        return result.completed();
    }
}
