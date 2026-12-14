package com.ethan.voxyworldgenv2.event;

import com.ethan.voxyworldgenv2.VoxyWorldGenV2;
import com.ethan.voxyworldgenv2.core.ChunkGenerationManager;
import com.ethan.voxyworldgenv2.core.PlayerTracker;
import com.ethan.voxyworldgenv2.network.NetworkHandler;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = VoxyWorldGenV2.MOD_ID)
public final class ServerEventHandler {
    private ServerEventHandler() {}

    // server lifecycle events
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        VoxyWorldGenV2.LOGGER.info("server started, initializing manager");
        ChunkGenerationManager.getInstance().initialize(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        VoxyWorldGenV2.LOGGER.info("server stopping, shutting down manager");
        ChunkGenerationManager.getInstance().shutdown();
        PlayerTracker.getInstance().clear();
    }

    // player connection events
    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        ServerPlayer player = (ServerPlayer) event.getEntity();

        PlayerTracker.getInstance().addPlayer(player);
        com.ethan.voxyworldgenv2.network.NetworkHandler.sendHandshake(player);
    }

    @SubscribeEvent
    public static void onPlayerDisconnect(PlayerEvent.PlayerLoggedOutEvent event) {
        PlayerTracker.getInstance().removePlayer((ServerPlayer) event.getEntity());
    }

    // server tick event
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ChunkGenerationManager.getInstance().tick();
    }

    // sync LOD data when a completed chunk loads into memory (issue #50)
    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        // re-ingest the freshly-loaded chunk so Voxy receives biome data with correct
        // neighbor context (fixes hard snow/biome blend edges on new worlds, issue #40).
        // also handles syncing pre-generated chunks that couldn't be sent at generation
        // time because the player wasn't loaded yet (issue #50).
        for (ServerPlayer player : PlayerTracker.getInstance().getPlayers()) {
            if (player.level() == event.getLevel()) {
                NetworkHandler.sendLODData(player, event.getChunk());
            }
        }
    }
}
