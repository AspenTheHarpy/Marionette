package com.aspen.harpy.marionette.client;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class PossessionBodyRenderer {

    public static void register() {

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {

            if (!PossessionClient.isPossessing()) {
                return;
            }

            MinecraftClient client =
                    MinecraftClient.getInstance();

            ClientPlayerEntity player = client.player;

            if (player == null
                    || client.world == null
                    || player.isRemoved()
                    || !player.isAlive()) {
                return;
            }

            if (client.getCameraEntity() == player) {
                return;
            }

            MatrixStack matrices = context.matrixStack();

            VertexConsumerProvider consumers =
                    context.consumers();

            if (matrices == null || consumers == null) {
                return;
            }

            float tickDelta = context.tickDelta();

            Vec3d cameraPos = context.camera().getPos();

            double x = MathHelper.lerp(
                    tickDelta,
                    player.lastRenderX,
                    player.getX()
            ) - cameraPos.x;

            double y = MathHelper.lerp(
                    tickDelta,
                    player.lastRenderY,
                    player.getY()
            ) - cameraPos.y;

            double z = MathHelper.lerp(
                    tickDelta,
                    player.lastRenderZ,
                    player.getZ()
            ) - cameraPos.z;

            float yaw = MathHelper.lerpAngleDegrees(
                    tickDelta,
                    player.prevYaw,
                    player.getYaw()
            );

            EntityRenderDispatcher dispatcher =
                    client.getEntityRenderDispatcher();

            int light = dispatcher.getLight(
                    player,
                    tickDelta
            );

            matrices.push();

            try {

                dispatcher.render(
                        player,
                        x,
                        y,
                        z,
                        yaw,
                        tickDelta,
                        matrices,
                        consumers,
                        light
                );

            } finally {

                matrices.pop();
            }
        });
    }
}