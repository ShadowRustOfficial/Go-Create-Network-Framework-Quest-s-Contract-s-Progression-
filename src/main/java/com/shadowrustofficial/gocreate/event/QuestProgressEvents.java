package com.shadowrustofficial.gocreate.event;

import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.integration.mca.McaBridge;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.ObjectiveService;
import com.shadowrustofficial.gocreate.progression.QuestContentRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side quest validators. Events are matched against the quest's declared
 * trigger and namespace; optional mod classes are never loaded by this class.
 */
@EventBusSubscriber(modid = "gocreate_civilisation")
public final class QuestProgressEvents {
    private static final Map<UUID, Integer> LAST_SYNC_TICK = new ConcurrentHashMap<>();

    private QuestProgressEvents() {}

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_SYNC_TICK.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void crafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) return;
        ItemStack stack = event.getCrafting();
        if (stack.isEmpty()) return;
        record(player, QuestContentRegistry.Trigger.CRAFT_MOD,
            BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace(), stack.getCount());
    }

    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) return;
        String namespace = BuiltInRegistries.BLOCK.getKey(event.getPlacedBlock().getBlock()).getNamespace();
        record(player, QuestContentRegistry.Trigger.PLACE_MOD, namespace, 1);
    }

    @SubscribeEvent
    public static void usedBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getLevel().isClientSide()) return;
        String itemNamespace = namespace(event.getItemStack());
        String blockNamespace = BuiltInRegistries.BLOCK.getKey(
            event.getLevel().getBlockState(event.getPos()).getBlock()).getNamespace();
        recordAny(player, QuestContentRegistry.Trigger.USE_MOD, new HashSet<>(List.of(itemNamespace, blockNamespace)), 1);
    }

    @SubscribeEvent
    public static void usedItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getLevel().isClientSide()) return;
        record(player, QuestContentRegistry.Trigger.USE_MOD, namespace(event.getItemStack()), 1);
    }

    @SubscribeEvent
    public static void interactedWithResident(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()
            || !ModList.get().isLoaded("mca")) return;
        Entity target = event.getTarget();
        if (McaBridge.inspect(target).isPresent()) {
            record(player, QuestContentRegistry.Trigger.MCA_RESIDENT, "", 1);
        }
    }

    @SubscribeEvent
    public static void hostileKilled(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) return;
        Entity victim = event.getEntity();
        if (victim instanceof Enemy) {
            String namespace = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).getNamespace();
            record(player, QuestContentRegistry.Trigger.HOSTILE_KILL, namespace, 1);
        }
    }

    private static String namespace(ItemStack stack) {
        return stack == null || stack.isEmpty() ? "" :
            BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
    }

    public static void recordDimension(ServerPlayer player, String dimensionId) {
        record(player, QuestContentRegistry.Trigger.DIMENSION, dimensionId, 1);
    }

    public static void recordSimpleEnemyOrder(ServerPlayer player) {
        record(player, QuestContentRegistry.Trigger.SIMPLE_ENEMY_ORDER, "", 1);
    }

    public static void recordAeronauticsActive(ServerPlayer player) {
        record(player, QuestContentRegistry.Trigger.AERONAUTICS_ACTIVE, "", 1);
    }

    public static void recordColonyExists(ServerPlayer player) {
        record(player, QuestContentRegistry.Trigger.COLONY_EXISTS, "", 1);
    }

    public static void recordDiscovery(ServerPlayer player, String structureNamespace) {
        record(player, QuestContentRegistry.Trigger.DISCOVERY, structureNamespace, 1);
    }

    public static void recordMachineOutput(ServerPlayer player, int amount) {
        record(player, QuestContentRegistry.Trigger.MACHINE_OUTPUT, "", amount);
    }

    private static void recordAny(ServerPlayer player, QuestContentRegistry.Trigger trigger,
                                  Set<String> namespaces, int amount) {
        if (namespaces.isEmpty()) return;
        record(player, trigger, namespaces, amount);
    }

    private static void record(ServerPlayer player, QuestContentRegistry.Trigger trigger,
                               String namespace, int amount) {
        record(player, trigger, Set.of(namespace == null ? "" : namespace), amount);
    }

    private static void record(ServerPlayer player, QuestContentRegistry.Trigger trigger,
                               Set<String> namespaces, int amount) {
        if (player == null || player.level().isClientSide() || amount <= 0
            || !FrameworkConfig.ENABLE_CORE_PROGRESSION.get()) return;
        var data = GoCreateWorldData.get(player.server);
        var progress = data.getOrCreate(player.getUUID());
        boolean changed = false;
        boolean completed = false;
        boolean genericActivityAssigned = false;

        for (var entry : QuestContentRegistry.all()) {
            String id = entry.getKey();
            QuestContentRegistry.Details details = entry.getValue();
            if (details.trigger() != trigger || details.staffVerification()
                || !QuestContentRegistry.enabled(id)) continue;
            if (trigger == QuestContentRegistry.Trigger.MOD_ACTIVITY && genericActivityAssigned) continue;
            if (!details.namespace().isBlank() && !namespaces.contains(details.namespace())) continue;
            if (trigger == QuestContentRegistry.Trigger.DIMENSION
                && !details.dimension().isBlank() && !namespaces.contains(details.dimension())) continue;

            int before = progress.objectiveProgress(id);
            boolean justCompleted = ObjectiveService.addProgress(data, player, id, amount);
            int after = progress.objectiveProgress(id);
            if (after > before) {
                changed = true;
                if (trigger == QuestContentRegistry.Trigger.MOD_ACTIVITY) genericActivityAssigned = true;
            }
            if (justCompleted) completed = true;
        }

        if (trigger != QuestContentRegistry.Trigger.MOD_ACTIVITY) {
            record(player, QuestContentRegistry.Trigger.MOD_ACTIVITY, namespaces, amount);
        }
        if (changed) {
            int last = LAST_SYNC_TICK.getOrDefault(player.getUUID(), Integer.MIN_VALUE / 2);
            if (completed || player.tickCount - last >= 10) {
                LAST_SYNC_TICK.put(player.getUUID(), player.tickCount);
                ProgressSyncService.sync(player);
            }
        }
    }

    /** Inventory objectives count matching mod items in the player's inventory without consuming them. */
    public static void scanInventory(ServerPlayer player) {
        if (player == null || player.level().isClientSide() || !FrameworkConfig.ENABLE_CORE_PROGRESSION.get()) return;
        var data = GoCreateWorldData.get(player.server);
        boolean changed = false;
        for (var entry : QuestContentRegistry.all()) {
            String id = entry.getKey();
            QuestContentRegistry.Details details = entry.getValue();
            if (details.trigger() != QuestContentRegistry.Trigger.INVENTORY_NAMESPACE
                || !QuestContentRegistry.enabled(id)) continue;
            String namespace = details.namespace();
            if (namespace.isBlank()) continue;
            int count = 0;
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (stack.isEmpty()) continue;
                if (namespace.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace())) {
                    count += stack.getCount();
                }
            }
            changed |= ObjectiveService.setInventoryProgress(data, player, id, count);
        }
        if (changed) ProgressSyncService.sync(player);
    }
}
