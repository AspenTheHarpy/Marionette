
package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.client.PossessionClient;
import com.aspen.harpy.marionette.item.custom.CurtainCallItem;
import com.aspen.harpy.marionette.networking.GrandEntranceNetworking;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;

import org.lwjgl.glfw.GLFW;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {

    @Redirect(
            method = "updateMouse",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"
            )
    )
    private void marionette$redirectMouse(
            ClientPlayerEntity player,
            double deltaX,
            double deltaY
    ) {
        if (PossessionClient.isPossessing()) {
            PossessionClient.rotate(deltaX, deltaY);
        } else {
            player.changeLookDirection(deltaX, deltaY);
        }
    }

    @Inject(
            method = "onMouseButton",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$grandEntrance(
            long window,
            int button,
            int action,
            int mods,
            CallbackInfo ci
    ) {

        // Only detect a left-click press.
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT
                || action != GLFW.GLFW_PRESS) {
            return;
        }

        // Don't interfere with possession controls.
        if (PossessionClient.isPossessing()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        ClientPlayerEntity player = client.player;

        if (player == null) {
            return;
        }

        // Only activate while blocking with Curtain Call.
        if (!(player.getMainHandStack().getItem()
                instanceof CurtainCallItem)) {
            return;
        }

        if (!CurtainCallItem.isBlocking(player)) {
            return;
        }

        // Send the Grand Entrance request to the server.
        ClientPlayNetworking.send(
                GrandEntranceNetworking.DASH_PACKET,
                PacketByteBufs.empty()
        );

        // Prevent the normal attack.
        ci.cancel();
    }
}
