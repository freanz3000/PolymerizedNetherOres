package dev.relism.polymerizednetherores;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.server.MinecraftServer;

public final class Polymerizednetherores implements ModInitializer {
    public static final String MOD_ID = "polymerizednetherores";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static volatile MinecraftServer server;

    public static MinecraftServer getServer() {
        return server;
    }

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> Polymerizednetherores.server = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Polymerizednetherores.server = null);

        NetherOreRegistry.registerAll(LOGGER);
    }
}
