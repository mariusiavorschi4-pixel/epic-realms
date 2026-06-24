package com.epicrealms;

import com.epicrealms.command.RPGCommands;
import com.epicrealms.entity.ModEntities;
import com.epicrealms.event.CombatHandler;
import com.epicrealms.event.LevelingHandler;
import com.epicrealms.event.PlayerJoinHandler;
import com.epicrealms.item.ModItems;
import com.epicrealms.network.ModNetworking;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EpicRealms implements ModInitializer {

    public static final String MOD_ID = "epicrealms";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.initialize();
        ModEntities.initialize();
        ModNetworking.initialize();
        PlayerJoinHandler.initialize();
        CombatHandler.initialize();
        LevelingHandler.initialize();
        RPGCommands.initialize();
        LOGGER.info("Epic Realms RPG initialized.");
    }
}