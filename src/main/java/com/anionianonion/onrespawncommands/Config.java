package com.anionianonion.onrespawncommands;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = OnRespawnCommandsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> COMMANDS_TO_EXECUTE_BY_SERVER;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> COMMANDS_TO_EXECUTE_AS_PLAYER;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> GAME_STAGE_COMMANDS;

    static {
        COMMANDS_TO_EXECUTE_BY_SERVER = BUILDER
                .comment("A list of commands that the server should execute for the player when they respawn. Player op levels are not checked." +
                        "\nFor this, you don't need to escape the double quotes by adding a \\ in front of the String, as this is just a simple String." +
                        "\nExamples: [\"tp @s {your_x} {your_y} {your_z}\", \"execute as @s run {your_command}\"]")
                .defineList("commandsToExecuteByServer", List.of("examplecommand"), Config::isValidString);

        COMMANDS_TO_EXECUTE_AS_PLAYER = BUILDER
                .comment("A list of commands that the player executes when they respawn. Player op levels are checked. " +
                        "\nYou don't need to escape the double quotes for this either" +
                        "\nExample (this command doesn't exist in Vanilla): [\"home\"]")
                .defineList("commandsToExecuteAsPlayer", List.of("examplecommand"), Config::isValidString);

        GAME_STAGE_COMMANDS = BUILDER
                .comment("If a player has a specific GameStage, they will execute the commands associated with each GameStage, the same way as the rules above. " +
                        "\nI highly recommend editing this with the JSONinja plugin in IntelliJ." +
                        "\nMake sure this is a list of JSON object strings, that is a list of strings starting with { and ending with }. " +
                        "\nRemember to escape double quotation marks, and have the keys: gameStageName, serverSideCommands, and playerSideCommands.")
                .defineList("gameStageCommands", List.of("{\"gameStageName\":\"stage1\",\"serverSideCommands\":[\"command1\",\"command2\",\"command3\"],\"playerSideCommands\":[\"commandA\",\"commandB\",\"commandC\"]}"), Config::isValidJson);
    }

    private static boolean isValidString(Object object) {
        return object instanceof String;
    }

    //DeepWiki
    // Validator that checks if a string is valid JSON
    private static boolean isValidJson(Object object) {
        if (!(object instanceof String string)) return false;
        try {
            JsonParser.parseString(string);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    static final ForgeConfigSpec SPEC = BUILDER.build();

    public static List<String> commandsToExecuteByServer, commandsToExecuteAsPlayer;
    public static List<JsonObject> gameStageCommandsJson;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        commandsToExecuteByServer = new ArrayList<>(COMMANDS_TO_EXECUTE_BY_SERVER.get());
        commandsToExecuteAsPlayer = new ArrayList<>(COMMANDS_TO_EXECUTE_AS_PLAYER.get());

        //deepWiki
        gameStageCommandsJson = GAME_STAGE_COMMANDS.get()
                .stream()
                .map(jsonString -> JsonParser.parseString(jsonString).getAsJsonObject())
                .toList();
    }
}
