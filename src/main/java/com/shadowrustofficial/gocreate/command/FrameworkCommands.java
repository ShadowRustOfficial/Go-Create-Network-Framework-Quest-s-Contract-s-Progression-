package com.shadowrustofficial.gocreate.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.shadowrustofficial.gocreate.contracts.DailyContract;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;
import com.shadowrustofficial.gocreate.network.ProgressSyncService;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.progression.*;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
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
            .then(Commands.literal("objectives").executes(context -> {
                var player = context.getSource().getPlayerOrException();
                var progress = GoCreateWorldData.get(player.server).getOrCreate(player.getUUID());
                for (var objective : ObjectiveRegistry.all()) {
                    var state = ObjectiveService.state(progress, objective);
                    context.getSource().sendSuccess(() -> Component.literal(
                        "[" + state + "] Tier " + objective.era().tier() + " " + objective.title()
                        + " — " + objective.id()
                        + (objective.skippable() ? " | Skip: " + objective.skipExperiencePoints() + " XP" : "")), false);
                }
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("skip").then(Commands.argument("objective", StringArgumentType.word()).executes(context -> {
                var player = context.getSource().getPlayerOrException();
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
                        progress.setEraTier(Math.max(progress.eraTier(), objective.era().tier()));
                        data.markDirtyData();
                        ProgressSyncService.sync(player);
                        context.getSource().sendSuccess(() -> Component.literal(
                            "Force-completed " + id + " for " + player.getGameProfile().getName()), true);
                        return Command.SINGLE_SUCCESS;
                    })))
            )
        );
    }

    private static int showContract(net.minecraft.server.level.ServerPlayer player,
                                    net.minecraft.commands.CommandSourceStack source) {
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
}
