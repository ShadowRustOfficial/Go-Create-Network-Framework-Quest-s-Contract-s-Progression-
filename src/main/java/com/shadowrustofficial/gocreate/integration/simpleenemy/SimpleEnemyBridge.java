package com.shadowrustofficial.gocreate.integration.simpleenemy;

import net.minecraft.world.entity.Entity;
import net.nekoyuni.SimpleEnemyMod.entity.ai.orders.ICommandableMob;
import net.nekoyuni.SimpleEnemyMod.entity.ai.orders.OrderType;
import java.util.Optional;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** Direct adapter for the Simple Enemy 1.21.1 NeoForge ICommandableMob contract. */
public final class SimpleEnemyBridge {
    private SimpleEnemyBridge() {}

    public static Optional<UnitSnapshot> inspect(Entity entity) {
        if (!(entity instanceof ICommandableMob unit)) return Optional.empty();
        var order = unit.getOrder();
        var target = unit.getMoveToTarget();
        return Optional.of(new UnitSnapshot(
            entity.getUUID(), unit.getOwnerUUID(), order == null ? "" : order.name(),
            target == null ? "" : target.toString()
        ));
    }

    /** Only exact OrderType values exposed by the installed Simple Enemy API are accepted. */
    public static boolean setOrder(Entity entity, String orderName) {
        if (!(entity instanceof ICommandableMob unit) || orderName == null) return false;
        try {
            unit.setOrder(OrderType.valueOf(orderName));
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    public static List<String> validOrders() {
        return Arrays.stream(OrderType.values()).map(Enum::name).toList();
    }

    public record UnitSnapshot(UUID entityId, UUID ownerUuid, String order, String moveTarget) {}
}
