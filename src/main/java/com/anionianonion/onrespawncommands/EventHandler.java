package com.anionianonion.onrespawncommands;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.darkhax.gamestages.GameStageHelper;

import static com.anionianonion.onrespawncommands.Helper.executeServerCommands;

@Mod.EventBusSubscriber(modid = OnRespawnCommandsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EventHandler {

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e)
    {
        ServerPlayer serverPlayer = (ServerPlayer) e.getEntity();
        executeServerCommands(serverPlayer, Config.commandsToExecuteByServer, false);
        executeServerCommands(serverPlayer, Config.commandsToExecuteAsPlayer, true);

        //GameStage-specific command handling
        if(OnRespawnCommandsMod.IS_GAME_STAGES_ENABLED) {
            for(var gameStageJson : Config.gameStageCommandsJson) {
                String gameStage = gameStageJson.get("gameStageName").getAsString();
                if(GameStageHelper.hasStage(serverPlayer, gameStage)) {
                    Helper.executeGameStageCommands(serverPlayer, gameStageJson);
                }
            }
        }
    }
}
