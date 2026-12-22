package com.aspen.harpy.marionette.client;

import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import com.aspen.harpy.marionette.networking.MaskAbilityNetworking;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.PacketByteBuf;
import org.lwjgl.glfw.GLFW;

public final class MaskAbilityClient {

    private static KeyBinding abilityKey;

    private static boolean jumpHeld = false;
    private static boolean dashUsed = false;
    private static boolean dashPending = false;
    private static boolean waitForJumpRelease = false;

    private static ClientPlayerEntity trackedPlayer;

    private MaskAbilityClient() {
    }

    public static void register() {

        abilityKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.marionette.mask_ability",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_V,
                        "category.marionette"
                )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                MaskAbilityNetworking.FOLLY_DASH_RESULT,
                (client, handler, buf, responseSender) -> {

                    boolean accepted = buf.readBoolean();
                    boolean used = buf.readBoolean();

                    client.execute(() -> {

                        dashPending = false;

                        if (client.player == null
                                || client.player.isOnGround()
                                || !client.player.isAlive()) {
                            dashUsed = false;
                            return;
                        }

                        dashUsed = accepted || used;
                    });
                }
        );

        ClientTickEvents.START_CLIENT_TICK.register(
                MaskAbilityClient::tick
        );

        ClientTickEvents.END_CLIENT_TICK.register(
                MaskAbilityClient::tickActiveAbility
        );

        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> reset()
        );
    }

    private static void tickActiveAbility(
            MinecraftClient client
    ) {
        while (abilityKey.wasPressed()) {

            ClientPlayerEntity player = client.player;

            if (player == null
                    || client.world == null
                    || client.currentScreen != null
                    || !player.isAlive()
                    || player.isSpectator()
                    || PossessionClient.isPossessing()) {
                continue;
            }

            if (!PorcelainMaskAbilities.hasActiveAbility(player)) {
                continue;
            }

            if (!ClientPlayNetworking.canSend(
                    MaskAbilityNetworking.ACTIVATE_MASK
            )) {
                continue;
            }

            ClientPlayNetworking.send(
                    MaskAbilityNetworking.ACTIVATE_MASK,
                    PacketByteBufs.empty()
            );
        }
    }

    private static void tick(MinecraftClient client) {

        ClientPlayerEntity player = client.player;

        if (player == null || client.world == null) {
            reset();
            return;
        }

        if (trackedPlayer != player) {
            reset();
            trackedPlayer = player;
        }

        boolean jumping = client.options.jumpKey.isPressed();

        boolean jumpPressed = jumping && !jumpHeld;

        jumpHeld = jumping;

        if (!jumping) {
            waitForJumpRelease = false;
        }

        if (player.isOnGround() || !player.isAlive()) {

            dashUsed = false;
            dashPending = false;
            waitForJumpRelease = false;

            return;
        }

        if (client.currentScreen != null
                || PossessionClient.isPossessing()
                || !PorcelainMaskAbilities.hasFolly(player)) {
            return;
        }

        if (!jumpPressed
                || dashUsed
                || dashPending
                || !PorcelainMaskAbilities.isFollyAirborne(player)) {
            return;
        }

        if (!ClientPlayNetworking.canSend(
                MaskAbilityNetworking.FOLLY_DASH
        )) {
            return;
        }

        float forward = 0.0F;
        float sideways = 0.0F;

        if (client.options.forwardKey.isPressed()) {
            forward += 1.0F;
        }

        if (client.options.backKey.isPressed()) {
            forward -= 1.0F;
        }

        if (client.options.leftKey.isPressed()) {
            sideways += 1.0F;
        }

        if (client.options.rightKey.isPressed()) {
            sideways -= 1.0F;
        }

        dashPending = true;
        waitForJumpRelease = true;

        PacketByteBuf buf = PacketByteBufs.create();

        buf.writeFloat(forward);
        buf.writeFloat(sideways);

        ClientPlayNetworking.send(
                MaskAbilityNetworking.FOLLY_DASH,
                buf
        );
    }

    public static boolean shouldBlockGale() {

        MinecraftClient client = MinecraftClient.getInstance();

        ClientPlayerEntity player = client.player;

        if (player == null
                || !PorcelainMaskAbilities.hasFolly(player)) {
            return false;
        }

        if (PossessionClient.isPossessing()) {
            return true;
        }

        if (!PorcelainMaskAbilities.isFollyAirborne(player)) {
            return false;
        }

        if (!ClientPlayNetworking.canSend(
                MaskAbilityNetworking.FOLLY_DASH
        )) {
            return false;
        }

        return !dashUsed
                || dashPending
                || waitForJumpRelease;
    }

    public static boolean hasUsedDash() {
        return dashUsed;
    }

    private static void reset() {

        jumpHeld = false;
        dashUsed = false;
        dashPending = false;
        waitForJumpRelease = false;

        trackedPlayer = null;
    }
}