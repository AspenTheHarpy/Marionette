package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.item.ModItems;
import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import com.aspen.harpy.marionette.item.custom.CurtainCallItem;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {

    @Inject(
            method = "renderLabelIfPresent",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$hideNameTag(
            AbstractClientPlayerEntity player,
            Text text,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        if (PorcelainMaskAbilities.isNameless(player)) {
            ci.cancel();
        }
    }

    @Inject(
            method = "getArmPose",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void marionette$curtainCallPose(
            AbstractClientPlayerEntity player,
            Hand hand,
            CallbackInfoReturnable<BipedEntityModel.ArmPose> cir
    ) {
        if (!player.getMainHandStack().isOf(ModItems.CURTAIN_CALL)) {
            return;
        }

        if (CurtainCallItem.isBlocking(player)) {
            cir.setReturnValue(BipedEntityModel.ArmPose.BOW_AND_ARROW);
            return;
        }

        cir.setReturnValue(
                hand == Hand.MAIN_HAND
                        ? BipedEntityModel.ArmPose.BLOCK
                        : BipedEntityModel.ArmPose.CROSSBOW_CHARGE
        );
    }
}