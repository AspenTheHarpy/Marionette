
package com.aspen.harpy.marionette.client;

import com.aspen.harpy.marionette.networking.StringsAttachedNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;

public class StringsAttachedClient {

    private static StringsAttachedSoundInstance sound;

    public static void register() {

        ClientPlayNetworking.registerGlobalReceiver(
                StringsAttachedNetworking.STRINGS_ATTACHED_STATE,
                (client, handler, buffer, responseSender) -> {

                    boolean active = buffer.readBoolean();

                    client.execute(() -> setActive(client, active));
                }
        );

        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> stop(client)
        );
    }

    private static void setActive(
            MinecraftClient client,
            boolean active
    ) {

        if (active) {

            if (sound != null && !sound.isDone()) {
                return;
            }

            sound = new StringsAttachedSoundInstance();

            client.getSoundManager().play(sound);

        } else {
            stop(client);
        }
    }

    private static void stop(MinecraftClient client) {

        if (sound != null) {

            client.getSoundManager().stop(sound);

            sound = null;
        }
    }
}
