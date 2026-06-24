package com.epicrealms.client.entity;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelPartNames;
import net.minecraft.util.math.MathHelper;

public class OrcWarriorModel extends EntityModel<OrcWarriorRenderState> {

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public OrcWarriorModel(ModelPart root) {
        super(root);
        this.head     = root.getChild(EntityModelPartNames.HEAD);
        this.body     = root.getChild(EntityModelPartNames.BODY);
        this.rightArm = root.getChild(EntityModelPartNames.RIGHT_ARM);
        this.leftArm  = root.getChild(EntityModelPartNames.LEFT_ARM);
        this.rightLeg = root.getChild(EntityModelPartNames.RIGHT_LEG);
        this.leftLeg  = root.getChild(EntityModelPartNames.LEFT_LEG);
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        root.addChild(EntityModelPartNames.HEAD,
                ModelPartBuilder.create().uv(0, 0).cuboid(-4f, -8f, -4f, 8, 8, 8),
                ModelTransform.pivot(0f, 0f, 0f));

        root.addChild(EntityModelPartNames.BODY,
                ModelPartBuilder.create().uv(16, 16).cuboid(-4f, 0f, -2f, 8, 12, 4),
                ModelTransform.pivot(0f, 0f, 0f));

        root.addChild(EntityModelPartNames.RIGHT_ARM,
                ModelPartBuilder.create().uv(40, 16).cuboid(-3f, -2f, -2f, 4, 12, 4),
                ModelTransform.pivot(-5f, 2f, 0f));

        root.addChild(EntityModelPartNames.LEFT_ARM,
                ModelPartBuilder.create().uv(40, 16).cuboid(-1f, -2f, -2f, 4, 12, 4),
                ModelTransform.pivot(5f, 2f, 0f));

        root.addChild(EntityModelPartNames.RIGHT_LEG,
                ModelPartBuilder.create().uv(0, 16).cuboid(-2f, 0f, -2f, 4, 12, 4),
                ModelTransform.pivot(-2f, 12f, 0f));

        root.addChild(EntityModelPartNames.LEFT_LEG,
                ModelPartBuilder.create().uv(0, 16).cuboid(-2f, 0f, -2f, 4, 12, 4),
                ModelTransform.pivot(2f, 12f, 0f));

        return TexturedModelData.of(data, 64, 32);
    }

    @Override
    public void setAngles(OrcWarriorRenderState state) {
        super.setAngles(state);
        float limbAngle    = state.limbAngle;
        float limbDistance = state.limbDistance;
        float bodyYaw      = state.bodyYaw * (float) (Math.PI / 180.0);

        rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 1.4f * limbDistance;
        leftLeg.pitch  = MathHelper.cos(limbAngle * 0.6662f) * 1.4f * limbDistance;
        rightArm.pitch = MathHelper.cos(limbAngle * 0.6662f) * 1.4f * limbDistance;
        leftArm.pitch  = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 1.4f * limbDistance;

        rightArm.roll = 0f;
        leftArm.roll  = 0f;
        body.yaw = bodyYaw;
        head.yaw = state.headYaw * (float) (Math.PI / 180.0);
        head.pitch = state.pitch * (float) (Math.PI / 180.0);
    }
}