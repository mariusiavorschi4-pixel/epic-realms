package com.epicrealms.client.entity;

import com.epicrealms.EpicRealms;
import com.epicrealms.EpicRealmsClient;
import com.epicrealms.entity.OrcWarriorEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class OrcWarriorRenderer extends MobEntityRenderer<OrcWarriorEntity, OrcWarriorRenderState, OrcWarriorModel> {

    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/entity/zombie/zombie.png");

    public OrcWarriorRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new OrcWarriorModel(ctx.getPart(EpicRealmsClient.ORC_WARRIOR_LAYER)), 0.5f);
    }

    @Override
    public OrcWarriorRenderState createRenderState() {
        return new OrcWarriorRenderState();
    }

    @Override
    public void updateRenderState(OrcWarriorEntity entity, OrcWarriorRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
    }

    @Override
    public Identifier getTexture(OrcWarriorRenderState state) {
        return TEXTURE;
    }
}