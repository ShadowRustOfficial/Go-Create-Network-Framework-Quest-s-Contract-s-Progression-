package com.shadowrustofficial.gocreate.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.persistence.PlayerProgress;
import com.shadowrustofficial.gocreate.progression.ObjectiveDefinition;
import com.shadowrustofficial.gocreate.progression.ObjectiveRegistry;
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
                    PlayerProgress progress = GoCreateWorldData.get(player.server).getOrCreate(player.getUUID());
                    context.getSource().sendSuccess(() -> Component.literal(
                            "Go Create Progression | Tier " + progress.eraTier() + ": " + progress.era().displayName()
                                    + " | Completed objectives: " + progress.completedObjectives().size()
                    ), false);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("objectives").executes(context -> {
                    var source = context.getSource();
                    ObjectiveRegistry.all().forEach(objective -> source.sendSuccess(
                            () -> Component.literal(format(objective)), false));
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("admin")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("complete")
                                .then(Commands.argument("objective", StringArgumentType.word())
                                        .executes(context -> {
                                            var player = context.getSource().getPlayerOrException();
                                            String id = StringArgumentType.getString(context, "objective");
                                            ObjectiveDefinition definition = ObjectiveRegistry.get(id).orElse(null);
                                            if (definition == null) {
                                                context.getSource().sendFailure(Component.literal("Unknown objective: " + id));
                                                return 0;
                                            }
                                            GoCreateWorldData data = GoCreateWorldData.get(player.server);
                                            PlayerProgress progress = data.getOrCreate(player.getUUID());
                                            progress.complete(id);
                                            progress.setEraTier(Math.max(progress.eraTier(), definition.era().tier()));
                                            data.markDirtyData();
                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("Completed objective " + id + " for " + player.getGameProfile().getName()), true);
                                            return Command.SINGLE_SUCCESS;
                                        })))));
    }

    private static String format(ObjectiveDefinition objective) {
        return "[" + objective.era().tier() + "] " + objective.id() + " — " + objective.title()
                + " (" + objective.category().name().toLowerCase() + ")";
    }
}
