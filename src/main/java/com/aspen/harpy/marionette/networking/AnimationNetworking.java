package com.aspen.harpy.marionette.networking;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class AnimationNetworking {

    public static final Identifier PLAY_FINAL_CUT =
            new Identifier("marionette", "play_final_cut");

    public static void playFinalCut(ServerPlayerEntity player) {

        sendFinalCut(player, player);

        for (ServerPlayerEntity observer : PlayerLookup.tracking(player)) {
            if (observer != player) {
                sendFinalCut(observer, player);
            }
        }
    }

    private static void sendFinalCut(
            ServerPlayerEntity recipient,
            ServerPlayerEntity animatedPlayer
    ) {
        var buffer = PacketByteBufs.create();

        buffer.writeInt(animatedPlayer.getId());

        ServerPlayNetworking.send(
                recipient,
                PLAY_FINAL_CUT,
                buffer
        );
    }
}