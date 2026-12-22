
package com.aspen.harpy.marionette.client;

import com.aspen.harpy.marionette.sound.ModSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.random.Random;

public class StringsAttachedSoundInstance extends MovingSoundInstance {

    public StringsAttachedSoundInstance() {

        super(
                ModSounds.STRINGS_ATTACHED_LOOP,
                SoundCategory.PLAYERS,
                Random.create()
        );

        this.repeat = true;
        this.repeatDelay = 0;

        this.volume = 0.8F;
        this.pitch = 1.0F;

        this.relative = false;
    }

    @Override
    public void tick() {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            this.setDone();
            return;
        }

        this.x = client.player.getX();
        this.y = client.player.getY();
        this.z = client.player.getZ();
    }
}
