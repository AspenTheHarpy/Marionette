package com.aspen.harpy.marionette.networking;

import com.aspen.harpy.marionette.ability.PossessionCombat;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public final class PossessionCombatNetworking {

    public static final Identifier ATTACK_POSSESSION =
            new Identifier(
                    "marionette",
                    "attack_possession"
            );

    public static void register() {

        ServerPlayNetworking.registerGlobalReceiver(
                ATTACK_POSSESSION,
                (server, player, handler, buffer, responseSender) -> {

                    server.execute(() -> {

                        System.out.println(
                                "[Marionette] Possession attack received from "
                                        + player.getName().getString()
                        );

                        PossessionCombat.attack(player);
                    });
                }
        );

        System.out.println(
                "[Marionette] Possession combat networking registered"
        );
    }
}