
package com.aspen.harpy.marionette.networking;

import com.aspen.harpy.marionette.Marionette;
import com.aspen.harpy.marionette.ability.GrandEntranceManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public final class GrandEntranceNetworking {

    public static final Identifier DASH_PACKET =
            new Identifier(Marionette.MOD_ID, "grand_entrance");

    private GrandEntranceNetworking() {}

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(
                DASH_PACKET,
                (server, player, handler, buf, responseSender) ->
                        server.execute(() ->
                                GrandEntranceManager.start(player)
                        )
        );
    }
}
