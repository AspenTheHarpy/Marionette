package com.aspen.harpy.marionette.client.model;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;

public class PuppeteersCloakModel {

    private final BipedEntityModel<LivingEntity> model;

    public PuppeteersCloakModel() {

        ModelPart root = TexturedModelData.of(
                BipedEntityModel.getModelData(
                        new Dilation(1.0F),
                        0.0F
                ),
                64,
                32
        ).createModel();

        model = new BipedEntityModel<>(root);
    }

    public void render(
            MatrixStack matrices,
            VertexConsumer vertices,
            BipedEntityModel<?> playerModel,
            LivingEntity entity,
            boolean hoodUp,
            float limbAngle,
            float limbDistance,
            float animationProgress,
            int light,
            int overlay
    ) {
        model.head.copyTransform(playerModel.head);
        model.hat.copyTransform(playerModel.hat);
        model.body.copyTransform(playerModel.body);

        model.rightArm.copyTransform(playerModel.rightArm);
        model.leftArm.copyTransform(playerModel.leftArm);

        model.rightLeg.copyTransform(playerModel.rightLeg);
        model.leftLeg.copyTransform(playerModel.leftLeg);

        model.child = playerModel.child;
        model.sneaking = playerModel.sneaking;
        model.riding = playerModel.riding;

        model.setVisible(false);

        model.head.visible = true;
        model.body.visible = true;
        model.rightArm.visible = true;
        model.leftArm.visible = true;

        model.render(
                matrices,
                vertices,
                light,
                overlay,
                1.0F,
                1.0F,
                1.0F,
                1.0F
        );
    }
}