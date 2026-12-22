package com.aspen.harpy.marionette.client.render;

import com.aspen.harpy.marionette.client.model.PuppeteersCloakModel;
import com.aspen.harpy.marionette.item.custom.PuppeteersCloakItem;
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

public class PuppeteersCloakRenderer implements TrinketRenderer {

    private static final Identifier HOOD_UP_TEXTURE =
            new Identifier(
                    "marionette",
                    "textures/entity/puppeteers_cloak.png"
            );

    private static final Identifier HOOD_DOWN_TEXTURE =
            new Identifier(
                    "marionette",
                    "textures/entity/puppeteers_cloak_hood_down.png"
            );

    private final PuppeteersCloakModel model =
            new PuppeteersCloakModel();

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
        if (!(stack.getItem() instanceof PuppeteersCloakItem)) {
            return;
        }

        if (!(contextModel instanceof BipedEntityModel<?> biped)) {
            return;
        }

        if (entity.isInvisible()) {
            return;
        }

        boolean hoodUp =
                PuppeteersCloakItem.isHoodUp(stack);

        Identifier texture = hoodUp
                ? HOOD_UP_TEXTURE
                : HOOD_DOWN_TEXTURE;

        VertexConsumer vertices = vertexConsumers.getBuffer(
                RenderLayer.getEntityCutoutNoCull(texture)
        );

        matrices.push();

        model.render(
                matrices,
                vertices,
                biped,
                entity,
                hoodUp,
                limbAngle,
                limbDistance,
                animationProgress,
                light,
                OverlayTexture.DEFAULT_UV
        );

        matrices.pop();
    }
}