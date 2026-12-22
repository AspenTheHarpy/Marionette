package com.aspen.harpy.marionette.client;

import com.aspen.harpy.marionette.networking.AnimationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public class AnimationClient {

    public static void register() {

        ClientPlayNetworking.registerGlobalReceiver(
                AnimationNetworking.PLAY_FINAL_CUT,
                (client, handler, buffer, responseSender) -> {

                    int entityId = buffer.readInt();

                    client.execute(() -> {

                        if (client.world == null) return;

                        var entity = client.world.getEntityById(entityId);

                        if (entity instanceof AbstractClientPlayerEntity player) {
                            PlayerAnimations.playFinalCut(player);
                        }
                    });
                }
        );
    }
}