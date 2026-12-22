package com.aspen.harpy.marionette.client.render;

import com.aspen.harpy.marionette.client.model.PorcelainMaskModel;
import com.aspen.harpy.marionette.item.custom.PorcelainMaskItem;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.client.TrinketRenderer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.Locale;

public class PorcelainMaskRenderer implements TrinketRenderer {

    private final PorcelainMaskModel model =
            new PorcelainMaskModel();

    @Override
    public void render(
            ItemStack stack,
            SlotReference slotReference,
            EntityModel<? extends LivingEntity> contextModel,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            LivingEntity entity,
            float limbAngle,
            float limbDistance,
            float tickDelta,
            float animationProgress,
            float headYaw,
            float headPitch
    ) {
        if (!(stack.getItem() instanceof PorcelainMaskItem mask)) {
            return;
        }

        if (!(contextModel instanceof BipedEntityModel<?> biped)) {
            return;
        }

        if (entity.isInvisible()) {
            return;
        }

        String textureName = mask.getType()
                .name()
                .toLowerCase(Locale.ROOT) + "_mask";

        Identifier texture = new Identifier(
                "marionette",
                "textures/item/" + textureName + ".png"
        );

        matrices.push();

        biped.head.rotate(matrices);

        VertexConsumer vertices = vertexConsumers.getBuffer(
                RenderLayer.getEntityCutoutNoCull(texture)
        );

        model.render(
                matrices,
                vertices,
                light,
                OverlayTexture.DEFAULT_UV
        );

        matrices.pop();
    }
}