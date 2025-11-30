package com.anionianonion.onrespawncommands;

import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public class Helper {

    protected static void executeServerCommands(ServerPlayer player, List<String> commands, boolean needPerms) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        CommandDispatcher<CommandSourceStack> dispatcher = server.getCommands().getDispatcher();
        //if the commands executed should require permissions, the former (in front of :)
        //if it doesn't, the latter (behind the :)
        CommandSourceStack source = needPerms ? player.createCommandSourceStack() : server.createCommandSourceStack();
        CommandSourceStack silentSource = source.withSuppressedOutput();

        //normal command handling for any player
        for (String commandString : commands) {
            try {

                if (commandString.contains("@s") && !needPerms) {
                    commandString = commandString.replaceAll("@s", player.getName().getString());
                }

                ParseResults<CommandSourceStack> parseResults = dispatcher.parse(commandString, silentSource);
                server.getCommands().performCommand(parseResults, commandString);
            } catch (Exception e) {
                // Handle command execution errors
                server.sendSystemMessage(Component.literal("Failed to execute server command: " + commandString));
            }
        }
    }

    protected static void executeGameStageCommands(ServerPlayer player, JsonObject gameStageJson) {

        try {
            Thread.sleep(10);

            List<String> serverSideCommands = new ArrayList<>();
            var serverSideCommandsJson = gameStageJson.getAsJsonArray("serverSideCommands");
            for(var element : serverSideCommandsJson) {
                serverSideCommands.add(element.getAsString());
            }
            executeServerCommands(player, serverSideCommands, false);

            List<String> playerSideCommands = new ArrayList<>();
            var playerSideCommandsJson = gameStageJson.getAsJsonArray("playerSideCommands");
            for(var element : playerSideCommandsJson) {
                playerSideCommands.add(element.getAsString());
            }
            executeServerCommands(player, playerSideCommands, true);
        }
        catch (InterruptedException e) {
            // Restore interrupted status
            Thread.currentThread().interrupt();
            System.err.println("Thread was interrupted during sleep.");
        }

    }
}
