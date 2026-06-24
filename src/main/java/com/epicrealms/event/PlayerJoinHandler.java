package com.epicrealms.event;

import com.epicrealms.component.ModComponents;
import com.epicrealms.component.PlayerRPGComponent;
import com.epicrealms.network.ModNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;

public class PlayerJoinHandler {

    public static void initialize() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            PlayerRPGComponent rpg = ModComponents.PLAYER_RPG.get(player);

            if (!rpg.hasChosen()) {
                ModNetworking.sendOpenClassSelect(player);
            } else {
                ModNetworking.sendSync(player);
            }
        });
    }
}