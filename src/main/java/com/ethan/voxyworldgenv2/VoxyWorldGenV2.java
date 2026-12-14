package com.ethan.voxyworldgenv2;

import com.ethan.voxyworldgenv2.core.Config;
import com.ethan.voxyworldgenv2.network.NetworkHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(VoxyWorldGenV2.MOD_ID)
@EventBusSubscriber(modid = VoxyWorldGenV2.MOD_ID)
public class VoxyWorldGenV2 {
    public static final String MOD_ID = "voxyworldgenv2";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public VoxyWorldGenV2(ModContainer container) {
        LOGGER.info("voxy world gen v2 initializing");
        container.registerConfig(ModConfig.Type.COMMON, Config.CONFIG_SPEC);

        container.getEventBus().addListener(RegisterPayloadHandlersEvent.class, NetworkHandler::init);
    }

    @SubscribeEvent()
    public static void onConfigSave(ModConfigEvent.Reloading event){
        com.ethan.voxyworldgenv2.core.ChunkGenerationManager.getInstance().scheduleConfigReload();
    }
}
