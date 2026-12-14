package com.ethan.voxyworldgenv2;

import com.ethan.voxyworldgenv2.core.ChunkGenerationManager;
import com.ethan.voxyworldgenv2.network.NetworkClientHandler;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@Mod(value = VoxyWorldGenV2.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = VoxyWorldGenV2.MOD_ID)
public class VoxyWorldGenV2Client {

    public VoxyWorldGenV2Client(ModContainer container) {
        VoxyWorldGenV2.LOGGER.info("initializing voxy world gen v2 client");

        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        // register pause check to stop background worker when game is paused
        ChunkGenerationManager.getInstance().setPauseCheck(() -> {
            Minecraft mc = Minecraft.getInstance();
            return mc != null && mc.isPaused();
        });

        // register network receivers
        container.getEventBus().addListener(RegisterClientPayloadHandlersEvent.class, NetworkClientHandler::init);
    }

    // reset connection state on disconnect
    @SubscribeEvent
    public static void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event){
        com.ethan.voxyworldgenv2.network.NetworkState.setServerConnected(false);
    }

    // tick network stats
    @SubscribeEvent
    public static void onDisconnect(ClientTickEvent.Post event){
        com.ethan.voxyworldgenv2.network.NetworkState.tick();
    }
}
