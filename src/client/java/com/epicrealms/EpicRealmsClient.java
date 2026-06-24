package com.epicrealms;

import com.epicrealms.client.entity.OrcWarriorModel;
import com.epicrealms.client.entity.OrcWarriorRenderer;
import com.epicrealms.client.entity.ShadowWraithRenderer;
import com.epicrealms.client.hud.RPGHudRenderer;
import com.epicrealms.client.network.ClientNetworkHandler;
import com.epicrealms.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class EpicRealmsClient implements ClientModInitializer {

    public static final EntityModelLayer ORC_WARRIOR_LAYER = new EntityModelLayer(
            Identifier.of(EpicRealms.MOD_ID, "orc_warrior"), "main");

    public static final EntityModelLayer SHADOW_WRAITH_LAYER = new EntityModelLayer(
            Identifier.of(EpicRealms.MOD_ID, "shadow_wraith"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(ORC_WARRIOR_LAYER, OrcWarriorModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(SHADOW_WRAITH_LAYER, OrcWarriorModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.ORC_WARRIOR, OrcWarriorRenderer::new);
        EntityRendererRegistry.register(ModEntities.SHADOW_WRAITH, ShadowWraithRenderer::new);

        ClientNetworkHandler.initialize();
        RPGHudRenderer.initialize();
    }
}