
package com.aspen.harpy.marionette.entity.client;

import com.aspen.harpy.marionette.entity.custom.MarionetteEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class MarionetteEntityModel extends EntityModel<MarionetteEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(
            new Identifier("marionette", "marionette"),
            "main"
    );

    private final ModelPart root;
    public final ModelPart torso;
    public final ModelPart head;
    public final ModelPart leftArm;
    public final ModelPart rightArm;
    public final ModelPart leftLeg;
    public final ModelPart rightLeg;

    public MarionetteEntityModel(ModelPart root) {
        this.root = root;
        this.torso = root.getChild("torso");
        this.head = torso.getChild("head");
        this.leftArm = torso.getChild("left_arm");
        this.rightArm = torso.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        ModelPartData torso = root.addChild(
                "torso",
                ModelPartBuilder.create()
                        .uv(0, 0)
                        .cuboid(-4.0F, -8.0F, -2.0F, 8.0F, 9.0F, 4.0F),
                ModelTransform.pivot(0.0F, 17.0F, 0.0F)
        );

        torso.addChild(
                "head",
                ModelPartBuilder.create()
                        .uv(0, 13)
                        .cuboid(-4.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                ModelTransform.pivot(1.0F, -8.0F, 0.0F)
        );

        torso.addChild(
                "left_arm",
                ModelPartBuilder.create()
                        .uv(24, 0)
                        .cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                ModelTransform.pivot(-5.0F, -7.0F, 0.0F)
        );

        torso.addChild(
                "right_arm",
                ModelPartBuilder.create()
                        .uv(24, 10)
                        .cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                ModelTransform.pivot(5.0F, -7.0F, 0.0F)
        );

        root.addChild(
                "left_leg",
                ModelPartBuilder.create()
                        .uv(24, 20)
                        .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                ModelTransform.pivot(2.0F, 17.0F, 0.0F)
        );

        root.addChild(
                "right_leg",
                ModelPartBuilder.create()
                        .uv(0, 25)
                        .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                ModelTransform.pivot(-2.0F, 17.0F, 0.0F)
        );

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public void setAngles(
            MarionetteEntity entity,
            float limbAngle,
            float limbDistance,
            float animationProgress,
            float headYaw,
            float headPitch
    ) {
        root.resetTransform();
        torso.resetTransform();
        head.resetTransform();
        leftArm.resetTransform();
        rightArm.resetTransform();
        leftLeg.resetTransform();
        rightLeg.resetTransform();

        head.yaw = headYaw * 0.017453292F;
        head.pitch = headPitch * 0.017453292F;

        MarionetteAnimations.animate(
                this,
                entity,
                limbAngle,
                limbDistance,
                animationProgress
        );
    }

    @Override
    public void render(
            MatrixStack matrices,
            VertexConsumer vertices,
            int light,
            int overlay,
            float red,
            float green,
            float blue,
            float alpha
    ) {
        root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
