package com.personalkeepinv;

import com.personalkeepinv.command.KeepInventoryCommand;
import com.personalkeepinv.data.KeepInventoryData;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PersonalKeepInv implements ModInitializer {
    public static final String MOD_ID = "personalkeepinv";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Personal Keep Inventory mod loaded!");
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            KeepInventoryCommand.register(dispatcher)
        );
        ServerLifecycleEvents.SERVER_STARTED.register(KeepInventoryData::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(KeepInventoryData::save);
    }
}
