package com.epicrealms.client.network;

import com.epicrealms.client.ClientPlayerData;
import com.epicrealms.client.screen.ClassSelectionScreen;
import com.epicrealms.client.screen.VillageScreen;
import com.epicrealms.network.payload.OpenClassSelectPayload;
import com.epicrealms.network.payload.OpenVillagePayload;
import com.epicrealms.network.payload.SyncPlayerDataPayload;
import com.epicrealms.village.VillageData;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

public class ClientNetworkHandler {

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(OpenClassSelectPayload.ID, (payload, context) -> {
            MinecraftClient.getInstance().setScreen(new ClassSelectionScreen());
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncPlayerDataPayload.ID, (payload, context) -> {
            ClientPlayerData.update(
                    payload.className(), payload.level(), payload.xp(), payload.xpToNext(),
                    payload.mana(), payload.maxMana(), payload.skillPoints(), payload.unlockedSkills());
        });

        ClientPlayNetworking.registerGlobalReceiver(OpenVillagePayload.ID, (payload, context) -> {
            VillageData village = VillageData.fromNbt(payload.villageNbt());
            if (village != null) {
                MinecraftClient.getInstance().setScreen(new VillageScreen(village));
            }
        });
    }
}