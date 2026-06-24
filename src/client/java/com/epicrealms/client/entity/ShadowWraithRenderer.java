package com.epicrealms.client.entity;

import com.epicrealms.EpicRealmsClient;
import com.epicrealms.entity.ShadowWraithBossEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class ShadowWraithRenderer extends MobEntityRenderer<ShadowWraithBossEntity, ShadowWraithRenderState, OrcWarriorModel> {

    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/entity/enderman/enderman.png");

    public ShadowWraithRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new OrcWarriorModel(ctx.getPart(EpicRealmsClient.SHADOW_WRAITH_LAYER)), 0.6f);
    }

    @Override
    public ShadowWraithRenderState createRenderState() {
        return new ShadowWraithRenderState();
    }

    @Override
    public void updateRenderState(ShadowWraithBossEntity entity, ShadowWraithRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
    }

    @Override
    public Identifier getTexture(ShadowWraithRenderState state) {
        return TEXTURE;
    }
}