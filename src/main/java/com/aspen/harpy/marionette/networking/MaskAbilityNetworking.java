package com.aspen.harpy.marionette.networking;

import com.aspen.harpy.marionette.Marionette;
import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public final class MaskAbilityNetworking {

    public static final Identifier FOLLY_DASH =
            new Identifier(Marionette.MOD_ID, "folly_dash");

    public static final Identifier FOLLY_DASH_RESULT =
            new Identifier(Marionette.MOD_ID, "folly_dash_result");

    public static final Identifier ACTIVATE_MASK =
            new Identifier(Marionette.MOD_ID, "activate_mask");

    private MaskAbilityNetworking() {
    }

    public static void register() {

        ServerPlayNetworking.registerGlobalReceiver(
                FOLLY_DASH,
                (server, player, handler, buf, responseSender) -> {

                    float forward = buf.readFloat();
                    float sideways = buf.readFloat();

                    server.execute(() -> {

                        boolean accepted =
                                PorcelainMaskAbilities.performFollyDash(
                                        player,
                                        forward,
                                        sideways
                                );

                        PacketByteBuf response =
                                PacketByteBufs.create();

                        response.writeBoolean(accepted);

                        response.writeBoolean(
                                PorcelainMaskAbilities.hasUsedFollyDash(
                                        player
                                )
                        );

                        ServerPlayNetworking.send(
                                player,
                                FOLLY_DASH_RESULT,
                                response
                        );
                    });
                }
        );

        ServerPlayNetworking.registerGlobalReceiver(
                ACTIVATE_MASK,
                (server, player, handler, buf, responseSender) ->
                        server.execute(() ->
                                PorcelainMaskAbilities
                                        .activateEquippedAbility(player)
                        )
        );

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            for (var player : server.getPlayerManager().getPlayerList()) {
                PorcelainMaskAbilities.tick(player);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) ->
                        PorcelainMaskAbilities.clear(handler.player)
        );
    }
}