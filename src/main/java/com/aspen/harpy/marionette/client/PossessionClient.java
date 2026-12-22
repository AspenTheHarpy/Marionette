
package com.aspen.harpy.marionette.client;

import com.aspen.harpy.marionette.networking.PossessionNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class PossessionClient {

    private static int possessedEntityId = -1;

    private static Perspective originalPerspective;

    private static float cameraYaw;
    private static float cameraPitch;

    private static boolean releaseRequested;

    private static Vec3d bodyPosition;

    public static boolean isPossessing() {
        return possessedEntityId != -1;
    }

    public static Entity getTarget() {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null || !isPossessing()) {
            return null;
        }

        return client.world.getEntityById(possessedEntityId);
    }

    public static void rotate(double deltaX, double deltaY) {

        if (!isPossessing() || releaseRequested) {
            return;
        }

        cameraYaw = MathHelper.wrapDegrees(
                cameraYaw + (float) deltaX * 0.15f
        );

        cameraPitch = MathHelper.clamp(
                cameraPitch + (float) deltaY * 0.15f,
                -90.0f,
                90.0f
        );

        applyRotation();
    }

    public static void applyRotation() {

        if (!isPossessing()) {
            return;
        }

        Entity target = getTarget();

        if (target == null || target.isRemoved()) {
            return;
        }

        target.setYaw(cameraYaw);
        target.setPitch(cameraPitch);

        target.prevYaw = cameraYaw;
        target.prevPitch = cameraPitch;

        if (target instanceof LivingEntity living) {

            living.setHeadYaw(cameraYaw);
            living.setBodyYaw(cameraYaw);

            living.prevHeadYaw = cameraYaw;
            living.prevBodyYaw = cameraYaw;
        }
    }

    private static void freezeBody(MinecraftClient client) {

        PlayerEntity player = client.player;

        if (player == null || bodyPosition == null) {
            return;
        }

        // Remove any momentum the player already had.
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;

        // Keep the player at the original possession position.
        player.setPosition(
                bodyPosition.x,
                bodyPosition.y,
                bodyPosition.z
        );

        player.fallDistance = 0;
    }

    private static void sendMovement(MinecraftClient client) {

        float forward = 0;
        float sideways = 0;

        boolean jumping = false;
        boolean descending = false;

        if (client.currentScreen == null) {

            if (client.options.forwardKey.isPressed()) {
                forward += 1;
            }

            if (client.options.backKey.isPressed()) {
                forward -= 1;
            }

            if (client.options.leftKey.isPressed()) {
                sideways += 1;
            }

            if (client.options.rightKey.isPressed()) {
                sideways -= 1;
            }

            jumping = client.options.jumpKey.isPressed();
            descending = client.options.sprintKey.isPressed();
        }

        PacketByteBuf buffer = PacketByteBufs.create();

        buffer.writeFloat(forward);
        buffer.writeFloat(sideways);

        buffer.writeBoolean(jumping);
        buffer.writeBoolean(descending);

        ClientPlayNetworking.send(
                PossessionNetworking.MOVE_POSSESSION,
                buffer
        );
    }

    public static void register() {

        ClientPlayNetworking.registerGlobalReceiver(
                PossessionNetworking.START_POSSESSION,
                (client, handler, buffer, responseSender) -> {

                    int entityId = buffer.readInt();

                    client.execute(() -> start(client, entityId));
                }
        );

        ClientPlayNetworking.registerGlobalReceiver(
                PossessionNetworking.END_POSSESSION,
                (client, handler, buffer, responseSender) -> {

                    client.execute(() -> release(client));
                }
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (!isPossessing()
                    || client.world == null
                    || client.player == null) {
                return;
            }

            // Freeze the player's body every client tick.
            freezeBody(client);

            Entity target = getTarget();

            if (target == null || target.isRemoved()) {
                client.setCameraEntity(client.player);
                return;
            }

            if (client.getCameraEntity() != target) {
                client.setCameraEntity(target);
            }

            if (client.currentScreen == null
                    && client.options.sneakKey.isPressed()
                    && !releaseRequested) {

                releaseRequested = true;

                ClientPlayNetworking.send(
                        PossessionNetworking.RELEASE_POSSESSION,
                        PacketByteBufs.empty()
                );

                return;
            }

            if (releaseRequested) {
                return;
            }

            applyRotation();

            PacketByteBuf rotationBuffer = PacketByteBufs.create();

            rotationBuffer.writeFloat(cameraYaw);
            rotationBuffer.writeFloat(cameraPitch);

            ClientPlayNetworking.send(
                    PossessionNetworking.ROTATE_POSSESSION,
                    rotationBuffer
            );

            sendMovement(client);
        });

        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> release(client)
        );
    }

    private static void start(
            MinecraftClient client,
            int entityId
    ) {

        if (!isPossessing()) {

            originalPerspective = client.options.getPerspective();

            if (client.player != null) {

                bodyPosition = client.player.getPos();

                // Clear existing movement immediately.
                client.player.setVelocity(Vec3d.ZERO);
                client.player.fallDistance = 0;
            }
        }

        possessedEntityId = entityId;
        releaseRequested = false;

        client.options.setPerspective(Perspective.FIRST_PERSON);

        Entity target = getTarget();

        if (target != null) {

            cameraYaw = target.getYaw();
            cameraPitch = target.getPitch();

            applyRotation();

            client.setCameraEntity(target);

        } else if (client.player != null) {

            cameraYaw = client.player.getYaw();
            cameraPitch = client.player.getPitch();
        }
    }

    public static void release(MinecraftClient client) {

        possessedEntityId = -1;
        releaseRequested = false;

        bodyPosition = null;

        if (client.player != null) {
            client.setCameraEntity(client.player);
        }

        if (originalPerspective != null) {

            client.options.setPerspective(originalPerspective);

            originalPerspective = null;
        }
    }
}