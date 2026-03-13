package com.rengv.cobblesync;

import com.rengv.cobblesync.command.ReloadCommand;
import com.rengv.cobblesync.config.ModConfig;
import com.rengv.cobblesync.events.PlayerLogoutEvent;
import com.rengv.cobblesync.storage.DbManager;
import com.rengv.cobblesync.utils.ThreadUtil;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CobbleSync implements ModInitializer {
    public static final String MOD_NAME ="CobbleSync";
    public static final String MOD_ID ="cobblesync";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static volatile boolean SHUTTING_DOWN = false;

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing CobbleSync Sidemod");

        ModConfig.load();
        PlayerLogoutEvent.register();


        ThreadUtil.runAsync(() -> {
            DbManager.init();
            LOGGER.info("CobbleSync DB initialized successfully");
        });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, enviroment) ->
                        ReloadCommand.register(dispatcher)
        );

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            SHUTTING_DOWN = true;
            DbManager.stop();
            LOGGER.info("CobbleSync DB closed successfully");
        });
    }
}
