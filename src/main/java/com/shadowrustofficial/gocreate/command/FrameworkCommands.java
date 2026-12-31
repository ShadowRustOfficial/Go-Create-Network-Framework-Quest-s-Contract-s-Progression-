package com.shadowrustofficial.gocreate.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.shadowrustofficial.gocreate.contracts.DailyContract;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.integration.combinedarms.CombinedArmsBridge;
import com.shadowrustofficial.gocreate.integration.cosmonautics.CosmonauticsBridge;
import com.shadowrustofficial.gocreate.integration.mca.McaBridge;
import com.shadowrustofficial.gocreate.integration.IntegrationStatus;
import com.shadowrustofficial.gocreate.integration.minecolonies.MineColoniesBridge;
import com.shadowrustofficial.gocreate.integration.simpleenemy.SimpleEnemyBridge;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.*;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class FrameworkCommands {
    private FrameworkCommands() {}

    public static void register(RegisterCommandsEvent event) {
        ObjectiveRegistry.bootstrapDefaults();
        event.getDispatcher().register(Commands.literal("gocreate")
            .then(Commands.literal("status").executes(context -> {
                var player = context.getSource().getPlayerOrException();
                var progress = GoCreateWorldData.get(player.server).getOrCreate(player.getUUID());
                context.getSource().sendSuccess(() -> Component.literal(
                    "Go Create | Tier " + progress.eraTier() + ": " + progress.era().displayName()
                    + " | Completed: " + progress.completedObjectives().size()
                    + " | Discoveries: " + progress.discoveries().size()), false);
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("integrations").executes(context -> {
                context.getSource().sendSuccess(() -> Component.literal("Go Create integrations: " + IntegrationStatus.report()), false);
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("objectives").executes(context -> {
                var player = context.getSource().getPlayerOrException();
                var progress = GoCreateWorldData.get(player.server).getOrCreate(player.getUUID());
                for (var objective : ObjectiveRegistry.all()) {
                    if (!QuestContentRegistry.available(objective.id())) continue;
                    var details = QuestContentRegistry.details(objective.id()).orElse(null);
                    if (details != null && details.totalWar() && !FrameworkConfig.ENABLE_TOTAL_WAR.get()) continue;
                    if (QuestContentRegistry.requiresMilitaryIntegration(objective.id())
                        && !FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get()) continue;
                    var state = ObjectiveService.state(progress, objective);
                    int current = progress.isComplete(objective.id()) ? objective.targetCount()
                        : Math.min(objective.targetCount(), progress.objectiveProgress(objective.id()));
                    context.getSource().sendSuccess(() -> Component.literal(
                        "[" + state + "] Tier " + objective.era().tier() + " " + objective.title()
                        + " — " + objective.id() + " | Progress " + current + "/" + objective.targetCount()
                        + (objective.skippable() ? " | Skip: " + objective.skipExperiencePoints() + " XP (~"
                            + XpLevelMath.formatLevelLoss(XpLevelMath.currentTotalXp(player), objective.skipExperiencePoints())
                            + " levels)" : "")), false);
                }
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("skip").then(Commands.argument("objective", StringArgumentType.word()).executes(context -> {
                var player = context.getSource().getPlayerOrException();
                if (!FrameworkConfig.ENABLE_CORE_PROGRESSION.get()) {
                    context.getSource().sendFailure(Component.literal("Core progression is disabled by the server."));
                    return 0;
                }
                var result = ObjectiveService.skip(GoCreateWorldData.get(player.server),
                    player, StringArgumentType.getString(context, "objective"));
                if (result.completed()) {
                    ProgressSyncService.sync(player);
                    context.getSource().sendSuccess(() -> Component.literal("Objective skipped and completed."), false);
                } else if (!result.missingPrerequisites().isEmpty()) {
                    context.getSource().sendFailure(Component.literal("Complete prerequisites first: "
                        + String.join(", ", result.missingPrerequisites())));
                } else if (result.requiredExperience() > 0) {
                    context.getSource().sendFailure(Component.literal("Not enough XP points. Required: "
                        + result.requiredExperience() + " | Available: " + result.availableExperience()));
                } else if (result.notSkippable()) {
                    context.getSource().sendFailure(Component.literal("This objective cannot be skipped."));
                } else {
                    context.getSource().sendFailure(Component.literal(
                        result.unknownObjective() ? "Unknown objective." : "Objective already complete."));
                }
                return result.completed() ? Command.SINGLE_SUCCESS : 0;
            })))
            .then(Commands.literal("contract")
                .executes(context -> showContract(context.getSource().getPlayerOrException(), context.getSource()))
                .then(Commands.literal("accept").executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    DailyContractService.issueIfDue(player);
                    if (!DailyContractService.accept(player)) {
                        context.getSource().sendFailure(Component.literal("There is no available contract to accept."));
                        return 0;
                    }
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("decline").executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    DailyContractService.issueIfDue(player);
                    if (!DailyContractService.decline(player)) {
                        context.getSource().sendFailure(Component.literal("This contract cannot be declined now."));
                        return 0;
                    }
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("deliver").executes(context -> {
                    var player = context.getSource().getPlayerOrException();
                    return DailyContractService.deliverItems(player) ? Command.SINGLE_SUCCESS : 0;
                }))
            )
            .then(Commands.literal("colony").executes(context -> {
                var player = context.getSource().getPlayerOrException();
                if (!ModList.get().isLoaded("minecolonies")) {
                    context.getSource().sendFailure(Component.literal("MineColonies is not installed."));
                    return 0;
                }
                var colony = MineColoniesBridge.findAccessibleColony(player);
                if (colony.isEmpty()) {
                    context.getSource().sendFailure(Component.literal("You do not own or have building access to a MineColonies colony."));
                    return 0;
                }
                var c = colony.get();
                var data = GoCreateWorldData.get(player.server);
                var civilisation = data.getOrCreateCivilisation(c.colonyId());
                context.getSource().sendSuccess(() -> Component.literal("Colony #" + c.colonyId() + " — "
                    + c.name() + " | " + c.dimension() + " | Centre " + c.center().toShortString()
                    + " | Civilisation Tier " + civilisation.eraTier() + ": " + civilisation.era().displayName()
                    + " | Shared milestones: " + civilisation.completedObjectives().size()), false);
                for (var objective : ObjectiveRegistry.all()) {
                    if (objective.category() == ObjectiveCategory.OPTIONAL) continue;
                    var state = ObjectiveService.state(civilisation, objective);
                    int current = civilisation.isComplete(objective.id()) ? objective.targetCount()
                        : Math.min(objective.targetCount(), civilisation.objectiveProgress(objective.id()));
                    context.getSource().sendSuccess(() -> Component.literal(
                        "[COLONY " + state + "] " + objective.title() + " — " + objective.id()
                        + " | Progress " + current + "/" + objective.targetCount()), false);
                }
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("character").executes(context -> {
                var player = context.getSource().getPlayerOrException();
                if (!ModList.get().isLoaded("mca")) {
                    context.getSource().sendFailure(Component.literal("MCA Reborn is not installed."));
                    return 0;
                }
                var residents = McaBridge.nearbyResidents(player, 24, 8);
                if (residents.isEmpty()) {
                    context.getSource().sendFailure(Component.literal("No MCA residents found nearby."));
                    return 0;
                }
                for (var resident : residents) {
                    context.getSource().sendSuccess(() -> Component.literal(resident.name()
                        + " | " + resident.ageState() + " | " + resident.professionId()
                        + " | Personality: " + resident.personalityId()
                        + " | Married: " + resident.married()), false);
                }
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("space").executes(context -> {
                var player = context.getSource().getPlayerOrException();
                if (!ModList.get().isLoaded("rocketnautics")) {
                    context.getSource().sendFailure(Component.literal("Create: Cosmonautics is not installed."));
                    return 0;
                }
                String dimension = player.serverLevel().dimension().location().toString();
                boolean space = CosmonauticsBridge.isInterplanetaryDimension(player);
                context.getSource().sendSuccess(() -> Component.literal("Current dimension: " + dimension
                    + " | Interplanetary presence: " + (space ? "YES" : "NO")), false);
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("military")
                .executes(context -> showMilitary(context.getSource().getPlayerOrException(), context.getSource()))
                .then(Commands.literal("order")
                    .then(Commands.argument("entityId", IntegerArgumentType.integer(0))
                        .then(Commands.argument("order", StringArgumentType.word()).executes(context -> {
                            var player = context.getSource().getPlayerOrException();
                            if (!FrameworkConfig.ENABLE_TOTAL_WAR.get() || !FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get()) {
                                context.getSource().sendFailure(Component.literal("Total War or military integrations are disabled by the server."));
                                return 0;
                            }
                            if (!ModList.get().isLoaded("simpleenemymod")) {
                                context.getSource().sendFailure(Component.literal("Simple Enemy is not installed."));
                                return 0;
                            }
                            Entity entity = player.serverLevel().getEntity(IntegerArgumentType.getInteger(context, "entityId"));
                            var unit = SimpleEnemyBridge.inspect(entity).orElse(null);
                            if (unit == null) {
                                context.getSource().sendFailure(Component.literal("That entity is not a commandable Simple Enemy unit."));
                                return 0;
                            }
                            if (!player.hasPermissions(2) && !player.getUUID().equals(unit.ownerUuid())) {
                                context.getSource().sendFailure(Component.literal("You do not own this unit."));
                                return 0;
                            }
                            String order = StringArgumentType.getString(context, "order");
                            if (!SimpleEnemyBridge.setOrder(entity, order)) {
                                context.getSource().sendFailure(Component.literal("Unknown or unsupported Simple Enemy order: " + order
                                    + " | Valid: " + String.join(", ", SimpleEnemyBridge.validOrders())));
                                return 0;
                            }
                            if (player.getUUID().equals(unit.ownerUuid())) {
                                DailyContractService.recordProgress(player, "military", 1);
                                com.shadowrustofficial.gocreate.event.QuestProgressEvents.recordSimpleEnemyOrder(player);
                            }
                            context.getSource().sendSuccess(() -> Component.literal("Unit order updated: " + order), false);
                            return Command.SINGLE_SUCCESS;
                        }))))
            )
            .then(Commands.literal("admin").requires(source -> source.hasPermission(2))
                .then(Commands.literal("complete")
                    .then(Commands.argument("objective", StringArgumentType.word()).executes(context -> {
                        var player = context.getSource().getPlayerOrException();
                        String id = StringArgumentType.getString(context, "objective");
                        var objective = ObjectiveRegistry.get(id).orElse(null);
                        if (objective == null) {
                            context.getSource().sendFailure(Component.literal("Unknown objective: " + id));
                            return 0;
                        }
                        var data = GoCreateWorldData.get(player.server);
                        var progress = data.getOrCreate(player.getUUID());
                        progress.complete(id);
                        progress.setObjectiveProgress(id, objective.targetCount(), objective.targetCount());
                        progress.setEraTier(Math.max(progress.eraTier(), objective.era().tier()));
                        data.markDirtyData();
                        ProgressSyncService.sync(player);
                        context.getSource().sendSuccess(() -> Component.literal(
                            "Force-completed " + id + " for " + player.getGameProfile().getName()), true);
                        return Command.SINGLE_SUCCESS;
                    })))
                .then(Commands.literal("verify")
                    .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("objective", StringArgumentType.word()).executes(context -> {
                            var target = EntityArgument.getPlayer(context, "player");
                            String id = StringArgumentType.getString(context, "objective");
                            var objective = ObjectiveRegistry.get(id).orElse(null);
                            if (objective == null || !QuestContentRegistry.isStaffTask(id)) {
                                context.getSource().sendFailure(Component.literal("That is not a staff-verifiable quest."));
                                return 0;
                            }
                            if (!FrameworkConfig.ENABLE_CORE_PROGRESSION.get()) {
                                context.getSource().sendFailure(Component.literal("Core progression is disabled by the server."));
                                return 0;
                            }
                            if (!QuestContentRegistry.available(id)) {
                                context.getSource().sendFailure(Component.literal("This quest is unavailable because a required mod is not loaded."));
                                return 0;
                            }
                            var details = QuestContentRegistry.details(id).orElseThrow();
                            if (details.totalWar() && !FrameworkConfig.ENABLE_TOTAL_WAR.get()) {
                                context.getSource().sendFailure(Component.literal("The optional Total War module is disabled."));
                                return 0;
                            }
                            if (QuestContentRegistry.requiresMilitaryIntegration(id)
                                && !FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get()) {
                                context.getSource().sendFailure(Component.literal("The optional military API integration is disabled."));
                                return 0;
                            }
                            var data = GoCreateWorldData.get(target.server);
                            var result = ObjectiveService.completeWithReward(data, target, id);
                            if (result.completed()) {
                                ProgressSyncService.sync(target);
                                context.getSource().sendSuccess(() -> Component.literal(
                                    "Verified " + objective.title() + " for " + target.getGameProfile().getName()), true);
                                return Command.SINGLE_SUCCESS;
                            }
                            if (!result.missingPrerequisites().isEmpty()) {
                                context.getSource().sendFailure(Component.literal("The player must complete prerequisites first: "
                                    + String.join(", ", result.missingPrerequisites())));
                            } else {
                                context.getSource().sendFailure(Component.literal("Quest is already complete or cannot be verified."));
                            }
                            return 0;
                        }))))
            )
        );
    }

    private static int showContract(net.minecraft.server.level.ServerPlayer player,
                                    net.minecraft.commands.CommandSourceStack source) {
        if (!FrameworkConfig.ENABLE_DAILY_CONTRACTS.get()) {
            source.sendFailure(Component.literal("Daily contracts are disabled by the server."));
            return 0;
        }
        DailyContract contract = DailyContractService.issueIfDue(player);
        var progress = GoCreateWorldData.get(player.server).getOrCreate(player.getUUID());
        if (contract == null) {
            source.sendFailure(Component.literal("No daily contract is available."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal(contract.persona() + " — " + contract.title()
            + ": " + contract.description() + " | " + DailyContractService.status(progress)
            + " | Reward " + contract.rewardExperience() + " XP"), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int showMilitary(net.minecraft.server.level.ServerPlayer player,
                                    net.minecraft.commands.CommandSourceStack source) {
        if (!FrameworkConfig.ENABLE_TOTAL_WAR.get() || !FrameworkConfig.ENABLE_MILITARY_INTEGRATION.get()) {
            source.sendFailure(Component.literal("Total War or military integrations are disabled by the server."));
            return 0;
        }
        if (!ModList.get().isLoaded("simpleenemymod")) {
            source.sendFailure(Component.literal("Simple Enemy is not installed."));
            return 0;
        }
        var entities = player.serverLevel().getEntities(player, player.getBoundingBox().inflate(64), e -> true);
        int count = 0;
        for (Entity entity : entities) {
            var unit = SimpleEnemyBridge.inspect(entity).orElse(null);
            if (unit == null) continue;
            count++;
            var platoon = CombinedArmsBridge.inspectPlatoon(player.serverLevel(), entity);
            String group = platoon.map(p -> " | Platoon " + p.groupId() + " (" + p.size() + " units)").orElse("");
            source.sendSuccess(() -> Component.literal("Unit " + entity.getId() + " | " + unit.order()
                + " | Owner: " + unit.ownerUuid() + group), false);
        }
        if (count == 0) source.sendSuccess(() -> Component.literal("No commandable Simple Enemy units within 64 blocks."), false);
        if (CombinedArmsBridge.isCombinedArmsLoaded()) {
            source.sendSuccess(() -> Component.literal("Combined Arms platoon integration active."), false);
        }
        return Command.SINGLE_SUCCESS;
    }
}
