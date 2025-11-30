package com.anionianonion.onrespawncommands;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(OnRespawnCommandsMod.MOD_ID)
public class OnRespawnCommandsMod
{
    public static final String MOD_ID = "onrespawncommands";
    private static final Logger LOGGER = LogUtils.getLogger();

    public OnRespawnCommandsMod(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();

        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        MinecraftForge.EVENT_BUS.register(this);
    }


}
