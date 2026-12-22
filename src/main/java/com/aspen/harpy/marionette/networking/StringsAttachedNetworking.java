
package com.aspen.harpy.marionette.networking;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StringsAttachedNetworking {

    public static final Identifier STRINGS_ATTACHED_STATE =
            new Identifier("marionette", "strings_attached_state");

    private static final Map<UUID, Boolean> PLAYER_STATES =
            new HashMap<>();

    public static void update(
            ServerPlayerEntity player,
            boolean hasPuppets
    ) {

        UUID uuid = player.getUuid();

        Boolean previous = PLAYER_STATES.get(uuid);

        if (previous != null && previous == hasPuppets) {
            return;
        }

        PLAYER_STATES.put(uuid, hasPuppets);

        var buffer = PacketByteBufs.create();

        buffer.writeBoolean(hasPuppets);

        ServerPlayNetworking.send(
                player,
                STRINGS_ATTACHED_STATE,
                buffer
        );
    }

    public static void remove(ServerPlayerEntity player) {
        PLAYER_STATES.remove(player.getUuid());
    }
}
