package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.item.ModItems;
import com.aspen.harpy.marionette.item.custom.CurtainCallItem;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin<T extends LivingEntity> {

    @Shadow
    @Final
    public ModelPart head;

    @Shadow
    @Final
    public ModelPart body;

    @Shadow
    @Final
    public ModelPart rightArm;

    @Shadow
    @Final
    public ModelPart leftArm;

    @Shadow
    protected abstract Arm getPreferredArm(T entity);

    @Inject(
            method = "setAngles",
            at = @At("TAIL")
    )
    private void marionette$blockingPose(
            T entity,
            float limbAngle,
            float limbDistance,
            float animationProgress,
            float headYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        if (!CurtainCallItem.isBlocking(entity)) {
            return;
        }

        rightArm.pitch = -MathHelper.HALF_PI;
        rightArm.yaw = 0.0F;
        rightArm.roll = 0.0F;

        leftArm.pitch = -MathHelper.HALF_PI;
        leftArm.yaw = 0.0F;
        leftArm.roll = 0.0F;
    }

    @Inject(
            method = "animateArms",
            at = @At("TAIL")
    )
    private void marionette$twoHandedSwing(
            T entity,
            float animationProgress,
            CallbackInfo ci
    ) {
        if (!entity.getMainHandStack().isOf(ModItems.CURTAIN_CALL)
                || CurtainCallItem.isBlocking(entity)) {
            return;
        }

        BipedEntityModel<?> model =
                (BipedEntityModel<?>) (Object) this;

        float progress = model.handSwingProgress;

        if (progress <= 0.0F) {
            return;
        }

        Arm opposite = getPreferredArm(entity).getOpposite();

        ModelPart oppositeArm = opposite == Arm.RIGHT
                ? rightArm
                : leftArm;

        double eased = 1.0D - Math.pow(
                1.0F - progress,
                3.0D
        );

        float headInfluence =
                MathHelper.sin(progress * MathHelper.PI)
                        * -(head.pitch - 0.7F)
                        * 0.75F;

        oppositeArm.pitch -=
                MathHelper.sin((float) (eased * Math.PI))
                        * 1.2F + headInfluence;

        oppositeArm.yaw += body.yaw * 2.0F;

        oppositeArm.roll +=
                MathHelper.sin(progress * MathHelper.PI)
                        * -0.4F;
    }
}